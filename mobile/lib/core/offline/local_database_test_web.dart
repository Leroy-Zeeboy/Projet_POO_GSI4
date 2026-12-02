// Web stub for test database - uses plain NativeDatabase.memory()

import 'package:drift/drift.dart';
import 'package:drift/native.dart';

/// Opens a test database connection (web version - no FFI)
QueryExecutor openTestConnection() {
  // Use in-memory database for tests
  return NativeDatabase.memory();
}

/// Opens a file-based test database connection (web version - not used)
QueryExecutor _openTestFileConnection(String path) {
  // Use in-memory database for tests on web
  return NativeDatabase.memory();
}