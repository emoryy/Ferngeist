#!/usr/bin/env bash
# Copies the Material icons the app references, and that material-icons-core lacks, from the
# official material-icons-extended sources into core/icons, so the ~10k-icon library stays out
# of the build. The files keep their androidx package, so no import in the app changes.
#
# Re-run after a build fails with "Unresolved reference" on an Icons.* property.
#
#   scripts/vendor-icons.sh
set -euo pipefail

ICONS_VERSION="1.7.8"
MAVEN="https://dl.google.com/android/maven2/androidx/compose/material"

root="$(cd "$(dirname "$0")/.." && pwd)"
out="$root/core/icons/src/main/generated"
pkg="androidx/compose/material/icons"

work="$(mktemp -d "${TMPDIR:-/tmp}/vendor-icons.XXXXXX")"
trap 'rm -rf "$work"' EXIT

for lib in core extended; do
    curl -fsSL "$MAVEN/material-icons-$lib-android/$ICONS_VERSION/material-icons-$lib-android-$ICONS_VERSION-sources.jar" \
        -o "$work/$lib.jar"
    unzip -Z1 "$work/$lib.jar" | sed -n "s|^commonMain/$pkg/\(.*\)\.kt$|\1|p" | sort -u >"$work/$lib.txt"
done

# Icons.Default is an alias of Icons.Filled; Icons.AutoMirrored.<Style> lives under automirrored/<style>.
grep -rhoE --include='*.kt' --exclude-dir=build --exclude-dir=generated \
    'Icons\.(Default|Filled|Outlined|Rounded|Sharp|TwoTone|AutoMirrored\.(Filled|Outlined|Rounded|Sharp|TwoTone))\.[A-Za-z0-9_]+' \
    "$root" |
    sed -E 's/^Icons\.Default\./Icons.Filled./; s/^Icons\.AutoMirrored\.([A-Za-z]+)\./automirrored\/\1\//; s/^Icons\.([A-Za-z]+)\./\1\//' |
    awk -F/ '{ dir = ""; for (i = 1; i < NF; i++) dir = dir tolower($i) "/"; print dir $NF }' |
    sort -u >"$work/used.txt"

comm -23 "$work/used.txt" "$work/core.txt" >"$work/needed.txt"
missing="$(comm -23 "$work/needed.txt" "$work/extended.txt")"
if [ -n "$missing" ]; then
    echo "Not found in material-icons-extended $ICONS_VERSION:" >&2
    echo "$missing" >&2
    exit 1
fi

rm -rf "$out"
while read -r icon; do
    mkdir -p "$out/$pkg/$(dirname "$icon")"
    unzip -p "$work/extended.jar" "commonMain/$pkg/$icon.kt" >"$out/$pkg/$icon.kt"
done <"$work/needed.txt"

echo "Icons referenced: $(wc -l <"$work/used.txt"), in material-icons-core: $(comm -12 "$work/used.txt" "$work/core.txt" | wc -l), vendored: $(wc -l <"$work/needed.txt")"
