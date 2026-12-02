import 'package:flutter_test/flutter_test.dart';
import 'package:drift/drift.dart' hide isNotNull;
import 'package:voyagecam_mobile/core/offline/local_database.dart';
import 'fake_local_database.dart';

void main() {
  group('LocalDatabase (Fake)', () {
    late FakeLocalDatabase database;

    setUpAll(() {
      database = FakeLocalDatabase();
    });

    tearDownAll(() {
      database.clear();
    });

    setUp(() async {
      database.clear();
    });

    test('insert and retrieve billet local', () async {
      final billet = BilletsLocauxCompanion(
        billetId: Value('bil_123'),
        departId: Value('dep_456'),
        qrCode: Value('{"billetId":"bil_123"}'),
        qrSignature: Value('HMAC123'),
        passagerNom: Value('Dupont'),
        passagerPrenom: Value('Jean'),
        passagerCni: Value('123456789'),
        siegeNumero: Value(12),
        statut: Value('EMBARQUE'),
        dateEmission: Value(DateTime.now()),
        dateEmbarquement: Value(DateTime.now()),
      );

      await database.insertBilletLocal(billet);

      final result = await database.getBilletLocalById('bil_123');
      expect(result, isNotNull);
      expect(result!.billetId, 'bil_123');
      expect(result.passagerNom, 'Dupont');
      expect(result.statut, 'EMBARQUE');
    });

    test('get unsynced billets', () async {
      // Insert synced billet
      await database.insertBilletLocal(BilletsLocauxCompanion(
        billetId: Value('synced_1'),
        departId: Value('dep_1'),
        qrCode: Value('{}'),
        qrSignature: Value('sig'),
        passagerNom: Value('A'),
        passagerPrenom: Value('B'),
        passagerCni: Value('1'),
        siegeNumero: Value(1),
        statut: Value('EMBARQUE'),
        dateEmission: Value(DateTime.now()),
        dateEmbarquement: Value(DateTime.now()),
        synced: Value(true),
      ));

      // Insert unsynced billet
      await database.insertBilletLocal(BilletsLocauxCompanion(
        billetId: Value('unsynced_1'),
        departId: Value('dep_1'),
        qrCode: Value('{}'),
        qrSignature: Value('sig'),
        passagerNom: Value('C'),
        passagerPrenom: Value('D'),
        passagerCni: Value('2'),
        siegeNumero: Value(2),
        statut: Value('EMBARQUE'),
        dateEmission: Value(DateTime.now()),
        dateEmbarquement: Value(DateTime.now()),
        synced: Value(false),
      ));

      final unsynced = await database.getUnsyncedBillets();
      expect(unsynced.length, 1);
      expect(unsynced.first.billetId, 'unsynced_1');
    });

    test('mark billet as synced', () async {
      await database.insertBilletLocal(BilletsLocauxCompanion(
        billetId: Value('bil_sync'),
        departId: Value('dep_1'),
        qrCode: Value('{}'),
        qrSignature: Value('sig'),
        passagerNom: Value('Test'),
        passagerPrenom: Value('User'),
        passagerCni: Value('123'),
        siegeNumero: Value(5),
        statut: Value('EMBARQUE'),
        dateEmission: Value(DateTime.now()),
        dateEmbarquement: Value(DateTime.now()),
      ));

      final before = await database.getUnsyncedBillets();
      expect(before.length, 1);

      await database.markBilletSynced(before.first.id);

      final after = await database.getUnsyncedBillets();
      expect(after.length, 0);
    });

    test('insert and retrieve scan local', () async {
      final scan = ScansLocauxCompanion(
        billetId: Value('bil_789'),
        departId: Value('dep_101'),
        passagerCni: Value('987654321'),
        contactUrgence: Value('Marie Dupont - 690 00 00 00'),
        siegeNumero: Value(25),
        scanneAt: Value(DateTime.now()),
      );

      await database.insertScanLocal(scan);

      final scans = await database.getUnsyncedScans();
      expect(scans.length, 1);
      expect(scans.first.billetId, 'bil_789');
      expect(scans.first.siegeNumero, 25);
    });

    test('mark scan as synced', () async {
      await database.insertScanLocal(ScansLocauxCompanion(
        billetId: Value('bil_scan'),
        departId: Value('dep_1'),
        passagerCni: Value('111'),
        contactUrgence: Value('Contact'),
        siegeNumero: Value(10),
        scanneAt: Value(DateTime.now()),
      ));

      final scans = await database.getUnsyncedScans();
      await database.markScanSynced(scans.first.id);

      final after = await database.getUnsyncedScans();
      expect(after.length, 0);
    });
  });
}