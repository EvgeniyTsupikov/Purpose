# Contributing to Purpose

Purpose is led by EvgeniyTsupikov (the owner). The rules below apply to everyone: people and AI assistants.

## Branches

| Branch | What it is | Who writes to it |
|---|---|---|
| `main` | stable code; future releases are tagged here | only via a PR from `beta`, by the owner |
| `beta` | integration branch: every finished change lands here first | only via a PR |
| your own branch (`<name>/<topic>`, AI: `claude/<topic>`) | your work | you |

1. Start every task from a fresh `beta`:
   ```bash
   git fetch origin beta
   git switch -c <name>/<topic> origin/beta
   ```
2. Commit and push to your branch; open a PR into `beta`.
3. Never force-push to `main` or `beta` and never rewrite their history.
4. If `beta` moved on while you worked, merge it into your branch (`git fetch origin beta && git merge origin/beta`), do not rebase shared branches.

## Before every commit

```bash
flutter analyze            # no issues
flutter test               # all green
tool/kotlin_check.sh       # Kotlin compile + unit tests (no Android SDK needed)
tool/structure_check.sh    # every new file is described in STRUCTURE.md
```

- Every new feature comes with tests. A failing test is fixed, never skipped or disabled.
- Format only the files you changed; do not reformat the whole project.
- New or moved files go into [`STRUCTURE.md`](STRUCTURE.md); read it before you add code.

## Language

Everything in git is English: code, identifiers, comments, docs, commit messages, PRs. User-facing texts in the app are Russian for now; localization into ru / en / uk / de is planned (stage 3), after which every new UI string is added in all four languages.

## Versions and changelog

- `version` in `pubspec.yaml`: a fix bumps the patch (0.2.0 → 0.2.1), a feature bumps the minor (0.2.0 → 0.3.0). The project stays on 0.x until the owner decides otherwise.
- Every visible change gets a line in [`CHANGELOG.md`](CHANGELOG.md) (Added / Changed / Fixed / Removed).

## Pull requests

The PR description says:
- what was done;
- how it was checked (analyzer, tests, on a phone);
- the version.

CI builds an APK for every push. Your branch's test APK is at
`https://github.com/EvgeniyTsupikov/Purpose/releases/download/branch-<name>/purpose-<name>.apk`
(`<name>` = branch name, `/` and other symbols replaced by `-`); the same release also has
`purpose-<name>-<version>.apk`, and the build log prints the link.

## Security and privacy

- Never commit signing keys, keystores, `key.properties`, `.env`, tokens or passwords. Secrets live only in GitHub Secrets and are added by the owner.
- User data (task texts, journal) never leaves the phone and never goes into logs.
- New dependencies must be compatible with the GPL-3.0 license.

## License

By contributing you agree that your contribution is licensed under [GPL-3.0](LICENSE).
