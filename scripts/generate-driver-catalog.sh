#!/bin/sh
# Produce a candidate bundle without modifying the application resource.
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
if [ "$#" -gt 2 ] || { [ "$#" -eq 2 ] && [ "$2" != "--include-matt" ]; }; then
  printf 'Usage: %s [output.json.gz] [--include-matt]\\n' "$0" >&2
  exit 2
fi
OUTPUT="${1:-$ROOT/target/bundled-drivers-candidate.json.gz}"
mkdir -p "$(dirname "$OUTPUT")"
sh ./mvnw -pl enclosurefx-driver-generator -am -DskipTests install
sh ./mvnw -pl enclosurefx-driver-generator \
  -Dexec.args="$OUTPUT${2:+ --include-matt}" exec:java
printf 'Candidate bundle: %s\n' "$OUTPUT"
printf 'Review before replacing the shipped driver catalog.\n'
