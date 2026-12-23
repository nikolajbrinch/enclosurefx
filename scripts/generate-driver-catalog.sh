#!/bin/sh
# Regenerate a candidate bundled-driver catalog for review.
# This intentionally does NOT replace the application resource.
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
cd "$ROOT"
OUTPUT="${1:-$ROOT/target/bundled-drivers-candidate.json.gz}"
mkdir -p "$(dirname "$OUTPUT")"
sh ./mvnw -pl enclosurefx-catalog-generator -am -DskipTests package
sh ./mvnw -pl enclosurefx-catalog-generator -DskipTests \
  -Dexec.mainClass=org.enclosurefx.catalog.generator.BundledDriverCatalogExporter \
  -Dexec.args="$OUTPUT" exec:java
printf 'Candidate catalog generated at %s\n' "$OUTPUT"
printf 'Review it against enclosurefx-application/src/main/resources/drivers/bundled-drivers.json.gz before replacing any shipped data.\n'
