import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

class PaiementPage extends ConsumerStatefulWidget {
  final String departId;
  final String siegeId;
  const PaiementPage({super.key, required this.departId, required this.siegeId});

  @override
  ConsumerState<PaiementPage> createState() => _PaiementPageState();
}

class _PaiementPageState extends ConsumerState<PaiementPage> {
  final _formKey = GlobalKey<FormState>();
  final _nomController = TextEditingController();
  final _prenomController = TextEditingController();
  final _telephoneController = TextEditingController();
  final _emailController = TextEditingController();
  final _cniController = TextEditingController();
  final _contactUrgenceNomController = TextEditingController();
  final _contactUrgenceTelController = TextEditingController();
  final _dateNaissanceController = TextEditingController();
  bool _isEnfant = false;

  String _modePaiement = 'MTN_MOMO';
  final _numeroMomoController = TextEditingController();

  bool _loading = false;
  bool _processing = false;

  final _modesPaiement = [
    {'value': 'MTN_MOMO', 'label': 'MTN MoMo', 'icon': Icons.phone_android},
    {'value': 'ORANGE_MONEY', 'label': 'Orange Money', 'icon': Icons.phone_android},
    {'value': 'ESPECES', 'label': 'Espèces au guichet', 'icon': Icons.payments},
  ];

  @override
  void dispose() {
    _nomController.dispose();
    _prenomController.dispose();
    _telephoneController.dispose();
    _emailController.dispose();
    _cniController.dispose();
    _contactUrgenceNomController.dispose();
    _contactUrgenceTelController.dispose();
    _dateNaissanceController.dispose();
    _numeroMomoController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final montant = _isEnfant ? 7500 : 15000;

    return Scaffold(
      appBar: AppBar(title: const Text('Paiement')),
      body: Form(
        key: _formKey,
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            _buildStepIndicator(),
            const SizedBox(height: 24),
            Text('Informations passager', style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold)),
            const SizedBox(height: 16),
            _buildPassengerFields(),
            const SizedBox(height: 24),
            Text('Mode de paiement', style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold)),
            const SizedBox(height: 16),
            _buildPaymentMethods(),
            if (_modePaiement != 'ESPECES') ...[
              const SizedBox(height: 16),
              TextFormField(
                controller: _numeroMomoController,
                decoration: const InputDecoration(labelText: 'Numéro Mobile Money *', hintText: '6XX XXXX XX'),
                keyboardType: TextInputType.phone,
                validator: (v) => v == null || v.isEmpty ? 'Requis' : null,
              ),
            ],
            if (_modePaiement == 'ESPECES') ...[
              const SizedBox(height: 16),
              Container(
                padding: const EdgeInsets.all(16),
                decoration: BoxDecoration(color: Colors.amber[50], borderRadius: BorderRadius.circular(12), border: Border.all(color: Colors.amber[200]!)),
                child: Row(
                  children: [
                    Icon(Icons.info_outline, color: Colors.amber[700]),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Text(
                        'Présentez-vous au guichet dans les 10 minutes pour payer. Votre siège sera libéré après ce délai.',
                        style: TextStyle(color: Colors.amber[800]),
                      ),
                    ),
                  ],
                ),
              ),
            ],
            const SizedBox(height: 24),
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Column(
                  children: [
                    _buildSummaryRow('Montant', '${montant.toString()} FCFA'),
                    if (_isEnfant) _buildSummaryRow('Tarif enfant', '-50%', color: Colors.green),
                    const Divider(),
                    _buildSummaryRow('Total', '${montant.toString()} FCFA', isTotal: true),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 24),
            FilledButton(
              onPressed: (_loading || _processing) ? null : _submit,
              style: FilledButton.styleFrom(padding: const EdgeInsets.symmetric(vertical: 16)),
              child: _processing
                  ? const SizedBox(height: 20, width: 20, child: CircularProgressIndicator(strokeWidth: 2, color: Colors.white))
                  : _loading
                      ? const Text('Création réservation...', style: TextStyle(fontSize: 18))
                      : Text('Payer ${montant.toString()} FCFA', style: const TextStyle(fontSize: 18)),
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildStepIndicator() {
    return Row(
      children: [
        _StepCircle(number: 1, completed: true, label: 'Siège'),
        Expanded(child: Container(height: 2, color: Colors.green)),
        _StepCircle(number: 2, active: true, label: 'Paiement'),
        Expanded(child: Container(height: 2, color: Colors.grey[300])),
        _StepCircle(number: 3, label: 'Billet'),
      ],
    );
  }

  Widget _buildPassengerFields() {
    return Column(
      children: [
        Row(
          children: [
            Expanded(child: _buildField(_nomController, 'Nom *')),
            const SizedBox(width: 12),
            Expanded(child: _buildField(_prenomController, 'Prénom *')),
          ],
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            Expanded(child: _buildField(_telephoneController, 'Téléphone *', keyboard: TextInputType.phone)),
            const SizedBox(width: 12),
            Expanded(child: _buildField(_emailController, 'Email', keyboard: TextInputType.emailAddress)),
          ],
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            Expanded(child: _buildField(_cniController, 'CNI *')),
            const SizedBox(width: 12),
            Expanded(child: _buildField(_dateNaissanceController, 'Naissance', readOnly: true, onTap: _pickDate)),
          ],
        ),
        const SizedBox(height: 12),
        Row(
          children: [
            Expanded(child: _buildField(_contactUrgenceNomController, 'Contact urgence - Nom *')),
            const SizedBox(width: 12),
            Expanded(child: _buildField(_contactUrgenceTelController, 'Contact urgence - Tel *', keyboard: TextInputType.phone)),
          ],
        ),
        const SizedBox(height: 12),
        CheckboxListTile(
          title: const Text('Tarif enfant (-50%)'),
          value: _isEnfant,
          onChanged: (v) => setState(() => _isEnfant = v ?? false),
          controlAffinity: ListTileControlAffinity.leading,
          contentPadding: EdgeInsets.zero,
        ),
      ],
    );
  }

  Widget _buildField(TextEditingController controller, String label,
      {TextInputType? keyboard, bool readOnly = false, VoidCallback? onTap}) {
    return TextFormField(
      controller: controller,
      decoration: InputDecoration(labelText: label),
      keyboardType: keyboard,
      readOnly: readOnly,
      onTap: onTap,
      validator: (v) => (v == null || v.isEmpty) && label.endsWith('*') ? 'Requis' : null,
    );
  }

  Widget _buildPaymentMethods() {
    return Column(
      children: _modesPaiement.map((m) {
        final selected = _modePaiement == m['value'];
        return RadioListTile<String>(
          value: m['value'] as String,
          groupValue: _modePaiement,
          onChanged: (v) => setState(() => _modePaiement = v!),
          title: Text(m['label'] as String),
          secondary: Icon(m['icon'] as IconData, color: selected ? Colors.blue : Colors.grey),
          activeColor: Colors.blue,
          contentPadding: EdgeInsets.zero,
        );
      }).toList(),
    );
  }

  Widget _buildSummaryRow(String label, String value, {bool isTotal = false, Color? color}) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(label, style: TextStyle(fontWeight: isTotal ? FontWeight.bold : FontWeight.normal, fontSize: isTotal ? 18 : 16)),
          Text(value, style: TextStyle(fontWeight: isTotal ? FontWeight.bold : FontWeight.normal, fontSize: isTotal ? 18 : 16, color: color)),
        ],
      ),
    );
  }

  Future<void> _pickDate() async {
    final date = await showDatePicker(context: context, initialDate: DateTime.now().subtract(const Duration(days: 365 * 18)), firstDate: DateTime(1950), lastDate: DateTime.now());
    if (date != null) _dateNaissanceController.text = date.toString().split(' ')[0];
  }

  void _submit() async {
    if (!_formKey.currentState!.validate()) return;
    if (_modePaiement != 'ESPECES' && _numeroMomoController.text.isEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Numéro Mobile Money requis')));
      return;
    }

    setState(() => _loading = true);
    await Future.delayed(const Duration(seconds: 1)); // Simulate reservation creation
    setState(() => _loading = false);
    setState(() => _processing = true);
    await Future.delayed(const Duration(seconds: 3)); // Simulate payment processing

    if (!mounted) return;
    setState(() => _processing = false);
    context.go('/voyageur/billet/billet_${widget.departId}_${widget.siegeId}');
  }
}

class _StepCircle extends StatelessWidget {
  final int number;
  final bool completed;
  final bool active;
  final String label;

  const _StepCircle({required this.number, this.completed = false, this.active = false, required this.label});

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        Container(
          width: 32,
          height: 32,
          decoration: BoxDecoration(
            shape: BoxShape.circle,
            color: completed ? Colors.green : (active ? Colors.blue : Colors.grey[300]),
            border: Border.all(color: completed ? Colors.green : (active ? Colors.blue : Colors.grey[300]!), width: 3),
          ),
          child: completed
              ? const Icon(Icons.check, color: Colors.white, size: 18)
              : Center(child: Text('$number', style: TextStyle(color: active ? Colors.white : Colors.grey[600], fontWeight: FontWeight.bold))),
        ),
        const SizedBox(height: 4),
        Text(label, style: TextStyle(fontSize: 11, color: active ? Colors.blue : Colors.grey[600], fontWeight: active ? FontWeight.bold : FontWeight.normal)),
      ],
    );
  }
}