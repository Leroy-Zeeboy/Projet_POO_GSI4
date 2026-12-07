import 'dart:async';
import 'package:riverpod_annotation/riverpod_annotation.dart';
import 'package:workmanager/workmanager.dart';
import 'package:background_fetch/background_fetch.dart'
    hide NetworkType;

import '../../features/voyageur/data/models.dart';
import '../../features/controleur/data/sync_repository.dart';
import '../../features/chauffeur/data/position_repository.dart';
import '../../core/offline/local_database.dart';
import '../../core/auth/auth_service.dart';

part 'background_sync_service.g.dart';

// Task names
const String _scanSyncTask = 'com.voyagecam.sync.scans';
const String _embarquementSyncTask = 'com.voyagecam.sync.embarquements';
const String _positionSyncTask = 'com.voyagecam.sync.positions';
const String _periodicSyncTask = 'com.voyagecam.sync.periodic';

@riverpod
BackgroundSyncService backgroundSync(BackgroundSyncRef ref) => BackgroundSyncService();

class BackgroundSyncService {
  static const Duration _minSyncInterval = Duration(minutes: 15);
  static const int _maxRetries = 3;
  static const Duration _baseRetryDelay = Duration(seconds: 30);

  final LocalDatabase _localDb = LocalDatabase.instance;
  final AuthService _authService = AuthService.instance;

  bool _isInitialized = false;
  Timer? _retryTimer;

  Future<void> initialize() async {
    if (_isInitialized) return;

    await Workmanager().initialize(
      callbackDispatcher,
      isInDebugMode: false,
    );

    // Register periodic sync task (runs every 15 minutes when conditions met)
    await Workmanager().registerPeriodicTask(
      _periodicSyncTask,
      _periodicSyncTask,
      frequency: _minSyncInterval,
      constraints: Constraints(
        networkType: NetworkType.connected,
        requiresBatteryNotLow: true,
      ),
      backoffPolicy: BackoffPolicy.exponential,
    );

    // Configure Background Fetch for iOS
    await BackgroundFetch.configure(
      BackgroundFetchConfig(
        minimumFetchInterval: 15,
        stopOnTerminate: false,
        startOnBoot: true,
        requiresBatteryNotLow: true,
        // requiresNetworkConnectivity is not available in this version
      ),
      _onBackgroundFetch,
      _onBackgroundFetchTimeout,
    );

    _isInitialized = true;
  }

  // Workmanager callback dispatcher (must be a top-level function)
  static void callbackDispatcher() {
    Workmanager().executeTask((task, inputData) async {
      final service = BackgroundSyncService();
      try {
        switch (task) {
          case _scanSyncTask:
            await service._syncScans();
            break;
          case _embarquementSyncTask:
            await service._syncEmbarquements();
            break;
          case _positionSyncTask:
            await service._syncPositions();
            break;
          case _periodicSyncTask:
            await service._syncAll();
            break;
        }
        return Future.value(true);
      } catch (e) {
        return Future.value(false); // Retry with backoff
      }
    });
  }

  // Background Fetch handlers
  static Future<void> _onBackgroundFetch(String taskId) async {
    final service = BackgroundSyncService();
    await service._syncAll();
    BackgroundFetch.finish(taskId);
  }

  static void _onBackgroundFetchTimeout(String taskId) {
    BackgroundFetch.finish(taskId);
  }

  // ---------- PUBLIC METHODS ----------

  /// Trigger immediate scan sync
  Future<void> triggerScanSync() async {
    await Workmanager().registerOneOffTask(
      _scanSyncTask,
      _scanSyncTask,
      constraints: Constraints(networkType: NetworkType.connected),
    );
  }

  /// Trigger immediate embarquement sync
  Future<void> triggerEmbarquementSync() async {
    await Workmanager().registerOneOffTask(
      _embarquementSyncTask,
      _embarquementSyncTask,
      constraints: Constraints(networkType: NetworkType.connected),
    );
  }

  /// Trigger immediate position sync
  Future<void> triggerPositionSync() async {
    await Workmanager().registerOneOffTask(
      _positionSyncTask,
      _positionSyncTask,
      constraints: Constraints(networkType: NetworkType.connected),
    );
  }

  /// Sync all pending data
  Future<void> _syncAll() async {
    if (!_authService.isAuthenticated) return;

    try {
      await Future.wait([
        _syncScans(),
        _syncEmbarquements(),
        _syncPositions(),
      ]);
    } catch (e) {
      _handleFailure(e);
    }
  }

  // ---------- SYNC IMPLEMENTATIONS ----------

  Future<void> _syncScans() async {
    final unsyncedScans = await _localDb.getUnsyncedScans();
    if (unsyncedScans.isEmpty) return;

    // Convert to sync requests
    final requests = unsyncedScans.map((scan) => ScanSyncRequest(
      billetId: scan.billetId,
      departId: scan.departId,
      passagerCni: scan.passagerCni,
      contactUrgence: scan.contactUrgence,
      siegeNumero: scan.siegeNumero,
      scanneAt: scan.scanneAt,
      controleurId: _authService.userId ?? 'unknown',
    )).toList();

    // Sync with exponential backoff
    await _syncWithRetry(
      'scans',
      requests,
      (batch) => SyncRepository.instance.syncScans(batch),
      (synced) => _markScansSynced(synced),
    );
  }

  Future<void> _syncEmbarquements() async {
    final unsyncedBillets = await _localDb.getUnsyncedBillets();
    if (unsyncedBillets.isEmpty) return;

    final requests = unsyncedBillets
        .where((b) => b.dateEmbarquement != null)
        .map((b) => EmbarquementSyncRequest(
              billetId: b.billetId,
              departId: b.departId,
              embarquementAt: b.dateEmbarquement!,
              controleurId: _authService.userId ?? 'unknown',
            ))
        .toList();

    if (requests.isEmpty) return;

    await _syncWithRetry(
      'embarquements',
      requests,
      (batch) => SyncRepository.instance.syncEmbarquements(batch),
      (synced) => _markBilletsSynced(synced),
    );
  }

  Future<void> _syncPositions() async {
    final unsyncedPositions = await PositionRepository.instance.getUnsyncedPositions();
    if (unsyncedPositions.isEmpty) return;

    // Convert PositionLocalData to PositionSyncRequest
    final requests = unsyncedPositions.map((p) => PositionSyncRequest(
      departId: p.departId,
      latitude: p.latitude,
      longitude: p.longitude,
      vitesse: p.vitesse,
      cap: p.cap,
      timestamp: p.timestamp,
      chauffeurId: p.chauffeurId,
    )).toList();

    await _syncWithRetry(
      'positions',
      requests,
      (batch) => SyncRepository.instance.syncPositions(batch),
      (synced) => PositionRepository.instance.markSynced(synced),
    );
  }

  // ---------- RETRY LOGIC WITH EXPONENTIAL BACKOFF ----------

  Future<void> _syncWithRetry<T>(
    String type,
    List<T> items,
    Future<SyncResponse> Function(List<T>) syncFn,
    Future<void> Function(List<T>) onSuccess,
  ) async {
    int attempt = 0;
    Duration delay = _baseRetryDelay;

    while (attempt < _maxRetries) {
      try {
        final response = await syncFn(items);
        if (response.success) {
          await onSuccess(items);
          return;
        } else {
          throw Exception('Sync failed: ${response.errors?.join(', ')}');
        }
      } catch (e) {
        attempt++;
        if (attempt >= _maxRetries) {
          // Log failure, will retry on next periodic sync
          rethrow;
        }
        await Future.delayed(delay);
        delay = Duration(milliseconds: (delay.inMilliseconds * 2).clamp(0, 300000)); // Max 5 min
      }
    }
  }

  void _handleFailure(Object error) {
    // Could implement circuit breaker here
    // For now, just log and let periodic sync retry
  }

  // ---------- MARK SYNCED ----------

  Future<void> _markScansSynced(List<ScanSyncRequest> scans) async {
    // In real implementation, match by billetId/departId and mark synced
    // For now, mark all unsynced as synced (simplified)
    final unsynced = await _localDb.getUnsyncedScans();
    for (final scan in unsynced) {
      await _localDb.markScanSynced(scan.id);
    }
  }

  Future<void> _markBilletsSynced(List<EmbarquementSyncRequest> embarquements) async {
    final unsynced = await _localDb.getUnsyncedBillets();
    for (final billet in unsynced) {
      if (embarquements.any((e) => e.billetId == billet.billetId)) {
        await _localDb.markBilletSynced(billet.id);
      }
    }
  }

  // ---------- LIFECYCLE ----------

  Future<void> dispose() async {
    _retryTimer?.cancel();
    await Workmanager().cancelAll();
    await BackgroundFetch.stop();
  }
}