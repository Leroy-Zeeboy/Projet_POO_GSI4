import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:qr_flutter/qr_flutter.dart';
import 'package:voyagecam_mobile/core/security/secure_storage_service.dart';

class BilletPage extends ConsumerWidget {
  final String billetId;
  const BilletPage({super.key, required this.billetId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    // Mock billet data
    final billet = _MockBillet(
      id: billetId,
      departId: 'dep1',
      siegeNumero: 12,
      passagerNom: 'Dupont',
      passagerPrenom: 'Jean',
      passagerTelephone: '690 00 00 00',
      passagerCni: '123456789',
      contactUrgenceNom: 'Dupont Marie',
      contactUrgenceTelephone: '699 00 00 00',
      qrCode: _generateQRCode(billetId, 'dep1'),
      statut: 'EMIS',
      dateEmission: DateTime.now(),
      dateDepart: DateTime.now().add(const Duration(days: 1)),
      ligne: 'Yaoundé → Douala',
      heureDepart: '08:00',
      bus: 'LT-1234 (VIP)',
    );

    return Scaffold(
      appBar: AppBar(
        title: const Text('Mon billet'),
        actions: [
          IconButton(icon: const Icon(Icons.share), onPressed: () {}),
          IconButton(icon: const Icon(Icons.download), onPressed: () {}),
        ],
      ),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            _buildStatusBadge(billet.statut),
            const SizedBox(height: 16),
            Card(
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Column(
                  children: [
                    Row(
                      children: [
                        Container(
                          width: 48,
                          height: 48,
                          decoration: BoxDecoration(color: Colors.blue[100], borderRadius: BorderRadius.circular(12)),
                          child: Icon(Icons.directions_bus, color: Colors.blue[700], size: 24),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(billet.ligne, style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold)),
                              Text(billet.bus, style: Theme.of(context).textTheme.bodyMedium?.copyWith(color: Colors.grey[600])),
                            ],
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 16),
                    Divider(color: Colors.grey[300]),
                    const SizedBox(height: 16),
                    _buildInfoRow('Date', _formatDate(billet.dateDepart)),
                    _buildInfoRow('Heure', '${billet.heureDepart} (arrivée estimée 11:30)'),
                    _buildInfoRow('Siège', '${billet.siegeNumero}'),
                    _buildInfoRow('Passager', '${billet.passagerPrenom} ${billet.passagerNom}'),
                    _buildInfoRow('Téléphone', billet.passagerTelephone),
                    _buildInfoRow('CNI', billet.passagerCni),
                    _buildInfoRow('Contact urgence', '${billet.contactUrgenceNom} - ${billet.contactUrgenceTelephone}'),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 24),
            Text('QR Code d\'embarquement', style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold), textAlign: TextAlign.center),
            const SizedBox(height: 16),
            Center(
              child: Container(
                padding: const EdgeInsets.all(20),
                decoration: BoxDecoration(color: Colors.white, borderRadius: BorderRadius.circular(16), border: Border.all(color: Colors.grey[300]!)),
                child: _buildQRCode(billet.qrCode),
              ),
            ),
            const SizedBox(height: 12),
            Text('Présentez ce QR code au contrôleur', style: Theme.of(context).textTheme.bodyMedium?.copyWith(color: Colors.grey[600]), textAlign: TextAlign.center),
            const SizedBox(height: 24),
            Card(
              color: Colors.amber[50],
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Row(
                      children: [
                        Icon(Icons.warning_amber, color: Colors.amber[700]),
                        const SizedBox(width: 8),
                        Text('Important', style: TextStyle(fontWeight: FontWeight.bold, color: Colors.amber[800])),
                      ],
                    ),
                    const SizedBox(height: 8),
                    _buildInstruction('Arrivez 30 min avant le départ'),
                    _buildInstruction('Munissez-vous de votre CNI'),
                    _buildInstruction('Billet personnel et non transférable'),
                    _buildInstruction('Vente en ligne fermée 30 min avant départ'),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 24),
            Row(
              children: [
                Expanded(child: OutlinedButton.icon(onPressed: () {}, icon: const Icon(Icons.share), label: const Text('Partager'))),
                const SizedBox(width: 12),
                Expanded(child: FilledButton.icon(onPressed: () {}, icon: const Icon(Icons.download), label: const Text('Télécharger'))),
              ],
            ),
            const SizedBox(height: 24),
          ],
        ),
      ),
    );
  }

  String _generateQRCode(String billetId, String departId) {
    final data = {
      'billetId': billetId,
      'departId': departId,
      'nom': 'Dupont',
      'prenom': 'Jean',
      'cni': '123456789',
      'siege': '12',
      'contactUrgence': '699 00 00 00',
      // In real app, add HMAC signature here
    };
    return jsonEncode(data);
  }

  Widget _buildQRCode(String data) {
    return QrImageView(
      data: data,
      version: QrVersions.auto,
      size: 200.0,
      backgroundColor: Colors.white,
      errorCorrectionLevel: QrErrorCorrectLevel.M,
    );
  }

  Widget _buildStatusBadge(String statut) {
    Color color;
    String label;
    switch (statut) {
      case 'EMIS':
        color = Colors.blue;
        label = 'Émis';
        break;
      case 'EMBARQUE':
        color = Colors.green;
        label = 'Embarqué';
        break;
      case 'ANNULE':
        color = Colors.red;
        label = 'Annulé';
        break;
      case 'REPORTE':
        color = Colors.orange;
        label = 'Reporté';
        break;
      default:
        color = Colors.grey;
        label = statut;
    }
    return Center(
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
        decoration: BoxDecoration(color: color.withOpacity(0.1), borderRadius: BorderRadius.circular(20), border: Border.all(color: color)),
        child: Text(label, style: TextStyle(color: color, fontWeight: FontWeight.bold)),
      ),
    );
  }

  Widget _buildInfoRow(String label, String value) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(width: 100, child: Text(label, style: TextStyle(color: Colors.grey[600]))),
          Expanded(child: Text(value, style: const TextStyle(fontWeight: FontWeight.w500))),
        ],
      ),
    );
  }

  Widget _buildInstruction(String text) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 2),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('• ', style: TextStyle(color: Colors.amber[700])),
          Expanded(child: Text(text, style: TextStyle(color: Colors.amber[800]))),
        ],
      ),
    );
  }

  String _formatDate(DateTime date) {
    return '${date.day.toString().padLeft(2, '0')}/${date.month.toString().padLeft(2, '0')}/${date.year}';
  }
}

class _MockBillet {
  final String id;
  final String departId;
  final int siegeNumero;
  final String passagerNom;
  final String passagerPrenom;
  final String passagerTelephone;
  final String passagerCni;
  final String contactUrgenceNom;
  final String contactUrgenceTelephone;
  final String qrCode;
  final String statut;
  final DateTime dateEmission;
  final DateTime dateDepart;
  final String ligne;
  final String heureDepart;
  final String bus;

  _MockBillet({
    required this.id,
    required this.departId,
    required this.siegeNumero,
    required this.passagerNom,
    required this.passagerPrenom,
    required this.passagerTelephone,
    required this.passagerCni,
    required this.contactUrgenceNom,
    required this.contactUrgenceTelephone,
    required this.qrCode,
    required this.statut,
    required this.dateEmission,
    required this.dateDepart,
    required this.ligne,
    required this.heureDepart,
    required this.bus,
  });
}