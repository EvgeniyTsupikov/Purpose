import 'package:material_ui/material_ui.dart';

/// How to enable the accessibility service (incl. Android 13+ restricted settings).
class SetupSteps extends StatelessWidget {
  const SetupSteps({super.key, required this.onOpenAppInfo});

  final VoidCallback onOpenAppInfo;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text('Как включить', style: Theme.of(context).textTheme.titleMedium),
        const SizedBox(height: 8),
        const _Step(
          n: 1,
          text:
              'Нажми «Включить Purpose» и включи переключатель. Если '
              'открылся общий список: «Установленные приложения» → Purpose.',
        ),
        const _Step(
          n: 2,
          text:
              'Если переключатель серый или пишет «Ограниченный '
              'параметр»: открой «О приложении», нажми ⋮ в правом '
              'верхнем углу → «Разрешить ограниченные настройки», '
              'и повтори шаг 1.',
        ),
        TextButton(
          onPressed: onOpenAppInfo,
          child: const Text('Открыть «О приложении»'),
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
