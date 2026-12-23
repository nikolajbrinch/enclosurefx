# Shared driver I/O

The shared library for file-based drivers.

- `org.enclosurefx.driver.importing`: maps source rows into the existing
  domain `Driver` model.
- `org.enclosurefx.driver.importing.winisd`: parses an indexed WinISD
  collection and individual `.wdr` files (also used by Matt).
- `org.enclosurefx.driver.importing.vituixcad`: parses the VituixCAD
  tabular driver export, including individual user-provided files.
- `org.enclosurefx.driver.io.bundle.DriverBundleCodec`: reads and writes
  the versioned JSON bundle, with `readCompressed` / `writeCompressed`
  for `.json.gz`.

No database, UI, application service, or generator dependency is present.
The shared bundle codec reuses the already existing driver-value
serializers. The `enclosurefx-serialization` module retains ownership
of workspace and design-snapshot serialization; none of those classes
have been relocated.
