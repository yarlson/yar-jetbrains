#!/bin/sh
set -eu

yar_repo="${YAR_REPO:-../yar}"
revision="$(tr -d '[:space:]' <YAR_REVISION)"

if ! git -C "$yar_repo" cat-file -e "$revision^{commit}"; then
  echo "declared YAR revision is unavailable: $revision" >&2
  exit 1
fi

tmp_dir="$(mktemp -d)"
trap 'rm -rf "$tmp_dir"' EXIT

git -C "$yar_repo" archive "$revision" testdata/syntax_surface | tar -x -C "$tmp_dir"
YAR_COMPAT_FIXTURES="$tmp_dir/testdata/syntax_surface" \
  ./gradlew test --tests dev.yarlson.yar.parser.YarCompatibilityTest
