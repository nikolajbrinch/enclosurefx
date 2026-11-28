# EnclosureFX application icons

The original high-resolution artwork is deliberately kept unmodified:

- `background-graphs.png` — selected background artwork
- `foreground.png` — transparent loudspeaker artwork
- `background-blue.png` — preserved alternative source, not used for the current app icon

`bash scripts/build-icons.sh` (equivalent to `bash scripts/build-icons.sh graphs`)
normalizes the active source layers to 1024 × 1024 and generates platform outputs
in `enclosurefx-app/target/generated-icons/graphs/`. It requires a full JDK
with `java.desktop` and does not commit derived images.

- **macOS native layers:** `AppIcon.icon/` contains separately resized PNG
  layers and `icon.json`, with foreground scale/shadow/translucency metadata. The `AppIcon.appiconset` catalog and matching `.icon` package are passed together to Xcode 26+ `actool`.
  This layered source is preserved for an Apple Icon Composer / native tooling
  integration; the current `jpackage` DMG uses the conventional flattened
  `EnclosureFX.icns` created via `iconutil` if Xcode does not emit a compatibility `.icns`. The DMG packaging additionally installs the compiled `Assets.car` into the `.app` bundle.
- **macOS legacy:** `EnclosureFX.iconset/` and `EnclosureFX.icns`.
- **Windows:** `EnclosureFX.ico`, with several embedded PNG sizes.
- **Linux:** `linux-icon.png` (512px).

Only platforms that require flattened icons receive composites. The source
layers are never flattened in-place. The Apple icon definition does not use
`background-blue.png`; it uses `background-graphs.png`.

Build the unsigned macOS installer with:

```sh
sh scripts/enclosurefx.sh dmg
```

This invokes the icon builder automatically and selects the graphs variant.
DMG packaging requires macOS and `iconutil`.

The About dialog and its artwork are separate backlog work. They must not be
implemented as a side effect of icon packaging.

**Verification:** Java icon generation and `iconutil`/DMG need to be exercised
on the target runners. A generated native `.icon` directory is not itself
embedded by the present `jpackage --icon` command.
