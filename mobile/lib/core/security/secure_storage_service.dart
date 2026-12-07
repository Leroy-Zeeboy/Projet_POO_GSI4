import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:riverpod_annotation/riverpod_annotation.dart';

part 'secure_storage_service.g.dart';

class SecureStorageService {
  SecureStorageService._();
  static final SecureStorageService _instance = SecureStorageService._();
  static SecureStorageService get instance => _instance;

  static final _storage = FlutterSecureStorage(
    aOptions: AndroidOptions(
      encryptedSharedPreferences: true,
      keyCipherAlgorithm: 'AES/GCM/NoPadding',
      storageCipherAlgorithm: 'AES/GCM/NoPadding',
    ),
    iOptions: IOSOptions(
      accessibility: KeychainAccessibility.first_unlock_this_device,
    ),
    lOptions: LinuxOptions(),
    wOptions: WindowsOptions(),
    mOptions: MacOsOptions(),
  );

  // Keys
  static const String _hmacSecretKey = 'hmac_secret_key';
  static const String _certPinKey = 'cert_pin_sha256';
  static const String _backupCertPinKey = 'backup_cert_pin_sha256';

  Future<void> initialize() async {
    // Ensure HMAC secret is stored
    if (await _storage.read(key: _hmacSecretKey) == null) {
      await setHmacSecret('voyagecam-secret-hmac-2026-dev');
    }
    // Ensure cert pins are stored
    if (await _storage.read(key: _certPinKey) == null) {
      await setCertPin('sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=');
    }
    if (await _storage.read(key: _backupCertPinKey) == null) {
      await setBackupCertPin('sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB=');
    }
  }

  // HMAC Secret for QR code verification
  Future<String?> getHmacSecret() => _storage.read(key: _hmacSecretKey);
  Future<void> setHmacSecret(String secret) => _storage.write(key: _hmacSecretKey, value: secret);

  // Certificate Pinning
  Future<String?> getCertPin() => _storage.read(key: _certPinKey);
  Future<void> setCertPin(String pin) => _storage.write(key: _certPinKey, value: pin);

  Future<String?> getBackupCertPin() => _storage.read(key: _backupCertPinKey);
  Future<void> setBackupCertPin(String pin) => _storage.write(key: _backupCertPinKey, value: pin);

  // Generic secure storage
  Future<String?> read(String key) => _storage.read(key: key);
  Future<void> write(String key, String value) => _storage.write(key: key, value: value);
  Future<void> delete(String key) => _storage.delete(key: key);
  Future<void> deleteAll() => _storage.deleteAll();
}

@riverpod
SecureStorageService secureStorage(SecureStorageRef ref) => SecureStorageService.instance;