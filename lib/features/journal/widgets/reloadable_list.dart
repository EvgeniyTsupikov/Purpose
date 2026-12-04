import 'package:material_ui/material_ui.dart';

import '../../../core/widgets/async_list.dart';

/// A journal tab: loads items once and reloads on pull-to-refresh.
class ReloadableList<T> extends StatefulWidget {
  const ReloadableList({
    super.key,
    required this.load,
    required this.emptyText,
    required this.itemBuilder,
  });

  final Future<List<T>> Function() load;
  final String emptyText;
  final Widget Function(BuildContext, T) itemBuilder;

  @override
  State<ReloadableList<T>> createState() => _ReloadableListState<T>();
}

class _ReloadableListState<T> extends State<ReloadableList<T>> {
  late Future<List<T>> _future = widget.load();

  Future<void> _reload() async {
    final future = widget.load();
    setState(() => _future = future);
    await future;
  }

  @override
  Widget build(BuildContext context) => AsyncList<T>(
    future: _future,
    onRefresh: _reload,
    emptyText: widget.emptyText,
    itemBuilder: widget.itemBuilder,
  );
}
