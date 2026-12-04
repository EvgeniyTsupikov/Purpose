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
    final active = status?.active ?? false;
    return Card(
      child: ListTile(
        leading: Icon(
          active ? Icons.check_circle : Icons.error_outline,
          color: active ? Colors.green : Theme.of(context).colorScheme.error,
          size: 32,
        ),
        title: Text(active ? 'Purpose работает' : 'Служба выключена'),
        subtitle: Text(
          error ??
              (status == null
                  ? 'Проверяю…'
                  : active
                  ? 'Открой Instagram — появится экран «Вход».'
                  : 'Включи службу Purpose в настройках спец. возможностей.'),
        ),
      ),
    );
  }
}
