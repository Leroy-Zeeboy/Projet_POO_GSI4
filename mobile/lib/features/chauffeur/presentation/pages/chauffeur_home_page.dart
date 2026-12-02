import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:permission_handler/permission_handler.dart';

class ChauffeurHomePage extends ConsumerWidget {
  const ChauffeurHomePage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final departs = [
      _DepartInfo(id: 'dep1', ligne: 'Yaoundé → Douala', heure: '08:00', bus: 'LT-1234', statut: 'EN_COURS'),
      _DepartInfo(id: 'dep2', ligne: 'Douala → Bafoussam', heure: '14:00', bus: 'LT-1234', statut: 'PLANIFIE'),
    ];

    return Scaffold(
      appBar: AppBar(
        title: const Text('Mode Chauffeur'),
        automaticallyImplyLeading: false,
        actions: [
          IconButton(icon: const Icon(Icons.logout), onPressed: () => context.go('/profile-selector')),
        ],
      ),
      body: Column(
        children: [
          Container(
            width: double.infinity,
            padding: const EdgeInsets.all(16),
            color: Colors.green[50],
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Icon(Icons.gps_fixed, color: Colors.green[700]),
                    const SizedBox(width: 8),
                    Text('Envoi position GPS activé', style: TextStyle(fontWeight: FontWeight.bold, color: Colors.green[800])),
                  ],
                ),
                const SizedBox(height: 8),
                Text('Position envoyée toutes les 30 secondes pendant le trajet', style: TextStyle(color: Colors.green[700])),
              ],
            ),
          ),
          Expanded(
            child: ListView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: departs.length,
              itemBuilder: (context, index) {
                final d = departs[index];
                final isActive = d.statut == 'EN_COURS';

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
                              decoration: BoxDecoration(
                                color: isActive ? Colors.green[100] : Colors.grey[100],
                                borderRadius: BorderRadius.circular(20),
                              ),
                              child: Text(
                                d.statut,
                                style: TextStyle(
                                  color: isActive ? Colors.green[700] : Colors.grey[700],
                                  fontWeight: FontWeight.w500,
                                ),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 8),
                        Row(
                          children: [
                            _StatChip(icon: Icons.access_time, label: d.heure, color: Colors.blue),
                            const SizedBox(width: 12),
                            _StatChip(icon: Icons.directions_bus, label: d.bus, color: Colors.orange),
                          ],
                        ),
                        const SizedBox(height: 16),
                        if (isActive)
                          FilledButton.icon(
                            onPressed: () => _startPositionSharing(context, d.id),
                            icon: const Icon(Icons.my_location),
                            label: const Text('Démarrer l\'envoi de position'),
                            style: FilledButton.styleFrom(
                              minimumSize: const Size(double.infinity, 48),
                              backgroundColor: Colors.green[700],
                            ),
                          )
                        else
                          OutlinedButton.icon(
                            onPressed: () {},
                            icon: const Icon(Icons.schedule),
                            label: const Text('Trajet planifié'),
                            style: OutlinedButton.styleFrom(minimumSize: const Size(double.infinity, 48)),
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
    );
  }

  Future<void> _startPositionSharing(BuildContext context, String departId) async {
    final status = await Permission.locationWhenInUse.request();
    if (status.isGranted) {
      if (context.mounted) context.go('/chauffeur/position/$departId');
    } else {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Permission de localisation requise')),
        );
      }
    }
  }
}

class _DepartInfo {
  final String id;
  final String ligne;
  final String heure;
  final String bus;
  final String statut;

  _DepartInfo({required this.id, required this.ligne, required this.heure, required this.bus, required this.statut});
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