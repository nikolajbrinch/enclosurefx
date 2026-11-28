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

`dmg` requires macOS and a JDK with `jpackage` (JDK 27 expected). It
first rebuilds the modular `jlink` image and then invokes `jpackage --type dmg`
with that image, the application's named-module entry point, and the
`--enable-native-access=javafx.graphics` runtime option. On macOS, the packaged
launcher also sets `-Dprism.maxTextureSize=16384` to allow a larger Prism
presentable texture on high-resolution / HiDPI displays. This is a JavaFX 27
workaround, not a guarantee of GPU support or a fix for all large-window issues.
The setting applies to the DMG-installed `.app`; `run` and `image-run` have
separate launch paths and are not changed by the DMG option. The resulting
unsigned installer is written to `enclosurefx-app/target/dist/`.
Signing, notarization and distribution are not performed by this command.
The DMG command has not yet been tested on the target Mac.

**Verification status (10 November 2026):** the user confirmed the unit
suite passes and Log4j 2 works during regular application startup. the JDK 27 reactor package build, `javafx:jlink`, and `image-run`
(including a clean exit) have been **verified by the user**. The DMG
packaging command remains **unverified**.
