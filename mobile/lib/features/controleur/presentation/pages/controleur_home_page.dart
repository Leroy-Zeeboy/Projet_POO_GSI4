import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

class ControleurHomePage extends ConsumerWidget {
  const ControleurHomePage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final departs = [
      _DepartInfo(id: 'dep1', ligne: 'Yaoundé → Douala', heure: '08:00', bus: 'LT-1234', places: 50, embarques: 38),
      _DepartInfo(id: 'dep2', ligne: 'Douala → Bafoussam', heure: '10:00', bus: 'LT-5678', places: 45, embarques: 22),
      _DepartInfo(id: 'dep3', ligne: 'Yaoundé → Ebolowa', heure: '14:00', bus: 'LT-9012', places: 50, embarques: 15),
    ];

    return Scaffold(
      appBar: AppBar(
        title: const Text('Mode Contrôleur'),
        automaticallyImplyLeading: false,
        actions: [
          IconButton(icon: const Icon(Icons.sync), onPressed: () => context.go('/controleur/sync')),
          IconButton(icon: const Icon(Icons.logout), onPressed: () => context.go('/profile-selector')),
        ],
      ),
      body: Column(
        children: [
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(16),
            color: Colors.orange[50],
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Icon(Icons.info_outline, color: Colors.orange[700]),
                    const SizedBox(width: 8),
                    Text('Mode hors ligne activé', style: TextStyle(fontWeight: FontWeight.bold, color: Colors.orange[800])),
                  ],
                ),
                const SizedBox(height: 8),
                Text('Les billets sont stockés localement. Synchronisez quand le réseau revient.', style: TextStyle(color: Colors.orange[700])),
              ],
            ),
          ),
          Expanded(
            child: ListView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: departs.length,
              itemBuilder: (context, index) {
                final d = departs[index];
                return Card(
                  margin: const EdgeInsets.only(bottom: 12),
                  child: Padding(
                    padding: const EdgeInsets.all(16),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            Expanded(child: Text(d.ligne, style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold))),
                            Container(
                              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
                              decoration: BoxDecoration(color: Colors.blue[100], borderRadius: BorderRadius.circular(20)),
                              child: Text(d.bus, style: TextStyle(color: Colors.blue[700], fontWeight: FontWeight.w500)),
                            ),
                          ],
                        ),
                        const SizedBox(height: 8),
                        Row(
                          children: [
                            _StatChip(icon: Icons.access_time, label: d.heure, color: Colors.blue),
                            const SizedBox(width: 12),
                            _StatChip(icon: Icons.event_seat, label: '${d.embarques}/${d.places}', color: Colors.green),
                          ],
                        ),
                        const SizedBox(height: 16),
                        FilledButton.icon(
                          onPressed: () => context.go('/controleur/scan/${d.id}'),
                          icon: const Icon(Icons.qr_code_scanner),
                          label: const Text('Démarrer le contrôle'),
                          style: FilledButton.styleFrom(minimumSize: const Size(double.infinity, 48), backgroundColor: Colors.orange[700]),
                        ),
                      ],
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
      bottomNavigationBar: BottomNavigationBar(
        currentIndex: 0,
        onTap: (index) {
          if (index == 1) context.go('/controleur/sync');
        },
        items: const [
          BottomNavigationBarItem(icon: Icon(Icons.list), label: 'Départs'),
          BottomNavigationBarItem(icon: Icon(Icons.sync), label: 'Synchroniser'),
        ],
      ),
    );
  }
}

class _DepartInfo {
  final String id;
  final String ligne;
  final String heure;
  final String bus;
  final int places;
  final int embarques;

  _DepartInfo({required this.id, required this.ligne, required this.heure, required this.bus, required this.places, required this.embarques});
}

class _StatChip extends StatelessWidget {
  final IconData icon;
  final String label;
  final Color color;

  const _StatChip({required this.icon, required this.label, required this.color});

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
      decoration: BoxDecoration(color: color.withOpacity(0.1), borderRadius: BorderRadius.circular(20)),
      child: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(icon, size: 16, color: color),
          const SizedBox(width: 6),
          Text(label, style: TextStyle(color: color, fontWeight: FontWeight.w500)),
        ],
      ),
    );
  }
}