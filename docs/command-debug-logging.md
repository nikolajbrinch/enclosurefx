# CMD-DEBUG-01 — Log4j 2 command lifecycle diagnostics

EnclosureFX uses Log4j 2's named JPMS modules. The application module depends
only on `log4j-api` (`org.apache.logging.log4j`); the executable app depends
on `log4j-core` (`org.apache.logging.log4j.core`) to make the provider
available to the module layer. The version is managed centrally in `pom.xml`.

The command lifecycle logs **types and outcomes only**: no values, command
records, model snapshots, design names or document paths.

## Events

- `WorkspaceSession.execute()`: `Command received: <class>`
- `CommandDispatcher.execute()`: `Command dispatched: <class>`
- `WorkspaceSession.execute()`: `Command executed: <class> changed=false historyRecorded=false dirty=<boolean>` for no-ops
- `WorkspaceSession.execute()`: `History recorded: <boolean> undoAvailable=<boolean> redoAvailable=<boolean>` for changed design lists
- `WorkspaceSession.execute()`: `Command executed: <class> changed=true historyRecorded=<boolean> dirty=<boolean>` for changes

A no-op stopped at the UI `tryCommit()` boundary emits **no command logs**.
An unchanged command dispatched directly is logged with `changed=false`.
Savepoint state is deliberately not logged: savepoint-aware tracking remains
unfinished.

## Enable DEBUG locally

Create a local file `log4j2-debug.properties`:

```properties
status = warn
name = EnclosureFxCommandDebug

appender.console.type = Console
appender.console.name = CONSOLE
appender.console.layout.type = PatternLayout
appender.console.layout.pattern = %d{HH:mm:ss.SSS} %-5level %logger{1} - %msg%n

rootLogger.level = info
rootLogger.appenderRef.console.ref = CONSOLE

logger.workspace.name = org.enclosurefx.application.workspace.WorkspaceSession
logger.workspace.level = debug

logger.dispatch.name = org.enclosurefx.application.handler.CommandDispatcher
logger.dispatch.level = debug
```

Pass `-Dlog4j2.configurationFile=/absolute/path/log4j2-debug.properties`
as a JVM argument. This is opt-in and does not require any UI changes.

Log4j 2 uses `{}` placeholders (not `{0}`) for parameterized logging.

## Maven test configuration

Modules with tests use `src/test/resources/log4j2.xml` with
console logging to stdout (INFO by default, DEBUG for command lifecycle loggers).
The executable app additionally ships `src/main/resources/log4j2.xml`.

`enclosurefx-test-support` provides JUnit Jupiter and Log4j Core as
compile-scoped dependencies so they are visible **transitively** to
modules depending on test-support with `<scope>test</scope>`.
The parent POM manages versions only and does not inject test dependencies.

`enclosurefx-math` and `enclosurefx-domain` keep direct test-scoped JUnit
and Log4j Core dependencies: test-support itself depends on both modules,
so reversing that dependency would create a cycle.
`enclosurefx-test-support` has its own JUnit and Log4j Core dependencies.

## Verification

- Focus an untouched field and press Enter: no lifecycle logs.
- Edit and press Enter: one receive/dispatch/outcome sequence.
- Press Enter again or blur: no additional sequence.
- Invoke an unchanged command directly: `changed=false`, no history entry.
- Perform an actual design edit: `changed=true historyRecorded=true dirty=true`.
- Confirm no parameter values or snapshots appear in DEBUG output.
- Undo/Redo: history logs include both the stable action key and the original command class name (for example `UpdatePortLengthCommand`), together with savepoint/dirty transitions.
- Verify named-module runtime and packaged `jlink` image on Java 27.

This document records the diagnostic contract; green CI and platform verification must be established from the corresponding workflow runs, not inferred from documentation.
