import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import 'package:voyagecam_mobile/core/offline/local_database.dart';

class SyncPage extends ConsumerStatefulWidget {
  const SyncPage({super.key});

  @override
  ConsumerState<SyncPage> createState() => _SyncPageState();
}

class _SyncPageState extends ConsumerState<SyncPage> {
  int _pendingScans = 0;
  int _pendingBillets = 0;
  bool _syncing = false;
  String _lastSync = 'Jamais';
  List<String> _logs = [];

  @override
  void initState() {
    super.initState();
    _loadCounts();
  }

  Future<void> _loadCounts() async {
    final scans = await LocalDatabase.instance.getUnsyncedScans();
    final billets = await LocalDatabase.instance.getUnsyncedBillets();
    setState(() {
      _pendingScans = scans.length;
      _pendingBillets = billets.length;
    });
  }

  Future<void> _sync() async {
    setState(() => _syncing = true);
    _addLog('Début de la synchronisation...');

    try {
      // Sync scans
      final scans = await LocalDatabase.instance.getUnsyncedScans();
      for (final scan in scans) {
        _addLog('Envoi scan billet ${scan.billetId}...');
        await Future.delayed(const Duration(milliseconds: 200)); // Simulate API call
        await LocalDatabase.instance.markScanSynced(scan.id);
        _addLog('✓ Scan ${scan.billetId} synchronisé');
      }

      // Sync billets
      final billets = await LocalDatabase.instance.getUnsyncedBillets();
      for (final billet in billets) {
        _addLog('Envoi embarquement billet ${billet.billetId}...');
        await Future.delayed(const Duration(milliseconds: 200));
        await LocalDatabase.instance.markBilletSynced(billet.id);
        _addLog('✓ Embarquement ${billet.billetId} synchronisé');
      }

      _addLog('Synchronisation terminée avec succès');
      _lastSync = DateTime.now().toString().split('.')[0];
    } catch (e) {
      _addLog('Erreur: $e');
    } finally {
      setState(() {
        _syncing = false;
        _pendingScans = 0;
        _pendingBillets = 0;
      });
      await _loadCounts();
    }
  }

  void _addLog(String msg) {
    setState(() {
      _logs.insert(0, '[${DateTime.now().toString().split('.')[0]}] $msg');
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Synchronisation'),
        leading: IconButton(icon: const Icon(Icons.arrow_back), onPressed: () => context.go('/controleur')),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  children: [
                    Row(
                      children: [
                        Expanded(
                          child: _StatCard(
                            title: 'Scans en attente',
                            value: '$_pendingScans',
                            icon: Icons.qr_code_scanner,
                            color: Colors.blue,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: _StatCard(
                            title: 'Billets en attente',
                            value: '$_pendingBillets',
                            icon: Icons.confirmation_number,
                            color: Colors.orange,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 16),
                    Row(
                      children: [
                        Expanded(
                          child: _StatCard(
                            title: 'Dernière sync',
                            value: _lastSync.split(' ')[0],
                            icon: Icons.access_time,
                            color: Colors.green,
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 24),
            FilledButton.icon(
              onPressed: (_pendingScans == 0 && _pendingBillets == 0) || _syncing ? null : _sync,
              icon: _syncing
                  ? const SizedBox(width: 20, height: 20, child: CircularProgressIndicator(strokeWidth: 2, color: Colors.white))
                  : const Icon(Icons.sync),
              label: Text(_syncing ? 'Synchronisation...' : 'Synchroniser maintenant'),
              style: FilledButton.styleFrom(minimumSize: const Size(double.infinity, 56)),
            ),
            const SizedBox(height: 24),
            Text('Journal', style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold)),
            const SizedBox(height: 12),
            Expanded(
              child: _logs.isEmpty
                  ? Center(child: Text('Aucune activité', style: TextStyle(color: Colors.grey[500])))
                  : ListView.builder(
                      itemCount: _logs.length,
                      itemBuilder: (context, index) => ListTile(
                        dense: true,
                        leading: const Icon(Icons.terminal, size: 18),
                        title: Text(_logs[index], style: const TextStyle(fontFamily: 'monospace', fontSize: 12)),
                      ),
                    ),
            ),
          ],
        ),
      ),
    );
  }
}

class _StatCard extends StatelessWidget {
  final String title;
  final String value;
  final IconData icon;
  final Color color;

  const _StatCard({required this.title, required this.value, required this.icon, required this.color});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(color: color.withOpacity(0.1), borderRadius: BorderRadius.circular(12)),
      child: Column(
        children: [
          Icon(icon, color: color, size: 24),
          const SizedBox(height: 8),
          Text(value, style: TextStyle(fontSize: 28, fontWeight: FontWeight.bold, color: color)),
          Text(title, style: TextStyle(fontSize: 12, color: color.withOpacity(0.8))),
        ],
      ),
    );
  }
}