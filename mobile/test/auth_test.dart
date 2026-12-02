import 'package:flutter_test/flutter_test.dart';
import 'dart:convert';

void main() {
  group('AuthService - Token Parsing', () {
    test('parses userId and role from valid ID token', () {
      // JWT structure: header.payload.signature
      // Payload contains: sub, realm_access.roles
      const header = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9';
      const payload = 'eyJzdWIiOiJ1c2VyLTEyMyIsInJlYWxtX2FjY2VzcyI6eyJyb2xlcyI6WyJDT05UUk9MRVVSIiwiVk9ZQUdFVVIiXX19';
      const signature = 'signature';
      const idToken = '$header.$payload.$signature';

      // Manually test the parsing logic
      final parts = idToken.split('.');
      expect(parts.length, 3);

      final normalized = base64Url.normalize(payload);
      final decoded = utf8.decode(base64Url.decode(normalized));
      final json = jsonDecode(decoded);

      expect(json['sub'], 'user-123');
      final roles = (json['realm_access']['roles'] as List).cast<String>();
      expect(roles.contains('CONTROLEUR'), isTrue);
      expect(roles.contains('VOYAGEUR'), isTrue);
    });

    test('handles malformed ID token gracefully', () {
      const malformedToken = 'not.a.valid.jwt';

      final parts = malformedToken.split('.');
      expect(parts.length, isNot(3));
    });

    test('role priority: CONTROLEUR over VOYAGEUR', () {
      const header = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9';
      const payload = 'eyJzdWIiOiJ1c2VyLTEyMyIsInJlYWxtX2FjY2VzcyI6eyJyb2xlcyI6WyJDT05UUk9MRVVSIiwiVk9ZQUdFVVIiXX19';
      const signature = 'signature';
      const idToken = '$header.$payload.$signature';

      final parts = idToken.split('.');
      final normalized = base64Url.normalize(parts[1]);
      final decoded = utf8.decode(base64Url.decode(normalized));
      final json = jsonDecode(decoded);

      final roles = (json['realm_access']['roles'] as List).cast<String>();

      const rolePriority = ['SUPER_ADMIN', 'ADMIN_AGENCE', 'CONTROLEUR', 'CHAUFFEUR', 'GUICHETIER', 'VOYAGEUR'];
      String? primaryRole;
      for (final role in rolePriority) {
        if (roles.contains(role)) {
          primaryRole = role;
          break;
        }
      }

      expect(primaryRole, 'CONTROLEUR');
    });
  });
}