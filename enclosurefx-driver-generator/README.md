# Offline driver bundle generator

This module has its own `DriverBundleGeneratorMain.main()`. It reads the
curated masterdata directory specified by `--master-data`, validates the
source records, and writes a driver bundle **candidate**. The masterdata
is the only supported source for bundle generation.

The generator does not depend on `enclosurefx-application` or
`enclosurefx-app`, start HSQLDB, or replace the shipped bundle.

Use JDK 27, from the repository root:

```sh
sh scripts/generate-driver-catalog.sh --master-data driver-data
# Or choose an explicit candidate output:
sh scripts/generate-driver-catalog.sh --master-data driver-data /tmp/bundle-candidate.json.gz
```

The default output is `target/bundled-drivers-candidate.json.gz`. The
masterdata directory must contain `catalog-rules.json` and `drivers/`.
Use the path to the curated data checkout if it is outside this branch.
Always review the candidate before replacing the shipped bundle.

Alternatively, run the generator directly through Maven:

```sh
sh ./mvnw -pl enclosurefx-driver-generator -am -DskipTests install
sh ./mvnw -pl enclosurefx-driver-generator \
  -Dexec.args="target/master-candidate.json.gz --master-data driver-data" exec:java
```

## Shared I/O

`enclosurefx-driver-io` owns the WinISD/VituixCAD parsers and
`DriverBundleCodec`, which reads and writes the existing versioned
JSON and GZIP format. The app uses that same library for system bundle
loading, exporting USER drivers, and individual external-file imports.
The reusable WinISD/VituixCAD parsers remain available for user imports;
their raw collections are no longer bundled as generator resources.

The existing driver-value serializers are **reused** from
`enclosurefx-serialization`; none of its workspace classes are moved,
duplicated or altered. This does not make the generator dependent on the
application. DATS measurement import and JavaFX file pickers are outside
this refactor.

## Curated masterdata candidate (integration work)

The `--master-data <directory>` input reads `catalog-rules.json` and
driver JSON files under `drivers/`. Only the explicitly selected default
dataset supplies the physical `Driver`; no values are copied from other
datasets. Every dataset, its original measurement strings, units, origin
and supplemental fields, product codes, verification state, aliases and
rejected source records are retained in `DriverCatalogEntry.catalogData()`
and in the version 2 bundle. Version 1 bundles remain readable.

The initial database schema 1.0 supports complete catalog metadata; verify
the database roundtrip before installation. Do not install a masterdata
bundle until identity reconciliation, full-catalog unit validation and
review of physical parameter projection are complete. An older development
database must be backed up and explicitly recreated: there is no automatic
migration or deletion. The current generator does not alter source files,
import or select competing datasets, infer unknown nominal impedance or
require workspace serialization changes. Nominal size projection and
power-rating semantics require review against the final data.

## Strict masterdata validation

The generator validates every file and every dataset, including conflicts and
datasets not chosen as the default. Fixed vocabularies use exact, case-sensitive
tokens; every supplied parameter must be positive and use one of its documented
units. Invalid input stops generation before the candidate is written. Source
text, units and structured supplemental data remain intact; conversion to SI
happens only when projecting a dataset onto the physical model.

Run the opt-in full-data validation against a checkout of the masterdata:

```sh
./mvnw -pl enclosurefx-driver-generator -am verify \
  -DdriverDataDir=/absolute/path/to/checkout/driver-data
```

Normal builds do not need that checkout. This test validates all input files but
does not merge same-driver groups, install a bundle or require all simulation
parameters yet. Passive radiators are validated using their own parameter rules;
mapping a passive radiator into the existing active-driver bundle is deliberately
rejected until its separate catalog representation is implemented. Version 1
bundles remain readable; previously generated development v2 candidates with
invalid or undocumented metadata must be regenerated. The database schema
remains 1.0.
