# Driver catalog generation

This **build-time** tool collects imported driver data, resolves duplicates and
writes a candidate `bundled-drivers.json.gz`. The shipped catalog remains in
`enclosurefx-application/src/main/resources/drivers/` and is **never**
overwritten by the generator.

Run from repository root with JDK 27:

```sh
sh scripts/generate-driver-catalog.sh
```

The generated candidate is written to `target/bundled-drivers-candidate.json.gz`
unless an explicit output file is supplied. Review the semantic diff before
copying any candidate into the application.

## Source sets

- WinISD: `drivers/winisd/*.wdr`, enabled.
- VituixCAD: `drivers/vituixcad/VituixCAD_Drivers.txt`, enabled.
- Matt: `drivers/matt/*.wdr` and `*_meta.yml`, retained as a distinct source
  set. The WDR files use the WinISD parser; sidecar metadata is not interpreted
  yet and the source is **not enabled in the bundle** by default.

The current historical bundle is not fully reproducible from the two enabled
sources because duplicate selection has evolved over time. **Do not use the
candidate as an automatic replacement.** Canonical manufacturer-verified
data and source conflict resolution are managed separately.

Import parsers reside in `enclosurefx-driver-import` and can be reused for
individual user-driven imports. DATS measurements are out of scope.
