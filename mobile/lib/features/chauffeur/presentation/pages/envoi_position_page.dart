import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:geolocator/geolocator.dart';

class EnvoiPositionPage extends ConsumerStatefulWidget {
  final String departId;
  const EnvoiPositionPage({super.key, required this.departId});

  @override
  ConsumerState<EnvoiPositionPage> createState() => _EnvoiPositionPageState();
}

class _EnvoiPositionPageState extends ConsumerState<EnvoiPositionPage> {
  Position? _currentPosition;
  double _speed = 0;
  double _heading = 0;
  bool _sending = true;
  int _sentCount = 0;
  String _lastSent = 'Jamais';
  String _eta = 'Calcul...';

  @override
  void initState() {
    super.initState();
    _startLocationUpdates();
  }

  Future<void> _startLocationUpdates() async {
    final permission = await Geolocator.checkPermission();
    if (permission == LocationPermission.denied || permission == LocationPermission.deniedForever) {
      await Geolocator.requestPermission();
    }

    Geolocator.getPositionStream(
      locationSettings: const LocationSettings(
        accuracy: LocationAccuracy.high,
        distanceFilter: 10,
      ),
    ).listen((position) {
      if (mounted) {
        setState(() {
          _currentPosition = position;
          _speed = position.speed * 3.6; // m/s to km/h
          _heading = position.heading;
        });
      }
    });

    _startSendingLoop();
  }

  void _startSendingLoop() {
    Future.doWhile(() async {
      await Future.delayed(const Duration(seconds: 30));
      if (mounted && _sending && _currentPosition != null) {
        _sendPosition();
        return true;
      }
      return false;
    });
  }

  void _sendPosition() {
    // In real app, send to Kafka via API
    setState(() {
      _sentCount++;
      _lastSent = 'À l\'instant';
      _eta = _calculateETA();
    });
  }

  String _calculateETA() {
    if (_currentPosition == null) return 'Calcul...';
    // Mock ETA calculation
    final remainingMinutes = (30 * (1 - 0.5)).round(); // Mock
    final now = DateTime.now().add(Duration(minutes: remainingMinutes));
    return '${now.hour.toString().padLeft(2, '0')}:${now.minute.toString().padLeft(2, '0')}';
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('Envoi position - ${widget.departId}'),
        leading: IconButton(
          icon: const Icon(Icons.arrow_back),
          onPressed: () {
            setState(() => _sending = false);
            context.go('/chauffeur');
          },
        ),
        actions: [
          IconButton(
            icon: Icon(_sending ? Icons.pause : Icons.play_arrow),
            onPressed: () => setState(() => _sending = !_sending),
          ),
        ],
      ),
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
                          width: 60,
                          height: 60,
                          decoration: BoxDecoration(
                            color: _sending ? Colors.green[100] : Colors.grey[100],
                            borderRadius: BorderRadius.circular(16),
                          ),
                          child: Icon(
                            _sending ? Icons.gps_fixed : Icons.gps_off,
                            color: _sending ? Colors.green[700] : Colors.grey[600],
                            size: 30,
                          ),
                        ),
                        const SizedBox(width: 16),
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                _sending ? 'Envoi actif' : 'En pause',
                                style: Theme.of(context).textTheme.titleLarge?.copyWith(
                                      fontWeight: FontWeight.bold,
                                      color: _sending ? Colors.green[700] : Colors.grey[700],
                                    ),
                              ),
                              Text(
                                'Toutes les 30 secondes vers Kafka',
                                style: Theme.of(context).textTheme.bodyMedium?.copyWith(color: Colors.grey[600]),
                              ),
                            ],
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),
            Row(
              children: [
                Expanded(child: _InfoCard(title: 'Vitesse', value: '${_speed.toStringAsFixed(1)} km/h', icon: Icons.speed, color: Colors.blue)),
                const SizedBox(width: 12),
                Expanded(child: _InfoCard(title: 'Cap', value: '${_heading.toStringAsFixed(0)}°', icon: Icons.explore, color: Colors.orange)),
              ],
            ),
            const SizedBox(height: 12),
            Row(
              children: [
                Expanded(child: _InfoCard(title: 'Envois', value: '$_sentCount', icon: Icons.send, color: Colors.purple)),
                const SizedBox(width: 12),
                Expanded(child: _InfoCard(title: 'Dernier envoi', value: _lastSent, icon: Icons.access_time, color: Colors.green)),
              ],
            ),
            const SizedBox(height: 12),
            Row(
              children: [
                Expanded(child: _InfoCard(title: 'ETA estimée', value: _eta, icon: Icons.schedule, color: Colors.red)),
              ],
            ),
            const SizedBox(height: 24),
            if (_currentPosition != null)
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('Position actuelle', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
                      const SizedBox(height: 8),
                      Text('Lat: ${_currentPosition!.latitude.toStringAsFixed(6)}'),
                      Text('Lng: ${_currentPosition!.longitude.toStringAsFixed(6)}'),
                      Text('Précision: ${_currentPosition!.accuracy.toStringAsFixed(1)} m'),
                      Text('Altitude: ${_currentPosition!.altitude.toStringAsFixed(1)} m'),
                    ],
                  ),
                ),
              )
            else
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(32),
                  child: Column(
                    children: [
                      CircularProgressIndicator(color: Colors.blue[600]),
                      const SizedBox(height: 16),
                      Text('Acquisition GPS...', style: TextStyle(color: Colors.grey[600])),
                    ],
                  ),
                ),
              ),
            const Spacer(),
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(color: Colors.blue[50], borderRadius: BorderRadius.circular(12)),
              child: Row(
                children: [
                  Icon(Icons.info_outline, color: Colors.blue[700]),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Text(
                      'La position est envoyée au service de géolocalisation via Kafka pour le calcul de l\'ETA temps réel.',
                      style: TextStyle(color: Colors.blue[800], fontSize: 13),
                    ),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _InfoCard extends StatelessWidget {
  final String title;
  final String value;
  final IconData icon;
  final Color color;

  const _InfoCard({required this.title, required this.value, required this.icon, required this.color});

  @override
  Widget build(BuildContext context) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            Icon(icon, color: color, size: 24),
            const SizedBox(height: 8),
            Text(value, style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold, color: color)),
            Text(title, style: TextStyle(fontSize: 12, color: color.withOpacity(0.8))),
          ],
        ),
      ),
    );
  }
}