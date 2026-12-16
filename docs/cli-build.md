# Command-line build and run (JDK 27)

Use the checked-in Maven Wrapper; installing global Maven is not necessary.
From the repository root:

```sh
sh scripts/enclosurefx.sh test       # all module tests
sh scripts/enclosurefx.sh build      # package all modules, skip tests
sh scripts/enclosurefx.sh verify     # clean build + tests
sh scripts/enclosurefx.sh run        # reactor package + launch JavaFX on JPMS
sh scripts/enclosurefx.sh jlink      # reactor package + create runtime image
sh scripts/enclosurefx.sh image-run  # launch existing runtime image
sh scripts/enclosurefx.sh dmg        # build unsigned macOS DMG via jpackage
sh scripts/enclosurefx.sh msi        # build unsigned Windows MSI
sh scripts/enclosurefx.sh linux-packages  # build native Linux DEB and RPM packages
```

The shell entry point uses `sh ./mvnw`, changes to the repository root
independently of the caller's current working directory, and stops on failure.
`run` and `jlink` use `-pl enclosurefx-app -am` so Maven includes
the application and its required reactor modules, and execute `package`
before the JavaFX plugin goal in the **same Maven invocation**.
The non-app modules inherit `javafx.skip=true`; the app module overrides
that to `false`. No `mvn install` is used and the application artifacts
are not installed in the local Maven repository.
These JavaFX reactor invocations still require verification on JDK 27.

The Maven Wrapper is pinned in `.mvn/wrapper/maven-wrapper.properties`.
The repository is configured for Java 27 (toolchain range `[27,28)`,
`maven.compiler.release=27`). Check `JAVA_HOME`, Maven toolchains
configuration and `sh ./mvnw -version` when troubleshooting.

`javafx:run` exercises the named module
`org.enclosurefx.app/org.enclosurefx.app.EnclosureFxApplication`.
`javafx:jlink` uses the `enclosurefx-app/pom.xml` plugin configuration
to generate `enclosurefx-app/target/enclosurefx/`; the launcher is
`bin/enclosurefx` beneath that directory. This is a runtime image, not
a macOS `.app` bundle or a `jpackage` installer.

`dmg` requires macOS, JDK 27 with `jpackage`, and Xcode tooling for
compiling the layered application icon. It
first rebuilds the modular `jlink` image and then invokes `jpackage --type dmg`
with that image, the application's named-module entry point, and the
`--enable-native-access=javafx.graphics,com.sun.jna` runtime option. On macOS, the packaged
launcher also sets `-Dprism.maxTextureSize=16384` to allow a larger Prism
presentable texture on high-resolution / HiDPI displays. This is a JavaFX 27
workaround, not a guarantee of GPU support or a fix for all large-window issues.
The setting applies to the DMG-installed `.app`; `run` and `image-run` have
separate launch paths and are not changed by the DMG option. The resulting
unsigned installer is written to `enclosurefx-app/target/dist/`.
Signing, notarization and distribution are not performed by this command.
`msi` requires Windows with `jpackage` and uses a fixed UpgradeCode for each
of the Stable and Preview installation channels. `linux-packages` requires
Linux, `dpkg-deb`, `rpmbuild` and `jpackage`, and creates both DEB and RPM.
The channel and native package version are selected through
`ENCLOSUREFX_CHANNEL` and `ENCLOSUREFX_PACKAGE_VERSION` when preparing a
release; see [releasing.md](releasing.md).

**Verification history:** As of 10 November 2026, the user had confirmed the
unit suite, regular application startup with Log4j 2, the JDK 27 reactor
package build, `javafx:jlink`, and `image-run` (including clean exit). Later
CI builds have produced native installer artifacts on the configured runners,
but CI packaging alone does not establish successful installation, upgrades,
uninstallation, signing or notarization on end-user systems. See
[CI builds](develop-builds.md) and [release verification](releasing.md) for
the current workflows and outstanding checks.
