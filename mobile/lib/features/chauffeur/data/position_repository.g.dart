// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'position_repository.dart';

// ignore_for_file: type=lint
class $PositionLocalTable extends PositionLocal
    with TableInfo<$PositionLocalTable, PositionLocalData> {
  @override
  final GeneratedDatabase attachedDatabase;
  final String? _alias;
  $PositionLocalTable(this.attachedDatabase, [this._alias]);
  static const VerificationMeta _idMeta = const VerificationMeta('id');
  @override
  late final GeneratedColumn<int> id = GeneratedColumn<int>(
      'id', aliasedName, false,
      hasAutoIncrement: true,
      type: DriftSqlType.int,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('PRIMARY KEY AUTOINCREMENT'));
  static const VerificationMeta _departIdMeta =
      const VerificationMeta('departId');
  @override
  late final GeneratedColumn<String> departId = GeneratedColumn<String>(
      'depart_id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _latitudeMeta =
      const VerificationMeta('latitude');
  @override
  late final GeneratedColumn<double> latitude = GeneratedColumn<double>(
      'latitude', aliasedName, false,
      type: DriftSqlType.double, requiredDuringInsert: true);
  static const VerificationMeta _longitudeMeta =
      const VerificationMeta('longitude');
  @override
  late final GeneratedColumn<double> longitude = GeneratedColumn<double>(
      'longitude', aliasedName, false,
      type: DriftSqlType.double, requiredDuringInsert: true);
  static const VerificationMeta _vitesseMeta =
      const VerificationMeta('vitesse');
  @override
  late final GeneratedColumn<double> vitesse = GeneratedColumn<double>(
      'vitesse', aliasedName, false,
      type: DriftSqlType.double, requiredDuringInsert: true);
  static const VerificationMeta _capMeta = const VerificationMeta('cap');
  @override
  late final GeneratedColumn<double> cap = GeneratedColumn<double>(
      'cap', aliasedName, false,
      type: DriftSqlType.double, requiredDuringInsert: true);
  static const VerificationMeta _timestampMeta =
      const VerificationMeta('timestamp');
  @override
  late final GeneratedColumn<DateTime> timestamp = GeneratedColumn<DateTime>(
      'timestamp', aliasedName, false,
      type: DriftSqlType.dateTime, requiredDuringInsert: true);
  static const VerificationMeta _chauffeurIdMeta =
      const VerificationMeta('chauffeurId');
  @override
  late final GeneratedColumn<String> chauffeurId = GeneratedColumn<String>(
      'chauffeur_id', aliasedName, false,
      type: DriftSqlType.string, requiredDuringInsert: true);
  static const VerificationMeta _syncedMeta = const VerificationMeta('synced');
  @override
  late final GeneratedColumn<bool> synced = GeneratedColumn<bool>(
      'synced', aliasedName, false,
      type: DriftSqlType.bool,
      requiredDuringInsert: false,
      defaultConstraints:
          GeneratedColumn.constraintIsAlways('CHECK ("synced" IN (0, 1))'),
      defaultValue: Value(false));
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
        departId,
        latitude,
        longitude,
        vitesse,
        cap,
        timestamp,
        chauffeurId,
        synced,
        createdAt
      ];
  @override
  String get aliasedName => _alias ?? actualTableName;
  @override
  String get actualTableName => $name;
  static const String $name = 'position_local';
  @override
  VerificationContext validateIntegrity(Insertable<PositionLocalData> instance,
      {bool isInserting = false}) {
    final context = VerificationContext();
    final data = instance.toColumns(true);
    if (data.containsKey('id')) {
      context.handle(_idMeta, id.isAcceptableOrUnknown(data['id']!, _idMeta));
    }
    if (data.containsKey('depart_id')) {
      context.handle(_departIdMeta,
          departId.isAcceptableOrUnknown(data['depart_id']!, _departIdMeta));
    } else if (isInserting) {
      context.missing(_departIdMeta);
    }
    if (data.containsKey('latitude')) {
      context.handle(_latitudeMeta,
          latitude.isAcceptableOrUnknown(data['latitude']!, _latitudeMeta));
    } else if (isInserting) {
      context.missing(_latitudeMeta);
    }
    if (data.containsKey('longitude')) {
      context.handle(_longitudeMeta,
          longitude.isAcceptableOrUnknown(data['longitude']!, _longitudeMeta));
    } else if (isInserting) {
      context.missing(_longitudeMeta);
    }
    if (data.containsKey('vitesse')) {
      context.handle(_vitesseMeta,
          vitesse.isAcceptableOrUnknown(data['vitesse']!, _vitesseMeta));
    } else if (isInserting) {
      context.missing(_vitesseMeta);
    }
    if (data.containsKey('cap')) {
      context.handle(
          _capMeta, cap.isAcceptableOrUnknown(data['cap']!, _capMeta));
    } else if (isInserting) {
      context.missing(_capMeta);
    }
    if (data.containsKey('timestamp')) {
      context.handle(_timestampMeta,
          timestamp.isAcceptableOrUnknown(data['timestamp']!, _timestampMeta));
    } else if (isInserting) {
      context.missing(_timestampMeta);
    }
    if (data.containsKey('chauffeur_id')) {
      context.handle(
          _chauffeurIdMeta,
          chauffeurId.isAcceptableOrUnknown(
              data['chauffeur_id']!, _chauffeurIdMeta));
    } else if (isInserting) {
      context.missing(_chauffeurIdMeta);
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
  PositionLocalData map(Map<String, dynamic> data, {String? tablePrefix}) {
    final effectivePrefix = tablePrefix != null ? '$tablePrefix.' : '';
    return PositionLocalData(
      id: attachedDatabase.typeMapping
          .read(DriftSqlType.int, data['${effectivePrefix}id'])!,
      departId: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}depart_id'])!,
      latitude: attachedDatabase.typeMapping
          .read(DriftSqlType.double, data['${effectivePrefix}latitude'])!,
      longitude: attachedDatabase.typeMapping
          .read(DriftSqlType.double, data['${effectivePrefix}longitude'])!,
      vitesse: attachedDatabase.typeMapping
          .read(DriftSqlType.double, data['${effectivePrefix}vitesse'])!,
      cap: attachedDatabase.typeMapping
          .read(DriftSqlType.double, data['${effectivePrefix}cap'])!,
      timestamp: attachedDatabase.typeMapping
          .read(DriftSqlType.dateTime, data['${effectivePrefix}timestamp'])!,
      chauffeurId: attachedDatabase.typeMapping
          .read(DriftSqlType.string, data['${effectivePrefix}chauffeur_id'])!,
      synced: attachedDatabase.typeMapping
          .read(DriftSqlType.bool, data['${effectivePrefix}synced'])!,
      createdAt: attachedDatabase.typeMapping
          .read(DriftSqlType.dateTime, data['${effectivePrefix}created_at'])!,
    );
  }

  @override
  $PositionLocalTable createAlias(String alias) {
    return $PositionLocalTable(attachedDatabase, alias);
  }
}

class PositionLocalData extends DataClass
    implements Insertable<PositionLocalData> {
  final int id;
  final String departId;
  final double latitude;
  final double longitude;
  final double vitesse;
  final double cap;
  final DateTime timestamp;
  final String chauffeurId;
  final bool synced;
  final DateTime createdAt;
  const PositionLocalData(
      {required this.id,
      required this.departId,
      required this.latitude,
      required this.longitude,
      required this.vitesse,
      required this.cap,
      required this.timestamp,
      required this.chauffeurId,
      required this.synced,
      required this.createdAt});
  @override
  Map<String, Expression> toColumns(bool nullToAbsent) {
    final map = <String, Expression>{};
    map['id'] = Variable<int>(id);
    map['depart_id'] = Variable<String>(departId);
    map['latitude'] = Variable<double>(latitude);
    map['longitude'] = Variable<double>(longitude);
    map['vitesse'] = Variable<double>(vitesse);
    map['cap'] = Variable<double>(cap);
    map['timestamp'] = Variable<DateTime>(timestamp);
    map['chauffeur_id'] = Variable<String>(chauffeurId);
    map['synced'] = Variable<bool>(synced);
    map['created_at'] = Variable<DateTime>(createdAt);
    return map;
  }

  PositionLocalCompanion toCompanion(bool nullToAbsent) {
    return PositionLocalCompanion(
      id: Value(id),
      departId: Value(departId),
      latitude: Value(latitude),
      longitude: Value(longitude),
      vitesse: Value(vitesse),
      cap: Value(cap),
      timestamp: Value(timestamp),
      chauffeurId: Value(chauffeurId),
      synced: Value(synced),
      createdAt: Value(createdAt),
    );
  }

  factory PositionLocalData.fromJson(Map<String, dynamic> json,
      {ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return PositionLocalData(
      id: serializer.fromJson<int>(json['id']),
      departId: serializer.fromJson<String>(json['departId']),
      latitude: serializer.fromJson<double>(json['latitude']),
      longitude: serializer.fromJson<double>(json['longitude']),
      vitesse: serializer.fromJson<double>(json['vitesse']),
      cap: serializer.fromJson<double>(json['cap']),
      timestamp: serializer.fromJson<DateTime>(json['timestamp']),
      chauffeurId: serializer.fromJson<String>(json['chauffeurId']),
      synced: serializer.fromJson<bool>(json['synced']),
      createdAt: serializer.fromJson<DateTime>(json['createdAt']),
    );
  }
  @override
  Map<String, dynamic> toJson({ValueSerializer? serializer}) {
    serializer ??= driftRuntimeOptions.defaultSerializer;
    return <String, dynamic>{
      'id': serializer.toJson<int>(id),
      'departId': serializer.toJson<String>(departId),
      'latitude': serializer.toJson<double>(latitude),
      'longitude': serializer.toJson<double>(longitude),
      'vitesse': serializer.toJson<double>(vitesse),
      'cap': serializer.toJson<double>(cap),
      'timestamp': serializer.toJson<DateTime>(timestamp),
      'chauffeurId': serializer.toJson<String>(chauffeurId),
      'synced': serializer.toJson<bool>(synced),
      'createdAt': serializer.toJson<DateTime>(createdAt),
    };
  }

  PositionLocalData copyWith(
          {int? id,
          String? departId,
          double? latitude,
          double? longitude,
          double? vitesse,
          double? cap,
          DateTime? timestamp,
          String? chauffeurId,
          bool? synced,
          DateTime? createdAt}) =>
      PositionLocalData(
        id: id ?? this.id,
        departId: departId ?? this.departId,
        latitude: latitude ?? this.latitude,
        longitude: longitude ?? this.longitude,
        vitesse: vitesse ?? this.vitesse,
        cap: cap ?? this.cap,
        timestamp: timestamp ?? this.timestamp,
        chauffeurId: chauffeurId ?? this.chauffeurId,
        synced: synced ?? this.synced,
        createdAt: createdAt ?? this.createdAt,
      );
  PositionLocalData copyWithCompanion(PositionLocalCompanion data) {
    return PositionLocalData(
      id: data.id.present ? data.id.value : this.id,
      departId: data.departId.present ? data.departId.value : this.departId,
      latitude: data.latitude.present ? data.latitude.value : this.latitude,
      longitude: data.longitude.present ? data.longitude.value : this.longitude,
      vitesse: data.vitesse.present ? data.vitesse.value : this.vitesse,
      cap: data.cap.present ? data.cap.value : this.cap,
      timestamp: data.timestamp.present ? data.timestamp.value : this.timestamp,
      chauffeurId:
          data.chauffeurId.present ? data.chauffeurId.value : this.chauffeurId,
      synced: data.synced.present ? data.synced.value : this.synced,
      createdAt: data.createdAt.present ? data.createdAt.value : this.createdAt,
    );
  }

  @override
  String toString() {
    return (StringBuffer('PositionLocalData(')
          ..write('id: $id, ')
          ..write('departId: $departId, ')
          ..write('latitude: $latitude, ')
          ..write('longitude: $longitude, ')
          ..write('vitesse: $vitesse, ')
          ..write('cap: $cap, ')
          ..write('timestamp: $timestamp, ')
          ..write('chauffeurId: $chauffeurId, ')
          ..write('synced: $synced, ')
          ..write('createdAt: $createdAt')
          ..write(')'))
        .toString();
  }

  @override
  int get hashCode => Object.hash(id, departId, latitude, longitude, vitesse,
      cap, timestamp, chauffeurId, synced, createdAt);
  @override
  bool operator ==(Object other) =>
      identical(this, other) ||
      (other is PositionLocalData &&
          other.id == this.id &&
          other.departId == this.departId &&
          other.latitude == this.latitude &&
          other.longitude == this.longitude &&
          other.vitesse == this.vitesse &&
          other.cap == this.cap &&
          other.timestamp == this.timestamp &&
          other.chauffeurId == this.chauffeurId &&
          other.synced == this.synced &&
          other.createdAt == this.createdAt);
}

class PositionLocalCompanion extends UpdateCompanion<PositionLocalData> {
  final Value<int> id;
  final Value<String> departId;
  final Value<double> latitude;
  final Value<double> longitude;
  final Value<double> vitesse;
  final Value<double> cap;
  final Value<DateTime> timestamp;
  final Value<String> chauffeurId;
  final Value<bool> synced;
  final Value<DateTime> createdAt;
  const PositionLocalCompanion({
    this.id = const Value.absent(),
    this.departId = const Value.absent(),
    this.latitude = const Value.absent(),
    this.longitude = const Value.absent(),
    this.vitesse = const Value.absent(),
    this.cap = const Value.absent(),
    this.timestamp = const Value.absent(),
    this.chauffeurId = const Value.absent(),
    this.synced = const Value.absent(),
    this.createdAt = const Value.absent(),
  });
  PositionLocalCompanion.insert({
    this.id = const Value.absent(),
    required String departId,
    required double latitude,
    required double longitude,
    required double vitesse,
    required double cap,
    required DateTime timestamp,
    required String chauffeurId,
    this.synced = const Value.absent(),
    this.createdAt = const Value.absent(),
  })  : departId = Value(departId),
        latitude = Value(latitude),
        longitude = Value(longitude),
        vitesse = Value(vitesse),
        cap = Value(cap),
        timestamp = Value(timestamp),
        chauffeurId = Value(chauffeurId);
  static Insertable<PositionLocalData> custom({
    Expression<int>? id,
    Expression<String>? departId,
    Expression<double>? latitude,
    Expression<double>? longitude,
    Expression<double>? vitesse,
    Expression<double>? cap,
    Expression<DateTime>? timestamp,
    Expression<String>? chauffeurId,
    Expression<bool>? synced,
    Expression<DateTime>? createdAt,
  }) {
    return RawValuesInsertable({
      if (id != null) 'id': id,
      if (departId != null) 'depart_id': departId,
      if (latitude != null) 'latitude': latitude,
      if (longitude != null) 'longitude': longitude,
      if (vitesse != null) 'vitesse': vitesse,
      if (cap != null) 'cap': cap,
      if (timestamp != null) 'timestamp': timestamp,
      if (chauffeurId != null) 'chauffeur_id': chauffeurId,
      if (synced != null) 'synced': synced,
      if (createdAt != null) 'created_at': createdAt,
    });
  }

  PositionLocalCompanion copyWith(
      {Value<int>? id,
      Value<String>? departId,
      Value<double>? latitude,
      Value<double>? longitude,
      Value<double>? vitesse,
      Value<double>? cap,
      Value<DateTime>? timestamp,
      Value<String>? chauffeurId,
      Value<bool>? synced,
      Value<DateTime>? createdAt}) {
    return PositionLocalCompanion(
      id: id ?? this.id,
      departId: departId ?? this.departId,
      latitude: latitude ?? this.latitude,
      longitude: longitude ?? this.longitude,
      vitesse: vitesse ?? this.vitesse,
      cap: cap ?? this.cap,
      timestamp: timestamp ?? this.timestamp,
      chauffeurId: chauffeurId ?? this.chauffeurId,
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
    if (departId.present) {
      map['depart_id'] = Variable<String>(departId.value);
    }
    if (latitude.present) {
      map['latitude'] = Variable<double>(latitude.value);
    }
    if (longitude.present) {
      map['longitude'] = Variable<double>(longitude.value);
    }
    if (vitesse.present) {
      map['vitesse'] = Variable<double>(vitesse.value);
    }
    if (cap.present) {
      map['cap'] = Variable<double>(cap.value);
    }
    if (timestamp.present) {
      map['timestamp'] = Variable<DateTime>(timestamp.value);
    }
    if (chauffeurId.present) {
      map['chauffeur_id'] = Variable<String>(chauffeurId.value);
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
    return (StringBuffer('PositionLocalCompanion(')
          ..write('id: $id, ')
          ..write('departId: $departId, ')
          ..write('latitude: $latitude, ')
          ..write('longitude: $longitude, ')
          ..write('vitesse: $vitesse, ')
          ..write('cap: $cap, ')
          ..write('timestamp: $timestamp, ')
          ..write('chauffeurId: $chauffeurId, ')
          ..write('synced: $synced, ')
          ..write('createdAt: $createdAt')
          ..write(')'))
        .toString();
  }
}

abstract class _$PositionDatabase extends GeneratedDatabase {
  _$PositionDatabase(QueryExecutor e) : super(e);
  $PositionDatabaseManager get managers => $PositionDatabaseManager(this);
  late final $PositionLocalTable positionLocal = $PositionLocalTable(this);
  @override
  Iterable<TableInfo<Table, Object?>> get allTables =>
      allSchemaEntities.whereType<TableInfo<Table, Object?>>();
  @override
  List<DatabaseSchemaEntity> get allSchemaEntities => [positionLocal];
}

typedef $$PositionLocalTableCreateCompanionBuilder = PositionLocalCompanion
    Function({
  Value<int> id,
  required String departId,
  required double latitude,
  required double longitude,
  required double vitesse,
  required double cap,
  required DateTime timestamp,
  required String chauffeurId,
  Value<bool> synced,
  Value<DateTime> createdAt,
});
typedef $$PositionLocalTableUpdateCompanionBuilder = PositionLocalCompanion
    Function({
  Value<int> id,
  Value<String> departId,
  Value<double> latitude,
  Value<double> longitude,
  Value<double> vitesse,
  Value<double> cap,
  Value<DateTime> timestamp,
  Value<String> chauffeurId,
  Value<bool> synced,
  Value<DateTime> createdAt,
});

class $$PositionLocalTableFilterComposer
    extends Composer<_$PositionDatabase, $PositionLocalTable> {
  $$PositionLocalTableFilterComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnFilters<int> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get departId => $composableBuilder(
      column: $table.departId, builder: (column) => ColumnFilters(column));

  ColumnFilters<double> get latitude => $composableBuilder(
      column: $table.latitude, builder: (column) => ColumnFilters(column));

  ColumnFilters<double> get longitude => $composableBuilder(
      column: $table.longitude, builder: (column) => ColumnFilters(column));

  ColumnFilters<double> get vitesse => $composableBuilder(
      column: $table.vitesse, builder: (column) => ColumnFilters(column));

  ColumnFilters<double> get cap => $composableBuilder(
      column: $table.cap, builder: (column) => ColumnFilters(column));

  ColumnFilters<DateTime> get timestamp => $composableBuilder(
      column: $table.timestamp, builder: (column) => ColumnFilters(column));

  ColumnFilters<String> get chauffeurId => $composableBuilder(
      column: $table.chauffeurId, builder: (column) => ColumnFilters(column));

  ColumnFilters<bool> get synced => $composableBuilder(
      column: $table.synced, builder: (column) => ColumnFilters(column));

  ColumnFilters<DateTime> get createdAt => $composableBuilder(
      column: $table.createdAt, builder: (column) => ColumnFilters(column));
}

class $$PositionLocalTableOrderingComposer
    extends Composer<_$PositionDatabase, $PositionLocalTable> {
  $$PositionLocalTableOrderingComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  ColumnOrderings<int> get id => $composableBuilder(
      column: $table.id, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get departId => $composableBuilder(
      column: $table.departId, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<double> get latitude => $composableBuilder(
      column: $table.latitude, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<double> get longitude => $composableBuilder(
      column: $table.longitude, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<double> get vitesse => $composableBuilder(
      column: $table.vitesse, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<double> get cap => $composableBuilder(
      column: $table.cap, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<DateTime> get timestamp => $composableBuilder(
      column: $table.timestamp, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<String> get chauffeurId => $composableBuilder(
      column: $table.chauffeurId, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<bool> get synced => $composableBuilder(
      column: $table.synced, builder: (column) => ColumnOrderings(column));

  ColumnOrderings<DateTime> get createdAt => $composableBuilder(
      column: $table.createdAt, builder: (column) => ColumnOrderings(column));
}

class $$PositionLocalTableAnnotationComposer
    extends Composer<_$PositionDatabase, $PositionLocalTable> {
  $$PositionLocalTableAnnotationComposer({
    required super.$db,
    required super.$table,
    super.joinBuilder,
    super.$addJoinBuilderToRootComposer,
    super.$removeJoinBuilderFromRootComposer,
  });
  GeneratedColumn<int> get id =>
      $composableBuilder(column: $table.id, builder: (column) => column);

  GeneratedColumn<String> get departId =>
      $composableBuilder(column: $table.departId, builder: (column) => column);

  GeneratedColumn<double> get latitude =>
      $composableBuilder(column: $table.latitude, builder: (column) => column);

  GeneratedColumn<double> get longitude =>
      $composableBuilder(column: $table.longitude, builder: (column) => column);

  GeneratedColumn<double> get vitesse =>
      $composableBuilder(column: $table.vitesse, builder: (column) => column);

  GeneratedColumn<double> get cap =>
      $composableBuilder(column: $table.cap, builder: (column) => column);

  GeneratedColumn<DateTime> get timestamp =>
      $composableBuilder(column: $table.timestamp, builder: (column) => column);

  GeneratedColumn<String> get chauffeurId => $composableBuilder(
      column: $table.chauffeurId, builder: (column) => column);

  GeneratedColumn<bool> get synced =>
      $composableBuilder(column: $table.synced, builder: (column) => column);

  GeneratedColumn<DateTime> get createdAt =>
      $composableBuilder(column: $table.createdAt, builder: (column) => column);
}

class $$PositionLocalTableTableManager extends RootTableManager<
    _$PositionDatabase,
    $PositionLocalTable,
    PositionLocalData,
    $$PositionLocalTableFilterComposer,
    $$PositionLocalTableOrderingComposer,
    $$PositionLocalTableAnnotationComposer,
    $$PositionLocalTableCreateCompanionBuilder,
    $$PositionLocalTableUpdateCompanionBuilder,
    (
      PositionLocalData,
      BaseReferences<_$PositionDatabase, $PositionLocalTable, PositionLocalData>
    ),
    PositionLocalData,
    PrefetchHooks Function()> {
  $$PositionLocalTableTableManager(
      _$PositionDatabase db, $PositionLocalTable table)
      : super(TableManagerState(
          db: db,
          table: table,
          createFilteringComposer: () =>
              $$PositionLocalTableFilterComposer($db: db, $table: table),
          createOrderingComposer: () =>
              $$PositionLocalTableOrderingComposer($db: db, $table: table),
          createComputedFieldComposer: () =>
              $$PositionLocalTableAnnotationComposer($db: db, $table: table),
          updateCompanionCallback: ({
            Value<int> id = const Value.absent(),
            Value<String> departId = const Value.absent(),
            Value<double> latitude = const Value.absent(),
            Value<double> longitude = const Value.absent(),
            Value<double> vitesse = const Value.absent(),
            Value<double> cap = const Value.absent(),
            Value<DateTime> timestamp = const Value.absent(),
            Value<String> chauffeurId = const Value.absent(),
            Value<bool> synced = const Value.absent(),
            Value<DateTime> createdAt = const Value.absent(),
          }) =>
              PositionLocalCompanion(
            id: id,
            departId: departId,
            latitude: latitude,
            longitude: longitude,
            vitesse: vitesse,
            cap: cap,
            timestamp: timestamp,
            chauffeurId: chauffeurId,
            synced: synced,
            createdAt: createdAt,
          ),
          createCompanionCallback: ({
            Value<int> id = const Value.absent(),
            required String departId,
            required double latitude,
            required double longitude,
            required double vitesse,
            required double cap,
            required DateTime timestamp,
            required String chauffeurId,
            Value<bool> synced = const Value.absent(),
            Value<DateTime> createdAt = const Value.absent(),
          }) =>
              PositionLocalCompanion.insert(
            id: id,
            departId: departId,
            latitude: latitude,
            longitude: longitude,
            vitesse: vitesse,
            cap: cap,
            timestamp: timestamp,
            chauffeurId: chauffeurId,
            synced: synced,
            createdAt: createdAt,
          ),
          withReferenceMapper: (p0) => p0
              .map((e) => (e.readTable(table), BaseReferences(db, table, e)))
              .toList(),
          prefetchHooksCallback: null,
        ));
}

typedef $$PositionLocalTableProcessedTableManager = ProcessedTableManager<
    _$PositionDatabase,
    $PositionLocalTable,
    PositionLocalData,
    $$PositionLocalTableFilterComposer,
    $$PositionLocalTableOrderingComposer,
    $$PositionLocalTableAnnotationComposer,
    $$PositionLocalTableCreateCompanionBuilder,
    $$PositionLocalTableUpdateCompanionBuilder,
    (
      PositionLocalData,
      BaseReferences<_$PositionDatabase, $PositionLocalTable, PositionLocalData>
    ),
    PositionLocalData,
    PrefetchHooks Function()>;

class $PositionDatabaseManager {
  final _$PositionDatabase _db;
  $PositionDatabaseManager(this._db);
  $$PositionLocalTableTableManager get positionLocal =>
      $$PositionLocalTableTableManager(_db, _db.positionLocal);
}

// **************************************************************************
// RiverpodGenerator
// **************************************************************************

String _$positionRepositoryHash() =>
    r'de38a0a7a089692805407cee3d073ac6db26e27f';

/// See also [positionRepository].
@ProviderFor(positionRepository)
final positionRepositoryProvider =
    AutoDisposeProvider<PositionRepository>.internal(
  positionRepository,
  name: r'positionRepositoryProvider',
  debugGetCreateSourceHash: const bool.fromEnvironment('dart.vm.product')
      ? null
      : _$positionRepositoryHash,
  dependencies: null,
  allTransitiveDependencies: null,
);

typedef PositionRepositoryRef = AutoDisposeProviderRef<PositionRepository>;
// ignore_for_file: type=lint
// ignore_for_file: subtype_of_sealed_class, invalid_use_of_internal_member, invalid_use_of_visible_for_testing_member
