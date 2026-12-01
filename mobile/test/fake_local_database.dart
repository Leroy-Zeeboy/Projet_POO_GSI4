// Fake in-memory database for testing without SQLite native dependencies
// This implements the same interface as LocalDatabase but uses Dart maps

import 'package:drift/drift.dart';
import 'package:voyagecam_mobile/core/offline/local_database.dart';

class FakeLocalDatabase {
  final Map<int, BilletsLocauxData> _billets = {};
  final Map<int, ScansLocauxData> _scans = {};
  int _nextBilletId = 1;
  int _nextScanId = 1;

  // Helper to get value or default
  T _getValue<T>(Value<T>? value, T defaultValue) {
    if (value == null || !value.present) {
      return defaultValue;
    }
    return value.value;
  }

  // Billets locaux
  Future<int> insertBilletLocal(BilletsLocauxCompanion billet) async {
    final id = _nextBilletId++;
    final data = BilletsLocauxData(
      id: id,
      billetId: _getValue(billet.billetId, ''),
      departId: _getValue(billet.departId, ''),
      qrCode: _getValue(billet.qrCode, ''),
      qrSignature: _getValue(billet.qrSignature, ''),
      passagerNom: _getValue(billet.passagerNom, ''),
      passagerPrenom: _getValue(billet.passagerPrenom, ''),
      passagerCni: _getValue(billet.passagerCni, ''),
      siegeNumero: _getValue(billet.siegeNumero, 0),
      statut: _getValue(billet.statut, 'EN_ATTENTE'),
      dateEmission: _getValue(billet.dateEmission, DateTime.now()),
      dateEmbarquement: billet.dateEmbarquement.value,
      synced: _getValue(billet.synced, false),
      createdAt: DateTime.now(),
      updatedAt: DateTime.now(),
    );
    _billets[id] = data;
    return id;
  }

  Future<List<BilletsLocauxData>> getAllBilletsLocaux() async {
    return _billets.values.toList();
  }

  Future<BilletsLocauxData?> getBilletLocalById(String billetId) async {
    return _billets.values.where((b) => b.billetId == billetId).firstOrNull;
  }

  Future<List<BilletsLocauxData>> getUnsyncedBillets() async {
    return _billets.values.where((b) => !b.synced).toList();
  }

  Future<void> markBilletSynced(int id) async {
    final billet = _billets[id];
    if (billet != null) {
      _billets[id] = BilletsLocauxData(
        id: billet.id,
        billetId: billet.billetId,
        departId: billet.departId,
        qrCode: billet.qrCode,
        qrSignature: billet.qrSignature,
        passagerNom: billet.passagerNom,
        passagerPrenom: billet.passagerPrenom,
        passagerCni: billet.passagerCni,
        siegeNumero: billet.siegeNumero,
        statut: billet.statut,
        dateEmission: billet.dateEmission,
        dateEmbarquement: billet.dateEmbarquement,
        synced: true,
        createdAt: billet.createdAt,
        updatedAt: DateTime.now(),
      );
    }
  }

  Future<void> updateBilletLocal(BilletsLocauxCompanion billet) async {
    if (billet.id.value != null && _billets.containsKey(billet.id.value!)) {
      final existing = _billets[billet.id.value!]!;
      _billets[billet.id.value!] = BilletsLocauxData(
        id: existing.id,
        billetId: _getValue(billet.billetId, existing.billetId),
        departId: _getValue(billet.departId, existing.departId),
        qrCode: _getValue(billet.qrCode, existing.qrCode),
        qrSignature: _getValue(billet.qrSignature, existing.qrSignature),
        passagerNom: _getValue(billet.passagerNom, existing.passagerNom),
        passagerPrenom: _getValue(billet.passagerPrenom, existing.passagerPrenom),
        passagerCni: _getValue(billet.passagerCni, existing.passagerCni),
        siegeNumero: _getValue(billet.siegeNumero, existing.siegeNumero),
        statut: _getValue(billet.statut, existing.statut),
        dateEmission: _getValue(billet.dateEmission, existing.dateEmission),
        dateEmbarquement: billet.dateEmbarquement.value ?? existing.dateEmbarquement,
        synced: _getValue(billet.synced, existing.synced),
        createdAt: existing.createdAt,
        updatedAt: DateTime.now(),
      );
    }
  }

  // Scans locaux
  Future<int> insertScanLocal(ScansLocauxCompanion scan) async {
    final id = _nextScanId++;
    final data = ScansLocauxData(
      id: id,
      billetId: _getValue(scan.billetId, ''),
      departId: _getValue(scan.departId, ''),
      passagerCni: _getValue(scan.passagerCni, ''),
      contactUrgence: _getValue(scan.contactUrgence, ''),
      siegeNumero: _getValue(scan.siegeNumero, 0),
      scanneAt: _getValue(scan.scanneAt, DateTime.now()),
      synced: _getValue(scan.synced, false),
      createdAt: DateTime.now(),
    );
    _scans[id] = data;
    return id;
  }

  Future<List<ScansLocauxData>> getUnsyncedScans() async {
    return _scans.values.where((s) => !s.synced).toList();
  }

  Future<void> markScanSynced(int id) async {
    final scan = _scans[id];
    if (scan != null) {
      _scans[id] = ScansLocauxData(
        id: scan.id,
        billetId: scan.billetId,
        departId: scan.departId,
        passagerCni: scan.passagerCni,
        contactUrgence: scan.contactUrgence,
        siegeNumero: scan.siegeNumero,
        scanneAt: scan.scanneAt,
        synced: true,
        createdAt: scan.createdAt,
      );
    }
  }

  Future<void> deleteOldScans({Duration olderThan = const Duration(days: 30)}) async {
    final cutoff = DateTime.now().subtract(olderThan);
    _scans.removeWhere((_, scan) => scan.createdAt.isBefore(cutoff));
  }

  void clear() {
    _billets.clear();
    _scans.clear();
    _nextBilletId = 1;
    _nextScanId = 1;
  }
}