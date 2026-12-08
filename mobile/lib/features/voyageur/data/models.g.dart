// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'models.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

_$DepartImpl _$$DepartImplFromJson(Map<String, dynamic> json) => _$DepartImpl(
      id: json['id'] as String,
      ligneId: json['ligneId'] as String,
      ligneNom: json['ligneNom'] as String,
      villeDepart: json['villeDepart'] as String,
      villeArrivee: json['villeArrivee'] as String,
      dateDepart: DateTime.parse(json['dateDepart'] as String),
      heureDepart: json['heureDepart'] as String,
      heureArrivee: json['heureArrivee'] as String,
      prix: (json['prix'] as num).toInt(),
      busId: json['busId'] as String,
      busImmatriculation: json['busImmatriculation'] as String,
      busType: json['busType'] as String,
      placesTotal: (json['placesTotal'] as num).toInt(),
      placesDisponibles: (json['placesDisponibles'] as num).toInt(),
      statut: json['statut'] as String,
    );

Map<String, dynamic> _$$DepartImplToJson(_$DepartImpl instance) =>
    <String, dynamic>{
      'id': instance.id,
      'ligneId': instance.ligneId,
      'ligneNom': instance.ligneNom,
      'villeDepart': instance.villeDepart,
      'villeArrivee': instance.villeArrivee,
      'dateDepart': instance.dateDepart.toIso8601String(),
      'heureDepart': instance.heureDepart,
      'heureArrivee': instance.heureArrivee,
      'prix': instance.prix,
      'busId': instance.busId,
      'busImmatriculation': instance.busImmatriculation,
      'busType': instance.busType,
      'placesTotal': instance.placesTotal,
      'placesDisponibles': instance.placesDisponibles,
      'statut': instance.statut,
    };

_$SiegeImpl _$$SiegeImplFromJson(Map<String, dynamic> json) => _$SiegeImpl(
      id: json['id'] as String,
      departId: json['departId'] as String,
      numero: (json['numero'] as num).toInt(),
      statut: json['statut'] as String,
      bloqueJusquau: json['bloqueJusquau'] == null
          ? null
          : DateTime.parse(json['bloqueJusquau'] as String),
      passagerId: json['passagerId'] as String?,
    );

Map<String, dynamic> _$$SiegeImplToJson(_$SiegeImpl instance) =>
    <String, dynamic>{
      'id': instance.id,
      'departId': instance.departId,
      'numero': instance.numero,
      'statut': instance.statut,
      'bloqueJusquau': instance.bloqueJusquau?.toIso8601String(),
      'passagerId': instance.passagerId,
    };

_$ReservationImpl _$$ReservationImplFromJson(Map<String, dynamic> json) =>
    _$ReservationImpl(
      id: json['id'] as String,
      departId: json['departId'] as String,
      siegeId: json['siegeId'] as String,
      passagerNom: json['passagerNom'] as String,
      passagerPrenom: json['passagerPrenom'] as String,
      passagerTelephone: json['passagerTelephone'] as String,
      passagerCni: json['passagerCni'] as String,
      contactUrgenceNom: json['contactUrgenceNom'] as String,
      contactUrgenceTelephone: json['contactUrgenceTelephone'] as String,
      montant: (json['montant'] as num).toInt(),
      statut: json['statut'] as String,
      dateCreation: DateTime.parse(json['dateCreation'] as String),
      dateConfirmation: json['dateConfirmation'] == null
          ? null
          : DateTime.parse(json['dateConfirmation'] as String),
      dateExpirationBlocage: json['dateExpirationBlocage'] == null
          ? null
          : DateTime.parse(json['dateExpirationBlocage'] as String),
    );

Map<String, dynamic> _$$ReservationImplToJson(_$ReservationImpl instance) =>
    <String, dynamic>{
      'id': instance.id,
      'departId': instance.departId,
      'siegeId': instance.siegeId,
      'passagerNom': instance.passagerNom,
      'passagerPrenom': instance.passagerPrenom,
      'passagerTelephone': instance.passagerTelephone,
      'passagerCni': instance.passagerCni,
      'contactUrgenceNom': instance.contactUrgenceNom,
      'contactUrgenceTelephone': instance.contactUrgenceTelephone,
      'montant': instance.montant,
      'statut': instance.statut,
      'dateCreation': instance.dateCreation.toIso8601String(),
      'dateConfirmation': instance.dateConfirmation?.toIso8601String(),
      'dateExpirationBlocage':
          instance.dateExpirationBlocage?.toIso8601String(),
    };

_$PaiementRequestImpl _$$PaiementRequestImplFromJson(
        Map<String, dynamic> json) =>
    _$PaiementRequestImpl(
      reservationId: json['reservationId'] as String,
      methode: json['methode'] as String,
      telephone: json['telephone'] as String,
      montant: (json['montant'] as num).toInt(),
      devise: json['devise'] as String,
    );

Map<String, dynamic> _$$PaiementRequestImplToJson(
        _$PaiementRequestImpl instance) =>
    <String, dynamic>{
      'reservationId': instance.reservationId,
      'methode': instance.methode,
      'telephone': instance.telephone,
      'montant': instance.montant,
      'devise': instance.devise,
    };

_$PaiementResponseImpl _$$PaiementResponseImplFromJson(
        Map<String, dynamic> json) =>
    _$PaiementResponseImpl(
      transactionId: json['transactionId'] as String,
      statut: json['statut'] as String,
      codeUSSD: json['codeUSSD'] as String?,
      message: json['message'] as String?,
      dateExpiration: json['dateExpiration'] == null
          ? null
          : DateTime.parse(json['dateExpiration'] as String),
    );

Map<String, dynamic> _$$PaiementResponseImplToJson(
        _$PaiementResponseImpl instance) =>
    <String, dynamic>{
      'transactionId': instance.transactionId,
      'statut': instance.statut,
      'codeUSSD': instance.codeUSSD,
      'message': instance.message,
      'dateExpiration': instance.dateExpiration?.toIso8601String(),
    };

_$BilletImpl _$$BilletImplFromJson(Map<String, dynamic> json) => _$BilletImpl(
      id: json['id'] as String,
      departId: json['departId'] as String,
      reservationId: json['reservationId'] as String,
      qrCode: json['qrCode'] as String,
      qrSignature: json['qrSignature'] as String,
      passagerNom: json['passagerNom'] as String,
      passagerPrenom: json['passagerPrenom'] as String,
      passagerTelephone: json['passagerTelephone'] as String,
      passagerCni: json['passagerCni'] as String,
      contactUrgenceNom: json['contactUrgenceNom'] as String,
      contactUrgenceTelephone: json['contactUrgenceTelephone'] as String,
      siegeNumero: (json['siegeNumero'] as num).toInt(),
      statut: json['statut'] as String,
      dateEmission: DateTime.parse(json['dateEmission'] as String),
      dateDepart: DateTime.parse(json['dateDepart'] as String),
      ligneNom: json['ligneNom'] as String,
      heureDepart: json['heureDepart'] as String,
      busImmatriculation: json['busImmatriculation'] as String,
      busType: json['busType'] as String,
    );

Map<String, dynamic> _$$BilletImplToJson(_$BilletImpl instance) =>
    <String, dynamic>{
      'id': instance.id,
      'departId': instance.departId,
      'reservationId': instance.reservationId,
      'qrCode': instance.qrCode,
      'qrSignature': instance.qrSignature,
      'passagerNom': instance.passagerNom,
      'passagerPrenom': instance.passagerPrenom,
      'passagerTelephone': instance.passagerTelephone,
      'passagerCni': instance.passagerCni,
      'contactUrgenceNom': instance.contactUrgenceNom,
      'contactUrgenceTelephone': instance.contactUrgenceTelephone,
      'siegeNumero': instance.siegeNumero,
      'statut': instance.statut,
      'dateEmission': instance.dateEmission.toIso8601String(),
      'dateDepart': instance.dateDepart.toIso8601String(),
      'ligneNom': instance.ligneNom,
      'heureDepart': instance.heureDepart,
      'busImmatriculation': instance.busImmatriculation,
      'busType': instance.busType,
    };

_$SuiviDepartImpl _$$SuiviDepartImplFromJson(Map<String, dynamic> json) =>
    _$SuiviDepartImpl(
      departId: json['departId'] as String,
      ligneNom: json['ligneNom'] as String,
      villeDepart: json['villeDepart'] as String,
      villeArrivee: json['villeArrivee'] as String,
      dateDepart: DateTime.parse(json['dateDepart'] as String),
      heureDepart: json['heureDepart'] as String,
      statut: json['statut'] as String,
      positionActuelle: json['positionActuelle'] as String?,
      latitude: (json['latitude'] as num?)?.toDouble(),
      longitude: (json['longitude'] as num?)?.toDouble(),
      derniereMiseAJour: json['derniereMiseAJour'] == null
          ? null
          : DateTime.parse(json['derniereMiseAJour'] as String),
      placesRestantes: (json['placesRestantes'] as num?)?.toInt(),
    );

Map<String, dynamic> _$$SuiviDepartImplToJson(_$SuiviDepartImpl instance) =>
    <String, dynamic>{
      'departId': instance.departId,
      'ligneNom': instance.ligneNom,
      'villeDepart': instance.villeDepart,
      'villeArrivee': instance.villeArrivee,
      'dateDepart': instance.dateDepart.toIso8601String(),
      'heureDepart': instance.heureDepart,
      'statut': instance.statut,
      'positionActuelle': instance.positionActuelle,
      'latitude': instance.latitude,
      'longitude': instance.longitude,
      'derniereMiseAJour': instance.derniereMiseAJour?.toIso8601String(),
      'placesRestantes': instance.placesRestantes,
    };

_$ScanSyncRequestImpl _$$ScanSyncRequestImplFromJson(
        Map<String, dynamic> json) =>
    _$ScanSyncRequestImpl(
      billetId: json['billetId'] as String,
      departId: json['departId'] as String,
      passagerCni: json['passagerCni'] as String,
      contactUrgence: json['contactUrgence'] as String,
      siegeNumero: (json['siegeNumero'] as num).toInt(),
      scanneAt: DateTime.parse(json['scanneAt'] as String),
      controleurId: json['controleurId'] as String,
    );

Map<String, dynamic> _$$ScanSyncRequestImplToJson(
        _$ScanSyncRequestImpl instance) =>
    <String, dynamic>{
      'billetId': instance.billetId,
      'departId': instance.departId,
      'passagerCni': instance.passagerCni,
      'contactUrgence': instance.contactUrgence,
      'siegeNumero': instance.siegeNumero,
      'scanneAt': instance.scanneAt.toIso8601String(),
      'controleurId': instance.controleurId,
    };

_$EmbarquementSyncRequestImpl _$$EmbarquementSyncRequestImplFromJson(
        Map<String, dynamic> json) =>
    _$EmbarquementSyncRequestImpl(
      billetId: json['billetId'] as String,
      departId: json['departId'] as String,
      embarquementAt: DateTime.parse(json['embarquementAt'] as String),
      controleurId: json['controleurId'] as String,
    );

Map<String, dynamic> _$$EmbarquementSyncRequestImplToJson(
        _$EmbarquementSyncRequestImpl instance) =>
    <String, dynamic>{
      'billetId': instance.billetId,
      'departId': instance.departId,
      'embarquementAt': instance.embarquementAt.toIso8601String(),
      'controleurId': instance.controleurId,
    };

_$PositionSyncRequestImpl _$$PositionSyncRequestImplFromJson(
        Map<String, dynamic> json) =>
    _$PositionSyncRequestImpl(
      departId: json['departId'] as String,
      latitude: (json['latitude'] as num).toDouble(),
      longitude: (json['longitude'] as num).toDouble(),
      vitesse: (json['vitesse'] as num).toDouble(),
      cap: (json['cap'] as num).toDouble(),
      timestamp: DateTime.parse(json['timestamp'] as String),
      chauffeurId: json['chauffeurId'] as String,
    );

Map<String, dynamic> _$$PositionSyncRequestImplToJson(
        _$PositionSyncRequestImpl instance) =>
    <String, dynamic>{
      'departId': instance.departId,
      'latitude': instance.latitude,
      'longitude': instance.longitude,
      'vitesse': instance.vitesse,
      'cap': instance.cap,
      'timestamp': instance.timestamp.toIso8601String(),
      'chauffeurId': instance.chauffeurId,
    };

_$SyncResponseImpl _$$SyncResponseImplFromJson(Map<String, dynamic> json) =>
    _$SyncResponseImpl(
      success: json['success'] as bool,
      syncedCount: (json['syncedCount'] as num).toInt(),
      failedCount: (json['failedCount'] as num).toInt(),
      errors:
          (json['errors'] as List<dynamic>?)?.map((e) => e as String).toList(),
    );

Map<String, dynamic> _$$SyncResponseImplToJson(_$SyncResponseImpl instance) =>
    <String, dynamic>{
      'success': instance.success,
      'syncedCount': instance.syncedCount,
      'failedCount': instance.failedCount,
      'errors': instance.errors,
    };
