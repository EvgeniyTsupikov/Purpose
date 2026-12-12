import 'package:material_ui/material_ui.dart';

import '../service_status.dart';

/// Whether Purpose works, with a one-line hint.
class StatusCard extends StatelessWidget {
  const StatusCard({super.key, required this.status, this.error});

  /// null — still loading.
  final ServiceStatus? status;
  final String? error;

  @override
  Widget build(BuildContext context) {
    final status = this.status;
    final ok =
        status != null && status.active && !status.stuck && !status.paused;
    final (title, hint) = switch (status) {
      null => ('Purpose', 'Проверяю…'),
      ServiceStatus(stuck: true) => (
        'Служба не запущена',
        'Она включена, но Android её не запустил. '
            'Нажми «Настройки службы», выключи и снова включи Purpose.',
      ),
      ServiceStatus(paused: true) => (
        'Purpose выключен',
        'Экран «Вход» не появляется. Включи переключатель вверху.',
      ),
      ServiceStatus(active: true) => (
        'Purpose работает',
        'Открой Instagram или YouTube — появится экран «Вход».',
      ),
      _ => (
        'Служба выключена',
        'Нажми «Включить Purpose» и включи переключатель.',
      ),
    };
    return Card(
      child: ListTile(
        leading: Icon(
          ok
              ? Icons.check_circle
              : status?.paused ?? false
              ? Icons.pause_circle_outline
              : Icons.error_outline,
          color: ok
              ? Colors.green
              : status?.paused ?? false
              ? Colors.orange
              : Theme.of(context).colorScheme.error,
          size: 32,
        ),
        title: Text(title),
        subtitle: Text(error ?? hint),
      ),
    );
  }
}
