import 'package:local_auth/local_auth.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

part 'biometric_service.g.dart';

class BiometricService {
  BiometricService._();
  static final BiometricService _instance = BiometricService._();
  static BiometricService get instance => _instance;

  final LocalAuthentication _auth = LocalAuthentication();
  bool _isAvailable = false;
  List<BiometricType> _availableBiometrics = [];

  Future<void> initialize() async {
    _isAvailable = await _auth.canCheckBiometrics;
    _availableBiometrics = await _auth.getAvailableBiometrics();
  }

  bool get isAvailable => _isAvailable;
  List<BiometricType> get availableBiometrics => _availableBiometrics;

  /// Check if biometric authentication is available
  Future<bool> canAuthenticate() async {
    return await _auth.canCheckBiometrics;
  }

  /// Authenticate with biometrics
  Future<bool> authenticate({
    String reason = 'Authentifiez-vous pour accéder à l\'application',
    bool useErrorDialogs = true,
    bool stickyAuth = true,
  }) async {
    if (!_isAvailable) return false;

    try {
      final result = await _auth.authenticate(
        localizedReason: reason,
        options: AuthenticationOptions(
          useErrorDialogs: useErrorDialogs,
          stickyAuth: stickyAuth,
          biometricOnly: true,
        ),
      );
      return result;
    } catch (e) {
      return false;
    }
  }

  /// Authenticate with device credentials (PIN/Pattern/Password) as fallback
  Future<bool> authenticateWithDeviceCredentials({
    String reason = 'Authentifiez-vous pour accéder à l\'application',
  }) async {
    try {
      final result = await _auth.authenticate(
        localizedReason: reason,
        options: const AuthenticationOptions(
          useErrorDialogs: true,
          stickyAuth: true,
          biometricOnly: false,
        ),
      );
      return result;
    } catch (e) {
      return false;
    }
  }

  /// Get a user-friendly name for the available biometric type
  String getBiometricName() {
    if (_availableBiometrics.contains(BiometricType.face)) {
      return 'Face ID';
    } else if (_availableBiometrics.contains(BiometricType.fingerprint)) {
      return 'Empreinte digitale';
    } else if (_availableBiometrics.contains(BiometricType.iris)) {
      return 'Reconnaissance de l\'iris';
    } else if (_availableBiometrics.contains(BiometricType.strong)) {
      return 'Biométrie forte';
    } else if (_availableBiometrics.contains(BiometricType.weak)) {
      return 'Biométrie faible';
    }
    return 'Biométrie';
  }
}

@riverpod
BiometricService biometric(BiometricRef ref) => BiometricService.instance;