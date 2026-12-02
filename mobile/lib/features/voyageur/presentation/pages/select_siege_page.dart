import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

class SelectSiegePage extends ConsumerStatefulWidget {
  final String departId;
  const SelectSiegePage({super.key, required this.departId});

  @override
  ConsumerState<SelectSiegePage> createState() => _SelectSiegePageState();
}

class _SelectSiegePageState extends ConsumerState<SelectSiegePage> {
  String? _selectedSiegeId;
  int _countdown = 600; // 10 minutes

  final List<_Siege> _sieges = List.generate(50, (i) => _Siege(
    id: 'siege${i + 1}',
    numero: i + 1,
    statut: i < 10 ? 'LIBRE' : (i < 15 ? 'BLOQUE' : 'OCCUPE'),
  ));

  @override
  void initState() {
    super.initState();
    _startCountdown();
  }

  void _startCountdown() {
    Future.doWhile(() async {
      await Future.delayed(const Duration(seconds: 1));
      if (mounted && _countdown > 0) {
        setState(() => _countdown--);
        return true;
      }
      return false;
    });
  }

  @override
  Widget build(BuildContext context) {
    final siegesLibres = _sieges.where((s) => s.statut == 'LIBRE').length;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Choisir votre siège'),
        actions: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: Center(
              child: Text(
                '${(_countdown ~/ 60).toString().padLeft(2, '0')}:${(_countdown % 60).toString().padLeft(2, '0')}',
                style: const TextStyle(fontFamily: 'monospace', fontWeight: FontWeight.bold, fontSize: 16),
              ),
            ),
          ),
        ],
      ),
      body: Column(
        children: [
          Padding(
            padding: const EdgeInsets.all(16),
            child: Row(
              children: [
                _LegendItem(color: Colors.grey[300]!, label: 'Libre ($siegesLibres)'),
                const SizedBox(width: 16),
                _LegendItem(color: Colors.orange[300]!, label: 'Bloqué'),
                const SizedBox(width: 16),
                _LegendItem(color: Colors.red[300]!, label: 'Occupé'),
                const SizedBox(width: 16),
                _LegendItem(color: Colors.blue[300]!, label: 'Sélectionné', border: true),
              ],
            ),
          ),
          Expanded(
            child: GridView.builder(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: 5,
                childAspectRatio: 1,
                crossAxisSpacing: 8,
                mainAxisSpacing: 8,
              ),
              itemCount: _sieges.length,
              itemBuilder: (context, index) {
                final siege = _sieges[index];
                final isSelected = _selectedSiegeId == siege.id;
                final isAvailable = siege.statut == 'LIBRE';

                return GestureDetector(
                  onTap: isAvailable ? () => setState(() => _selectedSiegeId = siege.id) : null,
                  child: AnimatedContainer(
                    duration: const Duration(milliseconds: 200),
                    decoration: BoxDecoration(
                      color: isSelected
                          ? Colors.blue[300]
                          : siege.statut == 'LIBRE'
                              ? Colors.grey[300]
                              : siege.statut == 'BLOQUE'
                                  ? Colors.orange[300]
                                  : Colors.red[300],
                      borderRadius: BorderRadius.circular(8),
                      border: isSelected ? Border.all(color: Colors.blue[700]!, width: 3) : null,
                    ),
                    child: Center(
                      child: Text(
                        '${siege.numero}',
                        style: TextStyle(
                          fontWeight: FontWeight.bold,
                          color: isSelected || siege.statut == 'OCCUPE' ? Colors.white : Colors.black87,
                        ),
                      ),
                    ),
                  ),
                );
              },
            ),
          ),
          if (_selectedSiegeId != null)
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: Colors.white,
                boxShadow: [BoxShadow(color: Colors.black12, blurRadius: 8, offset: Offset(0, -2))],
              ),
              child: Row(
                children: [
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('Siège $_selectedSiegeId sélectionné', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
                        Text('Bloqué pour ${(_countdown ~/ 60).toString().padLeft(2, '0')}:${(_countdown % 60).toString().padLeft(2, '0')}',
                            style: Theme.of(context).textTheme.bodyMedium?.copyWith(color: Colors.orange[700], fontWeight: FontWeight.w500)),
                      ],
                    ),
                  ),
                  FilledButton(
                    onPressed: () => context.go('/voyageur/paiement/${widget.departId}/$_selectedSiegeId'),
                    child: const Text('Continuer'),
                  ),
                ],
              ),
            ),
        ],
      ),
    );
  }
}

class _LegendItem extends StatelessWidget {
  final Color color;
  final String label;
  final bool border;

  const _LegendItem({required this.color, required this.label, this.border = false});

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Container(
          width: 20,
          height: 20,
          decoration: BoxDecoration(
            color: color,
            borderRadius: BorderRadius.circular(4),
            border: border ? Border.all(color: Colors.blue[700]!, width: 2) : null,
          ),
        ),
        const SizedBox(width: 6),
        Text(label, style: const TextStyle(fontSize: 12)),
      ],
    );
  }
}

class _Siege {
  final String id;
  final int numero;
  final String statut; // LIBRE, BLOQUE, OCCUPE

  _Siege({required this.id, required this.numero, required this.statut});
}