import 'package:material_ui/material_ui.dart';

/// Asks for one text value; null — cancelled.
Future<String?> showValueDialog(
  BuildContext context, {
  required String title,
  required String initial,
  String? hint,
  TextInputType keyboardType = TextInputType.number,
}) => showDialog<String>(
  context: context,
  builder: (_) => _ValueDialog(
    title: title,
    initial: initial,
    hint: hint,
    keyboardType: keyboardType,
  ),
);

/// Owns its controller, so it is disposed only after the closing animation.
class _ValueDialog extends StatefulWidget {
  const _ValueDialog({
    required this.title,
    required this.initial,
    required this.hint,
    required this.keyboardType,
  });

  final String title;
  final String initial;
  final String? hint;
  final TextInputType keyboardType;

  @override
  State<_ValueDialog> createState() => _ValueDialogState();
}

class _ValueDialogState extends State<_ValueDialog> {
  late final _controller = TextEditingController(text: widget.initial);

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  void _save() => Navigator.pop(context, _controller.text);

  @override
  Widget build(BuildContext context) => AlertDialog(
    title: Text(widget.title),
    content: TextField(
      key: const Key('valueField'),
      controller: _controller,
      autofocus: true,
      keyboardType: widget.keyboardType,
      decoration: InputDecoration(helperText: widget.hint),
      onSubmitted: (_) => _save(),
    ),
    actions: [
      TextButton(
        onPressed: () => Navigator.pop(context),
        child: const Text('Отмена'),
      ),
      TextButton(onPressed: _save, child: const Text('Сохранить')),
    ],
  );
}
