import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

class SuiviBusPage extends ConsumerStatefulWidget {
  final String departId;
  const SuiviBusPage({super.key, required this.departId});

  @override
  ConsumerState<SuiviBusPage> createState() => _SuiviBusPageState();
}

class _SuiviBusPageState extends ConsumerState<SuiviBusPage> {
  double _progress = 0.45;
  String _eta = '11:25';
  String _lastUpdate = 'Il y a 30s';

  @override
  void initState() {
    super.initState();
    _startSimulation();
  }

  void _startSimulation() {
    Future.doWhile(() async {
      await Future.delayed(const Duration(seconds: 30));
      if (mounted) {
        setState(() {
          _progress = (_progress + 0.02).clamp(0.0, 1.0);
          _lastUpdate = 'À l\'instant';
        });
        return _progress < 1.0;
      }
      return false;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Suivi du bus')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            Card(
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Column(
                  children: [
                    Row(
                      children: [
                        Container(
                          width: 48,
                          height: 48,
                          decoration: BoxDecoration(color: Colors.blue[100], borderRadius: BorderRadius.circular(12)),
                          child: Icon(Icons.directions_bus, color: Colors.blue[700], size: 24),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text('Yaoundé → Douala', style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold)),
                              Text('Bus LT-1234 (VIP) • Siège 12', style: Theme.of(context).textTheme.bodyMedium?.copyWith(color: Colors.grey[600])),
                            ],
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 20),
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Text('Progression', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
                            Text('${(_progress * 100).toInt()}%', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold, color: Colors.blue[700])),
                          ],
                        ),
                        const SizedBox(height: 8),
                        ClipRRect(
                          borderRadius: BorderRadius.circular(8),
                          child: LinearProgressIndicator(
                            value: _progress,
                            minHeight: 12,
                            backgroundColor: Colors.grey[200],
                            color: Colors.blue[600],
                          ),
                        ),
                        const SizedBox(height: 12),
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text('Arrivée estimée', style: TextStyle(color: Colors.grey[600], fontSize: 12)),
                                Text(_eta, style: Theme.of(context).textTheme.headlineSmall?.copyWith(fontWeight: FontWeight.bold, color: Colors.blue[700])),
                              ],
                            ),
                            Column(
                              crossAxisAlignment: CrossAxisAlignment.end,
                              children: [
                                Text('Dernière mise à jour', style: TextStyle(color: Colors.grey[600], fontSize: 12)),
                                Text(_lastUpdate, style: Theme.of(context).textTheme.bodyMedium?.copyWith(fontWeight: FontWeight.w500)),
                              ],
                            ),
                          ],
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 24),
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text('Carte du trajet', style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold)),
                    const SizedBox(height: 16),
                    Container(
                      height: 250,
                      decoration: BoxDecoration(
                        borderRadius: BorderRadius.circular(12),
                        border: Border.all(color: Colors.grey[300]!),
                        color: Colors.grey[100],
                      ),
                      child: Stack(
                        children: [
                          Center(
                            child: Column(
                              mainAxisAlignment: MainAxisAlignment.center,
                              children: [
                                Icon(Icons.map, size: 64, color: Colors.grey[400]),
                                const SizedBox(height: 8),
                                Text('Carte OpenStreetMap / Leaflet', style: TextStyle(color: Colors.grey[600])),
                                Text('(Intégration Leaflet à faire)', style: TextStyle(color: Colors.grey[500], fontSize: 12)),
                              ],
                            ),
                          ),
                          Positioned(
                            left: 20,
                            top: 20 + (250 - 40) * _progress,
                            child: Container(
                              width: 16,
                              height: 16,
                              decoration: BoxDecoration(color: Colors.blue[600], shape: BoxShape.circle, border: Border.all(color: Colors.white, width: 3)),
                            ),
                          ),
                        ],
                      ),
                    ),
                  ],
                ),
              ),
            ),
            const Spacer(),
            Text('Mise à jour automatique toutes les 30 secondes', style: Theme.of(context).textTheme.bodySmall?.copyWith(color: Colors.grey[500])),
          ],
        ),
      ),
    );
  }
}