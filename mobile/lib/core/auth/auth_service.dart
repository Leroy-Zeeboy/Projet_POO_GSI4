import 'dart:convert';

import 'package:flutter_appauth/flutter_appauth.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

import '../../core/config/app_config.dart';

part 'auth_service.g.dart';

@riverpod
AuthService authService(AuthServiceRef ref) => AuthService.instance;

class AuthService {
  AuthService._();
  static final AuthService _instance = AuthService._();
  static AuthService get instance => _instance;

  final FlutterAppAuth _appAuth = FlutterAppAuth();
  final FlutterSecureStorage _storage = const FlutterSecureStorage();

  String? _accessToken;
  String? _refreshToken;
  String? _idToken;
  String? _userId;
  String? _role;

  Future<void> initialize() async {
    _accessToken = await _storage.read(key: 'access_token');
    _refreshToken = await _storage.read(key: 'refresh_token');
    _idToken = await _storage.read(key: 'id_token');
    _userId = await _storage.read(key: 'user_id');
    _role = await _storage.read(key: 'role');
  }

  bool get isAuthenticated => _accessToken != null;

  String? get accessToken => _accessToken;
  String? get idToken => _idToken;
  String? get userId => _userId;
  String? get role => _role;

  Future<void> login() async {
    try {
      final result = await _appAuth.authorizeAndExchangeCode(
        AuthorizationTokenRequest(
          AppConfig.keycloakClientId,
          AppConfig.keycloakRedirectUrl,
          discoveryUrl: '${AppConfig.keycloakUrl}/realms/${AppConfig.keycloakRealm}/.well-known/openid-configuration',
          scopes: ['openid', 'profile', 'email', 'offline_access'],
          promptValues: ['login'],
        ),
      );

      await _storeTokens(result);
    } catch (e) {
      throw Exception('Erreur de connexion: $e');
    }
  }

  Future<void> _storeTokens(dynamic result) async {
    _accessToken = result.accessToken;
    _refreshToken = result.refreshToken;
    _idToken = result.idToken;

    await _storage.write(key: 'access_token', value: _accessToken);
    await _storage.write(key: 'refresh_token', value: _refreshToken);
    await _storage.write(key: 'id_token', value: _idToken);

    // Parse ID token for user info
    if (_idToken != null) {
      await _parseIdToken(_idToken!);
    }
  }

  Future<void> _parseIdToken(String idToken) async {
    try {
      final parts = idToken.split('.');
      if (parts.length != 3) return;

      final payload = parts[1];
      final normalized = base64Url.normalize(payload);
      final decoded = utf8.decode(base64Url.decode(normalized));
      final json = jsonDecode(decoded);

      _userId = json['sub'] as String?;
      final realmAccess = json['realm_access'] as Map<String, dynamic>?;
      final roles = (realmAccess?['roles'] as List?)?.cast<String>() ?? [];

      // Determine primary role
      const rolePriority = ['SUPER_ADMIN', 'ADMIN_AGENCE', 'CONTROLEUR', 'CHAUFFEUR', 'GUICHETIER', 'VOYAGEUR'];
      for (final role in rolePriority) {
        if (roles.contains(role)) {
          _role = role;
          break;
        }
      }

      await _storage.write(key: 'user_id', value: _userId);
      await _storage.write(key: 'role', value: _role);
    } catch (e) {
      // Ignore parsing errors
    }
  }

  Future<void> refreshToken() async {
    if (_refreshToken == null) {
      await logout();
      return;
    }

    try {
      final result = await _appAuth.token(TokenRequest(
        AppConfig.keycloakClientId,
        AppConfig.keycloakRedirectUrl,
        refreshToken: _refreshToken,
        discoveryUrl: '${AppConfig.keycloakUrl}/realms/${AppConfig.keycloakRealm}/.well-known/openid-configuration',
      ));

      await _storeTokens(result);
    } catch (e) {
      await logout();
    }
  }

  Future<void> logout() async {
    final currentIdToken = _idToken;

    _accessToken = null;
    _refreshToken = null;
    _idToken = null;
    _userId = null;
    _role = null;

    await _storage.delete(key: 'access_token');
    await _storage.delete(key: 'refresh_token');
    await _storage.delete(key: 'id_token');
    await _storage.delete(key: 'user_id');
    await _storage.delete(key: 'role');

    try {
      await _appAuth.endSession(EndSessionRequest(
        idTokenHint: currentIdToken,
        discoveryUrl: '${AppConfig.keycloakUrl}/realms/${AppConfig.keycloakRealm}/.well-known/openid-configuration',
      ));
    } catch (_) {
      // Ignore logout errors
    }
  }

  Future<String?> getValidAccessToken() async {
    if (_accessToken == null) return null;
    // TODO: Check token expiration and refresh if needed
    return _accessToken;
  }
}