import 'package:freezed_annotation/freezed_annotation.dart';

part 'models.freezed.dart';
part 'models.g.dart';

@freezed
abstract class Depart with _$Depart {
  const factory Depart({
    required String id,
    required String ligneId,
    required String ligneNom,
    required String villeDepart,
    required String villeArrivee,
    required DateTime dateDepart,
    required String heureDepart,
    required String heureArrivee,
    required int prix,
    required String busId,
    required String busImmatriculation,
    required String busType,
    required int placesTotal,
    required int placesDisponibles,
    required String statut,
  }) = _Depart;

  factory Depart.fromJson(Map<String, dynamic> json) => _$DepartFromJson(json);
}

@freezed
abstract class Siege with _$Siege {
  const factory Siege({
    required String id,
    required String departId,
    required int numero,
    required String statut, // LIBRE, BLOQUE, OCCUPE
    DateTime? bloqueJusquau,
    String? passagerId,
  }) = _Siege;

  factory Siege.fromJson(Map<String, dynamic> json) => _$SiegeFromJson(json);
}

@freezed
abstract class Reservation with _$Reservation {
  const factory Reservation({
    required String id,
    required String departId,
    required String siegeId,
    required String passagerNom,
    required String passagerPrenom,
    required String passagerTelephone,
    required String passagerCni,
    required String contactUrgenceNom,
    required String contactUrgenceTelephone,
    required int montant,
    required String statut, // EN_ATTENTE, CONFIRMEE, ANNULEE
    required DateTime dateCreation,
    DateTime? dateConfirmation,
    DateTime? dateExpirationBlocage,
  }) = _Reservation;

  factory Reservation.fromJson(Map<String, dynamic> json) => _$ReservationFromJson(json);
}

@freezed
abstract class PaiementRequest with _$PaiementRequest {
  const factory PaiementRequest({
    required String reservationId,
    required String methode, // ORANGE_MONEY, MTN_MOMO, WAVE, CARTE
    required String telephone,
    required int montant,
    required String devise,
  }) = _PaiementRequest;

  factory PaiementRequest.fromJson(Map<String, dynamic> json) => _$PaiementRequestFromJson(json);
}

@freezed
abstract class PaiementResponse with _$PaiementResponse {
  const factory PaiementResponse({
    required String transactionId,
    required String statut, // EN_COURS, CONFIRME, ECHOUE, ANNULE
    String? codeUSSD,
    String? message,
    DateTime? dateExpiration,
  }) = _PaiementResponse;

  factory PaiementResponse.fromJson(Map<String, dynamic> json) => _$PaiementResponseFromJson(json);
}

@freezed
abstract class Billet with _$Billet {
  const factory Billet({
    required String id,
    required String departId,
    required String reservationId,
    required String qrCode,
    required String qrSignature,
    required String passagerNom,
    required String passagerPrenom,
    required String passagerTelephone,
    required String passagerCni,
    required String contactUrgenceNom,
    required String contactUrgenceTelephone,
    required int siegeNumero,
    required String statut, // EMIS, EMBARQUE, ANNULE, REPORTE
    required DateTime dateEmission,
    required DateTime dateDepart,
    required String ligneNom,
    required String heureDepart,
    required String busImmatriculation,
    required String busType,
  }) = _Billet;

  factory Billet.fromJson(Map<String, dynamic> json) => _$BilletFromJson(json);
}

@freezed
abstract class SuiviDepart with _$SuiviDepart {
  const factory SuiviDepart({
    required String departId,
    required String ligneNom,
    required String villeDepart,
    required String villeArrivee,
    required DateTime dateDepart,
    required String heureDepart,
    required String statut, // PROGRAMME, EN_COURS, ARRIVE, ANNULE
    String? positionActuelle,
    double? latitude,
    double? longitude,
    DateTime? derniereMiseAJour,
    int? placesRestantes,
  }) = _SuiviDepart;

  factory SuiviDepart.fromJson(Map<String, dynamic> json) => _$SuiviDepartFromJson(json);
}

// ============ SYNC MODELS FOR CONTROLEUR ============

@freezed
abstract class ScanSyncRequest with _$ScanSyncRequest {
  const factory ScanSyncRequest({
    required String billetId,
    required String departId,
    required String passagerCni,
    required String contactUrgence,
    required int siegeNumero,
    required DateTime scanneAt,
    required String controleurId,
  }) = _ScanSyncRequest;

  factory ScanSyncRequest.fromJson(Map<String, dynamic> json) => _$ScanSyncRequestFromJson(json);
}

@freezed
abstract class EmbarquementSyncRequest with _$EmbarquementSyncRequest {
  const factory EmbarquementSyncRequest({
    required String billetId,
    required String departId,
    required DateTime embarquementAt,
    required String controleurId,
  }) = _EmbarquementSyncRequest;

  factory EmbarquementSyncRequest.fromJson(Map<String, dynamic> json) => _$EmbarquementSyncRequestFromJson(json);
}

@freezed
abstract class PositionSyncRequest with _$PositionSyncRequest {
  const factory PositionSyncRequest({
    required String departId,
    required double latitude,
    required double longitude,
    required double vitesse,
    required double cap,
    required DateTime timestamp,
    required String chauffeurId,
  }) = _PositionSyncRequest;

  factory PositionSyncRequest.fromJson(Map<String, dynamic> json) => _$PositionSyncRequestFromJson(json);
}

@freezed
abstract class SyncResponse with _$SyncResponse {
  const factory SyncResponse({
    required bool success,
    required int syncedCount,
    required int failedCount,
    List<String>? errors,
  }) = _SyncResponse;

  factory SyncResponse.fromJson(Map<String, dynamic> json) => _$SyncResponseFromJson(json);
}