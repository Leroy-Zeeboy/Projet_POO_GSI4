import 'package:dio/dio.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

import '../../core/config/app_config.dart';
import 'models.dart';
import 'mock_api_service.dart';

part 'api_service.g.dart';

/// Real API service using Dio directly
class RealVoyageurApiService {
  RealVoyageurApiService(this._dio);
  final Dio _dio;

  // ---------- DEPARTS ----------
  Future<List<Depart>> getDeparts({
    String? villeDepart,
    String? villeArrivee,
    String? date,
  }) async {
    final queryParams = <String, dynamic>{};
    if (villeDepart != null) queryParams['villeDepart'] = villeDepart;
    if (villeArrivee != null) queryParams['villeArrivee'] = villeArrivee;
    if (date != null) queryParams['date'] = date;
    final response = await _dio.get('/departs', queryParameters: queryParams);
    return (response.data as List).map((e) => Depart.fromJson(e)).toList();
  }

  Future<Depart> getDepart(String id) async {
    final response = await _dio.get('/departs/$id');
    return Depart.fromJson(response.data);
  }

  // ---------- SIEGES ----------
  Future<List<Siege>> getSieges(String departId) async {
    final response = await _dio.get('/departs/$departId/sieges');
    return (response.data as List).map((e) => Siege.fromJson(e)).toList();
  }

  Future<Siege> bloquerSiege(String departId, String siegeId, Map<String, dynamic> body) async {
    final response = await _dio.post('/departs/$departId/sieges/$siegeId/bloquer', data: body);
    return Siege.fromJson(response.data);
  }

  Future<void> debloquerSiege(String departId, String siegeId) async {
    await _dio.delete('/departs/$departId/sieges/$siegeId/debloquer');
  }

  // ---------- RESERVATIONS ----------
  Future<Reservation> createReservation(Reservation reservation) async {
    final response = await _dio.post('/reservations', data: reservation.toJson());
    return Reservation.fromJson(response.data);
  }

  Future<Reservation> getReservation(String id) async {
    final response = await _dio.get('/reservations/$id');
    return Reservation.fromJson(response.data);
  }

  Future<List<Reservation>> getReservations({String? telephone}) async {
    final queryParams = <String, dynamic>{};
    if (telephone != null) queryParams['passagerTelephone'] = telephone;
    final response = await _dio.get('/reservations', queryParameters: queryParams);
    return (response.data as List).map((e) => Reservation.fromJson(e)).toList();
  }

  Future<Reservation> confirmerReservation(String id) async {
    final response = await _dio.post('/reservations/$id/confirmer');
    return Reservation.fromJson(response.data);
  }

  Future<Reservation> annulerReservation(String id) async {
    final response = await _dio.post('/reservations/$id/annuler');
    return Reservation.fromJson(response.data);
  }

  // ---------- PAIEMENTS ----------
  Future<PaiementResponse> initierPaiement(PaiementRequest request) async {
    final response = await _dio.post('/paiements', data: request.toJson());
    return PaiementResponse.fromJson(response.data);
  }

  Future<PaiementResponse> getPaiementStatus(String transactionId) async {
    final response = await _dio.get('/paiements/$transactionId');
    return PaiementResponse.fromJson(response.data);
  }

  Future<PaiementResponse> verifierPaiement(String transactionId) async {
    final response = await _dio.post('/paiements/$transactionId/verifier');
    return PaiementResponse.fromJson(response.data);
  }

  // ---------- BILLETS ----------
  Future<Billet> getBillet(String id) async {
    final response = await _dio.get('/billets/$id');
    return Billet.fromJson(response.data);
  }

  Future<List<Billet>> getBillets({String? telephone}) async {
    final queryParams = <String, dynamic>{};
    if (telephone != null) queryParams['passagerTelephone'] = telephone;
    final response = await _dio.get('/billets', queryParameters: queryParams);
    return (response.data as List).map((e) => Billet.fromJson(e)).toList();
  }

  Future<Billet> annulerBillet(String id) async {
    final response = await _dio.post('/billets/$id/annuler');
    return Billet.fromJson(response.data);
  }

  Future<Billet> reporterBillet(String id, Map<String, dynamic> body) async {
    final response = await _dio.post('/billets/$id/reporter', data: body);
    return Billet.fromJson(response.data);
  }

  // ---------- SUIVI ----------
  Future<SuiviDepart> getSuiviDepart(String departId) async {
    final response = await _dio.get('/suivi/$departId');
    return SuiviDepart.fromJson(response.data);
  }

  // ---------- SYNC (CONTROLEUR) ----------
  Future<SyncResponse> syncScans(List<ScanSyncRequest> scans) async {
    final response = await _dio.post('/sync/scans', data: scans.map((e) => e.toJson()).toList());
    return SyncResponse.fromJson(response.data);
  }

  Future<SyncResponse> syncEmbarquements(List<EmbarquementSyncRequest> embarquements) async {
    final response = await _dio.post('/sync/embarquements', data: embarquements.map((e) => e.toJson()).toList());
    return SyncResponse.fromJson(response.data);
  }

  Future<SyncResponse> syncPositions(List<PositionSyncRequest> positions) async {
    final response = await _dio.post('/sync/positions', data: positions.map((e) => e.toJson()).toList());
    return SyncResponse.fromJson(response.data);
  }
}

// Abstract interface for the API service
abstract class VoyageurApiService {
  // DEPARTS
  Future<List<Depart>> getDeparts({String? villeDepart, String? villeArrivee, String? date});
  Future<Depart> getDepart(String id);

  // SIEGES
  Future<List<Siege>> getSieges(String departId);
  Future<Siege> bloquerSiege(String departId, String siegeId, Map<String, dynamic> body);
  Future<void> debloquerSiege(String departId, String siegeId);

  // RESERVATIONS
  Future<Reservation> createReservation(Reservation reservation);
  Future<Reservation> getReservation(String id);
  Future<List<Reservation>> getReservations({String? telephone});
  Future<Reservation> confirmerReservation(String id);
  Future<Reservation> annulerReservation(String id);

  // PAIEMENTS
  Future<PaiementResponse> initierPaiement(PaiementRequest request);
  Future<PaiementResponse> getPaiementStatus(String transactionId);
  Future<PaiementResponse> verifierPaiement(String transactionId);

  // BILLETS
  Future<Billet> getBillet(String id);
  Future<List<Billet>> getBillets({String? telephone});
  Future<Billet> annulerBillet(String id);
  Future<Billet> reporterBillet(String id, Map<String, dynamic> body);

  // SUIVI
  Future<SuiviDepart> getSuiviDepart(String departId);

  // SYNC
  Future<SyncResponse> syncScans(List<ScanSyncRequest> scans);
  Future<SyncResponse> syncEmbarquements(List<EmbarquementSyncRequest> embarquements);
  Future<SyncResponse> syncPositions(List<PositionSyncRequest> positions);
}

// Provider that switches between mock and real API based on config
@riverpod
VoyageurApiService voyageurApi(VoyageurApiRef ref) {
  if (AppConfig.useMockApi) {
    return MockVoyageurApiService();
  }

  final dio = Dio(BaseOptions(
    baseUrl: AppConfig.apiBaseUrl,
    connectTimeout: AppConfig.apiTimeout,
    receiveTimeout: AppConfig.apiTimeout,
    headers: {'Content-Type': 'application/json'},
  ));

  // Add auth interceptor
  dio.interceptors.add(InterceptorsWrapper(
    onRequest: (options, handler) async {
      // In real app, get token from AuthService
      // final token = await AuthService.instance.getValidAccessToken();
      // if (token != null) options.headers['Authorization'] = 'Bearer $token';
      return handler.next(options);
    },
    onError: (error, handler) {
      // Handle 401, retry logic, etc.
      return handler.next(error);
    },
  ));

  // Add certificate pinning interceptor (optional)
  // dio.interceptors.add(CertificatePinningInterceptor());

  return RealVoyageurApiService(dio);
}