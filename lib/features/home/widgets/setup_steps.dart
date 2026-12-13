import 'package:material_ui/material_ui.dart';

import '../../../core/l10n/l10n.dart';

/// How to enable the accessibility service (incl. Android 13+ restricted settings)
/// and keep it alive (battery).
class SetupSteps extends StatelessWidget {
  const SetupSteps({
    super.key,
    required this.onOpenAppInfo,
    required this.onOpenBattery,
  });

  final VoidCallback onOpenAppInfo;
  final VoidCallback onOpenBattery;

  @override
  Widget build(BuildContext context) {
    final l10n = context.l10n;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(l10n.setupTitle, style: Theme.of(context).textTheme.titleMedium),
        const SizedBox(height: 8),
        _Step(n: 1, text: l10n.setupStep1),
        _Step(n: 2, text: l10n.setupStep2),
        TextButton(
          onPressed: onOpenAppInfo,
          child: Text(l10n.setupOpenAppInfo),
        ),
        _Step(n: 3, text: l10n.setupStep3),
        TextButton(
          onPressed: onOpenBattery,
          child: Text(l10n.setupOpenBattery),
        ),
      ],
    );
  }
}

class _Step extends StatelessWidget {
  const _Step({required this.n, required this.text});

  final int n;
  final String text;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          CircleAvatar(radius: 12, child: Text('$n')),
          const SizedBox(width: 12),
          Expanded(child: Text(text)),
        ],
      ),
    );
  }
}
