import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import 'core/config/app_config.dart';
import 'core/theme/app_theme.dart';
import 'core/router/app_router.dart';
import 'core/auth/auth_service.dart';
import 'core/auth/biometric_service.dart';
import 'core/offline/local_database.dart';
import 'core/security/secure_storage_service.dart';
import 'core/sync/background_sync_service.dart';
import 'core/crashlytics/crashlytics_service.dart';
import 'core/notifications/push_notification_service.dart';
import 'firebase_options.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();

  // Initialize core services
  await _initializeServices();

  runApp(const ProviderScope(child: VoyageCamApp()));
}

Future<void> _initializeServices() async {
  // Initialize local database for offline mode (must be first)
  await LocalDatabase.initialize();

  // Initialize secure storage (HMAC keys, cert pins)
  await SecureStorageService.instance.initialize();

  // Initialize auth service
  await AuthService.instance.initialize();

  // Initialize biometric auth
  await BiometricService.instance.initialize();

  // Initialize background sync
  await BackgroundSyncService.instance.initialize();

  // Initialize crashlytics (non-blocking)
  CrashlyticsService.instance.initialize();

  // Initialize push notifications (non-blocking)
  PushNotificationService.instance.initialize();
}

class VoyageCamApp extends ConsumerWidget {
  const VoyageCamApp({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final router = ref.watch(appRouterProvider);

    return MaterialApp.router(
      title: 'VoyageCam',
      debugShowCheckedModeBanner: false,
      theme: AppTheme.lightTheme,
      darkTheme: AppTheme.darkTheme,
      themeMode: ThemeMode.system,
      routerConfig: router,
      builder: (context, child) {
        return MediaQuery(
          data: MediaQuery.of(context).copyWith(textScaler: TextScaler.linear(1.0)),
          child: child!,
        );
      },
    );
  }
}