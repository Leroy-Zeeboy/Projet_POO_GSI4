import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:mobile_scanner/mobile_scanner.dart';
import 'package:drift/drift.dart' hide Column;

import 'package:voyagecam_mobile/core/offline/local_database.dart';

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

      if (billetId == null) {
        _showResult('QR invalide', 'Ce billet ne correspond pas à ce départ', Colors.red);
        return;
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
          qrSignature: Value(data['signature'] as String? ?? ''),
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

      _showResult('Embarquement OK', '${data['prenom']} ${data['nom']} - Siège ${data['siege']}', Colors.green);
    } catch (e) {
      _showResult('Erreur', 'QR code invalide: $e', Colors.red);
    }
  }

  Map<String, String> _parseQR(String qrData) {
    try {
      final json = qrData;
      // Simple parsing - in real app use jsonDecode
      return {
        'billetId': _extract(json, 'billetId'),
        'departId': _extract(json, 'departId'),
        'signature': _extract(json, 'signature'),
        'nom': _extract(json, 'nom'),
        'prenom': _extract(json, 'prenom'),
        'cni': _extract(json, 'cni'),
        'siege': _extract(json, 'siege'),
        'contactUrgence': _extract(json, 'contactUrgence'),
      };
    } catch (_) {
      return {};
    }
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