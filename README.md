# EnclosureFX

**EnclosureFX** is a desktop application for designing and analysing loudspeaker enclosures. It combines a driver catalogue, an editable design workspace, acoustic and electrical calculations, and interactive graphs in a JavaFX interface.

The project is under active development. It is **not yet a published, production-ready release**, and results should be checked against measurements and known reference designs before they are used for critical loudspeaker or hardware decisions.

## What it does

- Model **sealed** and **vented (bass-reflex)** loudspeaker enclosures.
- Select drivers from a catalogue and work with Thiele–Small parameters and single/series/parallel driver configurations.
- Configure enclosure volume, tuning, port geometry, terminations, loss parameters, input signal and active filters.
- Explore calculated frequency response, SPL, impedance, cone excursion, port air velocity, group delay, electrical current and power.
- Compare designs in configurable graph layouts, with independently selectable visibility and stable per-design colours.
- Save and reopen workspaces, with undo/redo for supported design changes.
- Use application-wide calculation precision strategies, including Double and BigDecimal-based evaluators.

The physics uses small-signal models and explicit assumptions. Simulations do not account for every real-world effect, such as baffle diffraction, room response, power compression or mechanical nonlinearities. Some advanced modelling, measurement import, goal-seeking and other enclosure types are **planned**, not currently delivered.

## Requirements

To build from source:

- **JDK 27** (CI uses **BellSoft Liberica JDK 27.0.1.1+5**).
- Git and a POSIX-compatible shell to use the convenience script (on Windows, Git Bash/MSYS).
- An internet connection for the first Maven dependency download.

The repository includes the **Maven Wrapper**; a global Maven installation is not needed. JavaFX and the build dependencies are resolved by Maven.

## Build and run

From the repository root:

```sh
sh scripts/enclosurefx.sh verify     # clean reactor build and all tests
sh scripts/enclosurefx.sh run        # build and launch the JavaFX application
sh scripts/enclosurefx.sh jlink      # create a self-contained runtime image
sh scripts/enclosurefx.sh image-run  # launch the generated runtime image
```

Other supported commands:

| Command | Purpose |
| --- | --- |
| `test` | Run module tests |
| `build` | Package Maven modules without running tests |
| `verify` | Clean build and run the test suite |
| `run` | Build and run the desktop UI |
| `jlink` | Build the modular runtime under `enclosurefx-app/target/enclosurefx/` |
| `image-run` | Run an existing runtime image |
| `dmg` | Create an **unsigned** macOS installer; requires macOS and Xcode 26+ for the layered icon |
| `msi` | Create an **unsigned** Windows MSI; requires Windows and native installer tooling |
| `linux-packages` | Create Linux **DEB and RPM** installers; requires Linux, `dpkg-deb` and `rpmbuild` |

For Maven directly, use `sh ./mvnw` on macOS/Linux or `mvnw.cmd` from Windows. The script runs Maven for the full multi-module reactor and supplies the appropriate JavaFX goals.

More detail: [command-line builds](docs/cli-build.md).

## Develop Builds

**[Download development installers](docs/develop-builds.md)** via the GitHub Actions artifact list. These are temporary unsigned CI artifacts, not published releases; GitHub login is normally needed to download them. Linux ARM64 builds are experimental.

## Continuous integration and installers

GitHub Actions runs the supported build matrix on four targets, plus a separate **non-blocking experimental** Linux ARM64 job:

| Target | CI deliverable |
| --- | --- |
| Linux x64 (Ubuntu 26.04) | `.deb` and `.rpm` |
| Linux ARM64 (experimental, Ubuntu 26.04) | Attempts native `.deb` and `.rpm`; not a release deliverable |
| Windows x64 (Windows Server 2025 runner) | Unsigned `.msi` |
| macOS ARM64 (tested on macOS 27, packaged on macOS 26) | Unsigned `.dmg` |
| macOS x64 (macOS 26) | Unsigned `.dmg` |

CI uses `jlink` to bundle a runtime with each installer, so an installed application is not intended to depend on a separate system Java installation.

**Build artifacts are development outputs, not signed or certified releases.** Creating a package does not prove installation, upgrades or uninstallation work on all distributions. Linux ARM64 is being evaluated on a native ARM64 GitHub Actions runner. Its experimental job does **not** gate the normal build; Maven/JavaFX compatibility and real-machine installer tests remain unverified. Windows ARM64 is **not planned**. GitHub does not currently offer a standard Windows 11 x64 runner, nor a macOS 27 Intel runner; CI therefore keeps Windows Server 2025 x64 and macOS 26 Intel. The macOS 27 ARM64 runner is used for verification; DMG packaging remains on macOS 26 while the JDK's `jpackage`/`hdiutil` incompatibility is investigated.

The [Build workflow](.github/workflows/build.yml) uploads the native installers for successful builds and Maven test reports on failure. Test execution is unchanged by the artifact-retention policy.

## Architecture

EnclosureFX is a modular Java 27 application. Its core boundaries are:

- **Domain** — immutable designs, drivers, quantities, enclosures, ports, signals and filters.
- **Physics and mathematics** — reusable calculations for sealed and vented systems, with numerical evaluators.
- **Application and workspace** — design operations, calculations, state and persistence orchestration.
- **Persistence and serialization** — driver catalogue and workspace storage.
- **UI** — JavaFX controls, graph views and user interactions.

Configuration selects the applicable acoustic model; calculators evaluate it rather than deciding what type of enclosure the user should build.

Modules are organised under `enclosurefx-*`. The executable application module is `enclosurefx-app`.

## Roadmap and project documentation

- [Develop Builds downloads](docs/develop-builds.md) — latest temporary CI installers and download instructions.
- [Active backlog](backlog.md) — current work, known verification gaps and proposed features.
- [Build instructions](docs/cli-build.md) — Maven, JavaFX, jlink and native packaging.
- [Release process](docs/releasing.md) — manual version selection, prereleases, checksums and publishing gates.
- [Development and versioning ADR](docs/adr/0001-development-versioning-and-release-strategy.md) — project decisions.
- [Domain and calculation boundaries](docs/adr/0002-domain-and-calculation-boundaries.md) — durable modelling decisions and proposed composition direction.

Near-term work includes native installer testing, end-to-end release verification, and evaluation of experimental Linux ARM64. Longer-term topics include measured DATS V3 driver/impedance import, more flexible low-frequency reference conventions, and optional semi-inductive Wright voice-coil modelling. See the backlog for the status of each item.

## Releases and contributions

Releases are **manual**, identified by immutable SemVer tags, and must be built from an explicitly selected commit already on the release branch. The current [release workflow](.github/workflows/release.yml) is being verified and is **not evidence that a public release has been shipped**. Signing, notarization and native installer smoke tests remain release-readiness considerations.

Contributions and repository changes should be proposed on an agreed branch and reviewed before integration. No change or release is published automatically just because a CI build succeeds.

> **Licensing:** No root license file is currently present in this repository. Do not assume a specific open-source license until one has been explicitly selected and added.
