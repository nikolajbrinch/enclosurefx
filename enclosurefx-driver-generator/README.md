# Offline driver bundle generator

This module has its own `DriverBundleGeneratorMain.main()`. It reads the
WinISD and VituixCAD source collections (optionally Matt .wdr), maps them to
the existing `org.enclosurefx.domain.driver.Driver` model, applies the
existing quality-based duplicate policy in memory, and writes one
`bundled-drivers.json.gz` **candidate**.

It does not depend on `enclosurefx-application` or `enclosurefx-app`,
start HSQLDB, or change the shipped bundle. Canonical manufacturer-data
review is a separate project and is not included here.

Use JDK 27:

```sh
sh scripts/generate-driver-catalog.sh
# Or:
sh scripts/generate-driver-catalog.sh /tmp/bundle-candidate.json.gz --include-matt
```

The default path is `target/bundled-drivers-candidate.json.gz`. Always
review the candidate before replacing the shipped bundle. The historical
catalog is not reproduced exactly by current duplicate selection.

## Shared I/O

`enclosurefx-driver-io` owns the WinISD/VituixCAD parsers and
`DriverBundleCodec`, which reads and writes the existing versioned
JSON and GZIP format. The app uses that same library for system bundle
loading, exporting USER drivers, and individual external-file imports.

The existing driver-value serializers are **reused** from
`enclosurefx-serialization`; none of its workspace classes are moved,
duplicated or altered. This does not make the generator dependent on the
application. DATS measurement import and JavaFX file pickers are outside
this refactor.

## Curated masterdata candidate (integration work)

The `--master-data <directory>` input reads `catalog-rules.json` and driver JSON files under `drivers/`. Only the explicitly selected default dataset supplies the physical `Driver`; no values are copied from other datasets. Every dataset, its original measurement strings, units, origin and supplemental fields, product codes, verification state, aliases and rejected source records are retained in `DriverCatalogEntry.catalogData()` and in the version 2 bundle. Version 1 bundles remain readable.

Example, after installing the generator reactor with JDK 27:

```sh
sh ./mvnw -pl enclosurefx-driver-generator -am -DskipTests install
sh ./mvnw -pl enclosurefx-driver-generator exec:java \
  -Dexec.args="target/master-candidate.json.gz --master-data driver-data"
```

This produces a candidate only. The initial database schema 1.0 supports complete catalog metadata; verify the database roundtrip before installation. Do not install a masterdata bundle until identity reconciliation, full-catalog unit validation and review of physical parameter projection are complete. An older development database must be backed up and explicitly recreated: there is no automatic migration or deletion. The current generator does not alter source files, import or select competing datasets, infer unknown nominal impedance or require workspace serialization changes. Nominal size projection and power-rating semantics require review against the final data.


## Strict masterdata validation

The generator validates every file and every dataset, including conflicts and
datasets not chosen as the default. Fixed vocabularies use exact, case-sensitive
tokens; every supplied parameter must be positive and use one of its documented
units. Invalid input stops generation before the candidate is written. Source
text, units and structured supplemental data remain intact; conversion to SI
happens only when projecting a dataset onto the physical model.

Run the opt-in full-data validation against a separate checkout of the data branch:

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
