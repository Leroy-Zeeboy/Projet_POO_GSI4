// Test database implementation using sqflite_common_ffi for desktop testing
// This file is imported in local_database.dart
// Web stub is in local_database_test_web.dart

import 'package:drift/drift.dart';
import 'package:drift/native.dart';
import 'package:sqflite_common_ffi/sqflite_ffi.dart';
import 'package:path/path.dart' as p;
import 'dart:io' show Platform, File;

/// Opens a test database connection using FFI SQLite (for desktop testing)
/// Falls back to NativeDatabase.memory() if FFI is not available
QueryExecutor openTestConnection() {
  // Initialize FFI database factory for desktop platforms
  try {
    if (Platform.isLinux || Platform.isWindows || Platform.isMacOS) {
      sqfliteFfiInit();
      databaseFactory = databaseFactoryFfi;
    }
  } catch (_) {
    // Platform not available (e.g., web), use default
  }

  // Use in-memory database for tests
  return NativeDatabase.memory();
}

/// Opens a file-based test database connection (if needed for persistence)
QueryExecutor _openTestFileConnection(String path) {
  try {
    if (Platform.isLinux || Platform.isWindows || Platform.isMacOS) {
      sqfliteFfiInit();
      databaseFactory = databaseFactoryFfi;
    }
  } catch (_) {
    // Platform not available (e.g., web), use default
  }

  final file = File(path);
  return NativeDatabase.createInBackground(file);
}