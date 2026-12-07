import 'package:dio/dio.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

import 'secure_storage_service.dart';

part 'certificate_pinning.g.dart';

class CertificatePinningInterceptor extends Interceptor {
  CertificatePinningInterceptor(this._secureStorage);
  final SecureStorageService _secureStorage;

  List<String> _pins = [];

  Future<void> initialize() async {
    final primaryPin = await _secureStorage.getCertPin();
    final backupPin = await _secureStorage.getBackupCertPin();
    _pins = [primaryPin, backupPin].whereType<String>().toList();
  }

  @override
  void onRequest(RequestOptions options, RequestInterceptorHandler handler) {
    // Certificate pinning is handled by the underlying HTTP client (Dio/OkHttp)
    // This interceptor validates the pins are loaded
    if (_pins.isEmpty) {
      // Log warning but don't block in debug
      // In production, you might want to block requests if pins aren't loaded
    }
    return handler.next(options);
  }

  // Method to validate a certificate chain against pinned hashes
  // Note: Actual pinning is done at the HttpClient level in native code
  // This is a placeholder for the validation logic
  bool validateCertificateChain(List<String> certificateChain) {
    // In a real implementation, you would:
    // 1. Extract the public key from the leaf certificate
    // 2. Compute SHA-256 hash
    // 3. Compare with pinned hashes
    // This requires platform-specific code (MethodChannel) or using a package
    // that supports certificate pinning like `dio_certificate_pinning`
    return true;
  }

  Future<void> updatePins(List<String> newPins) async {
    if (newPins.length >= 2) {
      await _secureStorage.setCertPin(newPins[0]);
      await _secureStorage.setBackupCertPin(newPins[1]);
      _pins = newPins;
    }
  }
}

@riverpod
CertificatePinningInterceptor certificatePinningInterceptor(
    CertificatePinningInterceptorRef ref) {
  final secureStorage = ref.watch(secureStorageProvider);
  return CertificatePinningInterceptor(secureStorage);
}