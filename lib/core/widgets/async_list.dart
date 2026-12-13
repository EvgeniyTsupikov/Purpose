import 'package:material_ui/material_ui.dart';

import '../l10n/l10n.dart';

/// A list loaded from a [Future]: spinner, error, empty text and
/// pull-to-refresh.
class AsyncList<T> extends StatelessWidget {
  const AsyncList({
    super.key,
    required this.future,
    required this.onRefresh,
    required this.emptyText,
    required this.itemBuilder,
  });

  final Future<List<T>> future;
  final Future<void> Function() onRefresh;
  final String emptyText;
  final Widget Function(BuildContext, T) itemBuilder;

  @override
  Widget build(BuildContext context) {
    return FutureBuilder<List<T>>(
      future: future,
      builder: (context, snap) {
        if (snap.hasError) {
          return Center(child: Text(context.l10n.errorPrefix('${snap.error}')));
        }
        final items = snap.data;
        if (items == null) {
          return const Center(child: CircularProgressIndicator());
        }
        return RefreshIndicator(
          onRefresh: onRefresh,
          child: items.isEmpty
              ? ListView(
                  children: [
                    Padding(
                      padding: const EdgeInsets.all(32),
                      child: Text(emptyText, textAlign: TextAlign.center),
                    ),
                  ],
                )
              : ListView.separated(
                  itemCount: items.length,
                  separatorBuilder: (_, _) => const Divider(height: 1),
                  itemBuilder: (context, i) => itemBuilder(context, items[i]),
                ),
        );
      },
    );
  }
}
