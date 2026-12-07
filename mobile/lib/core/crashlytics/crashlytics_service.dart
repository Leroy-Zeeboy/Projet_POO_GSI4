import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_crashlytics/firebase_crashlytics.dart';
import 'package:flutter/foundation.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

part 'crashlytics_service.g.dart';

class CrashlyticsService {
  CrashlyticsService._();
  static final CrashlyticsService _instance = CrashlyticsService._();
  static CrashlyticsService get instance => _instance;

  FirebaseCrashlytics? _crashlytics;
  bool _isInitialized = false;

  Future<void> initialize() async {
    if (_isInitialized) return;

    try {
      await Firebase.initializeApp();
      _crashlytics = FirebaseCrashlytics.instance;

      // Enable crashlytics collection
      await _crashlytics!.setCrashlyticsCollectionEnabled(true);

      // Set custom keys for better debugging
      await _crashlytics!.setCustomKey('app_version', '0.1.0+1');

      // Handle Flutter errors
      FlutterError.onError = (details) {
        _crashlytics!.recordFlutterFatalError(details);
      };

      // Handle Dart errors
      PlatformDispatcher.instance.onError = (error, stack) {
        _crashlytics!.recordError(error, stack, fatal: true);
        return true;
      };

      _isInitialized = true;
    } catch (e) {
      // Fail silently in debug mode
      if (kDebugMode) {
        print('Crashlytics initialization failed: $e');
      }
    }
  }

  /// Record a non-fatal error
  void recordError(dynamic error, StackTrace? stack, {String? reason, Map<String, dynamic>? context}) {
    if (!_isInitialized || _crashlytics == null) return;
    final info = context?.entries.map((e) => '${e.key}: ${e.value}');
    if (info != null) {
      _crashlytics!.recordError(error, stack, reason: reason, information: info);
    } else {
      _crashlytics!.recordError(error, stack, reason: reason);
    }
  }

  /// Record a custom log
  void log(String message) {
    if (!_isInitialized || _crashlytics == null) return;
    _crashlytics!.log(message);
  }

  /// Set user identifier
  Future<void> setUserId(String userId) async {
    if (!_isInitialized || _crashlytics == null) return;
    await _crashlytics!.setUserIdentifier(userId);
  }

  /// Set custom key
  Future<void> setCustomKey(String key, dynamic value) async {
    if (!_isInitialized || _crashlytics == null) return;
    await _crashlytics!.setCustomKey(key, value);
  }

  /// Check if Crashlytics is enabled
  bool get isEnabled => _isInitialized && _crashlytics != null;
}

@riverpod
CrashlyticsService crashlytics(CrashlyticsRef ref) => CrashlyticsService.instance;