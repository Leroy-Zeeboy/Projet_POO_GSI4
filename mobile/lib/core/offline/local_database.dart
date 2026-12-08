import 'package:drift/drift.dart';
import 'package:drift/native.dart';
import 'package:path_provider/path_provider.dart';
import 'package:path/path.dart' as p;
import 'dart:io';

// Conditional import: use FFI version on desktop, web stub on web
import 'local_database_test.dart'
    if (dart.library.html) 'local_database_test_web.dart';

part 'local_database.g.dart';

class BilletsLocaux extends Table {
  IntColumn get id => integer().autoIncrement()();
  TextColumn get billetId => text()();
  TextColumn get departId => text()();
  TextColumn get qrCode => text()();
  TextColumn get qrSignature => text()();
  TextColumn get passagerNom => text()();
  TextColumn get passagerPrenom => text()();
  TextColumn get passagerCni => text()();
  IntColumn get siegeNumero => integer()();
  TextColumn get statut => text()();
  DateTimeColumn get dateEmission => dateTime()();
  DateTimeColumn get dateEmbarquement => dateTime().nullable()();
  BoolColumn get synced => boolean().withDefault(Constant(false))();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();
}

class ScansLocaux extends Table {
  IntColumn get id => integer().autoIncrement()();
  TextColumn get billetId => text()();
  TextColumn get departId => text()();
  TextColumn get passagerCni => text()();
  TextColumn get contactUrgence => text()();
  IntColumn get siegeNumero => integer()();
  DateTimeColumn get scanneAt => dateTime()();
  BoolColumn get synced => boolean().withDefault(Constant(false))();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
}

// Schema v2: Sync metadata for conflict resolution
class SyncMetadata extends Table {
  TextColumn get key => text()();
  TextColumn get value => text()();
  DateTimeColumn get updatedAt => dateTime().withDefault(currentDateAndTime)();

  @override
  Set<Column> get primaryKey => {key};
}

@DriftDatabase(tables: [BilletsLocaux, ScansLocaux, SyncMetadata])
class LocalDatabase extends _$LocalDatabase {
  LocalDatabase() : super(_openConnection());

  // Test constructor with in-memory database (uses FFI on desktop)
  LocalDatabase.test() : super(openTestConnection());

  @override
  int get schemaVersion => 2;

  @override
  MigrationStrategy get migration => MigrationStrategy(
        onCreate: (Migrator m) async {
          await m.createAll();
        },
        onUpgrade: (Migrator m, int from, int to) async {
          if (from == 1 && to >= 2) {
            // Add SyncMetadata table
            await m.createTable(syncMetadata);
          }
        },
        beforeOpen: (details) async {
          // Enable foreign keys
          await customStatement('PRAGMA foreign_keys = ON');
        },
      );

  static LocalDatabase? _instance;
  static LocalDatabase get instance => _instance ??= LocalDatabase();

  static Future<void> initialize() async {
    _instance = LocalDatabase();
  }

  // Billets locaux
  Future<int> insertBilletLocal(BilletsLocauxCompanion billet) => into(billetsLocaux).insert(billet);

  Future<List<BilletsLocauxData>> getAllBilletsLocaux() => select(billetsLocaux).get();

  Future<BilletsLocauxData?> getBilletLocalById(String billetId) =>
      (select(billetsLocaux)..where((t) => t.billetId.equals(billetId))).getSingleOrNull();

  Future<List<BilletsLocauxData>> getUnsyncedBillets() =>
      (select(billetsLocaux)..where((t) => t.synced.equals(false))).get();

  Future<void> markBilletSynced(int id) =>
      (update(billetsLocaux)..where((t) => t.id.equals(id))).write(BilletsLocauxCompanion(synced: Value(true)));

  Future<void> updateBilletLocal(BilletsLocauxCompanion billet) =>
      (update(billetsLocaux)..where((t) => t.id.equals(billet.id.value))).write(billet);

  // Scans locaux
  Future<int> insertScanLocal(ScansLocauxCompanion scan) => into(scansLocaux).insert(scan);

  Future<List<ScansLocauxData>> getUnsyncedScans() =>
      (select(scansLocaux)..where((t) => t.synced.equals(false))).get();

  Future<void> markScanSynced(int id) =>
      (update(scansLocaux)..where((t) => t.id.equals(id))).write(ScansLocauxCompanion(synced: Value(true)));

  Future<void> deleteOldScans({Duration olderThan = const Duration(days: 30)}) {
    final cutoff = DateTime.now().subtract(olderThan);
    return (delete(scansLocaux)..where((t) => t.createdAt.isSmallerThanValue(cutoff))).go();
  }

  // Sync Metadata (schema v2)
  Future<void> setSyncMetadata(String key, String value) =>
      into(syncMetadata).insertOnConflictUpdate(SyncMetadataCompanion(
        key: Value(key),
        value: Value(value),
        updatedAt: Value(DateTime.now()),
      ));

  Future<String?> getSyncMetadata(String key) =>
      (select(syncMetadata)..where((t) => t.key.equals(key))).getSingleOrNull().then((v) => v?.value);

  Future<void> clearSyncMetadata() => delete(syncMetadata).go();
}

LazyDatabase _openConnection() {
  return LazyDatabase(() async {
    final dbFolder = await getApplicationDocumentsDirectory();
    final file = File(p.join(dbFolder.path, 'voyagecam_offline.db'));
    return NativeDatabase.createInBackground(file);
  });
}