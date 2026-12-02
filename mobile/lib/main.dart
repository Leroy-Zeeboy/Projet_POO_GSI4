import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import 'core/config/app_config.dart';
import 'core/theme/app_theme.dart';
import 'core/router/app_router.dart';
import 'core/auth/auth_service.dart';
import 'core/offline/local_database.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();

  // Initialize local database for offline mode
  await LocalDatabase.initialize();

  // Initialize auth service
  await AuthService.instance.initialize();

  runApp(const ProviderScope(child: VoyageCamApp()));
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