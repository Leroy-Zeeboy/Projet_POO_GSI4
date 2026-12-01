import 'package:flutter/foundation.dart';

class AppConfig {
  static const String appName = 'VoyageCam';

  // API Configuration
  static const String apiBaseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: 'http://10.0.2.2:8080/api/v1', // Android emulator -> host machine
  );

  static const String mockApiBaseUrl = String.fromEnvironment(
    'MOCK_API_BASE_URL',
    defaultValue: 'http://10.0.2.2:4010',
  );

  static const bool useMockApi = bool.fromEnvironment(
    'USE_MOCK_API',
    defaultValue: true,
  );

  // Keycloak Configuration
  static const String keycloakUrl = String.fromEnvironment(
    'KEYCLOAK_URL',
    defaultValue: 'http://10.0.2.2:8180',
  );

  static const String keycloakRealm = String.fromEnvironment(
    'KEYCLOAK_REALM',
    defaultValue: 'voyagecam',
  );

  static const String keycloakClientId = String.fromEnvironment(
    'KEYCLOAK_CLIENT_ID',
    defaultValue: 'voyagecam-mobile',
  );

  static const String keycloakRedirectUrl = 'com.voyagecam://callback';

  // App Settings
  static const Duration apiTimeout = Duration(seconds: 30);
  static const int maxRetryAttempts = 3;
  static const Duration chauffeurLocationInterval = Duration(seconds: 30);

  // Offline Settings
  static const int offlineSyncBatchSize = 50;
  static const Duration offlineSyncInterval = Duration(minutes: 5);

  static bool get isDebug => kDebugMode;
  static bool get isRelease => kReleaseMode;
}