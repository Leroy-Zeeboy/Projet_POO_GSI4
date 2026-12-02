import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';

class SearchDepartsPage extends ConsumerStatefulWidget {
  const SearchDepartsPage({super.key});

  @override
  ConsumerState<SearchDepartsPage> createState() => _SearchDepartsPageState();
}

class _SearchDepartsPageState extends ConsumerState<SearchDepartsPage> {
  final _formKey = GlobalKey<FormState>();
  String? _gareDepartId;
  String? _gareArriveeId;
  DateTime _dateDepart = DateTime.now().add(const Duration(days: 1));
  bool _loading = false;

  final _gares = [
    {'id': '1', 'nom': 'Gare Yaoundé', 'ville': 'Yaoundé'},
    {'id': '2', 'nom': 'Gare Douala', 'ville': 'Douala'},
    {'id': '3', 'nom': 'Gare Bafoussam', 'ville': 'Bafoussam'},
    {'id': '4', 'nom': 'Gare Ebolowa', 'ville': 'Ebolowa'},
  ];

  @override
  Widget build(BuildContext context) {
    final garesArrivee = _gares.where((g) => g['id'] != _gareDepartId).toList();

    return Scaffold(
      appBar: AppBar(title: const Text('Rechercher un trajet')),
      body: Form(
        key: _formKey,
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            DropdownButtonFormField<String>(
              value: _gareDepartId,
              decoration: const InputDecoration(labelText: 'Gare de départ *'),
              items: _gares.map((g) => DropdownMenuItem(value: g['id'], child: Text('${g['nom']} (${g['ville']})'))).toList(),
              onChanged: (v) => setState(() => _gareDepartId = v),
              validator: (v) => v == null ? 'Sélectionnez une gare' : null,
            ),
            const SizedBox(height: 16),
            DropdownButtonFormField<String>(
              value: _gareArriveeId,
              decoration: const InputDecoration(labelText: 'Gare d\'arrivée *'),
              items: garesArrivee.map((g) => DropdownMenuItem(value: g['id'], child: Text('${g['nom']} (${g['ville']})'))).toList(),
              onChanged: (v) => setState(() => _gareArriveeId = v),
              validator: (v) => v == null ? 'Sélectionnez une gare' : null,
            ),
            const SizedBox(height: 16),
            InkWell(
              onTap: () async {
                final date = await showDatePicker(
                  context: context,
                  initialDate: _dateDepart,
                  firstDate: DateTime.now(),
                  lastDate: DateTime.now().add(const Duration(days: 90)),
                );
                if (date != null) setState(() => _dateDepart = date);
              },
              child: InputDecorator(
                decoration: const InputDecoration(labelText: 'Date de départ *', suffixIcon: Icon(Icons.calendar_today)),
                child: Text(DateFormat('dd/MM/yyyy').format(_dateDepart)),
              ),
            ),
            const SizedBox(height: 24),
            FilledButton(
              onPressed: _loading ? null : _search,
              style: FilledButton.styleFrom(padding: const EdgeInsets.symmetric(vertical: 16)),
              child: _loading
                  ? const SizedBox(height: 20, width: 20, child: CircularProgressIndicator(strokeWidth: 2, color: Colors.white))
                  : const Text('Rechercher', style: TextStyle(fontSize: 18)),
            ),
            const SizedBox(height: 24),
            if (_results.isNotEmpty) ...[
              Text('Résultats (${_results.length})', style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold)),
              const SizedBox(height: 16),
              ..._results.map((r) => _buildResultCard(r)),
            ],
          ],
        ),
      ),
    );
  }

  final List<_SearchResult> _results = [
    _SearchResult(
      departId: 'dep1',
      ligne: 'Yaoundé → Douala',
      heureDepart: '08:00',
      heureArrivee: '11:30',
      bus: 'LT-1234 (VIP)',
      placesDispo: 23,
      prix: 15000,
    ),
    _SearchResult(
      departId: 'dep2',
      ligne: 'Yaoundé → Douala',
      heureDepart: '10:00',
      heureArrivee: '13:30',
      bus: 'LT-5678 (Classique)',
      placesDispo: 45,
      prix: 10000,
    ),
  ];

  void _search() {
    if (!_formKey.currentState!.validate()) return;
    setState(() => _loading = true);
    Future.delayed(const Duration(seconds: 1), () {
      setState(() => _loading = false);
      // Results already mocked
    });
  }

  Widget _buildResultCard(_SearchResult r) {
    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Chip(label: Text(r.bus.split(' ').last.replaceAll('(', '').replaceAll(')', ''))),
                const Spacer(),
                Text('${r.placesDispo} places', style: TextStyle(color: r.placesDispo > 10 ? Colors.green : Colors.orange, fontWeight: FontWeight.bold)),
              ],
            ),
            const SizedBox(height: 8),
            Text(r.ligne, style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
            const SizedBox(height: 4),
            Text('${r.heureDepart} - ${r.heureArrivee} • ${r.bus}'),
            const SizedBox(height: 12),
            Row(
              children: [
                Text('${r.prix.toString()} FCFA', style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold, color: Colors.blue[700])),
                const Spacer(),
                FilledButton(
                  onPressed: r.placesDispo > 0 ? () => context.go('/voyageur/siege/${r.departId}') : null,
                  child: const Text('Réserver'),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _SearchResult {
  final String departId;
  final String ligne;
  final String heureDepart;
  final String heureArrivee;
  final String bus;
  final int placesDispo;
  final int prix;

  _SearchResult({
    required this.departId,
    required this.ligne,
    required this.heureDepart,
    required this.heureArrivee,
    required this.bus,
    required this.placesDispo,
    required this.prix,
  });
}