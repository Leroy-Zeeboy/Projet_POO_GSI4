import 'package:dio/dio.dart';

import 'api_service.dart';
import 'models.dart';

/// Mock implementation of VoyageurApiService for testing and development
class MockVoyageurApiService implements VoyageurApiService {
  final Map<String, Siege> _sieges = {};
  final Map<String, Reservation> _reservations = {};
  final Map<String, Billet> _billets = {};
  final Map<String, PaiementResponse> _paiements = {};

  MockVoyageurApiService() {
    _initMockData();
  }

  void _initMockData() {
    // Mock sieges for depart "dep1"
    for (int i = 1; i <= 40; i++) {
      _sieges['dep1-s$i'] = Siege(
        id: 's$i',
        departId: 'dep1',
        numero: i,
        statut: i <= 5 ? 'OCCUPE' : 'LIBRE',
      );
    }
  }

  // ---------- DEPARTS ----------
  @override
  Future<List<Depart>> getDeparts({
    String? villeDepart,
    String? villeArrivee,
    String? date,
  }) async {
    await Future.delayed(const Duration(milliseconds: 300));
    return [
      Depart(
        id: 'dep1',
        ligneId: 'ligne1',
        ligneNom: 'Yaoundé → Douala',
        villeDepart: 'Yaoundé',
        villeArrivee: 'Douala',
        dateDepart: DateTime.now().add(const Duration(days: 1)),
        heureDepart: '08:00',
        heureArrivee: '11:30',
        prix: 15000,
        busId: 'bus1',
        busImmatriculation: 'LT-1234',
        busType: 'VIP',
        placesTotal: 40,
        placesDisponibles: 35,
        statut: 'PROGRAMME',
      ),
      Depart(
        id: 'dep2',
        ligneId: 'ligne1',
        ligneNom: 'Yaoundé → Douala',
        villeDepart: 'Yaoundé',
        villeArrivee: 'Douala',
        dateDepart: DateTime.now().add(const Duration(days: 1)),
        heureDepart: '14:00',
        heureArrivee: '17:30',
        prix: 12000,
        busId: 'bus2',
        busImmatriculation: 'LT-5678',
        busType: 'STANDARD',
        placesTotal: 50,
        placesDisponibles: 42,
        statut: 'PROGRAMME',
      ),
      Depart(
        id: 'dep3',
        ligneId: 'ligne2',
        ligneNom: 'Douala → Bafoussam',
        villeDepart: 'Douala',
        villeArrivee: 'Bafoussam',
        dateDepart: DateTime.now().add(const Duration(days: 2)),
        heureDepart: '09:00',
        heureArrivee: '13:00',
        prix: 8000,
        busId: 'bus3',
        busImmatriculation: 'LT-9012',
        busType: 'VIP',
        placesTotal: 40,
        placesDisponibles: 38,
        statut: 'PROGRAMME',
      ),
    ];
  }

  @override
  Future<Depart> getDepart(String id) async {
    await Future.delayed(const Duration(milliseconds: 200));
    final departs = await getDeparts();
    return departs.firstWhere((d) => d.id == id);
  }

  // ---------- SIEGES ----------
  @override
  Future<List<Siege>> getSieges(String departId) async {
    await Future.delayed(const Duration(milliseconds: 200));
    return _sieges.entries
        .where((e) => e.key.startsWith('$departId-'))
        .map((e) => e.value)
        .toList();
  }

  @override
  Future<Siege> bloquerSiege(String departId, String siegeId, Map<String, dynamic> body) async {
    await Future.delayed(const Duration(milliseconds: 300));
    final key = '$departId-$siegeId';
    final siege = _sieges[key];
    if (siege == null) throw DioException(requestOptions: RequestOptions(path: ''), error: 'Siège non trouvé');
    if (siege.statut != 'LIBRE') throw DioException(requestOptions: RequestOptions(path: ''), error: 'Siège non disponible');

    final updated = siege.copyWith(
      statut: 'BLOQUE',
      bloqueJusquau: DateTime.now().add(const Duration(minutes: 10)),
      passagerId: body['passagerId'] as String?,
    );
    _sieges[key] = updated;
    return updated;
  }

  @override
  Future<void> debloquerSiege(String departId, String siegeId) async {
    await Future.delayed(const Duration(milliseconds: 200));
    final key = '$departId-$siegeId';
    final siege = _sieges[key];
    if (siege != null && siege.statut == 'BLOQUE') {
      _sieges[key] = siege.copyWith(statut: 'LIBRE', bloqueJusquau: null, passagerId: null);
    }
  }

  // ---------- RESERVATIONS ----------
  @override
  Future<Reservation> createReservation(Reservation reservation) async {
    await Future.delayed(const Duration(milliseconds: 500));
    _reservations[reservation.id] = reservation;
    return reservation;
  }

  @override
  Future<Reservation> getReservation(String id) async {
    await Future.delayed(const Duration(milliseconds: 200));
    return _reservations[id]!;
  }

  @override
  Future<List<Reservation>> getReservations({String? telephone}) async {
    await Future.delayed(const Duration(milliseconds: 200));
    var list = _reservations.values.toList();
    if (telephone != null) {
      list = list.where((r) => r.passagerTelephone == telephone).toList();
    }
    return list;
  }

  @override
  Future<Reservation> confirmerReservation(String id) async {
    await Future.delayed(const Duration(milliseconds: 300));
    final res = _reservations[id]!;
    final confirmed = res.copyWith(
      statut: 'CONFIRMEE',
      dateConfirmation: DateTime.now(),
    );
    _reservations[id] = confirmed;
    return confirmed;
  }

  @override
  Future<Reservation> annulerReservation(String id) async {
    await Future.delayed(const Duration(milliseconds: 300));
    final res = _reservations[id]!;
    final cancelled = res.copyWith(statut: 'ANNULEE');
    _reservations[id] = cancelled;
    // Free up the seat
    final siegeKey = '${res.departId}-${res.siegeId}';
    if (_sieges.containsKey(siegeKey)) {
      _sieges[siegeKey] = _sieges[siegeKey]!.copyWith(statut: 'LIBRE', bloqueJusquau: null, passagerId: null);
    }
    return cancelled;
  }

  // ---------- PAIEMENTS ----------
  @override
  Future<PaiementResponse> initierPaiement(PaiementRequest request) async {
    await Future.delayed(const Duration(milliseconds: 500));
    final response = PaiementResponse(
      transactionId: 'txn_${DateTime.now().millisecondsSinceEpoch}',
      statut: 'EN_COURS',
      codeUSSD: request.methode == 'ORANGE_MONEY' ? '*150*1*${request.montant}#' : null,
      message: 'Paiement initié, veuillez valider sur votre téléphone',
      dateExpiration: DateTime.now().add(const Duration(minutes: 5)),
    );
    _paiements[response.transactionId] = response;
    return response;
  }

  @override
  Future<PaiementResponse> getPaiementStatus(String transactionId) async {
    await Future.delayed(const Duration(milliseconds: 300));
    return _paiements[transactionId] ?? PaiementResponse(transactionId: transactionId, statut: 'ECHOUE');
  }

  @override
  Future<PaiementResponse> verifierPaiement(String transactionId) async {
    await Future.delayed(const Duration(milliseconds: 500));
    final paiement = _paiements[transactionId]!;
    // Simulate successful payment after verification
    final confirmed = paiement.copyWith(statut: 'CONFIRME');
    _paiements[transactionId] = confirmed;
    return confirmed;
  }

  // ---------- BILLETS ----------
  @override
  Future<Billet> getBillet(String id) async {
    await Future.delayed(const Duration(milliseconds: 200));
    return _billets[id]!;
  }

  @override
  Future<List<Billet>> getBillets({String? telephone}) async {
    await Future.delayed(const Duration(milliseconds: 200));
    var list = _billets.values.toList();
    if (telephone != null) {
      list = list.where((b) => b.passagerTelephone == telephone).toList();
    }
    return list;
  }

  @override
  Future<Billet> annulerBillet(String id) async {
    await Future.delayed(const Duration(milliseconds: 300));
    final billet = _billets[id]!;
    final cancelled = billet.copyWith(statut: 'ANNULE');
    _billets[id] = cancelled;
    return cancelled;
  }

  @override
  Future<Billet> reporterBillet(String id, Map<String, dynamic> body) async {
    await Future.delayed(const Duration(milliseconds: 300));
    final billet = _billets[id]!;
    final reporte = billet.copyWith(statut: 'REPORTE');
    _billets[id] = reporte;
    return reporte;
  }

  // ---------- SUIVI ----------
  @override
  Future<SuiviDepart> getSuiviDepart(String departId) async {
    await Future.delayed(const Duration(milliseconds: 200));
    return SuiviDepart(
      departId: departId,
      ligneNom: 'Yaoundé → Douala',
      villeDepart: 'Yaoundé',
      villeArrivee: 'Douala',
      dateDepart: DateTime.now().add(const Duration(days: 1)),
      heureDepart: '08:00',
      statut: 'EN_COURS',
      positionActuelle: 'Edea',
      latitude: 3.8000,
      longitude: 10.1333,
      derniereMiseAJour: DateTime.now(),
      placesRestantes: 35,
    );
  }

  // ---------- SYNC ----------
  @override
  Future<SyncResponse> syncScans(List<ScanSyncRequest> scans) async {
    await Future.delayed(const Duration(milliseconds: 500));
    return SyncResponse(success: true, syncedCount: scans.length, failedCount: 0);
  }

  @override
  Future<SyncResponse> syncEmbarquements(List<EmbarquementSyncRequest> embarquements) async {
    await Future.delayed(const Duration(milliseconds: 500));
    return SyncResponse(success: true, syncedCount: embarquements.length, failedCount: 0);
  }

  @override
  Future<SyncResponse> syncPositions(List<PositionSyncRequest> positions) async {
    await Future.delayed(const Duration(milliseconds: 500));
    return SyncResponse(success: true, syncedCount: positions.length, failedCount: 0);
  }
}

// Provider for mock API (use directly without @riverpod to avoid Retrofit interface issues)
// final mockVoyageurApiProvider = Provider<MockVoyageurApiService>((ref) => MockVoyageurApiService());