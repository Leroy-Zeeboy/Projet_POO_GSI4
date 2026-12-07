import 'package:drift/drift.dart';
import 'package:drift/native.dart';
import 'package:path_provider/path_provider.dart';
import 'package:path/path.dart' as p;
import 'dart:io';
import 'package:riverpod_annotation/riverpod_annotation.dart';

import '../../voyageur/data/models.dart';

part 'position_repository.g.dart';

class PositionLocal extends Table {
  IntColumn get id => integer().autoIncrement()();
  TextColumn get departId => text()();
  RealColumn get latitude => real()();
  RealColumn get longitude => real()();
  RealColumn get vitesse => real()();
  RealColumn get cap => real()();
  DateTimeColumn get timestamp => dateTime()();
  TextColumn get chauffeurId => text()();
  BoolColumn get synced => boolean().withDefault(Value(false))();
  DateTimeColumn get createdAt => dateTime().withDefault(currentDateAndTime)();
}

@DriftDatabase(tables: [PositionLocal])
class PositionDatabase extends _$PositionDatabase {
  PositionDatabase() : super(_openConnection());

  @override
  int get schemaVersion => 1;

  static PositionDatabase? _instance;
  static PositionDatabase get instance => _instance ??= PositionDatabase();

  // Insert position
  Future<int> insertPosition(PositionLocalCompanion position) => into(positionLocal).insert(position);

  // Get unsynced positions
  Future<List<PositionLocalData>> getUnsyncedPositions() =>
      (select(positionLocal)..where((t) => t.synced.equals(false))).get();

  // Mark synced
  Future<void> markSynced(List<PositionSyncRequest> positions) {
    // In real implementation, match by timestamp/departId
    // For now, mark all unsynced as synced
    return (update(positionLocal)..where((t) => t.synced.equals(false)))
        .write(PositionLocalCompanion(synced: Value(true)));
  }

  // Clean old positions
  Future<void> deleteOldPositions({Duration olderThan = const Duration(days: 7)}) {
    final cutoff = DateTime.now().subtract(olderThan);
    return (delete(positionLocal)..where((t) => t.createdAt.isSmallerThanValue(cutoff))).go();
  }
}

LazyDatabase _openConnection() {
  return LazyDatabase(() async {
    final dbFolder = await getApplicationDocumentsDirectory();
    final file = File(p.join(dbFolder.path, 'voyagecam_positions.db'));
    return NativeDatabase.createInBackground(file);
  });
}

class PositionRepository {
  PositionRepository._();
  static final PositionRepository _instance = PositionRepository._();
  static PositionRepository get instance => _instance;

  final _db = PositionDatabase.instance;

  Future<int> savePosition(PositionSyncRequest position) {
    return _db.insertPosition(PositionLocalCompanion(
      departId: Value(position.departId),
      latitude: Value(position.latitude),
      longitude: Value(position.longitude),
      vitesse: Value(position.vitesse),
      cap: Value(position.cap),
      timestamp: Value(position.timestamp),
      chauffeurId: Value(position.chauffeurId),
    ));
  }

  Future<List<PositionLocalData>> getUnsyncedPositions() => _db.getUnsyncedPositions();

  Future<void> markSynced(List<PositionSyncRequest> positions) => _db.markSynced(positions);

  Future<void> cleanup() => _db.deleteOldPositions();
}

@riverpod
PositionRepository positionRepository(PositionRepositoryRef ref) => PositionRepository.instance;