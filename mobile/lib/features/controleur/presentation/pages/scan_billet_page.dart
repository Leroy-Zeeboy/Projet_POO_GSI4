import 'dart:convert';
import 'package:crypto/crypto.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:mobile_scanner/mobile_scanner.dart';
import 'package:drift/drift.dart' hide Column;

import 'package:voyagecam_mobile/core/offline/local_database.dart';
import 'package:voyagecam_mobile/core/security/secure_storage_service.dart';

class ScanBilletPage extends ConsumerStatefulWidget {
  final String departId;
  const ScanBilletPage({super.key, required this.departId});

  @override
  ConsumerState<ScanBilletPage> createState() => _ScanBilletPageState();
}

class ScanResult {
  final String billetId;
  final String passengerName;
  final String seatNumber;
  final DateTime scannedAt;

  ScanResult({required this.billetId, required this.passengerName, required this.seatNumber, required this.scannedAt});
}

class _ScanBilletPageState extends ConsumerState<ScanBilletPage> {
  final MobileScannerController _scannerController = MobileScannerController();
  bool _scanning = true;
  final List<ScanResult> _scans = [];
  String? _hmacSecret;

  @override
  void initState() {
    super.initState();
    _loadHmacSecret();
  }

  Future<void> _loadHmacSecret() async {
    _hmacSecret = await SecureStorageService.instance.getHmacSecret();
  }

  @override
  void dispose() {
    _scannerController.dispose();
    super.dispose();
  }

  void _onDetect(BarcodeCapture capture) {
    if (!_scanning) return;

    final barcode = capture.barcodes.firstOrNull;
    if (barcode?.rawValue == null) return;

    _scanning = false;
    _scannerController.stop();

    _processScan(barcode!.rawValue!);
  }

  Future<void> _processScan(String qrData) async {
    try {
      final data = _parseQR(qrData);
      final billetId = data['billetId'] as String?;
      final departId = data['departId'] as String? ?? widget.departId;
      final signature = data['signature'] as String?;

      if (billetId == null) {
        _showResult('QR invalide', 'Ce billet ne correspond pas à ce départ', Colors.red);
        return;
      }

      // Verify HMAC signature
      if (signature != null && _hmacSecret != null) {
        final isValid = _verifyHmac(qrData, signature, _hmacSecret!);
        if (!isValid) {
          _showResult('Signature invalide', 'Le QR code a été altéré', Colors.red);
          return;
        }
      }

      // Check if already scanned locally
      final existing = await LocalDatabase.instance.getBilletLocalById(billetId);
      if (existing != null && existing.dateEmbarquement != null) {
        _showResult('Déjà embarqué', 'Ce billet a déjà été scanné à ${_formatTime(existing.dateEmbarquement!)}', Colors.orange);
        return;
      }

      // Save scan locally (offline mode)
      await LocalDatabase.instance.insertScanLocal(ScansLocauxCompanion(
        billetId: Value(billetId),
        departId: Value(departId),
        passagerCni: Value(data['cni'] as String? ?? ''),
        contactUrgence: Value(data['contactUrgence'] as String? ?? ''),
        siegeNumero: Value(int.tryParse(data['siege'] as String? ?? '0') ?? 0),
        scanneAt: Value(DateTime.now()),
        synced: const Value(false),
      ));

      // Also store billet if new
      if (existing == null) {
        await LocalDatabase.instance.insertBilletLocal(BilletsLocauxCompanion(
          billetId: Value(billetId),
          departId: Value(departId),
          qrCode: Value(qrData),
          qrSignature: Value(signature ?? ''),
          passagerNom: Value(data['nom'] as String? ?? ''),
          passagerPrenom: Value(data['prenom'] as String? ?? ''),
          passagerCni: Value(data['cni'] as String? ?? ''),
          siegeNumero: Value(int.tryParse(data['siege'] as String? ?? '0') ?? 0),
          statut: const Value('EMBARQUE'),
          dateEmission: Value(DateTime.now()),
          dateEmbarquement: Value(DateTime.now()),
          synced: const Value(false),
        ));
      }

      // Trigger background sync
      ref.read(backgroundSyncProvider).triggerScanSync();

      _showResult('Embarquement OK', '${data['prenom']} ${data['nom']} - Siège ${data['siege']}', Colors.green);
    } catch (e) {
      _showResult('Erreur', 'QR code invalide: $e', Colors.red);
    }
  }

  /// Parse QR code JSON data
  Map<String, String> _parseQR(String qrData) {
    try {
      final json = jsonDecode(qrData) as Map<String, dynamic>;
      return json.map((k, v) => MapEntry(k, v.toString()));
    } catch (_) {
      // Fallback: simple regex parsing for legacy format
      return {
        'billetId': _extract(qrData, 'billetId'),
        'departId': _extract(qrData, 'departId'),
        'signature': _extract(qrData, 'signature'),
        'nom': _extract(qrData, 'nom'),
        'prenom': _extract(qrData, 'prenom'),
        'cni': _extract(qrData, 'cni'),
        'siege': _extract(qrData, 'siege'),
        'contactUrgence': _extract(qrData, 'contactUrgence'),
      };
    }
  }

  /// Verify HMAC-SHA256 signature
  bool _verifyHmac(String payload, String signature, String secret) {
    try {
      // Extract the canonical JSON (without signature field)
      final json = jsonDecode(payload) as Map<String, dynamic>;
      final payloadWithoutSig = Map<String, dynamic>.from(json)..remove('signature');

      // Canonical JSON: sorted keys, no whitespace
      final canonical = _canonicalJson(payloadWithoutSig);

      // Compute HMAC-SHA256
      final hmac = Hmac(sha256, utf8.encode(secret));
      final digest = hmac.convert(utf8.encode(canonical));
      final computedSignature = base64Url.encode(digest.bytes);

      return computedSignature == signature;
    } catch (_) {
      return false;
    }
  }

  /// Generate canonical JSON string (sorted keys, no whitespace)
  String _canonicalJson(Map<String, dynamic> json) {
    final sortedKeys = json.keys.toList()..sort();
    final buffer = StringBuffer('{');
    for (int i = 0; i < sortedKeys.length; i++) {
      final key = sortedKeys[i];
      final value = json[key];
      if (i > 0) buffer.write(',');
      buffer.write('"${_escapeJson(key)}":${_jsonEncode(value)}');
    }
    buffer.write('}');
    return buffer.toString();
  }

  String _escapeJson(String s) => s.replaceAll('\\', '\\\\').replaceAll('"', '\\"');

  String _jsonEncode(dynamic value) {
    if (value == null) return 'null';
    if (value is String) return '"${_escapeJson(value)}"';
    if (value is bool) return value ? 'true' : 'false';
    if (value is num) return value.toString();
    if (value is Map) return _canonicalJson(Map<String, dynamic>.from(value));
    if (value is List) {
      final buffer = StringBuffer('[');
      for (int i = 0; i < value.length; i++) {
        if (i > 0) buffer.write(',');
        buffer.write(_jsonEncode(value[i]));
      }
      buffer.write(']');
      return buffer.toString();
    }
    return 'null';
  }

  String _extract(String json, String key) {
    final pattern = '"$key":"([^"]*)"';
    final match = RegExp(pattern).firstMatch(json);
    return match?.group(1) ?? '';
  }

  void _showResult(String title, String message, Color color) {
    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (context) => AlertDialog(
        title: Row(children: [Icon(Icons.check_circle, color: color), const SizedBox(width: 8), Text(title)]),
        content: Text(message),
        actions: [
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              setState(() => _scanning = true);
              _scannerController.start();
            },
            child: const Text('Continuer'),
          ),
        ],
      ),
    );
  }

  String _formatTime(DateTime dt) => '${dt.hour.toString().padLeft(2, '0')}:${dt.minute.toString().padLeft(2, '0')}';

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('Contrôle - ${widget.departId}'),
        actions: [
          IconButton(
            icon: Icon(_scanning ? Icons.pause : Icons.play_arrow),
            onPressed: () {
              setState(() => _scanning = !_scanning);
              _scanning ? _scannerController.start() : _scannerController.stop();
            },
          ),
          IconButton(
            icon: const Icon(Icons.sync),
            onPressed: () => context.push('/controleur/sync'),
          ),
        ],
      ),
      body: Stack(
        children: [
          MobileScanner(
            controller: _scannerController,
            onDetect: _onDetect,
          ),
          if (!_scanning)
            Container(
              color: Colors.black54,
              child: const Center(child: CircularProgressIndicator(color: Colors.white)),
            ),
          Positioned(
            bottom: 100,
            left: 16,
            right: 16,
            child: Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Row(
                      children: [
                        Icon(_scanning ? Icons.videocam : Icons.pause_circle, color: _scanning ? Colors.green : Colors.orange),
                        const SizedBox(width: 8),
                        Text(_scanning ? 'Scanner actif' : 'En pause', style: const TextStyle(fontWeight: FontWeight.bold)),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text('${_scans.length} billet(s) scanné(s) cette session', style: TextStyle(color: Colors.grey[600])),
                    const SizedBox(height: 8),
                    Row(
                      children: [
                        Expanded(
                          child: OutlinedButton.icon(
                            icon: const Icon(Icons.sync),
                            label: const Text('Synchroniser'),
                            onPressed: () => context.push('/controleur/sync'),
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}