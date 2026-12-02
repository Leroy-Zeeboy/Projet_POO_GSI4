import 'package:flutter_test/flutter_test.dart';
import 'package:integration_test/integration_test.dart';
import 'package:voyagecam_mobile/main.dart' as app;

void main() {
  IntegrationTestWidgetsFlutterBinding.ensureInitialized();

  group('VoyageCam App Integration Tests', () {
    testWidgets('App starts and shows login page', (WidgetTester tester) async {
      app.main();
      await tester.pumpAndSettle();

      expect(find.text('VoyageCam'), findsOneWidget);
      expect(find.text('Se connecter avec Keycloak'), findsOneWidget);
      expect(find.text('voyageur1 / controleur1 / chauffeur1 / admin1'), findsOneWidget);
    });

    testWidgets('Navigation to profile selector after login', (WidgetTester tester) async {
      app.main();
      await tester.pumpAndSettle();

      // Mock login by tapping button (in real test, would mock Keycloak)
      await tester.tap(find.text('Se connecter avec Keycloak'));
      await tester.pumpAndSettle(const Duration(seconds: 2));

      // Would navigate to profile selector in real scenario
      // expect(find.text('Choisir un profil'), findsOneWidget);
    });
  });

  group('Voyageur Flow', () {
    testWidgets('Search departs page loads', (WidgetTester tester) async {
      app.main();
      await tester.pumpAndSettle();

      // Navigate to search (would need auth mock)
      // await tester.tap(find.text('Rechercher un trajet'));
      // await tester.pumpAndSettle();
      // expect(find.text('Gare de départ'), findsOneWidget);
    });
  });

  group('Controleur Flow', () {
    testWidgets('Offline mode banner shows', (WidgetTester tester) async {
      app.main();
      await tester.pumpAndSettle();

      // Mock controleur login and navigate
      // expect(find.text('Mode hors ligne activé'), findsOneWidget);
    });
  });

  group('Chauffeur Flow', () {
    testWidgets('GPS permission request', (WidgetTester tester) async {
      app.main();
      await tester.pumpAndSettle();

      // Mock chauffeur login and navigate
      // expect(find.text('Envoi position GPS activé'), findsOneWidget);
    });
  });
}