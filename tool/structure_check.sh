#!/usr/bin/env bash
# Soft check that STRUCTURE.md is up to date: every source file must be named
# in it (by file name). Prints the missing ones; never fails the build.
# In GitHub Actions each missing file becomes a `::warning::` annotation.
#
# Checked: lib/ and test/ (*.dart), android/app/src (*.kt), tool/, .github/workflows/.
#
# Usage: tool/structure_check.sh
set -euo pipefail

root="$(cd "$(dirname "$0")/.." && pwd)"
cd "$root"

missing=0
while IFS= read -r file; do
  name="$(basename "$file")"
  if ! grep -qF "$name" STRUCTURE.md; then
    missing=$((missing + 1))
    if [ -n "${GITHUB_ACTIONS:-}" ]; then
      echo "::warning file=$file::Not described in STRUCTURE.md — add it there"
    else
      echo "not in STRUCTURE.md: $file"
    fi
  fi
done < <(git ls-files 'lib/*.dart' 'test/*.dart' 'android/app/src/*.kt' 'tool/*' '.github/workflows/*')

if [ "$missing" -eq 0 ]; then
  echo "STRUCTURE.md: OK"
else
  echo "STRUCTURE.md: $missing file(s) not described (warning only)"
fi
