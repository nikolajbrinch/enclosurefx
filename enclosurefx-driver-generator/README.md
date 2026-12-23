# Driver bundle generator

An **offline command-line tool**. It imports the WinISD and VituixCAD
source files through `enclosurefx-driver-io`, applies the currently
implemented duplicate-quality rules in memory, and writes a candidate
`bundled-drivers.json.gz`. No application service, database, or workspace
serializer is used by the generator.

The Matt .wdr collection can be included explicitly by passing
`--include-matt` as the second CLI argument. Its separate YAML metadata
is not interpreted yet. The default source selection remains unchanged.

Run with JDK 27 from the repository root:

```sh
sh scripts/generate-driver-catalog.sh
# Optionally: sh scripts/generate-driver-catalog.sh /tmp/candidate.json.gz --include-matt
```

This command writes only a **candidate** in `target/` by default.
It **never** replaces the application resource. The existing bundle
is a historical artifact and is **not equivalent** to re-running the
current duplicate-selection policy. Compare the candidate with the
existing bundle before considering a replacement.

The app reads the shipped bundle with the same
`enclosurefx-driver-io` bundle reader and can import individual
WinISD and VituixCAD files through `DriverFileImportService`.
The actual JavaFX file chooser is a separate UI task. DATS
measurements and canonical manufacturer-data work are out of scope.
