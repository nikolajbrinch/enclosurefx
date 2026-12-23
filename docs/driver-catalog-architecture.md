# Driver data boundaries

The application has four distinct representations. They must not be conflated:

1. **External source records** (WinISD, VituixCAD and Matt): parsed by
   `enclosurefx-driver-import`. Parsing does not access the database, the
   workspace or the catalog generator.
2. **Driver values**: immutable domain `Driver` and `ThieleSmallParameters`
   provide the shared physical representation and quantities.
3. **Driver catalog persistence and distribution**: `DriverCatalogEntry`
   identifies a catalog entry; repositories persist it, while
   `enclosurefx-catalog` owns the independent, versioned JSON distribution
   codec. Its current v1 wire representation is preserved for compatibility.
4. **Design snapshot**: `DriverSelection(catalogId, driver)` includes a
   catalog reference **and** a driver-value snapshot. A database catalog
   update must not silently change a saved design. Workspace snapshots
   continue to be serialized by `enclosurefx-serialization`.

`enclosurefx-model-codec` contains reusable encoding of quantities,
parameter states, and physical driver values. Both catalog and workspace
serialization depend on it. It is not a canonical master-data catalog.

## Dependency direction

```text
enclosurefx-domain
   ├── enclosurefx-driver-import
   └── enclosurefx-model-codec
           ├── enclosurefx-catalog
           │        ├── enclosurefx-application (catalog import)
           │        └── enclosurefx-catalog-generator (bundle creation)
           └── enclosurefx-serialization (workspace snapshots)
                    └── enclosurefx-application
```

The **generator** is build-time only. Neither `enclosurefx-application` nor
`enclosurefx-app` depends on it. The generator may depend on application
catalog services as a build-time utility; dependency direction is one-way.

The existing bundled `bundled-drivers.json.gz` remains unchanged. Generator
output is a candidate file, never automatically installed in the app.
Source conflict resolution, canonical manufacturer verification and the
provenance master-data format are explicitly **out of scope** of this
refactor and can be integrated later without changing these module
boundaries. Likewise, DATS measurements are not part of this change.
