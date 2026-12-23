# Testing, JPMS and code coverage

EnclosureFX is a modular Java 27 application. Its tests should exercise the
JPMS module boundaries used by the packaged application.

## Requirements

- JDK 27 (the same version used by CI).
- Maven Wrapper from the repository root (`./mvnw` on macOS/Linux).
- An IDE with Maven 4 and Java 27 support.

## Maven tests and JaCoCo

Run the full reactor using:

```sh
sh scripts/enclosurefx.sh verify
```

This runs `clean verify`: compiles all modules, executes JUnit tests with
Surefire on the **module path**, and generates JaCoCo coverage reports.

Reports:

- Each production module: `enclosurefx-*/target/site/jacoco/index.html`
  and `jacoco.xml`.
- Entire production reactor: `enclosurefx-coverage/target/site/jacoco-aggregate/index.html`
  and `jacoco.xml`.

The aggregate module depends on all production modules. It intentionally excludes
`enclosurefx-test-support-*` from the measured code. Aggregate coverage is
weighted by actual instructions/branches/lines covered across included classes;
it is **not the arithmetic average** of percentages from individual modules.

There is currently **no minimum coverage gate**. Establish a baseline first,
then decide separately whether overall coverage, per-module coverage, or selected
critical modules should be required. Do not equate coverage with test quality.

When targeting a single test or Maven module, build its reactor dependencies and
ensure the aggregate report is generated from a complete test run for comparable
results. A partial run will not represent total project coverage.

## Running tests directly in an IDE

### IntelliJ IDEA

1. Import the project as Maven (using its Maven Wrapper, Maven 4).
2. Select **JDK 27** for the project, Maven importer/runner and test run configuration.
3. Reimport Maven projects after changing the POM.
4. In **Run > Edit Configurations**, edit the JUnit run configuration,
   select **Modify options**, and enable **Do not use --module-path option**.
   Apply the same option to the JUnit configuration template for newly created
   configurations. IntelliJ IDEA 2026.3 currently may split JUnit dependencies
   between the classpath and module path, causing `InaccessibleObjectException`
   (JUnit cannot instantiate test classes) and `IllegalAccessError`.
5. Run or debug a test directly from the gutter with IntelliJ's native JUnit
   runner; this should work without delegating to Maven. The IDE workaround
   uses the classpath and does **not** validate JPMS boundaries. Always run
   Maven's modular `clean verify` for that validation.

### Eclipse

Import the repository as a Maven project (m2e), configure **JDK 27**, update Maven
projects, and run tests using the JUnit launch configuration on the module path.
A module-path failure needs to be diagnosed from the actual JVM command and stack
trace; avoid global `--add-opens` workarounds.

### Troubleshooting JPMS failures

First reproduce with the same JDK and Maven Wrapper:

```sh
sh ./mvnw clean test
```

If it fails, save the **first** failing module, test, and complete exception
(or the relevant `target/surefire-reports` entry). Examples to distinguish:

- `InaccessibleObjectException`: a package may need a narrowly scoped `opens`
  or a test-only patch.
- `IllegalAccessError`/`NoClassDefFoundError`: inspect `requires`, exported
  packages, and test-only modules on the module path.
- JUnit discovery or test-class errors: inspect Surefire/JUnit module-path
  configuration before adding JVM overrides.
- Maven works, IDE fails: compare the IDE's JDK and generated test JVM command
  against Surefire rather than immediately changing `module-info.java`.

Fix actual failures at the narrowest appropriate boundary and retain the modular
test execution. Do not relax production JPMS encapsulation just to make tests
start. Verify a representative test both in Maven and directly in IntelliJ;
repeat in Eclipse where available.

