// coverage:ignore-file
// GENERATED CODE - DO NOT MODIFY BY HAND
// ignore_for_file: type=lint
// ignore_for_file: unused_element, deprecated_member_use, deprecated_member_use_from_same_package, use_function_type_syntax_for_parameters, unnecessary_const, avoid_init_to_null, invalid_override_different_default_values_named, prefer_expression_function_bodies, annotate_overrides, invalid_annotation_target, unnecessary_question_mark

part of 'models.dart';

// **************************************************************************
// FreezedGenerator
// **************************************************************************

T _$identity<T>(T value) => value;

final _privateConstructorUsedError = UnsupportedError(
    'It seems like you constructed your class using `MyClass._()`. This constructor is only meant to be used by freezed and you are not supposed to need it nor use it.\nPlease check the documentation here for more information: https://github.com/rrousselGit/freezed#adding-getters-and-methods-to-our-models');

Depart _$DepartFromJson(Map<String, dynamic> json) {
  return _Depart.fromJson(json);
}

/// @nodoc
mixin _$Depart {
  String get id => throw _privateConstructorUsedError;
  String get ligneId => throw _privateConstructorUsedError;
  String get ligneNom => throw _privateConstructorUsedError;
  String get villeDepart => throw _privateConstructorUsedError;
  String get villeArrivee => throw _privateConstructorUsedError;
  DateTime get dateDepart => throw _privateConstructorUsedError;
  String get heureDepart => throw _privateConstructorUsedError;
  String get heureArrivee => throw _privateConstructorUsedError;
  int get prix => throw _privateConstructorUsedError;
  String get busId => throw _privateConstructorUsedError;
  String get busImmatriculation => throw _privateConstructorUsedError;
  String get busType => throw _privateConstructorUsedError;
  int get placesTotal => throw _privateConstructorUsedError;
  int get placesDisponibles => throw _privateConstructorUsedError;
  String get statut => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $DepartCopyWith<Depart> get copyWith => throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $DepartCopyWith<$Res> {
  factory $DepartCopyWith(Depart value, $Res Function(Depart) then) =
      _$DepartCopyWithImpl<$Res, Depart>;
  @useResult
  $Res call(
      {String id,
      String ligneId,
      String ligneNom,
      String villeDepart,
      String villeArrivee,
      DateTime dateDepart,
      String heureDepart,
      String heureArrivee,
      int prix,
      String busId,
      String busImmatriculation,
      String busType,
      int placesTotal,
      int placesDisponibles,
      String statut});
}

/// @nodoc
class _$DepartCopyWithImpl<$Res, $Val extends Depart>
    implements $DepartCopyWith<$Res> {
  _$DepartCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? id = null,
    Object? ligneId = null,
    Object? ligneNom = null,
    Object? villeDepart = null,
    Object? villeArrivee = null,
    Object? dateDepart = null,
    Object? heureDepart = null,
    Object? heureArrivee = null,
    Object? prix = null,
    Object? busId = null,
    Object? busImmatriculation = null,
    Object? busType = null,
    Object? placesTotal = null,
    Object? placesDisponibles = null,
    Object? statut = null,
  }) {
    return _then(_value.copyWith(
      id: null == id
          ? _value.id
          : id // ignore: cast_nullable_to_non_nullable
              as String,
      ligneId: null == ligneId
          ? _value.ligneId
          : ligneId // ignore: cast_nullable_to_non_nullable
              as String,
      ligneNom: null == ligneNom
          ? _value.ligneNom
          : ligneNom // ignore: cast_nullable_to_non_nullable
              as String,
      villeDepart: null == villeDepart
          ? _value.villeDepart
          : villeDepart // ignore: cast_nullable_to_non_nullable
              as String,
      villeArrivee: null == villeArrivee
          ? _value.villeArrivee
          : villeArrivee // ignore: cast_nullable_to_non_nullable
              as String,
      dateDepart: null == dateDepart
          ? _value.dateDepart
          : dateDepart // ignore: cast_nullable_to_non_nullable
              as DateTime,
      heureDepart: null == heureDepart
          ? _value.heureDepart
          : heureDepart // ignore: cast_nullable_to_non_nullable
              as String,
      heureArrivee: null == heureArrivee
          ? _value.heureArrivee
          : heureArrivee // ignore: cast_nullable_to_non_nullable
              as String,
      prix: null == prix
          ? _value.prix
          : prix // ignore: cast_nullable_to_non_nullable
              as int,
      busId: null == busId
          ? _value.busId
          : busId // ignore: cast_nullable_to_non_nullable
              as String,
      busImmatriculation: null == busImmatriculation
          ? _value.busImmatriculation
          : busImmatriculation // ignore: cast_nullable_to_non_nullable
              as String,
      busType: null == busType
          ? _value.busType
          : busType // ignore: cast_nullable_to_non_nullable
              as String,
      placesTotal: null == placesTotal
          ? _value.placesTotal
          : placesTotal // ignore: cast_nullable_to_non_nullable
              as int,
      placesDisponibles: null == placesDisponibles
          ? _value.placesDisponibles
          : placesDisponibles // ignore: cast_nullable_to_non_nullable
              as int,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$DepartImplCopyWith<$Res> implements $DepartCopyWith<$Res> {
  factory _$$DepartImplCopyWith(
          _$DepartImpl value, $Res Function(_$DepartImpl) then) =
      __$$DepartImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String id,
      String ligneId,
      String ligneNom,
      String villeDepart,
      String villeArrivee,
      DateTime dateDepart,
      String heureDepart,
      String heureArrivee,
      int prix,
      String busId,
      String busImmatriculation,
      String busType,
      int placesTotal,
      int placesDisponibles,
      String statut});
}

/// @nodoc
class __$$DepartImplCopyWithImpl<$Res>
    extends _$DepartCopyWithImpl<$Res, _$DepartImpl>
    implements _$$DepartImplCopyWith<$Res> {
  __$$DepartImplCopyWithImpl(
      _$DepartImpl _value, $Res Function(_$DepartImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? id = null,
    Object? ligneId = null,
    Object? ligneNom = null,
    Object? villeDepart = null,
    Object? villeArrivee = null,
    Object? dateDepart = null,
    Object? heureDepart = null,
    Object? heureArrivee = null,
    Object? prix = null,
    Object? busId = null,
    Object? busImmatriculation = null,
    Object? busType = null,
    Object? placesTotal = null,
    Object? placesDisponibles = null,
    Object? statut = null,
  }) {
    return _then(_$DepartImpl(
      id: null == id
          ? _value.id
          : id // ignore: cast_nullable_to_non_nullable
              as String,
      ligneId: null == ligneId
          ? _value.ligneId
          : ligneId // ignore: cast_nullable_to_non_nullable
              as String,
      ligneNom: null == ligneNom
          ? _value.ligneNom
          : ligneNom // ignore: cast_nullable_to_non_nullable
              as String,
      villeDepart: null == villeDepart
          ? _value.villeDepart
          : villeDepart // ignore: cast_nullable_to_non_nullable
              as String,
      villeArrivee: null == villeArrivee
          ? _value.villeArrivee
          : villeArrivee // ignore: cast_nullable_to_non_nullable
              as String,
      dateDepart: null == dateDepart
          ? _value.dateDepart
          : dateDepart // ignore: cast_nullable_to_non_nullable
              as DateTime,
      heureDepart: null == heureDepart
          ? _value.heureDepart
          : heureDepart // ignore: cast_nullable_to_non_nullable
              as String,
      heureArrivee: null == heureArrivee
          ? _value.heureArrivee
          : heureArrivee // ignore: cast_nullable_to_non_nullable
              as String,
      prix: null == prix
          ? _value.prix
          : prix // ignore: cast_nullable_to_non_nullable
              as int,
      busId: null == busId
          ? _value.busId
          : busId // ignore: cast_nullable_to_non_nullable
              as String,
      busImmatriculation: null == busImmatriculation
          ? _value.busImmatriculation
          : busImmatriculation // ignore: cast_nullable_to_non_nullable
              as String,
      busType: null == busType
          ? _value.busType
          : busType // ignore: cast_nullable_to_non_nullable
              as String,
      placesTotal: null == placesTotal
          ? _value.placesTotal
          : placesTotal // ignore: cast_nullable_to_non_nullable
              as int,
      placesDisponibles: null == placesDisponibles
          ? _value.placesDisponibles
          : placesDisponibles // ignore: cast_nullable_to_non_nullable
              as int,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$DepartImpl implements _Depart {
  const _$DepartImpl(
      {required this.id,
      required this.ligneId,
      required this.ligneNom,
      required this.villeDepart,
      required this.villeArrivee,
      required this.dateDepart,
      required this.heureDepart,
      required this.heureArrivee,
      required this.prix,
      required this.busId,
      required this.busImmatriculation,
      required this.busType,
      required this.placesTotal,
      required this.placesDisponibles,
      required this.statut});

  factory _$DepartImpl.fromJson(Map<String, dynamic> json) =>
      _$$DepartImplFromJson(json);

  @override
  final String id;
  @override
  final String ligneId;
  @override
  final String ligneNom;
  @override
  final String villeDepart;
  @override
  final String villeArrivee;
  @override
  final DateTime dateDepart;
  @override
  final String heureDepart;
  @override
  final String heureArrivee;
  @override
  final int prix;
  @override
  final String busId;
  @override
  final String busImmatriculation;
  @override
  final String busType;
  @override
  final int placesTotal;
  @override
  final int placesDisponibles;
  @override
  final String statut;

  @override
  String toString() {
    return 'Depart(id: $id, ligneId: $ligneId, ligneNom: $ligneNom, villeDepart: $villeDepart, villeArrivee: $villeArrivee, dateDepart: $dateDepart, heureDepart: $heureDepart, heureArrivee: $heureArrivee, prix: $prix, busId: $busId, busImmatriculation: $busImmatriculation, busType: $busType, placesTotal: $placesTotal, placesDisponibles: $placesDisponibles, statut: $statut)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$DepartImpl &&
            (identical(other.id, id) || other.id == id) &&
            (identical(other.ligneId, ligneId) || other.ligneId == ligneId) &&
            (identical(other.ligneNom, ligneNom) ||
                other.ligneNom == ligneNom) &&
            (identical(other.villeDepart, villeDepart) ||
                other.villeDepart == villeDepart) &&
            (identical(other.villeArrivee, villeArrivee) ||
                other.villeArrivee == villeArrivee) &&
            (identical(other.dateDepart, dateDepart) ||
                other.dateDepart == dateDepart) &&
            (identical(other.heureDepart, heureDepart) ||
                other.heureDepart == heureDepart) &&
            (identical(other.heureArrivee, heureArrivee) ||
                other.heureArrivee == heureArrivee) &&
            (identical(other.prix, prix) || other.prix == prix) &&
            (identical(other.busId, busId) || other.busId == busId) &&
            (identical(other.busImmatriculation, busImmatriculation) ||
                other.busImmatriculation == busImmatriculation) &&
            (identical(other.busType, busType) || other.busType == busType) &&
            (identical(other.placesTotal, placesTotal) ||
                other.placesTotal == placesTotal) &&
            (identical(other.placesDisponibles, placesDisponibles) ||
                other.placesDisponibles == placesDisponibles) &&
            (identical(other.statut, statut) || other.statut == statut));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(
      runtimeType,
      id,
      ligneId,
      ligneNom,
      villeDepart,
      villeArrivee,
      dateDepart,
      heureDepart,
      heureArrivee,
      prix,
      busId,
      busImmatriculation,
      busType,
      placesTotal,
      placesDisponibles,
      statut);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$DepartImplCopyWith<_$DepartImpl> get copyWith =>
      __$$DepartImplCopyWithImpl<_$DepartImpl>(this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$DepartImplToJson(
      this,
    );
  }
}

abstract class _Depart implements Depart {
  const factory _Depart(
      {required final String id,
      required final String ligneId,
      required final String ligneNom,
      required final String villeDepart,
      required final String villeArrivee,
      required final DateTime dateDepart,
      required final String heureDepart,
      required final String heureArrivee,
      required final int prix,
      required final String busId,
      required final String busImmatriculation,
      required final String busType,
      required final int placesTotal,
      required final int placesDisponibles,
      required final String statut}) = _$DepartImpl;

  factory _Depart.fromJson(Map<String, dynamic> json) = _$DepartImpl.fromJson;

  @override
  String get id;
  @override
  String get ligneId;
  @override
  String get ligneNom;
  @override
  String get villeDepart;
  @override
  String get villeArrivee;
  @override
  DateTime get dateDepart;
  @override
  String get heureDepart;
  @override
  String get heureArrivee;
  @override
  int get prix;
  @override
  String get busId;
  @override
  String get busImmatriculation;
  @override
  String get busType;
  @override
  int get placesTotal;
  @override
  int get placesDisponibles;
  @override
  String get statut;
  @override
  @JsonKey(ignore: true)
  _$$DepartImplCopyWith<_$DepartImpl> get copyWith =>
      throw _privateConstructorUsedError;
}

Siege _$SiegeFromJson(Map<String, dynamic> json) {
  return _Siege.fromJson(json);
}

/// @nodoc
mixin _$Siege {
  String get id => throw _privateConstructorUsedError;
  String get departId => throw _privateConstructorUsedError;
  int get numero => throw _privateConstructorUsedError;
  String get statut =>
      throw _privateConstructorUsedError; // LIBRE, BLOQUE, OCCUPE
  DateTime? get bloqueJusquau => throw _privateConstructorUsedError;
  String? get passagerId => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $SiegeCopyWith<Siege> get copyWith => throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $SiegeCopyWith<$Res> {
  factory $SiegeCopyWith(Siege value, $Res Function(Siege) then) =
      _$SiegeCopyWithImpl<$Res, Siege>;
  @useResult
  $Res call(
      {String id,
      String departId,
      int numero,
      String statut,
      DateTime? bloqueJusquau,
      String? passagerId});
}

/// @nodoc
class _$SiegeCopyWithImpl<$Res, $Val extends Siege>
    implements $SiegeCopyWith<$Res> {
  _$SiegeCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? id = null,
    Object? departId = null,
    Object? numero = null,
    Object? statut = null,
    Object? bloqueJusquau = freezed,
    Object? passagerId = freezed,
  }) {
    return _then(_value.copyWith(
      id: null == id
          ? _value.id
          : id // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      numero: null == numero
          ? _value.numero
          : numero // ignore: cast_nullable_to_non_nullable
              as int,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      bloqueJusquau: freezed == bloqueJusquau
          ? _value.bloqueJusquau
          : bloqueJusquau // ignore: cast_nullable_to_non_nullable
              as DateTime?,
      passagerId: freezed == passagerId
          ? _value.passagerId
          : passagerId // ignore: cast_nullable_to_non_nullable
              as String?,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$SiegeImplCopyWith<$Res> implements $SiegeCopyWith<$Res> {
  factory _$$SiegeImplCopyWith(
          _$SiegeImpl value, $Res Function(_$SiegeImpl) then) =
      __$$SiegeImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String id,
      String departId,
      int numero,
      String statut,
      DateTime? bloqueJusquau,
      String? passagerId});
}

/// @nodoc
class __$$SiegeImplCopyWithImpl<$Res>
    extends _$SiegeCopyWithImpl<$Res, _$SiegeImpl>
    implements _$$SiegeImplCopyWith<$Res> {
  __$$SiegeImplCopyWithImpl(
      _$SiegeImpl _value, $Res Function(_$SiegeImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? id = null,
    Object? departId = null,
    Object? numero = null,
    Object? statut = null,
    Object? bloqueJusquau = freezed,
    Object? passagerId = freezed,
  }) {
    return _then(_$SiegeImpl(
      id: null == id
          ? _value.id
          : id // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      numero: null == numero
          ? _value.numero
          : numero // ignore: cast_nullable_to_non_nullable
              as int,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      bloqueJusquau: freezed == bloqueJusquau
          ? _value.bloqueJusquau
          : bloqueJusquau // ignore: cast_nullable_to_non_nullable
              as DateTime?,
      passagerId: freezed == passagerId
          ? _value.passagerId
          : passagerId // ignore: cast_nullable_to_non_nullable
              as String?,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$SiegeImpl implements _Siege {
  const _$SiegeImpl(
      {required this.id,
      required this.departId,
      required this.numero,
      required this.statut,
      this.bloqueJusquau,
      this.passagerId});

  factory _$SiegeImpl.fromJson(Map<String, dynamic> json) =>
      _$$SiegeImplFromJson(json);

  @override
  final String id;
  @override
  final String departId;
  @override
  final int numero;
  @override
  final String statut;
// LIBRE, BLOQUE, OCCUPE
  @override
  final DateTime? bloqueJusquau;
  @override
  final String? passagerId;

  @override
  String toString() {
    return 'Siege(id: $id, departId: $departId, numero: $numero, statut: $statut, bloqueJusquau: $bloqueJusquau, passagerId: $passagerId)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$SiegeImpl &&
            (identical(other.id, id) || other.id == id) &&
            (identical(other.departId, departId) ||
                other.departId == departId) &&
            (identical(other.numero, numero) || other.numero == numero) &&
            (identical(other.statut, statut) || other.statut == statut) &&
            (identical(other.bloqueJusquau, bloqueJusquau) ||
                other.bloqueJusquau == bloqueJusquau) &&
            (identical(other.passagerId, passagerId) ||
                other.passagerId == passagerId));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(
      runtimeType, id, departId, numero, statut, bloqueJusquau, passagerId);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$SiegeImplCopyWith<_$SiegeImpl> get copyWith =>
      __$$SiegeImplCopyWithImpl<_$SiegeImpl>(this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$SiegeImplToJson(
      this,
    );
  }
}

abstract class _Siege implements Siege {
  const factory _Siege(
      {required final String id,
      required final String departId,
      required final int numero,
      required final String statut,
      final DateTime? bloqueJusquau,
      final String? passagerId}) = _$SiegeImpl;

  factory _Siege.fromJson(Map<String, dynamic> json) = _$SiegeImpl.fromJson;

  @override
  String get id;
  @override
  String get departId;
  @override
  int get numero;
  @override
  String get statut;
  @override // LIBRE, BLOQUE, OCCUPE
  DateTime? get bloqueJusquau;
  @override
  String? get passagerId;
  @override
  @JsonKey(ignore: true)
  _$$SiegeImplCopyWith<_$SiegeImpl> get copyWith =>
      throw _privateConstructorUsedError;
}

Reservation _$ReservationFromJson(Map<String, dynamic> json) {
  return _Reservation.fromJson(json);
}

/// @nodoc
mixin _$Reservation {
  String get id => throw _privateConstructorUsedError;
  String get departId => throw _privateConstructorUsedError;
  String get siegeId => throw _privateConstructorUsedError;
  String get passagerNom => throw _privateConstructorUsedError;
  String get passagerPrenom => throw _privateConstructorUsedError;
  String get passagerTelephone => throw _privateConstructorUsedError;
  String get passagerCni => throw _privateConstructorUsedError;
  String get contactUrgenceNom => throw _privateConstructorUsedError;
  String get contactUrgenceTelephone => throw _privateConstructorUsedError;
  int get montant => throw _privateConstructorUsedError;
  String get statut =>
      throw _privateConstructorUsedError; // EN_ATTENTE, CONFIRMEE, ANNULEE
  DateTime get dateCreation => throw _privateConstructorUsedError;
  DateTime? get dateConfirmation => throw _privateConstructorUsedError;
  DateTime? get dateExpirationBlocage => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $ReservationCopyWith<Reservation> get copyWith =>
      throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $ReservationCopyWith<$Res> {
  factory $ReservationCopyWith(
          Reservation value, $Res Function(Reservation) then) =
      _$ReservationCopyWithImpl<$Res, Reservation>;
  @useResult
  $Res call(
      {String id,
      String departId,
      String siegeId,
      String passagerNom,
      String passagerPrenom,
      String passagerTelephone,
      String passagerCni,
      String contactUrgenceNom,
      String contactUrgenceTelephone,
      int montant,
      String statut,
      DateTime dateCreation,
      DateTime? dateConfirmation,
      DateTime? dateExpirationBlocage});
}

/// @nodoc
class _$ReservationCopyWithImpl<$Res, $Val extends Reservation>
    implements $ReservationCopyWith<$Res> {
  _$ReservationCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? id = null,
    Object? departId = null,
    Object? siegeId = null,
    Object? passagerNom = null,
    Object? passagerPrenom = null,
    Object? passagerTelephone = null,
    Object? passagerCni = null,
    Object? contactUrgenceNom = null,
    Object? contactUrgenceTelephone = null,
    Object? montant = null,
    Object? statut = null,
    Object? dateCreation = null,
    Object? dateConfirmation = freezed,
    Object? dateExpirationBlocage = freezed,
  }) {
    return _then(_value.copyWith(
      id: null == id
          ? _value.id
          : id // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      siegeId: null == siegeId
          ? _value.siegeId
          : siegeId // ignore: cast_nullable_to_non_nullable
              as String,
      passagerNom: null == passagerNom
          ? _value.passagerNom
          : passagerNom // ignore: cast_nullable_to_non_nullable
              as String,
      passagerPrenom: null == passagerPrenom
          ? _value.passagerPrenom
          : passagerPrenom // ignore: cast_nullable_to_non_nullable
              as String,
      passagerTelephone: null == passagerTelephone
          ? _value.passagerTelephone
          : passagerTelephone // ignore: cast_nullable_to_non_nullable
              as String,
      passagerCni: null == passagerCni
          ? _value.passagerCni
          : passagerCni // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgenceNom: null == contactUrgenceNom
          ? _value.contactUrgenceNom
          : contactUrgenceNom // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgenceTelephone: null == contactUrgenceTelephone
          ? _value.contactUrgenceTelephone
          : contactUrgenceTelephone // ignore: cast_nullable_to_non_nullable
              as String,
      montant: null == montant
          ? _value.montant
          : montant // ignore: cast_nullable_to_non_nullable
              as int,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      dateCreation: null == dateCreation
          ? _value.dateCreation
          : dateCreation // ignore: cast_nullable_to_non_nullable
              as DateTime,
      dateConfirmation: freezed == dateConfirmation
          ? _value.dateConfirmation
          : dateConfirmation // ignore: cast_nullable_to_non_nullable
              as DateTime?,
      dateExpirationBlocage: freezed == dateExpirationBlocage
          ? _value.dateExpirationBlocage
          : dateExpirationBlocage // ignore: cast_nullable_to_non_nullable
              as DateTime?,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$ReservationImplCopyWith<$Res>
    implements $ReservationCopyWith<$Res> {
  factory _$$ReservationImplCopyWith(
          _$ReservationImpl value, $Res Function(_$ReservationImpl) then) =
      __$$ReservationImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String id,
      String departId,
      String siegeId,
      String passagerNom,
      String passagerPrenom,
      String passagerTelephone,
      String passagerCni,
      String contactUrgenceNom,
      String contactUrgenceTelephone,
      int montant,
      String statut,
      DateTime dateCreation,
      DateTime? dateConfirmation,
      DateTime? dateExpirationBlocage});
}

/// @nodoc
class __$$ReservationImplCopyWithImpl<$Res>
    extends _$ReservationCopyWithImpl<$Res, _$ReservationImpl>
    implements _$$ReservationImplCopyWith<$Res> {
  __$$ReservationImplCopyWithImpl(
      _$ReservationImpl _value, $Res Function(_$ReservationImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? id = null,
    Object? departId = null,
    Object? siegeId = null,
    Object? passagerNom = null,
    Object? passagerPrenom = null,
    Object? passagerTelephone = null,
    Object? passagerCni = null,
    Object? contactUrgenceNom = null,
    Object? contactUrgenceTelephone = null,
    Object? montant = null,
    Object? statut = null,
    Object? dateCreation = null,
    Object? dateConfirmation = freezed,
    Object? dateExpirationBlocage = freezed,
  }) {
    return _then(_$ReservationImpl(
      id: null == id
          ? _value.id
          : id // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      siegeId: null == siegeId
          ? _value.siegeId
          : siegeId // ignore: cast_nullable_to_non_nullable
              as String,
      passagerNom: null == passagerNom
          ? _value.passagerNom
          : passagerNom // ignore: cast_nullable_to_non_nullable
              as String,
      passagerPrenom: null == passagerPrenom
          ? _value.passagerPrenom
          : passagerPrenom // ignore: cast_nullable_to_non_nullable
              as String,
      passagerTelephone: null == passagerTelephone
          ? _value.passagerTelephone
          : passagerTelephone // ignore: cast_nullable_to_non_nullable
              as String,
      passagerCni: null == passagerCni
          ? _value.passagerCni
          : passagerCni // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgenceNom: null == contactUrgenceNom
          ? _value.contactUrgenceNom
          : contactUrgenceNom // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgenceTelephone: null == contactUrgenceTelephone
          ? _value.contactUrgenceTelephone
          : contactUrgenceTelephone // ignore: cast_nullable_to_non_nullable
              as String,
      montant: null == montant
          ? _value.montant
          : montant // ignore: cast_nullable_to_non_nullable
              as int,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      dateCreation: null == dateCreation
          ? _value.dateCreation
          : dateCreation // ignore: cast_nullable_to_non_nullable
              as DateTime,
      dateConfirmation: freezed == dateConfirmation
          ? _value.dateConfirmation
          : dateConfirmation // ignore: cast_nullable_to_non_nullable
              as DateTime?,
      dateExpirationBlocage: freezed == dateExpirationBlocage
          ? _value.dateExpirationBlocage
          : dateExpirationBlocage // ignore: cast_nullable_to_non_nullable
              as DateTime?,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$ReservationImpl implements _Reservation {
  const _$ReservationImpl(
      {required this.id,
      required this.departId,
      required this.siegeId,
      required this.passagerNom,
      required this.passagerPrenom,
      required this.passagerTelephone,
      required this.passagerCni,
      required this.contactUrgenceNom,
      required this.contactUrgenceTelephone,
      required this.montant,
      required this.statut,
      required this.dateCreation,
      this.dateConfirmation,
      this.dateExpirationBlocage});

  factory _$ReservationImpl.fromJson(Map<String, dynamic> json) =>
      _$$ReservationImplFromJson(json);

  @override
  final String id;
  @override
  final String departId;
  @override
  final String siegeId;
  @override
  final String passagerNom;
  @override
  final String passagerPrenom;
  @override
  final String passagerTelephone;
  @override
  final String passagerCni;
  @override
  final String contactUrgenceNom;
  @override
  final String contactUrgenceTelephone;
  @override
  final int montant;
  @override
  final String statut;
// EN_ATTENTE, CONFIRMEE, ANNULEE
  @override
  final DateTime dateCreation;
  @override
  final DateTime? dateConfirmation;
  @override
  final DateTime? dateExpirationBlocage;

  @override
  String toString() {
    return 'Reservation(id: $id, departId: $departId, siegeId: $siegeId, passagerNom: $passagerNom, passagerPrenom: $passagerPrenom, passagerTelephone: $passagerTelephone, passagerCni: $passagerCni, contactUrgenceNom: $contactUrgenceNom, contactUrgenceTelephone: $contactUrgenceTelephone, montant: $montant, statut: $statut, dateCreation: $dateCreation, dateConfirmation: $dateConfirmation, dateExpirationBlocage: $dateExpirationBlocage)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$ReservationImpl &&
            (identical(other.id, id) || other.id == id) &&
            (identical(other.departId, departId) ||
                other.departId == departId) &&
            (identical(other.siegeId, siegeId) || other.siegeId == siegeId) &&
            (identical(other.passagerNom, passagerNom) ||
                other.passagerNom == passagerNom) &&
            (identical(other.passagerPrenom, passagerPrenom) ||
                other.passagerPrenom == passagerPrenom) &&
            (identical(other.passagerTelephone, passagerTelephone) ||
                other.passagerTelephone == passagerTelephone) &&
            (identical(other.passagerCni, passagerCni) ||
                other.passagerCni == passagerCni) &&
            (identical(other.contactUrgenceNom, contactUrgenceNom) ||
                other.contactUrgenceNom == contactUrgenceNom) &&
            (identical(
                    other.contactUrgenceTelephone, contactUrgenceTelephone) ||
                other.contactUrgenceTelephone == contactUrgenceTelephone) &&
            (identical(other.montant, montant) || other.montant == montant) &&
            (identical(other.statut, statut) || other.statut == statut) &&
            (identical(other.dateCreation, dateCreation) ||
                other.dateCreation == dateCreation) &&
            (identical(other.dateConfirmation, dateConfirmation) ||
                other.dateConfirmation == dateConfirmation) &&
            (identical(other.dateExpirationBlocage, dateExpirationBlocage) ||
                other.dateExpirationBlocage == dateExpirationBlocage));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(
      runtimeType,
      id,
      departId,
      siegeId,
      passagerNom,
      passagerPrenom,
      passagerTelephone,
      passagerCni,
      contactUrgenceNom,
      contactUrgenceTelephone,
      montant,
      statut,
      dateCreation,
      dateConfirmation,
      dateExpirationBlocage);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$ReservationImplCopyWith<_$ReservationImpl> get copyWith =>
      __$$ReservationImplCopyWithImpl<_$ReservationImpl>(this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$ReservationImplToJson(
      this,
    );
  }
}

abstract class _Reservation implements Reservation {
  const factory _Reservation(
      {required final String id,
      required final String departId,
      required final String siegeId,
      required final String passagerNom,
      required final String passagerPrenom,
      required final String passagerTelephone,
      required final String passagerCni,
      required final String contactUrgenceNom,
      required final String contactUrgenceTelephone,
      required final int montant,
      required final String statut,
      required final DateTime dateCreation,
      final DateTime? dateConfirmation,
      final DateTime? dateExpirationBlocage}) = _$ReservationImpl;

  factory _Reservation.fromJson(Map<String, dynamic> json) =
      _$ReservationImpl.fromJson;

  @override
  String get id;
  @override
  String get departId;
  @override
  String get siegeId;
  @override
  String get passagerNom;
  @override
  String get passagerPrenom;
  @override
  String get passagerTelephone;
  @override
  String get passagerCni;
  @override
  String get contactUrgenceNom;
  @override
  String get contactUrgenceTelephone;
  @override
  int get montant;
  @override
  String get statut;
  @override // EN_ATTENTE, CONFIRMEE, ANNULEE
  DateTime get dateCreation;
  @override
  DateTime? get dateConfirmation;
  @override
  DateTime? get dateExpirationBlocage;
  @override
  @JsonKey(ignore: true)
  _$$ReservationImplCopyWith<_$ReservationImpl> get copyWith =>
      throw _privateConstructorUsedError;
}

PaiementRequest _$PaiementRequestFromJson(Map<String, dynamic> json) {
  return _PaiementRequest.fromJson(json);
}

/// @nodoc
mixin _$PaiementRequest {
  String get reservationId => throw _privateConstructorUsedError;
  String get methode =>
      throw _privateConstructorUsedError; // ORANGE_MONEY, MTN_MOMO, WAVE, CARTE
  String get telephone => throw _privateConstructorUsedError;
  int get montant => throw _privateConstructorUsedError;
  String get devise => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $PaiementRequestCopyWith<PaiementRequest> get copyWith =>
      throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $PaiementRequestCopyWith<$Res> {
  factory $PaiementRequestCopyWith(
          PaiementRequest value, $Res Function(PaiementRequest) then) =
      _$PaiementRequestCopyWithImpl<$Res, PaiementRequest>;
  @useResult
  $Res call(
      {String reservationId,
      String methode,
      String telephone,
      int montant,
      String devise});
}

/// @nodoc
class _$PaiementRequestCopyWithImpl<$Res, $Val extends PaiementRequest>
    implements $PaiementRequestCopyWith<$Res> {
  _$PaiementRequestCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? reservationId = null,
    Object? methode = null,
    Object? telephone = null,
    Object? montant = null,
    Object? devise = null,
  }) {
    return _then(_value.copyWith(
      reservationId: null == reservationId
          ? _value.reservationId
          : reservationId // ignore: cast_nullable_to_non_nullable
              as String,
      methode: null == methode
          ? _value.methode
          : methode // ignore: cast_nullable_to_non_nullable
              as String,
      telephone: null == telephone
          ? _value.telephone
          : telephone // ignore: cast_nullable_to_non_nullable
              as String,
      montant: null == montant
          ? _value.montant
          : montant // ignore: cast_nullable_to_non_nullable
              as int,
      devise: null == devise
          ? _value.devise
          : devise // ignore: cast_nullable_to_non_nullable
              as String,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$PaiementRequestImplCopyWith<$Res>
    implements $PaiementRequestCopyWith<$Res> {
  factory _$$PaiementRequestImplCopyWith(_$PaiementRequestImpl value,
          $Res Function(_$PaiementRequestImpl) then) =
      __$$PaiementRequestImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String reservationId,
      String methode,
      String telephone,
      int montant,
      String devise});
}

/// @nodoc
class __$$PaiementRequestImplCopyWithImpl<$Res>
    extends _$PaiementRequestCopyWithImpl<$Res, _$PaiementRequestImpl>
    implements _$$PaiementRequestImplCopyWith<$Res> {
  __$$PaiementRequestImplCopyWithImpl(
      _$PaiementRequestImpl _value, $Res Function(_$PaiementRequestImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? reservationId = null,
    Object? methode = null,
    Object? telephone = null,
    Object? montant = null,
    Object? devise = null,
  }) {
    return _then(_$PaiementRequestImpl(
      reservationId: null == reservationId
          ? _value.reservationId
          : reservationId // ignore: cast_nullable_to_non_nullable
              as String,
      methode: null == methode
          ? _value.methode
          : methode // ignore: cast_nullable_to_non_nullable
              as String,
      telephone: null == telephone
          ? _value.telephone
          : telephone // ignore: cast_nullable_to_non_nullable
              as String,
      montant: null == montant
          ? _value.montant
          : montant // ignore: cast_nullable_to_non_nullable
              as int,
      devise: null == devise
          ? _value.devise
          : devise // ignore: cast_nullable_to_non_nullable
              as String,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$PaiementRequestImpl implements _PaiementRequest {
  const _$PaiementRequestImpl(
      {required this.reservationId,
      required this.methode,
      required this.telephone,
      required this.montant,
      required this.devise});

  factory _$PaiementRequestImpl.fromJson(Map<String, dynamic> json) =>
      _$$PaiementRequestImplFromJson(json);

  @override
  final String reservationId;
  @override
  final String methode;
// ORANGE_MONEY, MTN_MOMO, WAVE, CARTE
  @override
  final String telephone;
  @override
  final int montant;
  @override
  final String devise;

  @override
  String toString() {
    return 'PaiementRequest(reservationId: $reservationId, methode: $methode, telephone: $telephone, montant: $montant, devise: $devise)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$PaiementRequestImpl &&
            (identical(other.reservationId, reservationId) ||
                other.reservationId == reservationId) &&
            (identical(other.methode, methode) || other.methode == methode) &&
            (identical(other.telephone, telephone) ||
                other.telephone == telephone) &&
            (identical(other.montant, montant) || other.montant == montant) &&
            (identical(other.devise, devise) || other.devise == devise));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(
      runtimeType, reservationId, methode, telephone, montant, devise);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$PaiementRequestImplCopyWith<_$PaiementRequestImpl> get copyWith =>
      __$$PaiementRequestImplCopyWithImpl<_$PaiementRequestImpl>(
          this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$PaiementRequestImplToJson(
      this,
    );
  }
}

abstract class _PaiementRequest implements PaiementRequest {
  const factory _PaiementRequest(
      {required final String reservationId,
      required final String methode,
      required final String telephone,
      required final int montant,
      required final String devise}) = _$PaiementRequestImpl;

  factory _PaiementRequest.fromJson(Map<String, dynamic> json) =
      _$PaiementRequestImpl.fromJson;

  @override
  String get reservationId;
  @override
  String get methode;
  @override // ORANGE_MONEY, MTN_MOMO, WAVE, CARTE
  String get telephone;
  @override
  int get montant;
  @override
  String get devise;
  @override
  @JsonKey(ignore: true)
  _$$PaiementRequestImplCopyWith<_$PaiementRequestImpl> get copyWith =>
      throw _privateConstructorUsedError;
}

PaiementResponse _$PaiementResponseFromJson(Map<String, dynamic> json) {
  return _PaiementResponse.fromJson(json);
}

/// @nodoc
mixin _$PaiementResponse {
  String get transactionId => throw _privateConstructorUsedError;
  String get statut =>
      throw _privateConstructorUsedError; // EN_COURS, CONFIRME, ECHOUE, ANNULE
  String? get codeUSSD => throw _privateConstructorUsedError;
  String? get message => throw _privateConstructorUsedError;
  DateTime? get dateExpiration => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $PaiementResponseCopyWith<PaiementResponse> get copyWith =>
      throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $PaiementResponseCopyWith<$Res> {
  factory $PaiementResponseCopyWith(
          PaiementResponse value, $Res Function(PaiementResponse) then) =
      _$PaiementResponseCopyWithImpl<$Res, PaiementResponse>;
  @useResult
  $Res call(
      {String transactionId,
      String statut,
      String? codeUSSD,
      String? message,
      DateTime? dateExpiration});
}

/// @nodoc
class _$PaiementResponseCopyWithImpl<$Res, $Val extends PaiementResponse>
    implements $PaiementResponseCopyWith<$Res> {
  _$PaiementResponseCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? transactionId = null,
    Object? statut = null,
    Object? codeUSSD = freezed,
    Object? message = freezed,
    Object? dateExpiration = freezed,
  }) {
    return _then(_value.copyWith(
      transactionId: null == transactionId
          ? _value.transactionId
          : transactionId // ignore: cast_nullable_to_non_nullable
              as String,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      codeUSSD: freezed == codeUSSD
          ? _value.codeUSSD
          : codeUSSD // ignore: cast_nullable_to_non_nullable
              as String?,
      message: freezed == message
          ? _value.message
          : message // ignore: cast_nullable_to_non_nullable
              as String?,
      dateExpiration: freezed == dateExpiration
          ? _value.dateExpiration
          : dateExpiration // ignore: cast_nullable_to_non_nullable
              as DateTime?,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$PaiementResponseImplCopyWith<$Res>
    implements $PaiementResponseCopyWith<$Res> {
  factory _$$PaiementResponseImplCopyWith(_$PaiementResponseImpl value,
          $Res Function(_$PaiementResponseImpl) then) =
      __$$PaiementResponseImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String transactionId,
      String statut,
      String? codeUSSD,
      String? message,
      DateTime? dateExpiration});
}

/// @nodoc
class __$$PaiementResponseImplCopyWithImpl<$Res>
    extends _$PaiementResponseCopyWithImpl<$Res, _$PaiementResponseImpl>
    implements _$$PaiementResponseImplCopyWith<$Res> {
  __$$PaiementResponseImplCopyWithImpl(_$PaiementResponseImpl _value,
      $Res Function(_$PaiementResponseImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? transactionId = null,
    Object? statut = null,
    Object? codeUSSD = freezed,
    Object? message = freezed,
    Object? dateExpiration = freezed,
  }) {
    return _then(_$PaiementResponseImpl(
      transactionId: null == transactionId
          ? _value.transactionId
          : transactionId // ignore: cast_nullable_to_non_nullable
              as String,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      codeUSSD: freezed == codeUSSD
          ? _value.codeUSSD
          : codeUSSD // ignore: cast_nullable_to_non_nullable
              as String?,
      message: freezed == message
          ? _value.message
          : message // ignore: cast_nullable_to_non_nullable
              as String?,
      dateExpiration: freezed == dateExpiration
          ? _value.dateExpiration
          : dateExpiration // ignore: cast_nullable_to_non_nullable
              as DateTime?,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$PaiementResponseImpl implements _PaiementResponse {
  const _$PaiementResponseImpl(
      {required this.transactionId,
      required this.statut,
      this.codeUSSD,
      this.message,
      this.dateExpiration});

  factory _$PaiementResponseImpl.fromJson(Map<String, dynamic> json) =>
      _$$PaiementResponseImplFromJson(json);

  @override
  final String transactionId;
  @override
  final String statut;
// EN_COURS, CONFIRME, ECHOUE, ANNULE
  @override
  final String? codeUSSD;
  @override
  final String? message;
  @override
  final DateTime? dateExpiration;

  @override
  String toString() {
    return 'PaiementResponse(transactionId: $transactionId, statut: $statut, codeUSSD: $codeUSSD, message: $message, dateExpiration: $dateExpiration)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$PaiementResponseImpl &&
            (identical(other.transactionId, transactionId) ||
                other.transactionId == transactionId) &&
            (identical(other.statut, statut) || other.statut == statut) &&
            (identical(other.codeUSSD, codeUSSD) ||
                other.codeUSSD == codeUSSD) &&
            (identical(other.message, message) || other.message == message) &&
            (identical(other.dateExpiration, dateExpiration) ||
                other.dateExpiration == dateExpiration));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(
      runtimeType, transactionId, statut, codeUSSD, message, dateExpiration);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$PaiementResponseImplCopyWith<_$PaiementResponseImpl> get copyWith =>
      __$$PaiementResponseImplCopyWithImpl<_$PaiementResponseImpl>(
          this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$PaiementResponseImplToJson(
      this,
    );
  }
}

abstract class _PaiementResponse implements PaiementResponse {
  const factory _PaiementResponse(
      {required final String transactionId,
      required final String statut,
      final String? codeUSSD,
      final String? message,
      final DateTime? dateExpiration}) = _$PaiementResponseImpl;

  factory _PaiementResponse.fromJson(Map<String, dynamic> json) =
      _$PaiementResponseImpl.fromJson;

  @override
  String get transactionId;
  @override
  String get statut;
  @override // EN_COURS, CONFIRME, ECHOUE, ANNULE
  String? get codeUSSD;
  @override
  String? get message;
  @override
  DateTime? get dateExpiration;
  @override
  @JsonKey(ignore: true)
  _$$PaiementResponseImplCopyWith<_$PaiementResponseImpl> get copyWith =>
      throw _privateConstructorUsedError;
}

Billet _$BilletFromJson(Map<String, dynamic> json) {
  return _Billet.fromJson(json);
}

/// @nodoc
mixin _$Billet {
  String get id => throw _privateConstructorUsedError;
  String get departId => throw _privateConstructorUsedError;
  String get reservationId => throw _privateConstructorUsedError;
  String get qrCode => throw _privateConstructorUsedError;
  String get qrSignature => throw _privateConstructorUsedError;
  String get passagerNom => throw _privateConstructorUsedError;
  String get passagerPrenom => throw _privateConstructorUsedError;
  String get passagerTelephone => throw _privateConstructorUsedError;
  String get passagerCni => throw _privateConstructorUsedError;
  String get contactUrgenceNom => throw _privateConstructorUsedError;
  String get contactUrgenceTelephone => throw _privateConstructorUsedError;
  int get siegeNumero => throw _privateConstructorUsedError;
  String get statut =>
      throw _privateConstructorUsedError; // EMIS, EMBARQUE, ANNULE, REPORTE
  DateTime get dateEmission => throw _privateConstructorUsedError;
  DateTime get dateDepart => throw _privateConstructorUsedError;
  String get ligneNom => throw _privateConstructorUsedError;
  String get heureDepart => throw _privateConstructorUsedError;
  String get busImmatriculation => throw _privateConstructorUsedError;
  String get busType => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $BilletCopyWith<Billet> get copyWith => throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $BilletCopyWith<$Res> {
  factory $BilletCopyWith(Billet value, $Res Function(Billet) then) =
      _$BilletCopyWithImpl<$Res, Billet>;
  @useResult
  $Res call(
      {String id,
      String departId,
      String reservationId,
      String qrCode,
      String qrSignature,
      String passagerNom,
      String passagerPrenom,
      String passagerTelephone,
      String passagerCni,
      String contactUrgenceNom,
      String contactUrgenceTelephone,
      int siegeNumero,
      String statut,
      DateTime dateEmission,
      DateTime dateDepart,
      String ligneNom,
      String heureDepart,
      String busImmatriculation,
      String busType});
}

/// @nodoc
class _$BilletCopyWithImpl<$Res, $Val extends Billet>
    implements $BilletCopyWith<$Res> {
  _$BilletCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? id = null,
    Object? departId = null,
    Object? reservationId = null,
    Object? qrCode = null,
    Object? qrSignature = null,
    Object? passagerNom = null,
    Object? passagerPrenom = null,
    Object? passagerTelephone = null,
    Object? passagerCni = null,
    Object? contactUrgenceNom = null,
    Object? contactUrgenceTelephone = null,
    Object? siegeNumero = null,
    Object? statut = null,
    Object? dateEmission = null,
    Object? dateDepart = null,
    Object? ligneNom = null,
    Object? heureDepart = null,
    Object? busImmatriculation = null,
    Object? busType = null,
  }) {
    return _then(_value.copyWith(
      id: null == id
          ? _value.id
          : id // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      reservationId: null == reservationId
          ? _value.reservationId
          : reservationId // ignore: cast_nullable_to_non_nullable
              as String,
      qrCode: null == qrCode
          ? _value.qrCode
          : qrCode // ignore: cast_nullable_to_non_nullable
              as String,
      qrSignature: null == qrSignature
          ? _value.qrSignature
          : qrSignature // ignore: cast_nullable_to_non_nullable
              as String,
      passagerNom: null == passagerNom
          ? _value.passagerNom
          : passagerNom // ignore: cast_nullable_to_non_nullable
              as String,
      passagerPrenom: null == passagerPrenom
          ? _value.passagerPrenom
          : passagerPrenom // ignore: cast_nullable_to_non_nullable
              as String,
      passagerTelephone: null == passagerTelephone
          ? _value.passagerTelephone
          : passagerTelephone // ignore: cast_nullable_to_non_nullable
              as String,
      passagerCni: null == passagerCni
          ? _value.passagerCni
          : passagerCni // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgenceNom: null == contactUrgenceNom
          ? _value.contactUrgenceNom
          : contactUrgenceNom // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgenceTelephone: null == contactUrgenceTelephone
          ? _value.contactUrgenceTelephone
          : contactUrgenceTelephone // ignore: cast_nullable_to_non_nullable
              as String,
      siegeNumero: null == siegeNumero
          ? _value.siegeNumero
          : siegeNumero // ignore: cast_nullable_to_non_nullable
              as int,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      dateEmission: null == dateEmission
          ? _value.dateEmission
          : dateEmission // ignore: cast_nullable_to_non_nullable
              as DateTime,
      dateDepart: null == dateDepart
          ? _value.dateDepart
          : dateDepart // ignore: cast_nullable_to_non_nullable
              as DateTime,
      ligneNom: null == ligneNom
          ? _value.ligneNom
          : ligneNom // ignore: cast_nullable_to_non_nullable
              as String,
      heureDepart: null == heureDepart
          ? _value.heureDepart
          : heureDepart // ignore: cast_nullable_to_non_nullable
              as String,
      busImmatriculation: null == busImmatriculation
          ? _value.busImmatriculation
          : busImmatriculation // ignore: cast_nullable_to_non_nullable
              as String,
      busType: null == busType
          ? _value.busType
          : busType // ignore: cast_nullable_to_non_nullable
              as String,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$BilletImplCopyWith<$Res> implements $BilletCopyWith<$Res> {
  factory _$$BilletImplCopyWith(
          _$BilletImpl value, $Res Function(_$BilletImpl) then) =
      __$$BilletImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String id,
      String departId,
      String reservationId,
      String qrCode,
      String qrSignature,
      String passagerNom,
      String passagerPrenom,
      String passagerTelephone,
      String passagerCni,
      String contactUrgenceNom,
      String contactUrgenceTelephone,
      int siegeNumero,
      String statut,
      DateTime dateEmission,
      DateTime dateDepart,
      String ligneNom,
      String heureDepart,
      String busImmatriculation,
      String busType});
}

/// @nodoc
class __$$BilletImplCopyWithImpl<$Res>
    extends _$BilletCopyWithImpl<$Res, _$BilletImpl>
    implements _$$BilletImplCopyWith<$Res> {
  __$$BilletImplCopyWithImpl(
      _$BilletImpl _value, $Res Function(_$BilletImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? id = null,
    Object? departId = null,
    Object? reservationId = null,
    Object? qrCode = null,
    Object? qrSignature = null,
    Object? passagerNom = null,
    Object? passagerPrenom = null,
    Object? passagerTelephone = null,
    Object? passagerCni = null,
    Object? contactUrgenceNom = null,
    Object? contactUrgenceTelephone = null,
    Object? siegeNumero = null,
    Object? statut = null,
    Object? dateEmission = null,
    Object? dateDepart = null,
    Object? ligneNom = null,
    Object? heureDepart = null,
    Object? busImmatriculation = null,
    Object? busType = null,
  }) {
    return _then(_$BilletImpl(
      id: null == id
          ? _value.id
          : id // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      reservationId: null == reservationId
          ? _value.reservationId
          : reservationId // ignore: cast_nullable_to_non_nullable
              as String,
      qrCode: null == qrCode
          ? _value.qrCode
          : qrCode // ignore: cast_nullable_to_non_nullable
              as String,
      qrSignature: null == qrSignature
          ? _value.qrSignature
          : qrSignature // ignore: cast_nullable_to_non_nullable
              as String,
      passagerNom: null == passagerNom
          ? _value.passagerNom
          : passagerNom // ignore: cast_nullable_to_non_nullable
              as String,
      passagerPrenom: null == passagerPrenom
          ? _value.passagerPrenom
          : passagerPrenom // ignore: cast_nullable_to_non_nullable
              as String,
      passagerTelephone: null == passagerTelephone
          ? _value.passagerTelephone
          : passagerTelephone // ignore: cast_nullable_to_non_nullable
              as String,
      passagerCni: null == passagerCni
          ? _value.passagerCni
          : passagerCni // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgenceNom: null == contactUrgenceNom
          ? _value.contactUrgenceNom
          : contactUrgenceNom // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgenceTelephone: null == contactUrgenceTelephone
          ? _value.contactUrgenceTelephone
          : contactUrgenceTelephone // ignore: cast_nullable_to_non_nullable
              as String,
      siegeNumero: null == siegeNumero
          ? _value.siegeNumero
          : siegeNumero // ignore: cast_nullable_to_non_nullable
              as int,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      dateEmission: null == dateEmission
          ? _value.dateEmission
          : dateEmission // ignore: cast_nullable_to_non_nullable
              as DateTime,
      dateDepart: null == dateDepart
          ? _value.dateDepart
          : dateDepart // ignore: cast_nullable_to_non_nullable
              as DateTime,
      ligneNom: null == ligneNom
          ? _value.ligneNom
          : ligneNom // ignore: cast_nullable_to_non_nullable
              as String,
      heureDepart: null == heureDepart
          ? _value.heureDepart
          : heureDepart // ignore: cast_nullable_to_non_nullable
              as String,
      busImmatriculation: null == busImmatriculation
          ? _value.busImmatriculation
          : busImmatriculation // ignore: cast_nullable_to_non_nullable
              as String,
      busType: null == busType
          ? _value.busType
          : busType // ignore: cast_nullable_to_non_nullable
              as String,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$BilletImpl implements _Billet {
  const _$BilletImpl(
      {required this.id,
      required this.departId,
      required this.reservationId,
      required this.qrCode,
      required this.qrSignature,
      required this.passagerNom,
      required this.passagerPrenom,
      required this.passagerTelephone,
      required this.passagerCni,
      required this.contactUrgenceNom,
      required this.contactUrgenceTelephone,
      required this.siegeNumero,
      required this.statut,
      required this.dateEmission,
      required this.dateDepart,
      required this.ligneNom,
      required this.heureDepart,
      required this.busImmatriculation,
      required this.busType});

  factory _$BilletImpl.fromJson(Map<String, dynamic> json) =>
      _$$BilletImplFromJson(json);

  @override
  final String id;
  @override
  final String departId;
  @override
  final String reservationId;
  @override
  final String qrCode;
  @override
  final String qrSignature;
  @override
  final String passagerNom;
  @override
  final String passagerPrenom;
  @override
  final String passagerTelephone;
  @override
  final String passagerCni;
  @override
  final String contactUrgenceNom;
  @override
  final String contactUrgenceTelephone;
  @override
  final int siegeNumero;
  @override
  final String statut;
// EMIS, EMBARQUE, ANNULE, REPORTE
  @override
  final DateTime dateEmission;
  @override
  final DateTime dateDepart;
  @override
  final String ligneNom;
  @override
  final String heureDepart;
  @override
  final String busImmatriculation;
  @override
  final String busType;

  @override
  String toString() {
    return 'Billet(id: $id, departId: $departId, reservationId: $reservationId, qrCode: $qrCode, qrSignature: $qrSignature, passagerNom: $passagerNom, passagerPrenom: $passagerPrenom, passagerTelephone: $passagerTelephone, passagerCni: $passagerCni, contactUrgenceNom: $contactUrgenceNom, contactUrgenceTelephone: $contactUrgenceTelephone, siegeNumero: $siegeNumero, statut: $statut, dateEmission: $dateEmission, dateDepart: $dateDepart, ligneNom: $ligneNom, heureDepart: $heureDepart, busImmatriculation: $busImmatriculation, busType: $busType)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$BilletImpl &&
            (identical(other.id, id) || other.id == id) &&
            (identical(other.departId, departId) ||
                other.departId == departId) &&
            (identical(other.reservationId, reservationId) ||
                other.reservationId == reservationId) &&
            (identical(other.qrCode, qrCode) || other.qrCode == qrCode) &&
            (identical(other.qrSignature, qrSignature) ||
                other.qrSignature == qrSignature) &&
            (identical(other.passagerNom, passagerNom) ||
                other.passagerNom == passagerNom) &&
            (identical(other.passagerPrenom, passagerPrenom) ||
                other.passagerPrenom == passagerPrenom) &&
            (identical(other.passagerTelephone, passagerTelephone) ||
                other.passagerTelephone == passagerTelephone) &&
            (identical(other.passagerCni, passagerCni) ||
                other.passagerCni == passagerCni) &&
            (identical(other.contactUrgenceNom, contactUrgenceNom) ||
                other.contactUrgenceNom == contactUrgenceNom) &&
            (identical(
                    other.contactUrgenceTelephone, contactUrgenceTelephone) ||
                other.contactUrgenceTelephone == contactUrgenceTelephone) &&
            (identical(other.siegeNumero, siegeNumero) ||
                other.siegeNumero == siegeNumero) &&
            (identical(other.statut, statut) || other.statut == statut) &&
            (identical(other.dateEmission, dateEmission) ||
                other.dateEmission == dateEmission) &&
            (identical(other.dateDepart, dateDepart) ||
                other.dateDepart == dateDepart) &&
            (identical(other.ligneNom, ligneNom) ||
                other.ligneNom == ligneNom) &&
            (identical(other.heureDepart, heureDepart) ||
                other.heureDepart == heureDepart) &&
            (identical(other.busImmatriculation, busImmatriculation) ||
                other.busImmatriculation == busImmatriculation) &&
            (identical(other.busType, busType) || other.busType == busType));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hashAll([
        runtimeType,
        id,
        departId,
        reservationId,
        qrCode,
        qrSignature,
        passagerNom,
        passagerPrenom,
        passagerTelephone,
        passagerCni,
        contactUrgenceNom,
        contactUrgenceTelephone,
        siegeNumero,
        statut,
        dateEmission,
        dateDepart,
        ligneNom,
        heureDepart,
        busImmatriculation,
        busType
      ]);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$BilletImplCopyWith<_$BilletImpl> get copyWith =>
      __$$BilletImplCopyWithImpl<_$BilletImpl>(this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$BilletImplToJson(
      this,
    );
  }
}

abstract class _Billet implements Billet {
  const factory _Billet(
      {required final String id,
      required final String departId,
      required final String reservationId,
      required final String qrCode,
      required final String qrSignature,
      required final String passagerNom,
      required final String passagerPrenom,
      required final String passagerTelephone,
      required final String passagerCni,
      required final String contactUrgenceNom,
      required final String contactUrgenceTelephone,
      required final int siegeNumero,
      required final String statut,
      required final DateTime dateEmission,
      required final DateTime dateDepart,
      required final String ligneNom,
      required final String heureDepart,
      required final String busImmatriculation,
      required final String busType}) = _$BilletImpl;

  factory _Billet.fromJson(Map<String, dynamic> json) = _$BilletImpl.fromJson;

  @override
  String get id;
  @override
  String get departId;
  @override
  String get reservationId;
  @override
  String get qrCode;
  @override
  String get qrSignature;
  @override
  String get passagerNom;
  @override
  String get passagerPrenom;
  @override
  String get passagerTelephone;
  @override
  String get passagerCni;
  @override
  String get contactUrgenceNom;
  @override
  String get contactUrgenceTelephone;
  @override
  int get siegeNumero;
  @override
  String get statut;
  @override // EMIS, EMBARQUE, ANNULE, REPORTE
  DateTime get dateEmission;
  @override
  DateTime get dateDepart;
  @override
  String get ligneNom;
  @override
  String get heureDepart;
  @override
  String get busImmatriculation;
  @override
  String get busType;
  @override
  @JsonKey(ignore: true)
  _$$BilletImplCopyWith<_$BilletImpl> get copyWith =>
      throw _privateConstructorUsedError;
}

SuiviDepart _$SuiviDepartFromJson(Map<String, dynamic> json) {
  return _SuiviDepart.fromJson(json);
}

/// @nodoc
mixin _$SuiviDepart {
  String get departId => throw _privateConstructorUsedError;
  String get ligneNom => throw _privateConstructorUsedError;
  String get villeDepart => throw _privateConstructorUsedError;
  String get villeArrivee => throw _privateConstructorUsedError;
  DateTime get dateDepart => throw _privateConstructorUsedError;
  String get heureDepart => throw _privateConstructorUsedError;
  String get statut =>
      throw _privateConstructorUsedError; // PROGRAMME, EN_COURS, ARRIVE, ANNULE
  String? get positionActuelle => throw _privateConstructorUsedError;
  double? get latitude => throw _privateConstructorUsedError;
  double? get longitude => throw _privateConstructorUsedError;
  DateTime? get derniereMiseAJour => throw _privateConstructorUsedError;
  int? get placesRestantes => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $SuiviDepartCopyWith<SuiviDepart> get copyWith =>
      throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $SuiviDepartCopyWith<$Res> {
  factory $SuiviDepartCopyWith(
          SuiviDepart value, $Res Function(SuiviDepart) then) =
      _$SuiviDepartCopyWithImpl<$Res, SuiviDepart>;
  @useResult
  $Res call(
      {String departId,
      String ligneNom,
      String villeDepart,
      String villeArrivee,
      DateTime dateDepart,
      String heureDepart,
      String statut,
      String? positionActuelle,
      double? latitude,
      double? longitude,
      DateTime? derniereMiseAJour,
      int? placesRestantes});
}

/// @nodoc
class _$SuiviDepartCopyWithImpl<$Res, $Val extends SuiviDepart>
    implements $SuiviDepartCopyWith<$Res> {
  _$SuiviDepartCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? departId = null,
    Object? ligneNom = null,
    Object? villeDepart = null,
    Object? villeArrivee = null,
    Object? dateDepart = null,
    Object? heureDepart = null,
    Object? statut = null,
    Object? positionActuelle = freezed,
    Object? latitude = freezed,
    Object? longitude = freezed,
    Object? derniereMiseAJour = freezed,
    Object? placesRestantes = freezed,
  }) {
    return _then(_value.copyWith(
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      ligneNom: null == ligneNom
          ? _value.ligneNom
          : ligneNom // ignore: cast_nullable_to_non_nullable
              as String,
      villeDepart: null == villeDepart
          ? _value.villeDepart
          : villeDepart // ignore: cast_nullable_to_non_nullable
              as String,
      villeArrivee: null == villeArrivee
          ? _value.villeArrivee
          : villeArrivee // ignore: cast_nullable_to_non_nullable
              as String,
      dateDepart: null == dateDepart
          ? _value.dateDepart
          : dateDepart // ignore: cast_nullable_to_non_nullable
              as DateTime,
      heureDepart: null == heureDepart
          ? _value.heureDepart
          : heureDepart // ignore: cast_nullable_to_non_nullable
              as String,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      positionActuelle: freezed == positionActuelle
          ? _value.positionActuelle
          : positionActuelle // ignore: cast_nullable_to_non_nullable
              as String?,
      latitude: freezed == latitude
          ? _value.latitude
          : latitude // ignore: cast_nullable_to_non_nullable
              as double?,
      longitude: freezed == longitude
          ? _value.longitude
          : longitude // ignore: cast_nullable_to_non_nullable
              as double?,
      derniereMiseAJour: freezed == derniereMiseAJour
          ? _value.derniereMiseAJour
          : derniereMiseAJour // ignore: cast_nullable_to_non_nullable
              as DateTime?,
      placesRestantes: freezed == placesRestantes
          ? _value.placesRestantes
          : placesRestantes // ignore: cast_nullable_to_non_nullable
              as int?,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$SuiviDepartImplCopyWith<$Res>
    implements $SuiviDepartCopyWith<$Res> {
  factory _$$SuiviDepartImplCopyWith(
          _$SuiviDepartImpl value, $Res Function(_$SuiviDepartImpl) then) =
      __$$SuiviDepartImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String departId,
      String ligneNom,
      String villeDepart,
      String villeArrivee,
      DateTime dateDepart,
      String heureDepart,
      String statut,
      String? positionActuelle,
      double? latitude,
      double? longitude,
      DateTime? derniereMiseAJour,
      int? placesRestantes});
}

/// @nodoc
class __$$SuiviDepartImplCopyWithImpl<$Res>
    extends _$SuiviDepartCopyWithImpl<$Res, _$SuiviDepartImpl>
    implements _$$SuiviDepartImplCopyWith<$Res> {
  __$$SuiviDepartImplCopyWithImpl(
      _$SuiviDepartImpl _value, $Res Function(_$SuiviDepartImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? departId = null,
    Object? ligneNom = null,
    Object? villeDepart = null,
    Object? villeArrivee = null,
    Object? dateDepart = null,
    Object? heureDepart = null,
    Object? statut = null,
    Object? positionActuelle = freezed,
    Object? latitude = freezed,
    Object? longitude = freezed,
    Object? derniereMiseAJour = freezed,
    Object? placesRestantes = freezed,
  }) {
    return _then(_$SuiviDepartImpl(
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      ligneNom: null == ligneNom
          ? _value.ligneNom
          : ligneNom // ignore: cast_nullable_to_non_nullable
              as String,
      villeDepart: null == villeDepart
          ? _value.villeDepart
          : villeDepart // ignore: cast_nullable_to_non_nullable
              as String,
      villeArrivee: null == villeArrivee
          ? _value.villeArrivee
          : villeArrivee // ignore: cast_nullable_to_non_nullable
              as String,
      dateDepart: null == dateDepart
          ? _value.dateDepart
          : dateDepart // ignore: cast_nullable_to_non_nullable
              as DateTime,
      heureDepart: null == heureDepart
          ? _value.heureDepart
          : heureDepart // ignore: cast_nullable_to_non_nullable
              as String,
      statut: null == statut
          ? _value.statut
          : statut // ignore: cast_nullable_to_non_nullable
              as String,
      positionActuelle: freezed == positionActuelle
          ? _value.positionActuelle
          : positionActuelle // ignore: cast_nullable_to_non_nullable
              as String?,
      latitude: freezed == latitude
          ? _value.latitude
          : latitude // ignore: cast_nullable_to_non_nullable
              as double?,
      longitude: freezed == longitude
          ? _value.longitude
          : longitude // ignore: cast_nullable_to_non_nullable
              as double?,
      derniereMiseAJour: freezed == derniereMiseAJour
          ? _value.derniereMiseAJour
          : derniereMiseAJour // ignore: cast_nullable_to_non_nullable
              as DateTime?,
      placesRestantes: freezed == placesRestantes
          ? _value.placesRestantes
          : placesRestantes // ignore: cast_nullable_to_non_nullable
              as int?,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$SuiviDepartImpl implements _SuiviDepart {
  const _$SuiviDepartImpl(
      {required this.departId,
      required this.ligneNom,
      required this.villeDepart,
      required this.villeArrivee,
      required this.dateDepart,
      required this.heureDepart,
      required this.statut,
      this.positionActuelle,
      this.latitude,
      this.longitude,
      this.derniereMiseAJour,
      this.placesRestantes});

  factory _$SuiviDepartImpl.fromJson(Map<String, dynamic> json) =>
      _$$SuiviDepartImplFromJson(json);

  @override
  final String departId;
  @override
  final String ligneNom;
  @override
  final String villeDepart;
  @override
  final String villeArrivee;
  @override
  final DateTime dateDepart;
  @override
  final String heureDepart;
  @override
  final String statut;
// PROGRAMME, EN_COURS, ARRIVE, ANNULE
  @override
  final String? positionActuelle;
  @override
  final double? latitude;
  @override
  final double? longitude;
  @override
  final DateTime? derniereMiseAJour;
  @override
  final int? placesRestantes;

  @override
  String toString() {
    return 'SuiviDepart(departId: $departId, ligneNom: $ligneNom, villeDepart: $villeDepart, villeArrivee: $villeArrivee, dateDepart: $dateDepart, heureDepart: $heureDepart, statut: $statut, positionActuelle: $positionActuelle, latitude: $latitude, longitude: $longitude, derniereMiseAJour: $derniereMiseAJour, placesRestantes: $placesRestantes)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$SuiviDepartImpl &&
            (identical(other.departId, departId) ||
                other.departId == departId) &&
            (identical(other.ligneNom, ligneNom) ||
                other.ligneNom == ligneNom) &&
            (identical(other.villeDepart, villeDepart) ||
                other.villeDepart == villeDepart) &&
            (identical(other.villeArrivee, villeArrivee) ||
                other.villeArrivee == villeArrivee) &&
            (identical(other.dateDepart, dateDepart) ||
                other.dateDepart == dateDepart) &&
            (identical(other.heureDepart, heureDepart) ||
                other.heureDepart == heureDepart) &&
            (identical(other.statut, statut) || other.statut == statut) &&
            (identical(other.positionActuelle, positionActuelle) ||
                other.positionActuelle == positionActuelle) &&
            (identical(other.latitude, latitude) ||
                other.latitude == latitude) &&
            (identical(other.longitude, longitude) ||
                other.longitude == longitude) &&
            (identical(other.derniereMiseAJour, derniereMiseAJour) ||
                other.derniereMiseAJour == derniereMiseAJour) &&
            (identical(other.placesRestantes, placesRestantes) ||
                other.placesRestantes == placesRestantes));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(
      runtimeType,
      departId,
      ligneNom,
      villeDepart,
      villeArrivee,
      dateDepart,
      heureDepart,
      statut,
      positionActuelle,
      latitude,
      longitude,
      derniereMiseAJour,
      placesRestantes);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$SuiviDepartImplCopyWith<_$SuiviDepartImpl> get copyWith =>
      __$$SuiviDepartImplCopyWithImpl<_$SuiviDepartImpl>(this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$SuiviDepartImplToJson(
      this,
    );
  }
}

abstract class _SuiviDepart implements SuiviDepart {
  const factory _SuiviDepart(
      {required final String departId,
      required final String ligneNom,
      required final String villeDepart,
      required final String villeArrivee,
      required final DateTime dateDepart,
      required final String heureDepart,
      required final String statut,
      final String? positionActuelle,
      final double? latitude,
      final double? longitude,
      final DateTime? derniereMiseAJour,
      final int? placesRestantes}) = _$SuiviDepartImpl;

  factory _SuiviDepart.fromJson(Map<String, dynamic> json) =
      _$SuiviDepartImpl.fromJson;

  @override
  String get departId;
  @override
  String get ligneNom;
  @override
  String get villeDepart;
  @override
  String get villeArrivee;
  @override
  DateTime get dateDepart;
  @override
  String get heureDepart;
  @override
  String get statut;
  @override // PROGRAMME, EN_COURS, ARRIVE, ANNULE
  String? get positionActuelle;
  @override
  double? get latitude;
  @override
  double? get longitude;
  @override
  DateTime? get derniereMiseAJour;
  @override
  int? get placesRestantes;
  @override
  @JsonKey(ignore: true)
  _$$SuiviDepartImplCopyWith<_$SuiviDepartImpl> get copyWith =>
      throw _privateConstructorUsedError;
}

ScanSyncRequest _$ScanSyncRequestFromJson(Map<String, dynamic> json) {
  return _ScanSyncRequest.fromJson(json);
}

/// @nodoc
mixin _$ScanSyncRequest {
  String get billetId => throw _privateConstructorUsedError;
  String get departId => throw _privateConstructorUsedError;
  String get passagerCni => throw _privateConstructorUsedError;
  String get contactUrgence => throw _privateConstructorUsedError;
  int get siegeNumero => throw _privateConstructorUsedError;
  DateTime get scanneAt => throw _privateConstructorUsedError;
  String get controleurId => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $ScanSyncRequestCopyWith<ScanSyncRequest> get copyWith =>
      throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $ScanSyncRequestCopyWith<$Res> {
  factory $ScanSyncRequestCopyWith(
          ScanSyncRequest value, $Res Function(ScanSyncRequest) then) =
      _$ScanSyncRequestCopyWithImpl<$Res, ScanSyncRequest>;
  @useResult
  $Res call(
      {String billetId,
      String departId,
      String passagerCni,
      String contactUrgence,
      int siegeNumero,
      DateTime scanneAt,
      String controleurId});
}

/// @nodoc
class _$ScanSyncRequestCopyWithImpl<$Res, $Val extends ScanSyncRequest>
    implements $ScanSyncRequestCopyWith<$Res> {
  _$ScanSyncRequestCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? billetId = null,
    Object? departId = null,
    Object? passagerCni = null,
    Object? contactUrgence = null,
    Object? siegeNumero = null,
    Object? scanneAt = null,
    Object? controleurId = null,
  }) {
    return _then(_value.copyWith(
      billetId: null == billetId
          ? _value.billetId
          : billetId // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      passagerCni: null == passagerCni
          ? _value.passagerCni
          : passagerCni // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgence: null == contactUrgence
          ? _value.contactUrgence
          : contactUrgence // ignore: cast_nullable_to_non_nullable
              as String,
      siegeNumero: null == siegeNumero
          ? _value.siegeNumero
          : siegeNumero // ignore: cast_nullable_to_non_nullable
              as int,
      scanneAt: null == scanneAt
          ? _value.scanneAt
          : scanneAt // ignore: cast_nullable_to_non_nullable
              as DateTime,
      controleurId: null == controleurId
          ? _value.controleurId
          : controleurId // ignore: cast_nullable_to_non_nullable
              as String,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$ScanSyncRequestImplCopyWith<$Res>
    implements $ScanSyncRequestCopyWith<$Res> {
  factory _$$ScanSyncRequestImplCopyWith(_$ScanSyncRequestImpl value,
          $Res Function(_$ScanSyncRequestImpl) then) =
      __$$ScanSyncRequestImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String billetId,
      String departId,
      String passagerCni,
      String contactUrgence,
      int siegeNumero,
      DateTime scanneAt,
      String controleurId});
}

/// @nodoc
class __$$ScanSyncRequestImplCopyWithImpl<$Res>
    extends _$ScanSyncRequestCopyWithImpl<$Res, _$ScanSyncRequestImpl>
    implements _$$ScanSyncRequestImplCopyWith<$Res> {
  __$$ScanSyncRequestImplCopyWithImpl(
      _$ScanSyncRequestImpl _value, $Res Function(_$ScanSyncRequestImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? billetId = null,
    Object? departId = null,
    Object? passagerCni = null,
    Object? contactUrgence = null,
    Object? siegeNumero = null,
    Object? scanneAt = null,
    Object? controleurId = null,
  }) {
    return _then(_$ScanSyncRequestImpl(
      billetId: null == billetId
          ? _value.billetId
          : billetId // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      passagerCni: null == passagerCni
          ? _value.passagerCni
          : passagerCni // ignore: cast_nullable_to_non_nullable
              as String,
      contactUrgence: null == contactUrgence
          ? _value.contactUrgence
          : contactUrgence // ignore: cast_nullable_to_non_nullable
              as String,
      siegeNumero: null == siegeNumero
          ? _value.siegeNumero
          : siegeNumero // ignore: cast_nullable_to_non_nullable
              as int,
      scanneAt: null == scanneAt
          ? _value.scanneAt
          : scanneAt // ignore: cast_nullable_to_non_nullable
              as DateTime,
      controleurId: null == controleurId
          ? _value.controleurId
          : controleurId // ignore: cast_nullable_to_non_nullable
              as String,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$ScanSyncRequestImpl implements _ScanSyncRequest {
  const _$ScanSyncRequestImpl(
      {required this.billetId,
      required this.departId,
      required this.passagerCni,
      required this.contactUrgence,
      required this.siegeNumero,
      required this.scanneAt,
      required this.controleurId});

  factory _$ScanSyncRequestImpl.fromJson(Map<String, dynamic> json) =>
      _$$ScanSyncRequestImplFromJson(json);

  @override
  final String billetId;
  @override
  final String departId;
  @override
  final String passagerCni;
  @override
  final String contactUrgence;
  @override
  final int siegeNumero;
  @override
  final DateTime scanneAt;
  @override
  final String controleurId;

  @override
  String toString() {
    return 'ScanSyncRequest(billetId: $billetId, departId: $departId, passagerCni: $passagerCni, contactUrgence: $contactUrgence, siegeNumero: $siegeNumero, scanneAt: $scanneAt, controleurId: $controleurId)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$ScanSyncRequestImpl &&
            (identical(other.billetId, billetId) ||
                other.billetId == billetId) &&
            (identical(other.departId, departId) ||
                other.departId == departId) &&
            (identical(other.passagerCni, passagerCni) ||
                other.passagerCni == passagerCni) &&
            (identical(other.contactUrgence, contactUrgence) ||
                other.contactUrgence == contactUrgence) &&
            (identical(other.siegeNumero, siegeNumero) ||
                other.siegeNumero == siegeNumero) &&
            (identical(other.scanneAt, scanneAt) ||
                other.scanneAt == scanneAt) &&
            (identical(other.controleurId, controleurId) ||
                other.controleurId == controleurId));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(runtimeType, billetId, departId, passagerCni,
      contactUrgence, siegeNumero, scanneAt, controleurId);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$ScanSyncRequestImplCopyWith<_$ScanSyncRequestImpl> get copyWith =>
      __$$ScanSyncRequestImplCopyWithImpl<_$ScanSyncRequestImpl>(
          this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$ScanSyncRequestImplToJson(
      this,
    );
  }
}

abstract class _ScanSyncRequest implements ScanSyncRequest {
  const factory _ScanSyncRequest(
      {required final String billetId,
      required final String departId,
      required final String passagerCni,
      required final String contactUrgence,
      required final int siegeNumero,
      required final DateTime scanneAt,
      required final String controleurId}) = _$ScanSyncRequestImpl;

  factory _ScanSyncRequest.fromJson(Map<String, dynamic> json) =
      _$ScanSyncRequestImpl.fromJson;

  @override
  String get billetId;
  @override
  String get departId;
  @override
  String get passagerCni;
  @override
  String get contactUrgence;
  @override
  int get siegeNumero;
  @override
  DateTime get scanneAt;
  @override
  String get controleurId;
  @override
  @JsonKey(ignore: true)
  _$$ScanSyncRequestImplCopyWith<_$ScanSyncRequestImpl> get copyWith =>
      throw _privateConstructorUsedError;
}

EmbarquementSyncRequest _$EmbarquementSyncRequestFromJson(
    Map<String, dynamic> json) {
  return _EmbarquementSyncRequest.fromJson(json);
}

/// @nodoc
mixin _$EmbarquementSyncRequest {
  String get billetId => throw _privateConstructorUsedError;
  String get departId => throw _privateConstructorUsedError;
  DateTime get embarquementAt => throw _privateConstructorUsedError;
  String get controleurId => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $EmbarquementSyncRequestCopyWith<EmbarquementSyncRequest> get copyWith =>
      throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $EmbarquementSyncRequestCopyWith<$Res> {
  factory $EmbarquementSyncRequestCopyWith(EmbarquementSyncRequest value,
          $Res Function(EmbarquementSyncRequest) then) =
      _$EmbarquementSyncRequestCopyWithImpl<$Res, EmbarquementSyncRequest>;
  @useResult
  $Res call(
      {String billetId,
      String departId,
      DateTime embarquementAt,
      String controleurId});
}

/// @nodoc
class _$EmbarquementSyncRequestCopyWithImpl<$Res,
        $Val extends EmbarquementSyncRequest>
    implements $EmbarquementSyncRequestCopyWith<$Res> {
  _$EmbarquementSyncRequestCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? billetId = null,
    Object? departId = null,
    Object? embarquementAt = null,
    Object? controleurId = null,
  }) {
    return _then(_value.copyWith(
      billetId: null == billetId
          ? _value.billetId
          : billetId // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      embarquementAt: null == embarquementAt
          ? _value.embarquementAt
          : embarquementAt // ignore: cast_nullable_to_non_nullable
              as DateTime,
      controleurId: null == controleurId
          ? _value.controleurId
          : controleurId // ignore: cast_nullable_to_non_nullable
              as String,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$EmbarquementSyncRequestImplCopyWith<$Res>
    implements $EmbarquementSyncRequestCopyWith<$Res> {
  factory _$$EmbarquementSyncRequestImplCopyWith(
          _$EmbarquementSyncRequestImpl value,
          $Res Function(_$EmbarquementSyncRequestImpl) then) =
      __$$EmbarquementSyncRequestImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String billetId,
      String departId,
      DateTime embarquementAt,
      String controleurId});
}

/// @nodoc
class __$$EmbarquementSyncRequestImplCopyWithImpl<$Res>
    extends _$EmbarquementSyncRequestCopyWithImpl<$Res,
        _$EmbarquementSyncRequestImpl>
    implements _$$EmbarquementSyncRequestImplCopyWith<$Res> {
  __$$EmbarquementSyncRequestImplCopyWithImpl(
      _$EmbarquementSyncRequestImpl _value,
      $Res Function(_$EmbarquementSyncRequestImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? billetId = null,
    Object? departId = null,
    Object? embarquementAt = null,
    Object? controleurId = null,
  }) {
    return _then(_$EmbarquementSyncRequestImpl(
      billetId: null == billetId
          ? _value.billetId
          : billetId // ignore: cast_nullable_to_non_nullable
              as String,
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      embarquementAt: null == embarquementAt
          ? _value.embarquementAt
          : embarquementAt // ignore: cast_nullable_to_non_nullable
              as DateTime,
      controleurId: null == controleurId
          ? _value.controleurId
          : controleurId // ignore: cast_nullable_to_non_nullable
              as String,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$EmbarquementSyncRequestImpl implements _EmbarquementSyncRequest {
  const _$EmbarquementSyncRequestImpl(
      {required this.billetId,
      required this.departId,
      required this.embarquementAt,
      required this.controleurId});

  factory _$EmbarquementSyncRequestImpl.fromJson(Map<String, dynamic> json) =>
      _$$EmbarquementSyncRequestImplFromJson(json);

  @override
  final String billetId;
  @override
  final String departId;
  @override
  final DateTime embarquementAt;
  @override
  final String controleurId;

  @override
  String toString() {
    return 'EmbarquementSyncRequest(billetId: $billetId, departId: $departId, embarquementAt: $embarquementAt, controleurId: $controleurId)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$EmbarquementSyncRequestImpl &&
            (identical(other.billetId, billetId) ||
                other.billetId == billetId) &&
            (identical(other.departId, departId) ||
                other.departId == departId) &&
            (identical(other.embarquementAt, embarquementAt) ||
                other.embarquementAt == embarquementAt) &&
            (identical(other.controleurId, controleurId) ||
                other.controleurId == controleurId));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(
      runtimeType, billetId, departId, embarquementAt, controleurId);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$EmbarquementSyncRequestImplCopyWith<_$EmbarquementSyncRequestImpl>
      get copyWith => __$$EmbarquementSyncRequestImplCopyWithImpl<
          _$EmbarquementSyncRequestImpl>(this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$EmbarquementSyncRequestImplToJson(
      this,
    );
  }
}

abstract class _EmbarquementSyncRequest implements EmbarquementSyncRequest {
  const factory _EmbarquementSyncRequest(
      {required final String billetId,
      required final String departId,
      required final DateTime embarquementAt,
      required final String controleurId}) = _$EmbarquementSyncRequestImpl;

  factory _EmbarquementSyncRequest.fromJson(Map<String, dynamic> json) =
      _$EmbarquementSyncRequestImpl.fromJson;

  @override
  String get billetId;
  @override
  String get departId;
  @override
  DateTime get embarquementAt;
  @override
  String get controleurId;
  @override
  @JsonKey(ignore: true)
  _$$EmbarquementSyncRequestImplCopyWith<_$EmbarquementSyncRequestImpl>
      get copyWith => throw _privateConstructorUsedError;
}

PositionSyncRequest _$PositionSyncRequestFromJson(Map<String, dynamic> json) {
  return _PositionSyncRequest.fromJson(json);
}

/// @nodoc
mixin _$PositionSyncRequest {
  String get departId => throw _privateConstructorUsedError;
  double get latitude => throw _privateConstructorUsedError;
  double get longitude => throw _privateConstructorUsedError;
  double get vitesse => throw _privateConstructorUsedError;
  double get cap => throw _privateConstructorUsedError;
  DateTime get timestamp => throw _privateConstructorUsedError;
  String get chauffeurId => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $PositionSyncRequestCopyWith<PositionSyncRequest> get copyWith =>
      throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $PositionSyncRequestCopyWith<$Res> {
  factory $PositionSyncRequestCopyWith(
          PositionSyncRequest value, $Res Function(PositionSyncRequest) then) =
      _$PositionSyncRequestCopyWithImpl<$Res, PositionSyncRequest>;
  @useResult
  $Res call(
      {String departId,
      double latitude,
      double longitude,
      double vitesse,
      double cap,
      DateTime timestamp,
      String chauffeurId});
}

/// @nodoc
class _$PositionSyncRequestCopyWithImpl<$Res, $Val extends PositionSyncRequest>
    implements $PositionSyncRequestCopyWith<$Res> {
  _$PositionSyncRequestCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? departId = null,
    Object? latitude = null,
    Object? longitude = null,
    Object? vitesse = null,
    Object? cap = null,
    Object? timestamp = null,
    Object? chauffeurId = null,
  }) {
    return _then(_value.copyWith(
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      latitude: null == latitude
          ? _value.latitude
          : latitude // ignore: cast_nullable_to_non_nullable
              as double,
      longitude: null == longitude
          ? _value.longitude
          : longitude // ignore: cast_nullable_to_non_nullable
              as double,
      vitesse: null == vitesse
          ? _value.vitesse
          : vitesse // ignore: cast_nullable_to_non_nullable
              as double,
      cap: null == cap
          ? _value.cap
          : cap // ignore: cast_nullable_to_non_nullable
              as double,
      timestamp: null == timestamp
          ? _value.timestamp
          : timestamp // ignore: cast_nullable_to_non_nullable
              as DateTime,
      chauffeurId: null == chauffeurId
          ? _value.chauffeurId
          : chauffeurId // ignore: cast_nullable_to_non_nullable
              as String,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$PositionSyncRequestImplCopyWith<$Res>
    implements $PositionSyncRequestCopyWith<$Res> {
  factory _$$PositionSyncRequestImplCopyWith(_$PositionSyncRequestImpl value,
          $Res Function(_$PositionSyncRequestImpl) then) =
      __$$PositionSyncRequestImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {String departId,
      double latitude,
      double longitude,
      double vitesse,
      double cap,
      DateTime timestamp,
      String chauffeurId});
}

/// @nodoc
class __$$PositionSyncRequestImplCopyWithImpl<$Res>
    extends _$PositionSyncRequestCopyWithImpl<$Res, _$PositionSyncRequestImpl>
    implements _$$PositionSyncRequestImplCopyWith<$Res> {
  __$$PositionSyncRequestImplCopyWithImpl(_$PositionSyncRequestImpl _value,
      $Res Function(_$PositionSyncRequestImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? departId = null,
    Object? latitude = null,
    Object? longitude = null,
    Object? vitesse = null,
    Object? cap = null,
    Object? timestamp = null,
    Object? chauffeurId = null,
  }) {
    return _then(_$PositionSyncRequestImpl(
      departId: null == departId
          ? _value.departId
          : departId // ignore: cast_nullable_to_non_nullable
              as String,
      latitude: null == latitude
          ? _value.latitude
          : latitude // ignore: cast_nullable_to_non_nullable
              as double,
      longitude: null == longitude
          ? _value.longitude
          : longitude // ignore: cast_nullable_to_non_nullable
              as double,
      vitesse: null == vitesse
          ? _value.vitesse
          : vitesse // ignore: cast_nullable_to_non_nullable
              as double,
      cap: null == cap
          ? _value.cap
          : cap // ignore: cast_nullable_to_non_nullable
              as double,
      timestamp: null == timestamp
          ? _value.timestamp
          : timestamp // ignore: cast_nullable_to_non_nullable
              as DateTime,
      chauffeurId: null == chauffeurId
          ? _value.chauffeurId
          : chauffeurId // ignore: cast_nullable_to_non_nullable
              as String,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$PositionSyncRequestImpl implements _PositionSyncRequest {
  const _$PositionSyncRequestImpl(
      {required this.departId,
      required this.latitude,
      required this.longitude,
      required this.vitesse,
      required this.cap,
      required this.timestamp,
      required this.chauffeurId});

  factory _$PositionSyncRequestImpl.fromJson(Map<String, dynamic> json) =>
      _$$PositionSyncRequestImplFromJson(json);

  @override
  final String departId;
  @override
  final double latitude;
  @override
  final double longitude;
  @override
  final double vitesse;
  @override
  final double cap;
  @override
  final DateTime timestamp;
  @override
  final String chauffeurId;

  @override
  String toString() {
    return 'PositionSyncRequest(departId: $departId, latitude: $latitude, longitude: $longitude, vitesse: $vitesse, cap: $cap, timestamp: $timestamp, chauffeurId: $chauffeurId)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$PositionSyncRequestImpl &&
            (identical(other.departId, departId) ||
                other.departId == departId) &&
            (identical(other.latitude, latitude) ||
                other.latitude == latitude) &&
            (identical(other.longitude, longitude) ||
                other.longitude == longitude) &&
            (identical(other.vitesse, vitesse) || other.vitesse == vitesse) &&
            (identical(other.cap, cap) || other.cap == cap) &&
            (identical(other.timestamp, timestamp) ||
                other.timestamp == timestamp) &&
            (identical(other.chauffeurId, chauffeurId) ||
                other.chauffeurId == chauffeurId));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(runtimeType, departId, latitude, longitude,
      vitesse, cap, timestamp, chauffeurId);

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$PositionSyncRequestImplCopyWith<_$PositionSyncRequestImpl> get copyWith =>
      __$$PositionSyncRequestImplCopyWithImpl<_$PositionSyncRequestImpl>(
          this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$PositionSyncRequestImplToJson(
      this,
    );
  }
}

abstract class _PositionSyncRequest implements PositionSyncRequest {
  const factory _PositionSyncRequest(
      {required final String departId,
      required final double latitude,
      required final double longitude,
      required final double vitesse,
      required final double cap,
      required final DateTime timestamp,
      required final String chauffeurId}) = _$PositionSyncRequestImpl;

  factory _PositionSyncRequest.fromJson(Map<String, dynamic> json) =
      _$PositionSyncRequestImpl.fromJson;

  @override
  String get departId;
  @override
  double get latitude;
  @override
  double get longitude;
  @override
  double get vitesse;
  @override
  double get cap;
  @override
  DateTime get timestamp;
  @override
  String get chauffeurId;
  @override
  @JsonKey(ignore: true)
  _$$PositionSyncRequestImplCopyWith<_$PositionSyncRequestImpl> get copyWith =>
      throw _privateConstructorUsedError;
}

SyncResponse _$SyncResponseFromJson(Map<String, dynamic> json) {
  return _SyncResponse.fromJson(json);
}

/// @nodoc
mixin _$SyncResponse {
  bool get success => throw _privateConstructorUsedError;
  int get syncedCount => throw _privateConstructorUsedError;
  int get failedCount => throw _privateConstructorUsedError;
  List<String>? get errors => throw _privateConstructorUsedError;

  Map<String, dynamic> toJson() => throw _privateConstructorUsedError;
  @JsonKey(ignore: true)
  $SyncResponseCopyWith<SyncResponse> get copyWith =>
      throw _privateConstructorUsedError;
}

/// @nodoc
abstract class $SyncResponseCopyWith<$Res> {
  factory $SyncResponseCopyWith(
          SyncResponse value, $Res Function(SyncResponse) then) =
      _$SyncResponseCopyWithImpl<$Res, SyncResponse>;
  @useResult
  $Res call(
      {bool success, int syncedCount, int failedCount, List<String>? errors});
}

/// @nodoc
class _$SyncResponseCopyWithImpl<$Res, $Val extends SyncResponse>
    implements $SyncResponseCopyWith<$Res> {
  _$SyncResponseCopyWithImpl(this._value, this._then);

  // ignore: unused_field
  final $Val _value;
  // ignore: unused_field
  final $Res Function($Val) _then;

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? success = null,
    Object? syncedCount = null,
    Object? failedCount = null,
    Object? errors = freezed,
  }) {
    return _then(_value.copyWith(
      success: null == success
          ? _value.success
          : success // ignore: cast_nullable_to_non_nullable
              as bool,
      syncedCount: null == syncedCount
          ? _value.syncedCount
          : syncedCount // ignore: cast_nullable_to_non_nullable
              as int,
      failedCount: null == failedCount
          ? _value.failedCount
          : failedCount // ignore: cast_nullable_to_non_nullable
              as int,
      errors: freezed == errors
          ? _value.errors
          : errors // ignore: cast_nullable_to_non_nullable
              as List<String>?,
    ) as $Val);
  }
}

/// @nodoc
abstract class _$$SyncResponseImplCopyWith<$Res>
    implements $SyncResponseCopyWith<$Res> {
  factory _$$SyncResponseImplCopyWith(
          _$SyncResponseImpl value, $Res Function(_$SyncResponseImpl) then) =
      __$$SyncResponseImplCopyWithImpl<$Res>;
  @override
  @useResult
  $Res call(
      {bool success, int syncedCount, int failedCount, List<String>? errors});
}

/// @nodoc
class __$$SyncResponseImplCopyWithImpl<$Res>
    extends _$SyncResponseCopyWithImpl<$Res, _$SyncResponseImpl>
    implements _$$SyncResponseImplCopyWith<$Res> {
  __$$SyncResponseImplCopyWithImpl(
      _$SyncResponseImpl _value, $Res Function(_$SyncResponseImpl) _then)
      : super(_value, _then);

  @pragma('vm:prefer-inline')
  @override
  $Res call({
    Object? success = null,
    Object? syncedCount = null,
    Object? failedCount = null,
    Object? errors = freezed,
  }) {
    return _then(_$SyncResponseImpl(
      success: null == success
          ? _value.success
          : success // ignore: cast_nullable_to_non_nullable
              as bool,
      syncedCount: null == syncedCount
          ? _value.syncedCount
          : syncedCount // ignore: cast_nullable_to_non_nullable
              as int,
      failedCount: null == failedCount
          ? _value.failedCount
          : failedCount // ignore: cast_nullable_to_non_nullable
              as int,
      errors: freezed == errors
          ? _value._errors
          : errors // ignore: cast_nullable_to_non_nullable
              as List<String>?,
    ));
  }
}

/// @nodoc
@JsonSerializable()
class _$SyncResponseImpl implements _SyncResponse {
  const _$SyncResponseImpl(
      {required this.success,
      required this.syncedCount,
      required this.failedCount,
      final List<String>? errors})
      : _errors = errors;

  factory _$SyncResponseImpl.fromJson(Map<String, dynamic> json) =>
      _$$SyncResponseImplFromJson(json);

  @override
  final bool success;
  @override
  final int syncedCount;
  @override
  final int failedCount;
  final List<String>? _errors;
  @override
  List<String>? get errors {
    final value = _errors;
    if (value == null) return null;
    if (_errors is EqualUnmodifiableListView) return _errors;
    // ignore: implicit_dynamic_type
    return EqualUnmodifiableListView(value);
  }

  @override
  String toString() {
    return 'SyncResponse(success: $success, syncedCount: $syncedCount, failedCount: $failedCount, errors: $errors)';
  }

  @override
  bool operator ==(Object other) {
    return identical(this, other) ||
        (other.runtimeType == runtimeType &&
            other is _$SyncResponseImpl &&
            (identical(other.success, success) || other.success == success) &&
            (identical(other.syncedCount, syncedCount) ||
                other.syncedCount == syncedCount) &&
            (identical(other.failedCount, failedCount) ||
                other.failedCount == failedCount) &&
            const DeepCollectionEquality().equals(other._errors, _errors));
  }

  @JsonKey(ignore: true)
  @override
  int get hashCode => Object.hash(runtimeType, success, syncedCount,
      failedCount, const DeepCollectionEquality().hash(_errors));

  @JsonKey(ignore: true)
  @override
  @pragma('vm:prefer-inline')
  _$$SyncResponseImplCopyWith<_$SyncResponseImpl> get copyWith =>
      __$$SyncResponseImplCopyWithImpl<_$SyncResponseImpl>(this, _$identity);

  @override
  Map<String, dynamic> toJson() {
    return _$$SyncResponseImplToJson(
      this,
    );
  }
}

abstract class _SyncResponse implements SyncResponse {
  const factory _SyncResponse(
      {required final bool success,
      required final int syncedCount,
      required final int failedCount,
      final List<String>? errors}) = _$SyncResponseImpl;

  factory _SyncResponse.fromJson(Map<String, dynamic> json) =
      _$SyncResponseImpl.fromJson;

  @override
  bool get success;
  @override
  int get syncedCount;
  @override
  int get failedCount;
  @override
  List<String>? get errors;
  @override
  @JsonKey(ignore: true)
  _$$SyncResponseImplCopyWith<_$SyncResponseImpl> get copyWith =>
      throw _privateConstructorUsedError;
}
