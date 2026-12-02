import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';

import 'package:voyagecam_mobile/core/auth/auth_service.dart';

class ProfileSelectorPage extends ConsumerWidget {
  const ProfileSelectorPage({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final authService = ref.watch(authServiceProvider);
    final role = authService.role;

    final profiles = <_ProfileOption>[
      _ProfileOption(
        key: 'voyageur',
        label: 'Voyageur',
        icon: Icons.person,
        color: Colors.blue,
        description: 'Réserver, payer, suivre mes trajets',
        requiredRoles: ['VOYAGEUR', 'SUPER_ADMIN'],
      ),
      _ProfileOption(
        key: 'controleur',
        label: 'Contrôleur',
        icon: Icons.verified_user,
        color: Colors.orange,
        description: 'Scanner billets, vérifier identité, mode hors ligne',
        requiredRoles: ['CONTROLEUR', 'SUPER_ADMIN'],
      ),
      _ProfileOption(
        key: 'chauffeur',
        label: 'Chauffeur',
        icon: Icons.drive_eta,
        color: Colors.green,
        description: 'Envoyer position GPS, voir itinéraire',
        requiredRoles: ['CHAUFFEUR', 'SUPER_ADMIN'],
      ),
    ];

    final availableProfiles = profiles.where((p) => p.requiredRoles.contains(role)).toList();

    return Scaffold(
      appBar: AppBar(
        title: const Text('Choisir un profil'),
        automaticallyImplyLeading: false,
        actions: [
          IconButton(
            icon: const Icon(Icons.logout),
            onPressed: () async {
              await authService.logout();
              if (context.mounted) context.go('/login');
            },
          ),
        ],
      ),
      body: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'Connecté en tant que ${authService.userId}',
              style: Theme.of(context).textTheme.bodyMedium?.copyWith(color: Colors.grey[600]),
            ),
            if (role != null) ...[
              const SizedBox(height: 4),
              Chip(
                label: Text(role, style: const TextStyle(fontSize: 12)),
                backgroundColor: Colors.blue[50],
                side: BorderSide(color: Colors.blue[200]!),
              ),
            ],
            const SizedBox(height: 24),
            Text(
              'Sélectionnez votre profil',
              style: Theme.of(context).textTheme.headlineSmall?.copyWith(fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 8),
            Text(
              'Choisissez comment vous souhaitez utiliser l\'application',
              style: Theme.of(context).textTheme.bodyMedium?.copyWith(color: Colors.grey[600]),
            ),
            const SizedBox(height: 24),
            Expanded(
              child: ListView.separated(
                itemCount: availableProfiles.length,
                separatorBuilder: (_, __) => const SizedBox(height: 12),
                itemBuilder: (context, index) {
                  final profile = availableProfiles[index];
                  return Card(
                    child: InkWell(
                      onTap: () => context.go('/${profile.key}'),
                      borderRadius: BorderRadius.circular(16),
                      child: Padding(
                        padding: const EdgeInsets.all(20),
                        child: Row(
                          children: [
                            Container(
                              width: 56,
                              height: 56,
                              decoration: BoxDecoration(
                                color: profile.color.withOpacity(0.1),
                                borderRadius: BorderRadius.circular(16),
                              ),
                              child: Icon(profile.icon, color: profile.color, size: 28),
                            ),
                            const SizedBox(width: 16),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                children: [
                                  Text(
                                    profile.label,
                                    style: Theme.of(context).textTheme.titleLarge?.copyWith(
                                          fontWeight: FontWeight.bold,
                                        ),
                                  ),
                                  const SizedBox(height: 4),
                                  Text(
                                    profile.description,
                                    style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                                          color: Colors.grey[600],
                                        ),
                                  ),
                                ],
                              ),
                            ),
                            Icon(Icons.chevron_right, color: Colors.grey[400]),
                          ],
                        ),
                      ),
                    ),
                  );
                },
              ),
            ),
            if (availableProfiles.isEmpty) ...[
              const SizedBox(height: 24),
              Center(
                child: Text(
                  'Aucun profil disponible pour votre rôle ($role)',
                  style: Theme.of(context).textTheme.bodyLarge?.copyWith(color: Colors.grey[600]),
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _ProfileOption {
  final String key;
  final String label;
  final IconData icon;
  final Color color;
  final String description;
  final List<String> requiredRoles;

  _ProfileOption({
    required this.key,
    required this.label,
    required this.icon,
    required this.color,
    required this.description,
    required this.requiredRoles,
  });
}