#!/bin/sh
# Produce a candidate bundle without modifying the application resource.
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
if [ "$#" -lt 2 ] || [ "$#" -gt 3 ] || [ "$1" != "--master-data" ] || [ -z "$2" ]; then
  printf 'Usage: %s --master-data <directory> [output.json.gz]\n' "$0" >&2
  exit 2
fi
MASTER_DATA="$2"
OUTPUT="${3:-$ROOT/target/bundled-drivers-candidate.json.gz}"
sh ./mvnw -pl enclosurefx-driver-generator -am -DskipTests install
sh ./mvnw -pl enclosurefx-driver-generator \
  -Dexec.args="\"$OUTPUT\" --master-data \"$MASTER_DATA\"" exec:java
printf 'Candidate bundle: %s\n' "$OUTPUT"
printf 'Review before replacing the shipped driver catalog.\n'
