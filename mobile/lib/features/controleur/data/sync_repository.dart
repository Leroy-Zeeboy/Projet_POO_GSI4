import 'package:riverpod_annotation/riverpod_annotation.dart';

import '../../voyageur/data/mock_api_service.dart';
import '../../voyageur/data/models.dart';

part 'sync_repository.g.dart';

class SyncRepository {
  SyncRepository._();
  static final SyncRepository _instance = SyncRepository._();
  static SyncRepository get instance => _instance;

  final _apiService = MockVoyageurApiService(); // Will be replaced with real API

  Future<SyncResponse> syncScans(List<ScanSyncRequest> scans) async {
    return _apiService.syncScans(scans);
  }

  Future<SyncResponse> syncEmbarquements(List<EmbarquementSyncRequest> embarquements) async {
    return _apiService.syncEmbarquements(embarquements);
  }

  Future<SyncResponse> syncPositions(List<PositionSyncRequest> positions) async {
    return _apiService.syncPositions(positions);
  }
}

@riverpod
SyncRepository syncRepository(SyncRepositoryRef ref) => SyncRepository.instance;