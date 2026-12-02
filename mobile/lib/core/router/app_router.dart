import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import 'package:voyagecam_mobile/features/auth/presentation/pages/login_page.dart';
import 'package:voyagecam_mobile/features/auth/presentation/pages/profile_selector_page.dart';
import 'package:voyagecam_mobile/features/voyageur/presentation/pages/voyageur_home_page.dart';
import 'package:voyagecam_mobile/features/voyageur/presentation/pages/search_departs_page.dart';
import 'package:voyagecam_mobile/features/voyageur/presentation/pages/select_siege_page.dart';
import 'package:voyagecam_mobile/features/voyageur/presentation/pages/paiement_page.dart';
import 'package:voyagecam_mobile/features/voyageur/presentation/pages/billet_page.dart';
import 'package:voyagecam_mobile/features/voyageur/presentation/pages/suivi_bus_page.dart';
import 'package:voyagecam_mobile/features/controleur/presentation/pages/controleur_home_page.dart';
import 'package:voyagecam_mobile/features/controleur/presentation/pages/scan_billet_page.dart';
import 'package:voyagecam_mobile/features/controleur/presentation/pages/sync_page.dart';
import 'package:voyagecam_mobile/features/chauffeur/presentation/pages/chauffeur_home_page.dart';
import 'package:voyagecam_mobile/features/chauffeur/presentation/pages/envoi_position_page.dart';

final appRouterProvider = Provider<GoRouter>((ref) {
  final authState = ref.watch(authStateProvider);

  return GoRouter(
    initialLocation: '/login',
    redirect: (context, state) {
      final isLoggedIn = authState.isAuthenticated;
      final isOnAuthPage = state.matchedLocation.startsWith('/login') ||
                           state.matchedLocation.startsWith('/profile-selector');

      if (!isLoggedIn && !isOnAuthPage) {
        return '/login';
      }

      if (isLoggedIn && isOnAuthPage) {
        return '/profile-selector';
      }

      return null;
    },
    routes: [
      GoRoute(
        path: '/login',
        builder: (context, state) => const LoginPage(),
      ),
      GoRoute(
        path: '/profile-selector',
        builder: (context, state) => const ProfileSelectorPage(),
      ),
      // Voyageur routes
      GoRoute(
        path: '/voyageur',
        builder: (context, state) => const VoyageurHomePage(),
        routes: [
          GoRoute(
            path: 'recherche',
            builder: (context, state) => const SearchDepartsPage(),
          ),
          GoRoute(
            path: 'siege/:departId',
            builder: (context, state) => SelectSiegePage(departId: state.pathParameters['departId']!),
          ),
          GoRoute(
            path: 'paiement/:departId/:siegeId',
            builder: (context, state) => PaiementPage(
              departId: state.pathParameters['departId']!,
              siegeId: state.pathParameters['siegeId']!,
            ),
          ),
          GoRoute(
            path: 'billet/:billetId',
            builder: (context, state) => BilletPage(billetId: state.pathParameters['billetId']!),
          ),
          GoRoute(
            path: 'suivi/:departId',
            builder: (context, state) => SuiviBusPage(departId: state.pathParameters['departId']!),
          ),
        ],
      ),
      // Controleur routes
      GoRoute(
        path: '/controleur',
        builder: (context, state) => const ControleurHomePage(),
        routes: [
          GoRoute(
            path: 'scan/:departId',
            builder: (context, state) => ScanBilletPage(departId: state.pathParameters['departId']!),
          ),
          GoRoute(
            path: 'sync',
            builder: (context, state) => const SyncPage(),
          ),
        ],
      ),
      // Chauffeur routes
      GoRoute(
        path: '/chauffeur',
        builder: (context, state) => const ChauffeurHomePage(),
        routes: [
          GoRoute(
            path: 'position/:departId',
            builder: (context, state) => EnvoiPositionPage(departId: state.pathParameters['departId']!),
          ),
        ],
      ),
    ],
  );
});

// Auth state provider - will be implemented in auth_service
final authStateProvider = StateProvider<AuthState>((ref) => AuthState.unauthenticated());

class AuthState {
  final bool isAuthenticated;
  final String? userId;
  final String? role;

  const AuthState._({required this.isAuthenticated, this.userId, this.role});

  factory AuthState.authenticated({required String userId, required String role}) {
    return AuthState._(isAuthenticated: true, userId: userId, role: role);
  }

  factory AuthState.unauthenticated() {
    return const AuthState._(isAuthenticated: false);
  }
}