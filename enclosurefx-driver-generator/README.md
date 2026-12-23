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
