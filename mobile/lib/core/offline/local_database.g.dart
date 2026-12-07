// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'local_database.dart';

// ignore_for_file: type=lint
class $BilletsLocauxTable extends BilletsLocaux
    with TableInfo<$BilletsLocauxTable, BilletsLocauxData> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $BilletsLocauxTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<int> id = GeneratedColumn<int>(
      'id', aliasedName, false,
      hasAutoIncrement: true,
      type: DriftSqlType.int,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('PRIMARY KEY AUTOINCREMENT'));
  static const VerificationMeta _billetIdMeta =
      const VerificationMeta('billetId');
  @override
  late final GeneratedColumn<String> billetId = GeneratedColumn<String>(
      'billet_id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _departIdMeta =
      const VerificationMeta('departId');
  @override
  late final GeneratedColumn<String> departId = GeneratedColumn<String>(
      'depart_id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _qrCodeMeta = const VerificationMeta('qrCode');
  @override
  late final GeneratedColumn<String> qrCode = GeneratedColumn<String>(
      'qr_code', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _qrSignatureMeta =
      const VerificationMeta('qrSignature');
  @override
  late final GeneratedColumn<String> qrSignature = GeneratedColumn<String>(
      'qr_signature', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _passagerNomMeta =
      const VerificationMeta('passagerNom');
  @override
  late final GeneratedColumn<String> passagerNom = GeneratedColumn<String>(
      'passager_nom', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _passagerPrenomMeta =
      const VerificationMeta('passagerPrenom');
  @override
  late final GeneratedColumn<String> passagerPrenom = GeneratedColumn<String>(
      'passager_prenom', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _passagerCniMeta =
      const VerificationMeta('passagerCni');
  @override
  late final GeneratedColumn<String> passagerCni = GeneratedColumn<String>(
      'passager_cni', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _siegeNumeroMeta =
      const VerificationMeta('siegeNumero');
  @override
  late final GeneratedColumn<int> siegeNumero = GeneratedColumn<int>(
      'siege_numero', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  static const VerificationMeta _statutMeta = const VerificationMeta('statut');
  @override
  late final GeneratedColumn<String> statut = GeneratedColumn<String>(
      'statut', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _dateEmissionMeta =
      const VerificationMeta('dateEmission');
  @override
  late final GeneratedColumn<DateTime> dateEmission = GeneratedColumn<DateTime>(
      'date_emission', aliasedName, false,
      type: DriftSqlType.dateTime, requiredDuringInsert: true);
  static const VerificationMeta _dateEmbarquementMeta =
      const VerificationMeta('dateEmbarquement');
  @override
  late final GeneratedColumn<DateTime> dateEmbarquement =
      GeneratedColumn<DateTime>('date_embarquement', aliasedName, true,
          type: DriftSqlType.dateTime, requiredDuringInsert: false);
  static const VerificationMeta _syncedMeta = const VerificationMeta('synced');
  @override
  late final GeneratedColumn<bool> synced = GeneratedColumn<bool>(
      'synced', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('CHECK ("synced" IN (0, 1))'),
      defaultValue: Constant(false));
  static const VerificationMeta _createdAtMeta =
      const VerificationMeta('createdAt');
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
      'created_at', aliasedName, false,
      type: DriftSqlType.dateTime,
      requiredDuringInsert: false,
      defaultValue: currentDateAndTime);
  static const VerificationMeta _updatedAtMeta =
      const VerificationMeta('updatedAt');
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
      'updated_at', aliasedName, false,
      type: DriftSqlType.dateTime,
      requiredDuringInsert: false,
      defaultValue: currentDateAndTime);
  @override
  List<GeneratedColumn> get $columns => [
        id,
        billetId,
        departId,
        qrCode,
        qrSignature,
        passagerNom,
        passagerPrenom,
        passagerCni,
        siegeNumero,
        statut,
        dateEmission,
        dateEmbarquement,
        synced,
        createdAt,
        updatedAt
      ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'billets_locaux';
  @override
  VerificationContext validateIntegrity(Insertable<BilletsLocauxData> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    }
    if (data.containsKey('billet_id')) {
      context.handle(_billetIdMeta,
          billetId.isAcceptableOrUnknown(data['billet_id']!, _billetIdMeta));
    } else if (isInserting) {
      context.missing(_billetIdMeta);
    }
    if (data.containsKey('depart_id')) {
      context.handle(_departIdMeta,
          departId.isAcceptableOrUnknown(data['depart_id']!, _departIdMeta));
    } else if (isInserting) {
      context.missing(_departIdMeta);
    }
    if (data.containsKey('qr_code')) {
      context.handle(_qrCodeMeta,
          qrCode.isAcceptableOrUnknown(data['qr_code']!, _qrCodeMeta));
    } else if (isInserting) {
      context.missing(_qrCodeMeta);
    }
    if (data.containsKey('qr_signature')) {
      context.handle(
          _qrSignatureMeta,
          qrSignature.isAcceptableOrUnknown(
              data['qr_signature']!, _qrSignatureMeta));
    } else if (isInserting) {
      context.missing(_qrSignatureMeta);
    }
    if (data.containsKey('passager_nom')) {
      context.handle(
          _passagerNomMeta,
          passagerNom.isAcceptableOrUnknown(
              data['passager_nom']!, _passagerNomMeta));
    } else if (isInserting) {
      context.missing(_passagerNomMeta);
    }
    if (data.containsKey('passager_prenom')) {
      context.handle(
          _passagerPrenomMeta,
          passagerPrenom.isAcceptableOrUnknown(
              data['passager_prenom']!, _passagerPrenomMeta));
    } else if (isInserting) {
      context.missing(_passagerPrenomMeta);
    }
    if (data.containsKey('passager_cni')) {
      context.handle(
          _passagerCniMeta,
          passagerCni.isAcceptableOrUnknown(
              data['passager_cni']!, _passagerCniMeta));
    } else if (isInserting) {
      context.missing(_passagerCniMeta);
    }
    if (data.containsKey('siege_numero')) {
      context.handle(
          _siegeNumeroMeta,
          siegeNumero.isAcceptableOrUnknown(
              data['siege_numero']!, _siegeNumeroMeta));
    } else if (isInserting) {
      context.missing(_siegeNumeroMeta);
    }
    if (data.containsKey('statut')) {
      context.handle(_statutMeta,
          statut.isAcceptableOrUnknown(data['statut']!, _statutMeta));
    } else if (isInserting) {
      context.missing(_statutMeta);
    }
    if (data.containsKey('date_emission')) {
      context.handle(
          _dateEmissionMeta,
          dateEmission.isAcceptableOrUnknown(
              data['date_emission']!, _dateEmissionMeta));
    } else if (isInserting) {
      context.missing(_dateEmissionMeta);
    }
    if (data.containsKey('date_embarquement')) {
      context.handle(
          _dateEmbarquementMeta,
          dateEmbarquement.isAcceptableOrUnknown(
              data['date_embarquement']!, _dateEmbarquementMeta));
    }
    if (data.containsKey('synced')) {
      context.handle(_syncedMeta,
          synced.isAcceptableOrUnknown(data['synced']!, _syncedMeta));
    }
    if (data.containsKey('created_at')) {
      context.handle(_createdAtMeta,
          createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta));
    }
    if (data.containsKey('updated_at')) {
      context.handle(_updatedAtMeta,
          updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta));
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  BilletsLocauxData map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return BilletsLocauxData(
      id: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}id'])!,
      billetId: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}billet_id'])!,
      departId: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}depart_id'])!,
      qrCode: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}qr_code'])!,
      qrSignature: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}qr_signature'])!,
      passagerNom: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}passager_nom'])!,
      passagerPrenom: attachedDatabase.typeMapping.read(
          DriftSqlType.string, data['${effectivePrefix}passager_prenom'])!,
      passagerCni: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}passager_cni'])!,
      siegeNumero: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}siege_numero'])!,
      statut: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}statut'])!,
      dateEmission: attachedDatabase.typeMapping.read(
          DriftSqlType.dateTime, data['${effectivePrefix}date_emission'])!,
      dateEmbarquement: attachedDatabase.typeMapping.read(
          DriftSqlType.dateTime, data['${effectivePrefix}date_embarquement']),
      synced: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}synced'])!,
      createdAt: attachedDatabase.typeMapping
          .read(DriftSqlType.dateTime, data['${effectivePrefix}created_at'])!,
      updatedAt: attachedDatabase.typeMapping
          .read(DriftSqlType.dateTime, data['${effectivePrefix}updated_at'])!,
    );
  }

  @override
  $BilletsLocauxTable createAlias(String alias) {
    return $BilletsLocauxTable(attachedDatabase, alias);
  }
}

class BilletsLocauxData extends DataClass
    implements Insertable<BilletsLocauxData> {
  final int id;
  final String billetId;
  final String departId;
  final String qrCode;
  final String qrSignature;
  final String passagerNom;
  final String passagerPrenom;
  final String passagerCni;
  final int siegeNumero;
  final String statut;
  final DateTime dateEmission;
  final DateTime? dateEmbarquement;
  final bool synced;
  final DateTime createdAt;
  final DateTime updatedAt;
  const BilletsLocauxData(
      {required this.id,
      required this.billetId,
      required this.departId,
      required this.qrCode,
      required this.qrSignature,
      required this.passagerNom,
      required this.passagerPrenom,
      required this.passagerCni,
      required this.siegeNumero,
      required this.statut,
      required this.dateEmission,
      this.dateEmbarquement,
      required this.synced,
      required this.createdAt,
      required this.updatedAt});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<int>(id);
    map['billet_id'] = Variable<String>(billetId);
    map['depart_id'] = Variable<String>(departId);
    map['qr_code'] = Variable<String>(qrCode);
    map['qr_signature'] = Variable<String>(qrSignature);
    map['passager_nom'] = Variable<String>(passagerNom);
    map['passager_prenom'] = Variable<String>(passagerPrenom);
    map['passager_cni'] = Variable<String>(passagerCni);
    map['siege_numero'] = Variable<int>(siegeNumero);
    map['statut'] = Variable<String>(statut);
    map['date_emission'] = Variable<DateTime>(dateEmission);
    if (!nullToAbsent || dateEmbarquement != null) {
      map['date_embarquement'] = Variable<DateTime>(dateEmbarquement);
    }
    map['synced'] = Variable<bool>(synced);
    map['created_at'] = Variable<DateTime>(createdAt);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    return map;
  }

  BilletsLocauxCompanion toCompanion(bool nullToAbsent) {
    return BilletsLocauxCompanion(
      id: Value(id),
      billetId: Value(billetId),
      departId: Value(departId),
      qrCode: Value(qrCode),
      qrSignature: Value(qrSignature),
      passagerNom: Value(passagerNom),
      passagerPrenom: Value(passagerPrenom),
      passagerCni: Value(passagerCni),
      siegeNumero: Value(siegeNumero),
      statut: Value(statut),
      dateEmission: Value(dateEmission),
      dateEmbarquement: dateEmbarquement == null && nullToAbsent
          ? const Value.absent()
          : Value(dateEmbarquement),
      synced: Value(synced),
      createdAt: Value(createdAt),
      updatedAt: Value(updatedAt),
    );
  }

  factory BilletsLocauxData.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return BilletsLocauxData(
      id: serializer.fromJson<int>(json['id']),
      billetId: serializer.fromJson<String>(json['billetId']),
      departId: serializer.fromJson<String>(json['departId']),
      qrCode: serializer.fromJson<String>(json['qrCode']),
      qrSignature: serializer.fromJson<String>(json['qrSignature']),
      passagerNom: serializer.fromJson<String>(json['passagerNom']),
      passagerPrenom: serializer.fromJson<String>(json['passagerPrenom']),
      passagerCni: serializer.fromJson<String>(json['passagerCni']),
      siegeNumero: serializer.fromJson<int>(json['siegeNumero']),
      statut: serializer.fromJson<String>(json['statut']),
      dateEmission: serializer.fromJson<DateTime>(json['dateEmission']),
      dateEmbarquement:
          serializer.fromJson<DateTime?>(json['dateEmbarquement']),
      synced: serializer.fromJson<bool>(json['synced']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<int>(id),
      'billetId': serializer.toJson<String>(billetId),
      'departId': serializer.toJson<String>(departId),
      'qrCode': serializer.toJson<String>(qrCode),
      'qrSignature': serializer.toJson<String>(qrSignature),
      'passagerNom': serializer.toJson<String>(passagerNom),
      'passagerPrenom': serializer.toJson<String>(passagerPrenom),
      'passagerCni': serializer.toJson<String>(passagerCni),
      'siegeNumero': serializer.toJson<int>(siegeNumero),
      'statut': serializer.toJson<String>(statut),
      'dateEmission': serializer.toJson<DateTime>(dateEmission),
      'dateEmbarquement': serializer.toJson<DateTime?>(dateEmbarquement),
      'synced': serializer.toJson<bool>(synced),
      'createdAt': serializer.toJson<DateTime>(createdAt),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
    };
  }

  BilletsLocauxData copyWith(
          {int? id,
          String? billetId,
          String? departId,
          String? qrCode,
          String? qrSignature,
          String? passagerNom,
          String? passagerPrenom,
          String? passagerCni,
          int? siegeNumero,
          String? statut,
          DateTime? dateEmission,
          Value<DateTime?> dateEmbarquement = const Value.absent(),
          bool? synced,
          DateTime? createdAt,
          DateTime? updatedAt}) =>
      BilletsLocauxData(
        id: id ?? this.id,
        billetId: billetId ?? this.billetId,
        departId: departId ?? this.departId,
        qrCode: qrCode ?? this.qrCode,
        qrSignature: qrSignature ?? this.qrSignature,
        passagerNom: passagerNom ?? this.passagerNom,
        passagerPrenom: passagerPrenom ?? this.passagerPrenom,
        passagerCni: passagerCni ?? this.passagerCni,
        siegeNumero: siegeNumero ?? this.siegeNumero,
        statut: statut ?? this.statut,
        dateEmission: dateEmission ?? this.dateEmission,
        dateEmbarquement: dateEmbarquement.present
            ? dateEmbarquement.value
            : this.dateEmbarquement,
        synced: synced ?? this.synced,
        createdAt: createdAt ?? this.createdAt,
        updatedAt: updatedAt ?? this.updatedAt,
      );
  BilletsLocauxData copyWithCompanion(BilletsLocauxCompanion data) {
    return BilletsLocauxData(
      id: data.id.present ? data.id.value : this.id,
      billetId: data.billetId.present ? data.billetId.value : this.billetId,
      departId: data.departId.present ? data.departId.value : this.departId,
      qrCode: data.qrCode.present ? data.qrCode.value : this.qrCode,
      qrSignature:
          data.qrSignature.present ? data.qrSignature.value : this.qrSignature,
      passagerNom:
          data.passagerNom.present ? data.passagerNom.value : this.passagerNom,
      passagerPrenom: data.passagerPrenom.present
          ? data.passagerPrenom.value
          : this.passagerPrenom,
      passagerCni:
          data.passagerCni.present ? data.passagerCni.value : this.passagerCni,
      siegeNumero:
          data.siegeNumero.present ? data.siegeNumero.value : this.siegeNumero,
      statut: data.statut.present ? data.statut.value : this.statut,
      dateEmission: data.dateEmission.present
          ? data.dateEmission.value
          : this.dateEmission,
      dateEmbarquement: data.dateEmbarquement.present
          ? data.dateEmbarquement.value
          : this.dateEmbarquement,
      synced: data.synced.present ? data.synced.value : this.synced,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('BilletsLocauxData(')
          ..write('id: $id, ')
          ..write('billetId: $billetId, ')
          ..write('departId: $departId, ')
          ..write('qrCode: $qrCode, ')
          ..write('qrSignature: $qrSignature, ')
          ..write('passagerNom: $passagerNom, ')
          ..write('passagerPrenom: $passagerPrenom, ')
          ..write('passagerCni: $passagerCni, ')
          ..write('siegeNumero: $siegeNumero, ')
          ..write('statut: $statut, ')
          ..write('dateEmission: $dateEmission, ')
          ..write('dateEmbarquement: $dateEmbarquement, ')
          ..write('synced: $synced, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(
      id,
      billetId,
      departId,
      qrCode,
      qrSignature,
      passagerNom,
      passagerPrenom,
      passagerCni,
      siegeNumero,
      statut,
      dateEmission,
      dateEmbarquement,
      synced,
      createdAt,
      updatedAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is BilletsLocauxData &&
          other.id == this.id &&
          other.billetId == this.billetId &&
          other.departId == this.departId &&
          other.qrCode == this.qrCode &&
          other.qrSignature == this.qrSignature &&
          other.passagerNom == this.passagerNom &&
          other.passagerPrenom == this.passagerPrenom &&
          other.passagerCni == this.passagerCni &&
          other.siegeNumero == this.siegeNumero &&
          other.statut == this.statut &&
          other.dateEmission == this.dateEmission &&
          other.dateEmbarquement == this.dateEmbarquement &&
          other.synced == this.synced &&
          other.createdAt == this.createdAt &&
          other.updatedAt == this.updatedAt);
}

class BilletsLocauxCompanion extends UpdateCompanion<BilletsLocauxData> {
  final Value<int> id;
  final Value<String> billetId;
  final Value<String> departId;
  final Value<String> qrCode;
  final Value<String> qrSignature;
  final Value<String> passagerNom;
  final Value<String> passagerPrenom;
  final Value<String> passagerCni;
  final Value<int> siegeNumero;
  final Value<String> statut;
  final Value<DateTime> dateEmission;
  final Value<DateTime?> dateEmbarquement;
  final Value<bool> synced;
  final Value<DateTime> createdAt;
  final Value<DateTime> updatedAt;
  const BilletsLocauxCompanion({
    this.id = const Value.absent(),
    this.billetId = const Value.absent(),
    this.departId = const Value.absent(),
    this.qrCode = const Value.absent(),
    this.qrSignature = const Value.absent(),
    this.passagerNom = const Value.absent(),
    this.passagerPrenom = const Value.absent(),
    this.passagerCni = const Value.absent(),
    this.siegeNumero = const Value.absent(),
    this.statut = const Value.absent(),
    this.dateEmission = const Value.absent(),
    this.dateEmbarquement = const Value.absent(),
    this.synced = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
  });
  BilletsLocauxCompanion.insert({
    this.id = const Value.absent(),
    required String billetId,
    required String departId,
    required String qrCode,
    required String qrSignature,
    required String passagerNom,
    required String passagerPrenom,
    required String passagerCni,
    required int siegeNumero,
    required String statut,
    required DateTime dateEmission,
    this.dateEmbarquement = const Value.absent(),
    this.synced = const Value.absent(),
    this.createdAt = const Value.absent(),
    this.updatedAt = const Value.absent(),
  })  : billetId = Value(billetId),
        departId = Value(departId),
        qrCode = Value(qrCode),
        qrSignature = Value(qrSignature),
        passagerNom = Value(passagerNom),
        passagerPrenom = Value(passagerPrenom),
        passagerCni = Value(passagerCni),
        siegeNumero = Value(siegeNumero),
        statut = Value(statut),
        dateEmission = Value(dateEmission);
  static Insertable<BilletsLocauxData> custom({
    Expression<int>? id,
    Expression<String>? billetId,
    Expression<String>? departId,
    Expression<String>? qrCode,
    Expression<String>? qrSignature,
    Expression<String>? passagerNom,
    Expression<String>? passagerPrenom,
    Expression<String>? passagerCni,
    Expression<int>? siegeNumero,
    Expression<String>? statut,
    Expression<DateTime>? dateEmission,
    Expression<DateTime>? dateEmbarquement,
    Expression<bool>? synced,
    Expression<DateTime>? createdAt,
    Expression<DateTime>? updatedAt,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (billetId != null) 'billet_id': billetId,
      if (departId != null) 'depart_id': departId,
      if (qrCode != null) 'qr_code': qrCode,
      if (qrSignature != null) 'qr_signature': qrSignature,
      if (passagerNom != null) 'passager_nom': passagerNom,
      if (passagerPrenom != null) 'passager_prenom': passagerPrenom,
      if (passagerCni != null) 'passager_cni': passagerCni,
      if (siegeNumero != null) 'siege_numero': siegeNumero,
      if (statut != null) 'statut': statut,
      if (dateEmission != null) 'date_emission': dateEmission,
      if (dateEmbarquement != null) 'date_embarquement': dateEmbarquement,
      if (synced != null) 'synced': synced,
      if (createdAt != null) 'created_at': createdAt,
      if (updatedAt != null) 'updated_at': updatedAt,
    });
  }

  BilletsLocauxCompanion copyWith(
      {Value<int>? id,
      Value<String>? billetId,
      Value<String>? departId,
      Value<String>? qrCode,
      Value<String>? qrSignature,
      Value<String>? passagerNom,
      Value<String>? passagerPrenom,
      Value<String>? passagerCni,
      Value<int>? siegeNumero,
      Value<String>? statut,
      Value<DateTime>? dateEmission,
      Value<DateTime?>? dateEmbarquement,
      Value<bool>? synced,
      Value<DateTime>? createdAt,
      Value<DateTime>? updatedAt}) {
    return BilletsLocauxCompanion(
      id: id ?? this.id,
      billetId: billetId ?? this.billetId,
      departId: departId ?? this.departId,
      qrCode: qrCode ?? this.qrCode,
      qrSignature: qrSignature ?? this.qrSignature,
      passagerNom: passagerNom ?? this.passagerNom,
      passagerPrenom: passagerPrenom ?? this.passagerPrenom,
      passagerCni: passagerCni ?? this.passagerCni,
      siegeNumero: siegeNumero ?? this.siegeNumero,
      statut: statut ?? this.statut,
      dateEmission: dateEmission ?? this.dateEmission,
      dateEmbarquement: dateEmbarquement ?? this.dateEmbarquement,
      synced: synced ?? this.synced,
      createdAt: createdAt ?? this.createdAt,
      updatedAt: updatedAt ?? this.updatedAt,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<int>(id.value);
    }
    if (billetId.present) {
      map['billet_id'] = Variable<String>(billetId.value);
    }
    if (departId.present) {
      map['depart_id'] = Variable<String>(departId.value);
    }
    if (qrCode.present) {
      map['qr_code'] = Variable<String>(qrCode.value);
    }
    if (qrSignature.present) {
      map['qr_signature'] = Variable<String>(qrSignature.value);
    }
    if (passagerNom.present) {
      map['passager_nom'] = Variable<String>(passagerNom.value);
    }
    if (passagerPrenom.present) {
      map['passager_prenom'] = Variable<String>(passagerPrenom.value);
    }
    if (passagerCni.present) {
      map['passager_cni'] = Variable<String>(passagerCni.value);
    }
    if (siegeNumero.present) {
      map['siege_numero'] = Variable<int>(siegeNumero.value);
    }
    if (statut.present) {
      map['statut'] = Variable<String>(statut.value);
    }
    if (dateEmission.present) {
      map['date_emission'] = Variable<DateTime>(dateEmission.value);
    }
    if (dateEmbarquement.present) {
      map['date_embarquement'] = Variable<DateTime>(dateEmbarquement.value);
    }
    if (synced.present) {
      map['synced'] = Variable<bool>(synced.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('BilletsLocauxCompanion(')
          ..write('id: $id, ')
          ..write('billetId: $billetId, ')
          ..write('departId: $departId, ')
          ..write('qrCode: $qrCode, ')
          ..write('qrSignature: $qrSignature, ')
          ..write('passagerNom: $passagerNom, ')
          ..write('passagerPrenom: $passagerPrenom, ')
          ..write('passagerCni: $passagerCni, ')
          ..write('siegeNumero: $siegeNumero, ')
          ..write('statut: $statut, ')
          ..write('dateEmission: $dateEmission, ')
          ..write('dateEmbarquement: $dateEmbarquement, ')
          ..write('synced: $synced, ')
          ..write('createdAt: $createdAt, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }
}

class $ScansLocauxTable extends ScansLocaux
    with TableInfo<$ScansLocauxTable, ScansLocauxData> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $ScansLocauxTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<int> id = GeneratedColumn<int>(
      'id', aliasedName, false,
      hasAutoIncrement: true,
      type: DriftSqlType.int,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('PRIMARY KEY AUTOINCREMENT'));
  static const VerificationMeta _billetIdMeta =
      const VerificationMeta('billetId');
  @override
  late final GeneratedColumn<String> billetId = GeneratedColumn<String>(
      'billet_id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _departIdMeta =
      const VerificationMeta('departId');
  @override
  late final GeneratedColumn<String> departId = GeneratedColumn<String>(
      'depart_id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _passagerCniMeta =
      const VerificationMeta('passagerCni');
  @override
  late final GeneratedColumn<String> passagerCni = GeneratedColumn<String>(
      'passager_cni', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _contactUrgenceMeta =
      const VerificationMeta('contactUrgence');
  @override
  late final GeneratedColumn<String> contactUrgence = GeneratedColumn<String>(
      'contact_urgence', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _siegeNumeroMeta =
      const VerificationMeta('siegeNumero');
  @override
  late final GeneratedColumn<int> siegeNumero = GeneratedColumn<int>(
      'siege_numero', aliasedName, false,
      type: DriftSqlType.int, requiredDuringInsert: true);
  static const VerificationMeta _scanneAtMeta =
      const VerificationMeta('scanneAt');
  @override
  late final GeneratedColumn<DateTime> scanneAt = GeneratedColumn<DateTime>(
      'scanne_at', aliasedName, false,
      type: DriftSqlType.dateTime, requiredDuringInsert: true);
  static const VerificationMeta _syncedMeta = const VerificationMeta('synced');
  @override
  late final GeneratedColumn<bool> synced = GeneratedColumn<bool>(
      'synced', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('CHECK ("synced" IN (0, 1))'),
      defaultValue: Constant(false));
  static const VerificationMeta _createdAtMeta =
      const VerificationMeta('createdAt');
  @override
  late final GeneratedColumn<DateTime> createdAt = GeneratedColumn<DateTime>(
      'created_at', aliasedName, false,
      type: DriftSqlType.dateTime,
      requiredDuringInsert: false,
      defaultValue: currentDateAndTime);
  @override
  List<GeneratedColumn> get $columns => [
        id,
        billetId,
        departId,
        passagerCni,
        contactUrgence,
        siegeNumero,
        scanneAt,
        synced,
        createdAt
      ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'scans_locaux';
  @override
  VerificationContext validateIntegrity(Insertable<ScansLocauxData> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    }
    if (data.containsKey('billet_id')) {
      context.handle(_billetIdMeta,
          billetId.isAcceptableOrUnknown(data['billet_id']!, _billetIdMeta));
    } else if (isInserting) {
      context.missing(_billetIdMeta);
    }
    if (data.containsKey('depart_id')) {
      context.handle(_departIdMeta,
          departId.isAcceptableOrUnknown(data['depart_id']!, _departIdMeta));
    } else if (isInserting) {
      context.missing(_departIdMeta);
    }
    if (data.containsKey('passager_cni')) {
      context.handle(
          _passagerCniMeta,
          passagerCni.isAcceptableOrUnknown(
              data['passager_cni']!, _passagerCniMeta));
    } else if (isInserting) {
      context.missing(_passagerCniMeta);
    }
    if (data.containsKey('contact_urgence')) {
      context.handle(
          _contactUrgenceMeta,
          contactUrgence.isAcceptableOrUnknown(
              data['contact_urgence']!, _contactUrgenceMeta));
    } else if (isInserting) {
      context.missing(_contactUrgenceMeta);
    }
    if (data.containsKey('siege_numero')) {
      context.handle(
          _siegeNumeroMeta,
          siegeNumero.isAcceptableOrUnknown(
              data['siege_numero']!, _siegeNumeroMeta));
    } else if (isInserting) {
      context.missing(_siegeNumeroMeta);
    }
    if (data.containsKey('scanne_at')) {
      context.handle(_scanneAtMeta,
          scanneAt.isAcceptableOrUnknown(data['scanne_at']!, _scanneAtMeta));
    } else if (isInserting) {
      context.missing(_scanneAtMeta);
    }
    if (data.containsKey('synced')) {
      context.handle(_syncedMeta,
          synced.isAcceptableOrUnknown(data['synced']!, _syncedMeta));
    }
    if (data.containsKey('created_at')) {
      context.handle(_createdAtMeta,
          createdAt.isAcceptableOrUnknown(data['created_at']!, _createdAtMeta));
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {id};
  @override
  ScansLocauxData map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return ScansLocauxData(
      id: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}id'])!,
      billetId: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}billet_id'])!,
      departId: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}depart_id'])!,
      passagerCni: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}passager_cni'])!,
      contactUrgence: attachedDatabase.typeMapping.read(
          DriftSqlType.string, data['${effectivePrefix}contact_urgence'])!,
      siegeNumero: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}siege_numero'])!,
      scanneAt: attachedDatabase.typeMapping
          .read(DriftSqlType.dateTime, data['${effectivePrefix}scanne_at'])!,
      synced: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}synced'])!,
      createdAt: attachedDatabase.typeMapping
          .read(DriftSqlType.dateTime, data['${effectivePrefix}created_at'])!,
    );
  }

  @override
  $ScansLocauxTable createAlias(String alias) {
    return $ScansLocauxTable(attachedDatabase, alias);
  }
}

class ScansLocauxData extends DataClass implements Insertable<ScansLocauxData> {
  final int id;
  final String billetId;
  final String departId;
  final String passagerCni;
  final String contactUrgence;
  final int siegeNumero;
  final DateTime scanneAt;
  final bool synced;
  final DateTime createdAt;
  const ScansLocauxData(
      {required this.id,
      required this.billetId,
      required this.departId,
      required this.passagerCni,
      required this.contactUrgence,
      required this.siegeNumero,
      required this.scanneAt,
      required this.synced,
      required this.createdAt});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<int>(id);
    map['billet_id'] = Variable<String>(billetId);
    map['depart_id'] = Variable<String>(departId);
    map['passager_cni'] = Variable<String>(passagerCni);
    map['contact_urgence'] = Variable<String>(contactUrgence);
    map['siege_numero'] = Variable<int>(siegeNumero);
    map['scanne_at'] = Variable<DateTime>(scanneAt);
    map['synced'] = Variable<bool>(synced);
    map['created_at'] = Variable<DateTime>(createdAt);
    return map;
  }

  ScansLocauxCompanion toCompanion(bool nullToAbsent) {
    return ScansLocauxCompanion(
      id: Value(id),
      billetId: Value(billetId),
      departId: Value(departId),
      passagerCni: Value(passagerCni),
      contactUrgence: Value(contactUrgence),
      siegeNumero: Value(siegeNumero),
      scanneAt: Value(scanneAt),
      synced: Value(synced),
      createdAt: Value(createdAt),
    );
  }

  factory ScansLocauxData.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return ScansLocauxData(
      id: serializer.fromJson<int>(json['id']),
      billetId: serializer.fromJson<String>(json['billetId']),
      departId: serializer.fromJson<String>(json['departId']),
      passagerCni: serializer.fromJson<String>(json['passagerCni']),
      contactUrgence: serializer.fromJson<String>(json['contactUrgence']),
      siegeNumero: serializer.fromJson<int>(json['siegeNumero']),
      scanneAt: serializer.fromJson<DateTime>(json['scanneAt']),
      synced: serializer.fromJson<bool>(json['synced']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<int>(id),
      'billetId': serializer.toJson<String>(billetId),
      'departId': serializer.toJson<String>(departId),
      'passagerCni': serializer.toJson<String>(passagerCni),
      'contactUrgence': serializer.toJson<String>(contactUrgence),
      'siegeNumero': serializer.toJson<int>(siegeNumero),
      'scanneAt': serializer.toJson<DateTime>(scanneAt),
      'synced': serializer.toJson<bool>(synced),
      'createdAt': serializer.toJson<DateTime>(createdAt),
    };
  }

  ScansLocauxData copyWith(
          {int? id,
          String? billetId,
          String? departId,
          String? passagerCni,
          String? contactUrgence,
          int? siegeNumero,
          DateTime? scanneAt,
          bool? synced,
          DateTime? createdAt}) =>
      ScansLocauxData(
        id: id ?? this.id,
        billetId: billetId ?? this.billetId,
        departId: departId ?? this.departId,
        passagerCni: passagerCni ?? this.passagerCni,
        contactUrgence: contactUrgence ?? this.contactUrgence,
        siegeNumero: siegeNumero ?? this.siegeNumero,
        scanneAt: scanneAt ?? this.scanneAt,
        synced: synced ?? this.synced,
        createdAt: createdAt ?? this.createdAt,
      );
  ScansLocauxData copyWithCompanion(ScansLocauxCompanion data) {
    return ScansLocauxData(
      id: data.id.present ? data.id.value : this.id,
      billetId: data.billetId.present ? data.billetId.value : this.billetId,
      departId: data.departId.present ? data.departId.value : this.departId,
      passagerCni:
          data.passagerCni.present ? data.passagerCni.value : this.passagerCni,
      contactUrgence: data.contactUrgence.present
          ? data.contactUrgence.value
          : this.contactUrgence,
      siegeNumero:
          data.siegeNumero.present ? data.siegeNumero.value : this.siegeNumero,
      scanneAt: data.scanneAt.present ? data.scanneAt.value : this.scanneAt,
      synced: data.synced.present ? data.synced.value : this.synced,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('ScansLocauxData(')
          ..write('id: $id, ')
          ..write('billetId: $billetId, ')
          ..write('departId: $departId, ')
          ..write('passagerCni: $passagerCni, ')
          ..write('contactUrgence: $contactUrgence, ')
          ..write('siegeNumero: $siegeNumero, ')
          ..write('scanneAt: $scanneAt, ')
          ..write('synced: $synced, ')
          ..write('createdAt: $createdAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(id, billetId, departId, passagerCni,
      contactUrgence, siegeNumero, scanneAt, synced, createdAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is ScansLocauxData &&
          other.id == this.id &&
          other.billetId == this.billetId &&
          other.departId == this.departId &&
          other.passagerCni == this.passagerCni &&
          other.contactUrgence == this.contactUrgence &&
          other.siegeNumero == this.siegeNumero &&
          other.scanneAt == this.scanneAt &&
          other.synced == this.synced &&
          other.createdAt == this.createdAt);
}

class ScansLocauxCompanion extends UpdateCompanion<ScansLocauxData> {
  final Value<int> id;
  final Value<String> billetId;
  final Value<String> departId;
  final Value<String> passagerCni;
  final Value<String> contactUrgence;
  final Value<int> siegeNumero;
  final Value<DateTime> scanneAt;
  final Value<bool> synced;
  final Value<DateTime> createdAt;
  const ScansLocauxCompanion({
    this.id = const Value.absent(),
    this.billetId = const Value.absent(),
    this.departId = const Value.absent(),
    this.passagerCni = const Value.absent(),
    this.contactUrgence = const Value.absent(),
    this.siegeNumero = const Value.absent(),
    this.scanneAt = const Value.absent(),
    this.synced = const Value.absent(),
    this.createdAt = const Value.absent(),
  });
  ScansLocauxCompanion.insert({
    this.id = const Value.absent(),
    required String billetId,
    required String departId,
    required String passagerCni,
    required String contactUrgence,
    required int siegeNumero,
    required DateTime scanneAt,
    this.synced = const Value.absent(),
    this.createdAt = const Value.absent(),
  })  : billetId = Value(billetId),
        departId = Value(departId),
        passagerCni = Value(passagerCni),
        contactUrgence = Value(contactUrgence),
        siegeNumero = Value(siegeNumero),
        scanneAt = Value(scanneAt);
  static Insertable<ScansLocauxData> custom({
    Expression<int>? id,
    Expression<String>? billetId,
    Expression<String>? departId,
    Expression<String>? passagerCni,
    Expression<String>? contactUrgence,
    Expression<int>? siegeNumero,
    Expression<DateTime>? scanneAt,
    Expression<bool>? synced,
    Expression<DateTime>? createdAt,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (billetId != null) 'billet_id': billetId,
      if (departId != null) 'depart_id': departId,
      if (passagerCni != null) 'passager_cni': passagerCni,
      if (contactUrgence != null) 'contact_urgence': contactUrgence,
      if (siegeNumero != null) 'siege_numero': siegeNumero,
      if (scanneAt != null) 'scanne_at': scanneAt,
      if (synced != null) 'synced': synced,
      if (createdAt != null) 'created_at': createdAt,
    });
  }

  ScansLocauxCompanion copyWith(
      {Value<int>? id,
      Value<String>? billetId,
      Value<String>? departId,
      Value<String>? passagerCni,
      Value<String>? contactUrgence,
      Value<int>? siegeNumero,
      Value<DateTime>? scanneAt,
      Value<bool>? synced,
      Value<DateTime>? createdAt}) {
    return ScansLocauxCompanion(
      id: id ?? this.id,
      billetId: billetId ?? this.billetId,
      departId: departId ?? this.departId,
      passagerCni: passagerCni ?? this.passagerCni,
      contactUrgence: contactUrgence ?? this.contactUrgence,
      siegeNumero: siegeNumero ?? this.siegeNumero,
      scanneAt: scanneAt ?? this.scanneAt,
      synced: synced ?? this.synced,
      createdAt: createdAt ?? this.createdAt,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (id.present) {
      map['id'] = Variable<int>(id.value);
    }
    if (billetId.present) {
      map['billet_id'] = Variable<String>(billetId.value);
    }
    if (departId.present) {
      map['depart_id'] = Variable<String>(departId.value);
    }
    if (passagerCni.present) {
      map['passager_cni'] = Variable<String>(passagerCni.value);
    }
    if (contactUrgence.present) {
      map['contact_urgence'] = Variable<String>(contactUrgence.value);
    }
    if (siegeNumero.present) {
      map['siege_numero'] = Variable<int>(siegeNumero.value);
    }
    if (scanneAt.present) {
      map['scanne_at'] = Variable<DateTime>(scanneAt.value);
    }
    if (synced.present) {
      map['synced'] = Variable<bool>(synced.value);
    }
    if (createdAt.present) {
      map['created_at'] = Variable<DateTime>(createdAt.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('ScansLocauxCompanion(')
          ..write('id: $id, ')
          ..write('billetId: $billetId, ')
          ..write('departId: $departId, ')
          ..write('passagerCni: $passagerCni, ')
          ..write('contactUrgence: $contactUrgence, ')
          ..write('siegeNumero: $siegeNumero, ')
          ..write('scanneAt: $scanneAt, ')
          ..write('synced: $synced, ')
          ..write('createdAt: $createdAt')
          ..write(')'))
        .toString();
  }
}

class $SyncMetadataTable extends SyncMetadata
    with TableInfo<$SyncMetadataTable, SyncMetadataData> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $SyncMetadataTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _keyMeta = const VerificationMeta('key');
  @override
  late final GeneratedColumn<String> key = GeneratedColumn<String>(
      'key', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _valueMeta = const VerificationMeta('value');
  @override
  late final GeneratedColumn<String> value = GeneratedColumn<String>(
      'value', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _updatedAtMeta =
      const VerificationMeta('updatedAt');
  @override
  late final GeneratedColumn<DateTime> updatedAt = GeneratedColumn<DateTime>(
      'updated_at', aliasedName, false,
      type: DriftSqlType.dateTime,
      requiredDuringInsert: false,
      defaultValue: currentDateAndTime);
  @override
  List<GeneratedColumn> get $columns => [key, value, updatedAt];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'sync_metadata';
  @override
  VerificationContext validateIntegrity(Insertable<SyncMetadataData> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('key')) {
      context.handle(
          _keyMeta, key.isAcceptableOrUnknown(data['key']!, _keyMeta));
    } else if (isInserting) {
      context.missing(_keyMeta);
    }
    if (data.containsKey('value')) {
      context.handle(
          _valueMeta, value.isAcceptableOrUnknown(data['value']!, _valueMeta));
    } else if (isInserting) {
      context.missing(_valueMeta);
    }
    if (data.containsKey('updated_at')) {
      context.handle(_updatedAtMeta,
          updatedAt.isAcceptableOrUnknown(data['updated_at']!, _updatedAtMeta));
    }
    return context;
  }

  @override
  Set<GeneratedColumn> get $primaryKey => {key};
  @override
  SyncMetadataData map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return SyncMetadataData(
      key: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}key'])!,
      value: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}value'])!,
      updatedAt: attachedDatabase.typeMapping
          .read(DriftSqlType.dateTime, data['${effectivePrefix}updated_at'])!,
    );
  }

  @override
  $SyncMetadataTable createAlias(String alias) {
    return $SyncMetadataTable(attachedDatabase, alias);
  }
}

class SyncMetadataData extends DataClass
    implements Insertable<SyncMetadataData> {
  final String key;
  final String value;
  final DateTime updatedAt;
  const SyncMetadataData(
      {required this.key, required this.value, required this.updatedAt});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['key'] = Variable<String>(key);
    map['value'] = Variable<String>(value);
    map['updated_at'] = Variable<DateTime>(updatedAt);
    return map;
  }

  SyncMetadataCompanion toCompanion(bool nullToAbsent) {
    return SyncMetadataCompanion(
      key: Value(key),
      value: Value(value),
      updatedAt: Value(updatedAt),
    );
  }

  factory SyncMetadataData.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return SyncMetadataData(
      key: serializer.fromJson<String>(json['key']),
      value: serializer.fromJson<String>(json['value']),
      updatedAt: serializer.fromJson<DateTime>(json['updatedAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'key': serializer.toJson<String>(key),
      'value': serializer.toJson<String>(value),
      'updatedAt': serializer.toJson<DateTime>(updatedAt),
    };
  }

  SyncMetadataData copyWith(
          {String? key, String? value, DateTime? updatedAt}) =>
      SyncMetadataData(
        key: key ?? this.key,
        value: value ?? this.value,
        updatedAt: updatedAt ?? this.updatedAt,
      );
  SyncMetadataData copyWithCompanion(SyncMetadataCompanion data) {
    return SyncMetadataData(
      key: data.key.present ? data.key.value : this.key,
      value: data.value.present ? data.value.value : this.value,
      updatedAt: data.updatedAt.present ? data.updatedAt.value : this.updatedAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('SyncMetadataData(')
          ..write('key: $key, ')
          ..write('value: $value, ')
          ..write('updatedAt: $updatedAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(key, value, updatedAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is SyncMetadataData &&
          other.key == this.key &&
          other.value == this.value &&
          other.updatedAt == this.updatedAt);
}

class SyncMetadataCompanion extends UpdateCompanion<SyncMetadataData> {
  final Value<String> key;
  final Value<String> value;
  final Value<DateTime> updatedAt;
  final Value<int> rowid;
  const SyncMetadataCompanion({
    this.key = const Value.absent(),
    this.value = const Value.absent(),
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  });
  SyncMetadataCompanion.insert({
    required String key,
    required String value,
    this.updatedAt = const Value.absent(),
    this.rowid = const Value.absent(),
  })  : key = Value(key),
        value = Value(value);
  static Insertable<SyncMetadataData> custom({
    Expression<String>? key,
    Expression<String>? value,
    Expression<DateTime>? updatedAt,
    Expression<int>? rowid,
  }) {
    return RawValuesInsertable({
      if (key != null) 'key': key,
      if (value != null) 'value': value,
      if (updatedAt != null) 'updated_at': updatedAt,
      if (rowid != null) 'rowid': rowid,
    });
  }

  SyncMetadataCompanion copyWith(
      {Value<String>? key,
      Value<String>? value,
      Value<DateTime>? updatedAt,
      Value<int>? rowid}) {
    return SyncMetadataCompanion(
      key: key ?? this.key,
      value: value ?? this.value,
      updatedAt: updatedAt ?? this.updatedAt,
      rowid: rowid ?? this.rowid,
    );
  }

  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    if (key.present) {
      map['key'] = Variable<String>(key.value);
    }
    if (value.present) {
      map['value'] = Variable<String>(value.value);
    }
    if (updatedAt.present) {
      map['updated_at'] = Variable<DateTime>(updatedAt.value);
    }
    if (rowid.present) {
      map['rowid'] = Variable<int>(rowid.value);
    }
    return map;
  }

  @override
  String toString() {
    return (StringBuffer('SyncMetadataCompanion(')
          ..write('key: $key, ')
          ..write('value: $value, ')
          ..write('updatedAt: $updatedAt, ')
          ..write('rowid: $rowid')
          ..write(')'))
        .toString();
  }
}

abstract class _$LocalDatabase extends GeneratedDatabase {
  _$LocalDatabase(QueryExecutor e) : super(e);
  $LocalDatabaseManager get managers => $LocalDatabaseManager(this);
  late final $BilletsLocauxTable billetsLocaux = $BilletsLocauxTable(this);
  late final $ScansLocauxTable scansLocaux = $ScansLocauxTable(this);
  late final $SyncMetadataTable syncMetadata = $SyncMetadataTable(this);
  @override
  Iterable<TableInfo<Table, Object?>> get allTables =>
      allSchemaEntities.whereType<TableInfo<Table, Object?>>();
  @override
  List<DatabaseSchemaEntity> get allSchemaEntities =>
      [billetsLocaux, scansLocaux, syncMetadata];
}

typedef $$BilletsLocauxTableCreateCompanionBuilder = BilletsLocauxCompanion
    Function({
  Value<int> id,
  required String billetId,
  required String departId,
  required String qrCode,
  required String qrSignature,
  required String passagerNom,
  required String passagerPrenom,
  required String passagerCni,
  required int siegeNumero,
  required String statut,
  required DateTime dateEmission,
  Value<DateTime?> dateEmbarquement,
  Value<bool> synced,
  Value<DateTime> createdAt,
  Value<DateTime> updatedAt,
});
typedef $$BilletsLocauxTableUpdateCompanionBuilder = BilletsLocauxCompanion
    Function({
  Value<int> id,
  Value<String> billetId,
  Value<String> departId,
  Value<String> qrCode,
  Value<String> qrSignature,
  Value<String> passagerNom,
  Value<String> passagerPrenom,
  Value<String> passagerCni,
  Value<int> siegeNumero,
  Value<String> statut,
  Value<DateTime> dateEmission,
  Value<DateTime?> dateEmbarquement,
  Value<bool> synced,
  Value<DateTime> createdAt,
  Value<DateTime> updatedAt,
});

class $$BilletsLocauxTableFilterComposer
    extends Composer<_$LocalDatabase, $BilletsLocauxTable> {
  $$BilletsLocauxTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<int> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get billetId => $composableBuilder(
      column: $table.billetId, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get departId => $composableBuilder(
      column: $table.departId, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get qrCode => $composableBuilder(
      column: $table.qrCode, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get qrSignature => $composableBuilder(
      column: $table.qrSignature, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get passagerNom => $composableBuilder(
      column: $table.passagerNom, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get passagerPrenom => $composableBuilder(
      column: $table.passagerPrenom,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get passagerCni => $composableBuilder(
      column: $table.passagerCni, builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get siegeNumero => $composableBuilder(
      column: $table.siegeNumero, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get statut => $composableBuilder(
      column: $table.statut, builder: (column) => ColumnFilters(column));

  ColumnFilters<DateTime> get dateEmission => $composableBuilder(
      column: $table.dateEmission, builder: (column) => ColumnFilters(column));

  ColumnFilters<DateTime> get dateEmbarquement => $composableBuilder(
      column: $table.dateEmbarquement,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get synced => $composableBuilder(
      column: $table.synced, builder: (column) => ColumnFilters(column));

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
      column: $table.createdAt, builder: (column) => ColumnFilters(column));

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnFilters(column));
}

class $$BilletsLocauxTableOrderingComposer
    extends Composer<_$LocalDatabase, $BilletsLocauxTable> {
  $$BilletsLocauxTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<int> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get billetId => $composableBuilder(
      column: $table.billetId, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get departId => $composableBuilder(
      column: $table.departId, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get qrCode => $composableBuilder(
      column: $table.qrCode, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get qrSignature => $composableBuilder(
      column: $table.qrSignature, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get passagerNom => $composableBuilder(
      column: $table.passagerNom, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get passagerPrenom => $composableBuilder(
      column: $table.passagerPrenom,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get passagerCni => $composableBuilder(
      column: $table.passagerCni, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get siegeNumero => $composableBuilder(
      column: $table.siegeNumero, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get statut => $composableBuilder(
      column: $table.statut, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<DateTime> get dateEmission => $composableBuilder(
      column: $table.dateEmission,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<DateTime> get dateEmbarquement => $composableBuilder(
      column: $table.dateEmbarquement,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get synced => $composableBuilder(
      column: $table.synced, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
      column: $table.createdAt, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnOrderings(column));
}

class $$BilletsLocauxTableAnnotationComposer
    extends Composer<_$LocalDatabase, $BilletsLocauxTable> {
  $$BilletsLocauxTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<int> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get billetId =>
      $composableBuilder(column: $table.billetId, builder: (column) => column);

  GeneratedColumn<String> get departId =>
      $composableBuilder(column: $table.departId, builder: (column) => column);

  GeneratedColumn<String> get qrCode =>
      $composableBuilder(column: $table.qrCode, builder: (column) => column);

  GeneratedColumn<String> get qrSignature => $composableBuilder(
      column: $table.qrSignature, builder: (column) => column);

  GeneratedColumn<String> get passagerNom => $composableBuilder(
      column: $table.passagerNom, builder: (column) => column);

  GeneratedColumn<String> get passagerPrenom => $composableBuilder(
      column: $table.passagerPrenom, builder: (column) => column);

  GeneratedColumn<String> get passagerCni => $composableBuilder(
      column: $table.passagerCni, builder: (column) => column);

  GeneratedColumn<int> get siegeNumero => $composableBuilder(
      column: $table.siegeNumero, builder: (column) => column);

  GeneratedColumn<String> get statut =>
      $composableBuilder(column: $table.statut, builder: (column) => column);

  GeneratedColumn<DateTime> get dateEmission => $composableBuilder(
      column: $table.dateEmission, builder: (column) => column);

  GeneratedColumn<DateTime> get dateEmbarquement => $composableBuilder(
      column: $table.dateEmbarquement, builder: (column) => column);

  GeneratedColumn<bool> get synced =>
      $composableBuilder(column: $table.synced, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);
}

class $$BilletsLocauxTableTableManager extends RootTableManager<
    _$LocalDatabase,
    $BilletsLocauxTable,
    BilletsLocauxData,
    $$BilletsLocauxTableFilterComposer,
    $$BilletsLocauxTableOrderingComposer,
    $$BilletsLocauxTableAnnotationComposer,
    $$BilletsLocauxTableCreateCompanionBuilder,
    $$BilletsLocauxTableUpdateCompanionBuilder,
    (
      BilletsLocauxData,
      BaseReferences<_$LocalDatabase, $BilletsLocauxTable, BilletsLocauxData>
    ),
    BilletsLocauxData,
    PrefetchHooks Function()> {
  $$BilletsLocauxTableTableManager(
      _$LocalDatabase db, $BilletsLocauxTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$BilletsLocauxTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$BilletsLocauxTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$BilletsLocauxTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback: ({
            Value<int> id = const Value.absent(),
            Value<String> billetId = const Value.absent(),
            Value<String> departId = const Value.absent(),
            Value<String> qrCode = const Value.absent(),
            Value<String> qrSignature = const Value.absent(),
            Value<String> passagerNom = const Value.absent(),
            Value<String> passagerPrenom = const Value.absent(),
            Value<String> passagerCni = const Value.absent(),
            Value<int> siegeNumero = const Value.absent(),
            Value<String> statut = const Value.absent(),
            Value<DateTime> dateEmission = const Value.absent(),
            Value<DateTime?> dateEmbarquement = const Value.absent(),
            Value<bool> synced = const Value.absent(),
            Value<DateTime> createdAt = const Value.absent(),
            Value<DateTime> updatedAt = const Value.absent(),
          }) =>
              BilletsLocauxCompanion(
            id: id,
            billetId: billetId,
            departId: departId,
            qrCode: qrCode,
            qrSignature: qrSignature,
            passagerNom: passagerNom,
            passagerPrenom: passagerPrenom,
            passagerCni: passagerCni,
            siegeNumero: siegeNumero,
            statut: statut,
            dateEmission: dateEmission,
            dateEmbarquement: dateEmbarquement,
            synced: synced,
            createdAt: createdAt,
            updatedAt: updatedAt,
          ),
          createCompanionCallback: ({
            Value<int> id = const Value.absent(),
            required String billetId,
            required String departId,
            required String qrCode,
            required String qrSignature,
            required String passagerNom,
            required String passagerPrenom,
            required String passagerCni,
            required int siegeNumero,
            required String statut,
            required DateTime dateEmission,
            Value<DateTime?> dateEmbarquement = const Value.absent(),
            Value<bool> synced = const Value.absent(),
            Value<DateTime> createdAt = const Value.absent(),
            Value<DateTime> updatedAt = const Value.absent(),
          }) =>
              BilletsLocauxCompanion.insert(
            id: id,
            billetId: billetId,
            departId: departId,
            qrCode: qrCode,
            qrSignature: qrSignature,
            passagerNom: passagerNom,
            passagerPrenom: passagerPrenom,
            passagerCni: passagerCni,
            siegeNumero: siegeNumero,
            statut: statut,
            dateEmission: dateEmission,
            dateEmbarquement: dateEmbarquement,
            synced: synced,
            createdAt: createdAt,
            updatedAt: updatedAt,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (e.readTable(table), BaseReferences(db, table, e)))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$BilletsLocauxTableProcessedTableManager = ProcessedTableManager<
    _$LocalDatabase,
    $BilletsLocauxTable,
    BilletsLocauxData,
    $$BilletsLocauxTableFilterComposer,
    $$BilletsLocauxTableOrderingComposer,
    $$BilletsLocauxTableAnnotationComposer,
    $$BilletsLocauxTableCreateCompanionBuilder,
    $$BilletsLocauxTableUpdateCompanionBuilder,
    (
      BilletsLocauxData,
      BaseReferences<_$LocalDatabase, $BilletsLocauxTable, BilletsLocauxData>
    ),
    BilletsLocauxData,
    PrefetchHooks Function()>;
typedef $$ScansLocauxTableCreateCompanionBuilder = ScansLocauxCompanion
    Function({
  Value<int> id,
  required String billetId,
  required String departId,
  required String passagerCni,
  required String contactUrgence,
  required int siegeNumero,
  required DateTime scanneAt,
  Value<bool> synced,
  Value<DateTime> createdAt,
});
typedef $$ScansLocauxTableUpdateCompanionBuilder = ScansLocauxCompanion
    Function({
  Value<int> id,
  Value<String> billetId,
  Value<String> departId,
  Value<String> passagerCni,
  Value<String> contactUrgence,
  Value<int> siegeNumero,
  Value<DateTime> scanneAt,
  Value<bool> synced,
  Value<DateTime> createdAt,
});

class $$ScansLocauxTableFilterComposer
    extends Composer<_$LocalDatabase, $ScansLocauxTable> {
  $$ScansLocauxTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<int> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get billetId => $composableBuilder(
      column: $table.billetId, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get departId => $composableBuilder(
      column: $table.departId, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get passagerCni => $composableBuilder(
      column: $table.passagerCni, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get contactUrgence => $composableBuilder(
      column: $table.contactUrgence,
      builder: (column) => ColumnFilters(column));

  ColumnFilters<int> get siegeNumero => $composableBuilder(
      column: $table.siegeNumero, builder: (column) => ColumnFilters(column));

  ColumnFilters<DateTime> get scanneAt => $composableBuilder(
      column: $table.scanneAt, builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get synced => $composableBuilder(
      column: $table.synced, builder: (column) => ColumnFilters(column));

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
      column: $table.createdAt, builder: (column) => ColumnFilters(column));
}

class $$ScansLocauxTableOrderingComposer
    extends Composer<_$LocalDatabase, $ScansLocauxTable> {
  $$ScansLocauxTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<int> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get billetId => $composableBuilder(
      column: $table.billetId, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get departId => $composableBuilder(
      column: $table.departId, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get passagerCni => $composableBuilder(
      column: $table.passagerCni, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get contactUrgence => $composableBuilder(
      column: $table.contactUrgence,
      builder: (column) => ColumnOrderings(column));

  ColumnOrderings<int> get siegeNumero => $composableBuilder(
      column: $table.siegeNumero, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<DateTime> get scanneAt => $composableBuilder(
      column: $table.scanneAt, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get synced => $composableBuilder(
      column: $table.synced, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
      column: $table.createdAt, builder: (column) => ColumnOrderings(column));
}

class $$ScansLocauxTableAnnotationComposer
    extends Composer<_$LocalDatabase, $ScansLocauxTable> {
  $$ScansLocauxTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<int> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get billetId =>
      $composableBuilder(column: $table.billetId, builder: (column) => column);

  GeneratedColumn<String> get departId =>
      $composableBuilder(column: $table.departId, builder: (column) => column);

  GeneratedColumn<String> get passagerCni => $composableBuilder(
      column: $table.passagerCni, builder: (column) => column);

  GeneratedColumn<String> get contactUrgence => $composableBuilder(
      column: $table.contactUrgence, builder: (column) => column);

  GeneratedColumn<int> get siegeNumero => $composableBuilder(
      column: $table.siegeNumero, builder: (column) => column);

  GeneratedColumn<DateTime> get scanneAt =>
      $composableBuilder(column: $table.scanneAt, builder: (column) => column);

  GeneratedColumn<bool> get synced =>
      $composableBuilder(column: $table.synced, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);
}

class $$ScansLocauxTableTableManager extends RootTableManager<
    _$LocalDatabase,
    $ScansLocauxTable,
    ScansLocauxData,
    $$ScansLocauxTableFilterComposer,
    $$ScansLocauxTableOrderingComposer,
    $$ScansLocauxTableAnnotationComposer,
    $$ScansLocauxTableCreateCompanionBuilder,
    $$ScansLocauxTableUpdateCompanionBuilder,
    (
      ScansLocauxData,
      BaseReferences<_$LocalDatabase, $ScansLocauxTable, ScansLocauxData>
    ),
    ScansLocauxData,
    PrefetchHooks Function()> {
  $$ScansLocauxTableTableManager(_$LocalDatabase db, $ScansLocauxTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$ScansLocauxTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$ScansLocauxTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$ScansLocauxTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback: ({
            Value<int> id = const Value.absent(),
            Value<String> billetId = const Value.absent(),
            Value<String> departId = const Value.absent(),
            Value<String> passagerCni = const Value.absent(),
            Value<String> contactUrgence = const Value.absent(),
            Value<int> siegeNumero = const Value.absent(),
            Value<DateTime> scanneAt = const Value.absent(),
            Value<bool> synced = const Value.absent(),
            Value<DateTime> createdAt = const Value.absent(),
          }) =>
              ScansLocauxCompanion(
            id: id,
            billetId: billetId,
            departId: departId,
            passagerCni: passagerCni,
            contactUrgence: contactUrgence,
            siegeNumero: siegeNumero,
            scanneAt: scanneAt,
            synced: synced,
            createdAt: createdAt,
          ),
          createCompanionCallback: ({
            Value<int> id = const Value.absent(),
            required String billetId,
            required String departId,
            required String passagerCni,
            required String contactUrgence,
            required int siegeNumero,
            required DateTime scanneAt,
            Value<bool> synced = const Value.absent(),
            Value<DateTime> createdAt = const Value.absent(),
          }) =>
              ScansLocauxCompanion.insert(
            id: id,
            billetId: billetId,
            departId: departId,
            passagerCni: passagerCni,
            contactUrgence: contactUrgence,
            siegeNumero: siegeNumero,
            scanneAt: scanneAt,
            synced: synced,
            createdAt: createdAt,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (e.readTable(table), BaseReferences(db, table, e)))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$ScansLocauxTableProcessedTableManager = ProcessedTableManager<
    _$LocalDatabase,
    $ScansLocauxTable,
    ScansLocauxData,
    $$ScansLocauxTableFilterComposer,
    $$ScansLocauxTableOrderingComposer,
    $$ScansLocauxTableAnnotationComposer,
    $$ScansLocauxTableCreateCompanionBuilder,
    $$ScansLocauxTableUpdateCompanionBuilder,
    (
      ScansLocauxData,
      BaseReferences<_$LocalDatabase, $ScansLocauxTable, ScansLocauxData>
    ),
    ScansLocauxData,
    PrefetchHooks Function()>;
typedef $$SyncMetadataTableCreateCompanionBuilder = SyncMetadataCompanion
    Function({
  required String key,
  required String value,
  Value<DateTime> updatedAt,
  Value<int> rowid,
});
typedef $$SyncMetadataTableUpdateCompanionBuilder = SyncMetadataCompanion
    Function({
  Value<String> key,
  Value<String> value,
  Value<DateTime> updatedAt,
  Value<int> rowid,
});

class $$SyncMetadataTableFilterComposer
    extends Composer<_$LocalDatabase, $SyncMetadataTable> {
  $$SyncMetadataTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<String> get key => $composableBuilder(
      column: $table.key, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get value => $composableBuilder(
      column: $table.value, builder: (column) => ColumnFilters(column));

  ColumnFilters<DateTime> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnFilters(column));
}

class $$SyncMetadataTableOrderingComposer
    extends Composer<_$LocalDatabase, $SyncMetadataTable> {
  $$SyncMetadataTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<String> get key => $composableBuilder(
      column: $table.key, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get value => $composableBuilder(
      column: $table.value, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<DateTime> get updatedAt => $composableBuilder(
      column: $table.updatedAt, builder: (column) => ColumnOrderings(column));
}

class $$SyncMetadataTableAnnotationComposer
    extends Composer<_$LocalDatabase, $SyncMetadataTable> {
  $$SyncMetadataTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<String> get key =>
      $composableBuilder(column: $table.key, builder: (column) => column);

  GeneratedColumn<String> get value =>
      $composableBuilder(column: $table.value, builder: (column) => column);

  GeneratedColumn<DateTime> get updatedAt =>
      $composableBuilder(column: $table.updatedAt, builder: (column) => column);
}

class $$SyncMetadataTableTableManager extends RootTableManager<
    _$LocalDatabase,
    $SyncMetadataTable,
    SyncMetadataData,
    $$SyncMetadataTableFilterComposer,
    $$SyncMetadataTableOrderingComposer,
    $$SyncMetadataTableAnnotationComposer,
    $$SyncMetadataTableCreateCompanionBuilder,
    $$SyncMetadataTableUpdateCompanionBuilder,
    (
      SyncMetadataData,
      BaseReferences<_$LocalDatabase, $SyncMetadataTable, SyncMetadataData>
    ),
    SyncMetadataData,
    PrefetchHooks Function()> {
  $$SyncMetadataTableTableManager(_$LocalDatabase db, $SyncMetadataTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$SyncMetadataTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$SyncMetadataTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$SyncMetadataTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback: ({
            Value<String> key = const Value.absent(),
            Value<String> value = const Value.absent(),
            Value<DateTime> updatedAt = const Value.absent(),
            Value<int> rowid = const Value.absent(),
          }) =>
              SyncMetadataCompanion(
            key: key,
            value: value,
            updatedAt: updatedAt,
            rowid: rowid,
          ),
          createCompanionCallback: ({
            required String key,
            required String value,
            Value<DateTime> updatedAt = const Value.absent(),
            Value<int> rowid = const Value.absent(),
          }) =>
              SyncMetadataCompanion.insert(
            key: key,
            value: value,
            updatedAt: updatedAt,
            rowid: rowid,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (e.readTable(table), BaseReferences(db, table, e)))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$SyncMetadataTableProcessedTableManager = ProcessedTableManager<
    _$LocalDatabase,
    $SyncMetadataTable,
    SyncMetadataData,
    $$SyncMetadataTableFilterComposer,
    $$SyncMetadataTableOrderingComposer,
    $$SyncMetadataTableAnnotationComposer,
    $$SyncMetadataTableCreateCompanionBuilder,
    $$SyncMetadataTableUpdateCompanionBuilder,
    (
      SyncMetadataData,
      BaseReferences<_$LocalDatabase, $SyncMetadataTable, SyncMetadataData>
    ),
    SyncMetadataData,
    PrefetchHooks Function()>;

class $LocalDatabaseManager {
  final _$LocalDatabase _db;
  $LocalDatabaseManager(this._db);
  $$BilletsLocauxTableTableManager get billetsLocaux =>
      $$BilletsLocauxTableTableManager(_db, _db.billetsLocaux);
  $$ScansLocauxTableTableManager get scansLocaux =>
      $$ScansLocauxTableTableManager(_db, _db.scansLocaux);
  $$SyncMetadataTableTableManager get syncMetadata =>
      $$SyncMetadataTableTableManager(_db, _db.syncMetadata);
}
