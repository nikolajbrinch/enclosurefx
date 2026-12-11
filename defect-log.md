# EnclosureFX — Defect Log

**Created:** 2026-12-02  
**Source:** Claude's static code review of `develop` at `ff28a1091b6e8c937349d62b8b17d18be4660583`, followed by independent inspection of the named source files.  
**Status:** Living defect register. Statuses reflect implementation/merge information where known; verification is tracked separately.

## Purpose and workflow

Track correctness, reliability and input-handling defects independently of new features and the `release/prepare-0.1.0-alpha.1` work.

- Give every defect a permanent ID; keep one **agreed feature/fix branch per defect**.
- Obtain explicit user approval before code changes. **Never change `develop` or `main` directly and never merge** on the user's behalf.
- Each fix needs a focused regression test, review and evidence of successful verification before it can be marked resolved.
- `CONFIRMED` below means the relevant code path was inspected, **not** that a runtime reproduction or completed fix has been verified.
- Mark dependencies explicitly; do not silently bundle other fixes into a branch.
- `P0`: silent incorrect engineering results. `P1`: significant risk to correctness/data or calculation reliability. `P2`: robustness and responsiveness. `P3`: minor numerical boundary/behavior issue.

## Overview

| ID | Priority | Status | Defect |
| --- | --- | --- | --- |
| EFX-DEF-001 | P0 | MERGED / CI passed; review and local tests reported | Stale calculation results displayed for changed designs |
| EFX-DEF-002 | P0 | MERGED / verification recorded (CI packaging caveat) | Calculation failures are not handled or reported |
| EFX-DEF-003 | P1 | MERGED / PR #15; tests and JDK 27 benchmark passed | Executor saturation and incomplete cancellation |
| EFX-DEF-004 | P1 | MERGED / PR #11; develop CI passed | Workspace save is not atomic |
| EFX-DEF-005 | P1 | MERGED / PR #13; owner reports tests green | Save failures and settings persistence |
| EFX-DEF-006 | P1 | CLOSED / NOT A DEFECT — BY DESIGN | Intentional permissive decimal input grammar |
| EFX-DEF-007 | P2 | MERGED / PR #9; develop CI passed on JDK 27 | Executor ownership and capacity per workspace |
| EFX-DEF-008 | P2 | CLOSED / BY DESIGN; hardening merged PR #16; develop CI passed | Kernel shutdown may block JavaFX thread |
| EFX-DEF-009 | P2 | MERGED / PR #17; develop CI passed on JDK 27 | JDBC transaction cleanup may mask original failure |
| EFX-DEF-010 | P3 | MERGED / PR #18; owner tests and develop CI passed | Audio frequency sweep does not guarantee exact 20 kHz endpoint |
| EFX-DEF-011 | P1 | MERGED / PR #14; owner reports tests green | Save can overwrite a file created or changed after the user's save decision |
| EFX-DEF-012 | P1 | IMPLEMENTED / regression tests added; CI pending | Workspace open/read failures are not shown to users |
| EFX-DEF-013 | P2 (startup lifecycle risk P1) | IMPLEMENTED ON BRANCH / JDK 27 CI PENDING | Settings persistence failures disrupt workspace and preferences flows |

### Baseline verification after PR #18

On 2026-12-09, GitHub Actions [Build run 48282653319](https://github.com/nikolajbrinch/enclosurefx/actions/runs/48282653319) completed **successfully** for `develop` at `46fc8060417439ad49519c0ef5a2bcbe1e9efc52`. Verification jobs succeeded on Windows x64, Linux x64, macOS x64 and macOS ARM64 (plus experimental Linux ARM64); packaging jobs succeeded on Windows x64, Linux x64 and both macOS architectures. This supports the integrated automated build status of the merged DEF-001–011 code, but does **not** substitute for manual alpha acceptance testing of workspace file conflicts, read-only destinations, exFAT/SMB atomic-move fallbacks or multi-window scheduling. The 2026-12-08 CI failure on the earlier `3a71b62` develop commit was superseded by this later successful run.

---

## EFX-DEF-001 — Stale calculation results

**Priority:** P0  
**Status:** MERGED / verification evidence recorded below  
**Source:** `enclosurefx-ui/.../WorkspaceController.java`, `calculateDesigns()`, `updateCalculatedDesign()`; `CalculatedDesign.java`; `DesignCalculation.java`  
**Suggested branch:** `fix/efx-def-001-stale-calculations`

### Problem

`calculateDesigns()` retains a previous `CalculatedDesign` by design ID and replaces a result field only when a new `Execution` completes. Missing executions do not clear old fields. Xmax, AES power and program power are also updated only when non-null.

This can leave an earlier sealed curve attached to an invalid vented configuration, preserve port-velocity data after switching to sealed, or retain old limits when the new driver has no corresponding specification. Previous results can appear current even though inputs have changed.

### Proposed fix

Define an explicit **calculation validity/lifecycle contract**, owned by the calculation coordination layer rather than by individual graph renderers: `PENDING`, `VALID`, `UNAVAILABLE` and `FAILED`. Bind result validity to the current calculation generation/revision and configuration (driver, enclosure, signal, precision, filters). Existing curves may remain visible *as clearly stale* while new work is pending, but never be presented as valid current results.

When the new calculation is empty or a particular output is inapplicable, explicitly invalidate/remove that output; do the same for absent Xmax/AES/program-power values. Preserve intentional UI continuity only with a clear distinction between cached display data and valid engineering data. Prefer extracting this orchestration into testable non-JavaFX logic rather than making every graph implement state handling.

### Acceptance criteria

- Sealed ↔ vented transitions remove/invalidate incompatible output, particularly port velocity.
- Missing volume, tuning, port or loss input cannot leave the previous result marked valid.
- Replacing a driver without Xmax/AES/program-power values clears those previous values.
- Completion from an obsolete generation cannot mark a result current.
- Focused tests reproduce these cases without requiring a running JavaFX application.

**Dependency:** Define the validity/error representation so EFX-DEF-002 can reuse it.

### Merge and verification evidence

- Merged to `develop` via [PR #6](https://github.com/nikolajbrinch/enclosurefx/pull/6), merge commit `f38989d3c2f469ed4d084b40183774c561f40fd0`.
- GitHub Actions run `46949855762`: overall **success**; all listed verify and package jobs succeeded, including experimental Linux ARM64.
- The project owner reports completed JDK 21 test runs and a manual code review. These are owner-reported checks; their command output is not embedded in this register.


---

## EFX-DEF-002 — Unhandled calculation failures

**Priority:** P0  
**Status:** MERGED / verification evidence recorded below  
**Source:** `WorkspaceController.subscribe()` (uses `execution.stage().thenAccept(...)`); `calculateDesigns()`  
**Suggested branch:** `fix/efx-def-002-calculation-failures`

### Problem

`thenAccept` does not handle exceptional completion. Executor rejection, failed dependencies and task exceptions can go unreported, potentially leaving old graphs visible. A synchronous exception from `calculator.calculate(design)` can abort the loop and prevent later designs from being submitted.

### Proposed fix

Use an explicit completion handler (e.g. `whenComplete`) distinguishing success, expected cancellation of an obsolete generation, unavailable/invalid input and unexpected failure. Log unexpected exceptions with design and calculation context. Mark the relevant output/design as failed and give a proportionate UI indication without treating cancelled obsolete work as a new user error. Isolate synchronous failures per design.

### Acceptance criteria

- Exceptional asynchronous completion is logged and changes state to `FAILED`, never silently retained as valid.
- Obsolete generation cancellation does not trigger a misleading error.
- A synchronous error for one design does not prevent subsequent designs from calculating.
- Tests cover failure, cancellation, rejection and normal completion.

**Dependency:** EFX-DEF-001 result-state contract.

### Merge and verification evidence

- Merged to `develop` via [PR #7](https://github.com/nikolajbrinch/enclosurefx/pull/7), merge commit `ff048d144329c2ee727cb0bfc480bf05b9cfc9a4`.
- GitHub Actions run `46967596439`: all five standard **verify** jobs succeeded (Windows x64, Linux x64, macOS x64, macOS ARM64, and experimental Linux ARM64). The overall workflow conclusion was **failure**; the macOS ARM64 packaging job was **cancelled**, while the other packaging jobs succeeded. Do not record this workflow as fully green.
- The project owner reports completed JDK 21 test runs and a manual code review. These are owner-reported checks; their command output is not embedded in this register.


---

## EFX-DEF-003 — Executor queue saturation and cancellation

**Priority:** P1  
**Status:** MERGED via [PR #15](https://github.com/nikolajbrinch/enclosurefx/pull/15) into `develop` at `70db03322e5831e87df1a08b02921aec1194f2e0`; kernel tests and JDK 27 benchmark passed  
**Source:** `enclosurefx-kernel/.../DefaultKernel.java`, `DeferredExecution.java`  
**Branch:** `fix/efx-def-003-kernel-scheduling` (created from `develop` at `fe1b7a78912ae9ed93b3f78e9df506bbe5acff93`)

### Problem

`DefaultKernel.create()` configures one worker per available processor, `ArrayBlockingQueue<>(32)` and `AbortPolicy`. Internal dependency tasks may exceed the number of visible graph results. Rapid edits/undo, multiple designs or costly BigDecimal evaluations can saturate the queue. A `DeferredExecution` does cancel an attached `Future`, but cancelled tasks and running computation may not promptly free capacity; calculations do not uniformly check cancellation inside expensive loops.

The extent of real user impact has **not** been measured.

### Proposed fix

First specify desired scheduling/backpressure behavior and reproduce saturation with a small deterministic executor. Ensure cancelled generations release queued work promptly, propagate rejection as a visible failure, and add cooperative cancellation checks in expensive calculations where justified. Consider execution-slot/coalescing policies for superseded work. Do **not** simply switch to an unbounded queue or increase capacity as a substitute for defining semantics.

### Acceptance criteria

- Stress tests cover repeated recalculation, cancelled queued tasks, executor rejection and a constrained pool.
- Old generations cannot update the current view.
- Rejection and failure are observable.
- Queue/resource consumption and shutdown remain bounded and predictable.

**Dependencies:** EFX-DEF-001/002 for visible result state and errors. **EFX-DEF-008** separately owns application/kernel shutdown behavior, including the risk of blocking the JavaFX thread; successful queue eviction in DEF-003 does not establish nonblocking shutdown.

### Branch implementation and verification

- `DeferredExecution` receives a cancelled-future eviction callback. Its `cancel()` and late `attach()` paths cancel the `Future` and ask the owning executor to remove it from its bounded work queue.
- `DefaultKernel` performs eviction only when the injected executor is a `ThreadPoolExecutor`; other `ExecutorService` implementations retain their own cancellation policy. This also applies to dependent executions after they become queued.
- The worker count, bounded queue of 32 and `AbortPolicy` remain unchanged; rejection still completes the returned stage exceptionally for the UI's DEF-002 failure handling.
- Added deterministic single-worker/one-slot tests covering queued cancellation, repeated superseding, rejection at saturation, cancellation before dependency completion, and cancellation of already queued dependent tasks.
- **Kernel tests:** Owner reported the test suite green; reviewer independently reported all five `DefaultKernelSchedulingTest` cases passing on JDK 21 with JUnit stubs, repeated five times without failures. These reports do not establish end-to-end vented calculation latency.
- **Opt-in full-calculation benchmark:** Added `VentedCalculationPerformanceBenchmark` in the vented physics test module. It runs the actual production orchestrator, all eight audio curves for a 10NW650 30 L / 60 Hz fixture at Precise (34 digits) and Ultra (40 digits), with five warmups and twenty measured recalculations per mode. It checks all eight outputs and prints median, p95 and maximum wall-clock time, processor count and JDK. It deliberately has no timing-based assertion and is excluded from default Surefire patterns (class name ends in `Benchmark`, not `Test`).
- **Executed on Mac with JDK 27:** `mvn -pl enclosurefx-physics-vented -am -Dtest=VentedCalculationPerformanceBenchmark -Dsurefire.failIfNoSpecifiedTests=false test`. User-supplied Surefire output: **Tests run: 1, Failures: 0, Errors: 0, Skipped: 0**. Host reported **10 available processors** and **JDK 27.0.1.1+5**. Each precision used five warmups and twenty measured complete recalculations, covering all eight curves.

  | Full vented calculation | Median | P95 | Maximum observed |
  | --- | ---: | ---: | ---: |
  | Precise (34 digits) | 73.00 ms | 85.06 ms | 90.85 ms |
  | Ultra (40 digits) | 83.94 ms | 89.07 ms | 89.21 ms |

  These are measured samples on this Mac, **not an absolute upper bound** on all designs, hardware, concurrent workloads, or future physics models.
- **Decision:** Deliberately **do not implement cancellation of already running physics calculations** for DEF-003. The measured complete calculation finishes in approximately 70–90 ms (maximum observed **90.85 ms**) on the measured Mac; extending cancellation through physics modules would add substantial complexity without a demonstrated benefit. **Revisit this decision** if new calculation types, denser frequency sweeps, additional concurrent work, or other changes make individual calculations substantially slower. Superseded results remain protected by the generation checks from DEF-001/002.
- **Separate dependency:** Application shutdown and potential blocking of the JavaFX thread remain within **EFX-DEF-008**, not DEF-003. Queued cancellation does not guarantee prompt termination of a running calculation.

### Related merged-defect status reconciliation

- **EFX-DEF-005:** [PR #13](https://github.com/nikolajbrinch/enclosurefx/pull/13) merged into `develop` at `9181281e366621547b9fd150fe1f3d3b4b4befe7`. The owner reported green tests; do not retain the old "implemented on branch" status.
- **EFX-DEF-011:** [PR #14](https://github.com/nikolajbrinch/enclosurefx/pull/14) merged into `develop` at `fe1b7a78912ae9ed93b3f78e9df506bbe5acff93`. The owner reported green tests; accepted filesystem and TOCTOU caveats remain documented in its own section.

---

## EFX-DEF-004 — Non-atomic workspace save

**Priority:** P1  
**Status:** MERGED into `develop` via [PR #11](https://github.com/nikolajbrinch/enclosurefx/pull/11) on 2026-12-03; subsequent `develop` CI passed  
**Source:** `enclosurefx-serialization/.../JacksonWorkspaceSerializer.java`, `write()`; `enclosurefx-platform/.../filesystem/AtomicFileWriter.java`  
**Branch:** `fix/efx-def-004-atomic-workspace-save` (merged; commit `a5b12e9c93b37c49a844e6079f1139d5e7d569ac`)

### Problem

Jackson previously wrote directly to the destination workspace file. Serialization, disk or process failure could truncate or corrupt the previous valid document.

### Contract

- Serialize completely to a temporary file in the destination directory and replace with `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)`. No non-atomic fallback.
- Serialization and atomic-replacement errors preserve the old document and remove the temporary file when cleanup is possible.
- Follow existing symlinks to their real target without replacing the link itself. Reject dangling symlinks.
- Reject normal Save when the existing file is not writable; do not bypass file read-only permissions simply because the parent directory permits rename.
- Copy supported POSIX permissions and ACL metadata on a best-effort basis. Metadata errors are logged and do not independently fail the save; each strategy is attempted separately.
- Avoid rewriting ACL lists when original and temporary lists are already equal, to reduce changes to inherited ACL behavior.
- Do not change settings persistence (EFX-DEF-005). Power-loss durability (`fsync`/directory syncing), native Windows ACL fidelity, and extended attributes remain separate concerns.
- **Out of scope (EFX-DEF-011):** A file may be created or replaced after the user selects or confirms a Save/Save As destination but before the atomic replacement. The atomic move does not make the entire save-decision-to-write sequence atomic. Detecting these overwrite conflicts belongs to DEF-011; this limitation is consciously accepted for DEF-004.

### Implementation

- `JacksonWorkspaceSerializer.write()` delegates to `org.enclosurefx.platform.filesystem.AtomicFileWriter`; serialization and I/O exceptions are wrapped in `WorkspaceSerializationException` with their original causes.
- `enclosurefx-platform` contains the single `OperatingSystem` implementation, the reusable atomic writer and the `FileMetadata` interface.
- `NioFileMetadata` implements `FileMetadata`. File-store capabilities and POSIX/ACL strategies are internal details, rather than a public capability record.
- `verifyWritable` is strict: check effective writability plus POSIX read-only permissions and DOS read-only attributes where the provider exposes them. `copy` is best effort.
- Metadata-copy warnings avoid repeated full stacktraces at WARN level; detailed failures are logged at DEBUG.
- `AtomicFileWriter` lives in platform so application may reuse it for settings under DEF-005 without a serialization dependency.
- Temporary-file cleanup suppresses a secondary cleanup exception onto the original failure. Crash interruption may leave a temporary file.

### Verification

The reviewer ran all 12 platform `AtomicFileWriterTest` cases with JDK 21 and JUnit/Log4j stubs, as both root and a normal user (`nobody`), and reported all 12 passing for the capability-branch variant. The reviewer confirmed that strict read-only checks, ACL comparison, metadata best effort, and shared atomic writer behave as intended. This review is distinct from a full Maven/JPMS build.

The macOS ARM64 JDK 27.0.1.1 Surefire report dated 2026-12-03 showed 12 tests, 0 failures/errors, and two expected skips: ACL and DOS file attribute views are unavailable on that filesystem. Following the review, capability-specific tests were returned to explicit JUnit assumptions (rather than reporting green without exercising the capability); **Windows NTFS requires ACL and DOS views and fails if they are missing**. Other filesystem types skip capability-specific tests when support is absent, while general atomic-save tests continue to execute.

GitHub Actions build for merge commit `a5b12e9c93b37c49a844e6079f1139d5e7d569ac` was cancelled, but the subsequent `develop` build [47139309693](https://github.com/nikolajbrinch/enclosurefx/actions/runs/47139309693) completed successfully at commit `1526bb1f2411a28090be395a73fa9ac7f007dd8c`, which includes DEF-004. Windows ACL/DOS and network-backed SMB/NFS filesystem-specific behavior still require targeted verification.

The unrelated test-support modularization is isolated on `refactor/efx-test-support-modules` based on `develop`. This DEF-004 branch deliberately uses independent JUnit/Log4j test dependencies for the new platform module and preserves the existing `enclosurefx-test-support` module elsewhere.

Metadata preservation remains best effort and may fail on restricted shares. ACL-list comparison reduces but does not guarantee exact Windows inheritance semantics. Atomic replacement does not promise power-loss durability.

---

## EFX-DEF-005 — Save errors and settings persistence

**Priority:** P1  
**Status:** MERGED into `develop` via [PR #13](https://github.com/nikolajbrinch/enclosurefx/pull/13), merge commit `9181281e366621547b9fd150fe1f3d3b4b4befe7`; owner reports green tests  
**Source:** `WorkspaceWindowManager.saveWorkspace()`, `canCloseWorkspace()`, `FileApplicationSettingsStore.save()`  
**Suggested branch:** `fix/efx-def-005-save-error-handling`

### Problem

A failed workspace write propagates as an exception without a user-facing error dialog. During close, the normal save/dirty-state decision cannot complete. The code marks the workspace saved **after** successful serialization, which is correct; do not regress this. Application settings are likewise written directly to their YAML file, exposing them to interrupted-write corruption.

### Proposed fix

Handle expected save failures at the application/UI boundary; show the filename and useful cause, leave the document dirty, prevent close from proceeding on failure, and allow retry or a different path. Keep Save As path binding unchanged if the write fails. Protect settings with the same temp-file/atomic-replace mechanism from EFX-DEF-004, or split it into a separate explicitly approved issue if scope is too large.

### Acceptance criteria

- Failed Save and Save As produce a visible, actionable error.
- Closing after a failed Save does not silently discard unsaved changes.
- Workspace remains dirty and retains its previous path on failure.
- Interrupted settings save does not truncate the previous valid settings.
- Tests use a failing serializer/store rather than relying on JavaFX thread exceptions.

**Dependency:** Prefer shared atomic-file-writing behavior from EFX-DEF-004.

### Implementation

- Save and Save As report write failures in a localized error dialog with the destination path and underlying reason.
- A failed write does not update the session path, workspace name, or savepoint.
- Close and Quit refuse to discard pending edits after a failed or incomplete save; the decision is isolated in `WorkspaceCloseOperation` for direct tests.
- Settings persistence uses the shared `AtomicFileWriter`, retaining the previous settings file if writing fails.
- Regression tests cover failed/successful Save As, close decisions (including SAVE, CANCEL, DISCARD and clean sessions), and atomic settings writes.

**Verification:** Implemented, reviewed, and merged via PR #13. The owner confirmed green tests; detailed run output is not recorded here.

---

## EFX-DEF-006 — Intentional permissive decimal input

**Priority:** P1 (original report; reclassified as not a defect)  
**Status:** CLOSED / NOT A DEFECT — BY DESIGN  
**Source:** `enclosurefx-ui/src/main/java/org/enclosurefx/ui/units/DecimalInputParser.java`  
**Documentation branch:** `docs/efx-def-006-parser-contract`

### Decision

The existing behavior is intentional and locale-independent. Both comma and
period are accepted. The **rightmost** separator is the decimal separator;
all earlier commas and periods are ignored without validating their grouping.
For instance, `1.000,25`, `1,000.25`, `1.000.25` and `1,000,25`
all parse as 1000.25.

A single separator is **always** decimal: `1.000` and `1,000` both
parse as 1, **not** 1000. This ambiguity is an acknowledged consequence of
the agreed input contract, not a bug in the parser.

### Resolution

Keep the parsing algorithm unchanged. Clarify its precise contract with
class-level English Javadoc and concrete examples. This was reviewed and
agreed as **BY DESIGN**, not a locale-sensitive numeric parsing defect.
No fix to calculation or input semantics is required.

---

## EFX-DEF-007 — Executor ownership per workspace

**Priority:** P2  
**Status:** MERGED into `develop` via PR #9 (`ad0848f530909e0d0f8a405616d08027c6b39233`); develop JDK 27 CI passed  
**Source:** Workspace initialization and `DefaultKernel.create()`  
**Suggested branch:** `fix/efx-def-007-executor-ownership`

### Problem

Each workspace can create a CPU-sized executor. Several open workspaces may compete for many workers and calculation slots.

### Proposed fix

Use one application-owned kernel shared across workspaces, with workspace-local execution cancellation and generation tracking. The original recommendation was to settle DEF-003's scheduling contract first; the project explicitly chose to establish ownership in DEF-007 before addressing scheduling in DEF-003. This is a deliberate change in sequencing, not an implicit resolution of scheduling concerns.

### Acceptance criteria

- Ownership, shutdown, cancellation and cross-workspace isolation are documented.
- Multiple workspaces have bounded and predictable resource consumption.
- Closing one workspace cannot cancel another's work.

### Implementation

- `ApplicationContextFactory` constructs one `Kernel`, retained by the application-owned `ApplicationContext`.
- `WorkspaceWindowManager` passes the shared kernel to each `WorkspaceController` before binding its workspace session.
- Workspace disposal cancels that workspace's active calculations but no longer closes the shared kernel.
- `ApplicationContext.close()` closes the kernel and database at application shutdown, attempting both closures even if the first fails.
- Added `ApplicationContextKernelTest` to check kernel identity, application-owned executor shutdown and cancellation isolation between two independent executions on the shared kernel.
- Executor capacity, cancellation implementation and scheduling policies remain unchanged for EFX-DEF-003. A shared pool of N workers and a single 32-task queue with `AbortPolicy` now serves all workspaces. This is bounded, but not yet fair or predictable under contention: heavy activity in one workspace can cause tasks from another to be rejected. DEF-002 ensures the rejection is observable rather than exposing stale valid results. Scheduling fairness and backpressure belong to DEF-003. The potentially blocking application shutdown remains in scope for EFX-DEF-008.

### Verification status

Both tests in `ApplicationContextKernelTest` were executed by the reviewer with JDK 21 using a stub instead of JUnit; both passed in five consecutive runs. The isolation test subsequently gained `@Timeout(10)` and explicit latch release in `finally`; no later test run was reported. PR #9 was merged into `develop` (merge commit `ad0848f530909e0d0f8a405616d08027c6b39233`). Subsequent `develop` CI completed successfully on JDK 27 at `46fc806` (run 48282653319; Windows x64, Linux x64 and macOS x64/ARM64 verification jobs). The original JDK 21 stub-test result remains separate; JavaFX wiring was reviewed statically, not manually tested end-to-end.

**Follow-up:** EFX-DEF-008 (shutdown responsiveness) and EFX-DEF-003 (queue/cancellation scheduling).


---

## EFX-DEF-008 — Potentially blocking application kernel shutdown

**Priority:** P2  
**Status:** CLOSED / NOT A DEFECT — BY DESIGN; synchronous shutdown hardening MERGED via [PR #16](https://github.com/nikolajbrinch/enclosurefx/pull/16); develop CI passed  
**Source:** `EnclosureFxApplication.stop()`, `ApplicationShutdown.close()`, `ApplicationContext.close()`  
**Branch:** `fix/efx-def-008-shutdown-hardening` (created from `develop` at `70db03322e5831e87df1a08b02921aec1194f2e0`)

### Decision and rationale

The potential application-exit wait is deliberate, not a demonstrated user-facing defect:

- **EFX-DEF-007** already removed the actual window-close problem: closing an individual workspace cancels only its own calculations and never closes the shared kernel.
- The JavaFX **`Application.stop()`** callback runs during application shutdown, after normal workspace closure and as the UI is going away. An ordinary outstanding calculation does not justify a separate shutdown thread.
- EFX-DEF-003 measured all eight vented curves at **Precise (34): median 73.00 ms, p95 85.06 ms, max 90.85 ms** and **Ultra (40): median 83.94 ms, p95 89.07 ms, max 89.21 ms**, on the owner's Mac reporting 10 processors and JDK 27.0.1.1+5 (20 measured runs per mode). **Approximately 91 ms is a maximum observed in this benchmark, not a hard latency bound**: other designs, future calculations, denser sweeps or non-cooperative tasks may run longer.
- **Synchronous kernel-then-database shutdown** preserves the ordering guarantee: on a successful return from `ApplicationContext.close()`, its database shutdown has completed. Moving shutdown to a background thread would weaken that boundary without a demonstrated benefit.

### Narrow hardening included with this closure

- Keep `ApplicationContext.close()` synchronous. Make it `synchronized` and idempotent with a `closed` flag, set before cleanup. A concurrent second caller blocks until the first exits and does not close either resource twice.
- If the first close attempt fails, the first caller receives the failure. A later call returns without retrying partially closed resources. This is an **at-most-once close attempt**, not a guarantee of successful cleanup after an error.
- Keep the original kernel-then-database order and attempt database closure even if kernel closure throws. JavaFX `stop()` invokes a small synchronous `ApplicationShutdown` helper, which logs a runtime shutdown failure via Log4j rather than throwing it through the JavaFX lifecycle.
- Tests added for two concurrent close callers blocked on a slow database close, one-time cleanup, failed-close/no-retry behavior, and error handling through the JavaFX-independent shutdown boundary.
- **Merge/verification:** Hardening merged via [PR #16](https://github.com/nikolajbrinch/enclosurefx/pull/16) at `c35bc84dd9c6d46bed784ec66d6265fcfb9c6e86`. Subsequent `develop` CI passed on JDK 27 at `46fc806` (run 48282653319), including Windows, Linux and macOS verification jobs. This is automated verification, not a manual test of application shutdown.

**Dependencies:** EFX-DEF-007 provides application-level ownership of the shared kernel; EFX-DEF-003 provides queue cancellation and the measured vented latency context.


---

## EFX-DEF-009 — JDBC transaction cleanup may mask failures

**Priority:** P2  
**Status:** MERGED / [PR #17](https://github.com/nikolajbrinch/enclosurefx/pull/17), 2026-12-08; subsequent develop JDK 27 CI passed  
**Source:** `enclosurefx-persistence-jdbc/.../TransactionManager.java`, `inTransaction()`  
**Branch:** `fix/efx-def-009-transaction-cleanup` (created from `develop` at `c35bc84dd9c6d46bed784ec66d6265fcfb9c6e86`)

### Problem

Restoring `setAutoCommit(original)` or closing a connection can fail during transaction cleanup. Such failures must not hide a primary work/commit error or cause callers to retry work that has already been committed.

### Decision and failure contract

- **Work failure:** Attempt rollback. Preserve the original unchecked exception or `Error`; wrap a checked failure in `JdbcException` with its original cause. Attach rollback and restoration failures as suppressed exceptions. `try-with-resources` likewise retains a connection-close failure as suppressed on the thrown exception.
- **Commit throws:** Attempt rollback, retain the commit exception as the cause of a neutral `JdbcException("Transaction failed", ...)`, and attach rollback/restoration failures. **A thrown commit exception does not prove rollback succeeded or even that commit failed on the server. The durable transaction outcome may be unknown.** Do not describe this path as definitely rolled back.
- **Commit returns normally:** The transaction is treated as committed. If restoring auto-commit and/or closing the connection subsequently raises `SQLException`, log a concise Log4j **WARN** and the stack trace at **DEBUG**, and **return the committed work's result**. Do not retry or rollback committed work, and do not throw a cleanup exception that suggests the save failed. Independent post-commit cleanup failures are each logged.
- **ThreadLocal cleanup:** Always remove `current` before attempting auto-commit restoration, including error paths. A nested transaction shares the existing connection rather than acquiring or closing another one.

### JDBC connection ownership and limitation

Connections come from a caller-owned `DataSource` and are closed at the end of the outer transaction. The current application uses HSQLDB `JDBCDataSource` with non-pooled connections, but `TransactionManager` remains generic: restore the original auto-commit state before closing. **If a future connection pool is introduced, a failed `setAutoCommit(original)` might return a connection with `autoCommit=false` to that pool.** Pool-specific connection invalidation/eviction (potentially `Connection.abort(...)`) must be reviewed before enabling pooling. Logging alone is not proof that a pooled connection has been safely reset.

### Implementation and regression tests

- Added `log4j-api` to `enclosurefx-persistence-jdbc/pom.xml` and `requires org.apache.logging.log4j` to its module descriptor.
- Consolidated overlapping tests into `TransactionManagerTest`. Cases cover work exceptions, checked exceptions, `Error`, commit exceptions, rollback/restore/close failure suppression, successful commit followed by restore and/or close failure, nested transactions and ThreadLocal cleanup.
- Earlier review reported that all 13 tests in the two original test classes passed three times with **JDK 21 and a JUnit stub**. Those results do **not** verify the final implementation, which changes post-commit behavior and consolidates tests.
- **Merge:** [PR #17](https://github.com/nikolajbrinch/enclosurefx/pull/17) was merged into `develop` on 2026-12-08 at 19:07:36 UTC. **Verification:** Subsequent `develop` CI passed on JDK 27 at `46fc806` (run 48282653319), covering the merged code. A separate local run of the final tests is not recorded here; automated CI and local verification are distinct.

From the repository root, without `install`:

```bash
mvn -pl enclosurefx-persistence-jdbc -am test
```


---

## EFX-DEF-010 — Audio frequency sweep endpoint

**Priority:** P3  
**Status:** MERGED into `develop` via [PR #18](https://github.com/nikolajbrinch/enclosurefx/pull/18), commit `46fc8060417439ad49519c0ef5a2bcbe1e9efc52`; owner tests and develop JDK 27 CI passed  
**Source:** `FrequencySweeps.AUDIO`, `FrequencySweep.frequencies()`, `FrequencySweepCalculator.calculate()`  
**Branch:** `fix/efx-def-010-frequency-endpoint` (created from `develop` at `3a71b62ffda898955bb656e244f06f9b8a30844b`)

### Problem

The audio frequency sweep uses multiplicative stepping from 5 Hz towards 20,000 Hz at 24 points per octave. A calculated next point can overshoot the upper bound without ever generating an exact 20,000 Hz sample. The original record method and calculator duplicated the step logic and had different progress checks.

### Decision and implementation

- **Inclusive endpoints:** Both the supplied minimum and maximum frequency are always included as the **exact original `Frequency` values**, not approximations obtained by repeated multiplication. If minimum and maximum compare equal in the evaluator, return a single sample.
- Intermediate frequencies follow geometric stepping by `2^(1/pointsPerOctave)` and must be **strictly increasing** in the numeric backend. Reserve at least **half a nominal geometric step** before the exact maximum: if the *next* candidate multiplied by `2^(1/(2·pointsPerOctave))` reaches or exceeds the maximum, omit that candidate and append the exact maximum instead. This prevents a final near-duplicate caused by rounding on the frequency grid. If the evaluator cannot make progress, throw `ArithmeticException` rather than loop forever.
- **Exception:** If the entire specified range is narrower than half a geometric step, retain both exact endpoints (two samples); the minimum-spacing rule is mathematically impossible for that special case. If minimum equals maximum, retain one sample.
- Require a strictly positive frequency range with `minimum <= maximum` and `pointsPerOctave > 0`. Reject invalid ranges or resolutions.
- `FrequencySweep.frequencies()` owns the calculation. `FrequencySweepCalculator.calculate()` delegates to this single implementation so the two public APIs share the same semantics.
- **Final decision:** The 5–20,000 Hz AUDIO sweep changes from **289 to 288 samples**, preserving the exact 20,000 Hz endpoint while eliminating the too-short final interval. This adjusts the final graph interval and may slightly change results calculated at the upper end of a curve.
- Tests cover AUDIO and its 288-point count, 20–20,480 Hz @ 24 points/octave, 1–1,024 Hz @ 3 points/octave, short 100–101 Hz @ 24 points/octave, exact endpoints, invalid inputs, calculator parity and strictly increasing samples using `DoubleEvaluator` and `BigDecimalEvaluator(MathContext.DECIMAL128)`.
- **Numeric boundary caveat:** Exact half-step tie cases can round differently between double and BigDecimal, so equal sample counts across backends are asserted **for the tested intervals**, not promised universally. Iterative multiplication is intentionally retained in this fix.

### Verification

**Owner verification (2026-12-09):** The owner reports green tests after the final half-step correction and expanded regression suite, following the JDK 27 Maven test instructions below. Test execution was owner-reported, not run through this GitHub connector. **Merged via [PR #18](https://github.com/nikolajbrinch/enclosurefx/pull/18)** on 2026-12-09 at 10:35:12 UTC. Subsequent `develop` JDK 27 CI passed (run 48282653319), with successful Windows, Linux and macOS verification and packaging jobs. The owner's green local tests remain owner-reported.

From the repository root:

```bash
mvn -pl enclosurefx-physics -am test
```


---

## EFX-DEF-011 — Save may overwrite a file created or changed after the user's decision

**Priority:** P1  
**Status:** MERGED into `develop` via [PR #14](https://github.com/nikolajbrinch/enclosurefx/pull/14), merge commit `fe1b7a78912ae9ed93b3f78e9df506bbe5acff93`; owner confirms green tests  
**Source:** `WorkspaceWindowManager.saveWorkspaceAs()`, `WorkspaceWindowManager.saveWorkspace()`, `JavaFxWorkspaceFileDialogs.saveWorkspace()`, `AtomicFileWriter.write()`  
**Branch:** `fix/efx-def-011-save-overwrite-conflict` (created from `develop` at `9181281e366621547b9fd150fe1f3d3b4b4befe7`)

### Problem

The native Save As dialog may confirm that a chosen name is available, or obtain approval to overwrite an existing file, but another process can create or replace the destination before EnclosureFX performs its atomic move. Likewise, between a user's decision to save and the actual replacement, the file may no longer be the file for which overwrite was authorized.

The temporary-file-and-atomic-rename approach from DEF-004 prevents partially written workspace documents, but it does not make destination selection, overwrite authorization and replacement one indivisible operation. A check with `Files.exists()` followed by a move has a time-of-check-to-time-of-use (TOCTOU) race. `ATOMIC_MOVE` also does not portably guarantee no-clobber semantics for an already existing destination.

This is a distinct data-loss risk and is **not classified as a DEF-004 regression**. DEF-004 deliberately leaves overwrite races outside its scope.

### Proposed fix

Define explicit new-file and authorized-overwrite semantics so a save cannot silently replace a different or newly created file after the user's decision. Investigate which conditional-create/replace primitives and identity checks can actually guarantee this on supported local and network file systems; do not treat a preflight existence check as an atomic guarantee. Report a detected conflict at the application/UI boundary and let the user decide how to proceed without silently discarding either file.

### Acceptance criteria

- If the Save As destination was absent when the user chose it but appears before writing, it is not silently overwritten.
- If an authorized overwrite target is replaced or materially changes before the actual write, the application detects or safely prevents an unauthorized replacement under its documented platform guarantees.
- Any conflict leaves the workspace unsaved/dirty, preserves its previous path, and offers a clear user-facing choice (for example retry, Save As, or explicit overwrite).
- Regression tests simulate destination creation/replacement between decision and commit, including the limits of the selected filesystem primitives.
- Platform/provider limitations and behavior on SMB/NFS are documented explicitly rather than claimed to be fully race-free without evidence.

### Scope exclusion

Do **not** implement background monitoring of changes to a file while a workspace is open (such as a “file changed on disk” notification). That is a separate feature; DEF-011 only covers the save-decision-to-write conflict window.

**Dependencies:** EFX-DEF-004 (shared atomic writer) and EFX-DEF-005 (user-facing conflict/error handling).

### Work on the DEF-011 branch

- `FileVersion` captures the selected destination's identity, canonical target, size, modified time and SHA-256 contents, with an explicit recheck before replacement.
- Opening a workspace records the observed disk version; ordinary Save compares against the version captured on open or after the last successful save, not a freshly captured version at Save time.
- Save As captures the selected path after the native file chooser returns. The operating system's native overwrite confirmation is used without a duplicate application prompt; the captured version is rechecked when writing. Native chooser semantics are platform-dependent and do not constitute an atomic authorization.
- For an absent destination, `AtomicFileWriter.writeIfUnchanged` first attempts `Files.createLink` (no-clobber, complete file), and falls back when hardlinks are rejected with `UnsupportedOperationException` or `FileSystemException` (including typical exFAT/FAT32/SMB errors): reserve the name with `Files.createFile`, recheck the empty reservation, then use `ATOMIC_MOVE` for replacement. No unconditional overwriting of a competing file is intentional; the fallback has an explicitly documented residual TOCTOU window and a transient empty destination.
- For an existing destination, the writer checks the expected version again immediately before `ATOMIC_MOVE` and returns a distinct `FileConflictException` on a detected conflict. The UI finds that exception **anywhere in the cause chain** and offers explicit **Overwrite Anyway / Save As / Cancel** choices; Overwrite recaptures the current version and retries conditionally. Cancel leaves path/savepoint/dirty state intact. This is intentionally a separate confirmation from native Save As overwrite selection, so normal Save As does not produce two successive confirmations.
- New-file saves attempt to apply normal filesystem default POSIX permissions instead of inheriting `createTempFile` mode 0600; this is **best-effort**, consistent with DEF-004: rejected or unsupported permission metadata is logged with Log4j and the completed save continues with the temporary file's existing permissions (typically 0600). Regression tests compare supported permissions with ordinary `Files.createFile` permissions and inject permission-copy failure both with hardlinks and with the reservation fallback. Regression tests cover external modifications, competing file creation during serialization, unsupported-hardlink fallback, matching timestamps with differing content, removed files, symlinks, nested conflict exception causes, and serializer conflict propagation. The unused `WorkspaceSaveOperation.save()` path was removed; the unconditional public `WorkspaceSerializer.write()` API remains for non-UI callers and is explicitly documented as legacy (UI always calls `writeIfUnchanged`).

### Verification and limitations

**Verification reported by reviewer:** 28 isolated tests passed on JDK 21 with JUnit/Log4j stubs, run as both root and `nobody` with `umask 022`; the Linux ACL-specific test was skipped as expected. This includes `rejectedDefaultPermissionsDoNotPreventNewFileSave` and `unsupportedDefaultPermissionsDoNotPreventHardlinkFallback`, both with only the destination file remaining afterward. This is reviewer-reported verification, not a full Maven/JPMS test run. The owner subsequently confirmed that **all tests are green**, superseding the earlier pending-tests status. The exact CI workflow/run ID and JDK version for that confirmation have not been independently recorded here.

**Status: implementation reviewed, owner-reported green tests, merged via PR #14 (CI run/version evidence not linked).** Existing-file overwrite is **not fully race-free**: a different process can modify the file between the final version check and the atomic replacement; standard Java NIO does not provide a portable atomic compare-and-swap rename. This means the second acceptance criterion is only fulfilled for conflicts detected before the final check, not for adversarial concurrent modification in that last window. Do not mark DEF-011 complete without deciding the platform-specific or product-level guarantee.

Hard-link creation may be rejected by providers/shares (including FAT32/exFAT and SMB/NFS configurations). An atomic create-new reservation is the compatibility fallback; it can temporarily expose an empty file, and it cannot guarantee atomic no-clobber replacement after the reservation. A failed reservation fallback deliberately leaves the empty reservation in place rather than risk deleting a concurrent writer's replacement; the user must resolve that file. This is a known limitation until an ownership-safe cleanup mechanism is available. Provider behaviour and Windows NTFS/POSIX capabilities still require platform-specific tests. The native Save As chooser's overwrite prompt is treated as the one expected initial confirmation; native UI behaviour must be checked on macOS and Windows. **Known Save As race:** a path that was absent when the user chose it can become occupied before `FileVersion.capture()`; if the capture observes that new file as an existing destination, the subsequent conditional replacement may overwrite it without another explicit confirmation. Removing the duplicate confirmation leaves this millisecond-scale authorization gap; do not claim the chooser-to-capture interval is race-free. The code does not provide network-wide coordination between writers, lock remote processes, or guarantee power-loss durability. **Reviewed and accepted post-write capture limitation:** if `FileVersion.capture()` fails after a successful write (for example because a sync client immediately changes the file), `markSaved` is not called, and the workspace stays dirty with its previous path and recorded version. A save error/conflict may be shown despite content having been written; the next Save may conflict with the application's own saved file, and explicit Overwrite Anyway can recover. This conservatively protects against discarding changes and is accepted as safe, although potentially confusing, without adding special-case UI behavior.


---

## Engineering observations — not recorded as defects

- **Calculation precision:** Limited significant digits in measured T/S data do not by themselves justify removing generic `<T>`, BigDecimal or other evaluators. Measurement uncertainty and numerical evaluation error are distinct.
- **Test coverage:** Add focused tests for calculation coordination alongside EFX-DEF-001 and EFX-DEF-002. A broad test refactoring is not a prerequisite.
- **Release:** Treat EFX-DEF-001 and EFX-DEF-002 as blockers for a public alpha unless explicitly reconsidered. The release preparation branch remains separate.
- **Evidence:** Original review was static, without JDK 27 execution. Existing green build CI is not evidence that these particular behavioral defects are resolved.

## Recommended sequence

| Order | Defect | Rationale |
| --- | --- | --- |
| 1 | EFX-DEF-001 | Establish result validity |
| 2 | EFX-DEF-002 | Surface calculation failures |
| — | EFX-DEF-006 | Closed as BY DESIGN; no parser behavior change |
| 4 | EFX-DEF-004 | Protect workspace files; TOCTOU overwrite races deferred to DEF-011 |
| 5 | EFX-DEF-005 | Report save errors; protect settings |
| 6 | EFX-DEF-011 | Prevent unapproved overwrite between save decision and write |
| 7 | EFX-DEF-003 | Improve scheduling and cancellation |
| 8 | EFX-DEF-008 | Avoid blocking shutdown |
| — | EFX-DEF-007 | Already merged via PR #9; no further implementation planned here |
| 9 | EFX-DEF-009 | Harden JDBC transaction lifecycle |
| 10 | EFX-DEF-010 | Define frequency endpoint semantics |

Open defects require implementation and regression testing on separately agreed branches. EFX-DEF-001 and EFX-DEF-002 are merged, with recorded PR/CI evidence and owner-reported review and JDK 21 test runs; see their sections for details and the DEF-002 workflow caveat. EFX-DEF-006 is closed by design decision. No merge or release publication is authorized by this document.

---

## EFX-DEF-012 — Workspace open failures are not reported to users

**Priority:** P1  
**Status:** IMPLEMENTED / regression tests added; JDK 27 CI and review pending  
**Source:** `WorkspaceWindowManager.openWorkspace(Path)`, `startWorkspace(Stage)`, `WorkspaceFileDialogs`  
**Branch:** `fix/efx-def-012-workspace-open-errors` (created from `develop` at `46fc8060417439ad49519c0ef5a2bcbe1e9efc52`)

### Problem

When opening a workspace fails due to malformed/newer serialization, access denial, or a concurrent modification detected by `readWorkspaceAtVersion`, the menu/Open Recent path propagates an `IllegalStateException` to the JavaFX event thread without an actionable dialog. Startup restoration logs and opens an empty workspace, but does not tell the user why restoration failed.

### Acceptance criteria

- Display a localized error dialog with the selected path and underlying reason on read/deserialize/version failure; offer retry guidance for concurrent modifications.
- Both regular Open and Open Recent paths report the error; startup restoration gives clear feedback and retains its empty-workspace fallback.
- A failed read does not replace an existing workspace or leave a partially opened session/window/controller.
- Tests cover the failure-handling boundary and message-catalogue parity. Do not mark resolved before JDK 27 verification and review.

### Implementation and failure policy

- Implemented `WorkspaceOpenOperation.readAtVersion` as a testable read/version-check boundary; existing windows are not replaced on read failure.
- Regular Open and Open Recent now carry the originating workspace window into error reporting. Startup restoration shows a localized read-error dialog and opens an empty workspace instead of throwing on the JavaFX event thread.
- English and Danish error dialogs include the selected path and deepest exception message; localized `.properties` text uses a single escaped `\n` to render a real line break.
- **Decision:** Preserve unreadable recent-workspace entries on startup instead of removing them automatically. In particular, a disconnected NAS/SMB share or temporary permission problem can be recoverable. The user may see the dialog again on subsequent starts while automatic restore remains enabled. A missing file follows the existing missing-file removal behavior, unless the failure only becomes apparent after the preflight check.
- Added `WorkspaceOpenOperationTest` covering missing paths, serializer failures, concurrent file modification, and successful stable reads. These tests are not a substitute for a manual JavaFX dialog/restore test. **JDK 27 CI has not yet been verified on this branch.**


---

## EFX-DEF-013 — Settings persistence errors affect workspace lifecycle

**Priority:** P2; **P1 impact for startup restoration/controller consistency**  
**Status:** IMPLEMENTED on `fix/efx-def-013-settings-failure-isolation`; JDK 27 CI and review pending  
**Source:** `WorkspaceWindowManager.openWorkspace`, `startWorkspace`, `missingWorkspace`; `SettingsController.applyPreferences`; `DefaultApplicationSettingsService.updatePreferences`  
**Branch:** `fix/efx-def-013-settings-failure-isolation`

### Problem

The recent-workspace settings write can fail after successful workspace reading, aborting Open. During startup, a failure after `showWorkspace` is caught as if workspace restoration failed, and `newWorkspace(stage)` is called while the prior session/controller may still be tracked. Removing a missing recent workspace also writes unguarded. Preference updates mutate in-memory settings before persistence; a persistence failure prevents listeners being notified despite changed live state.

### Acceptance criteria

- Recent-workspace persistence is **best effort** in Open, startup restore, and missing-workspace handling. Log failure without invalidating a successful open, without duplicating windows, and without misrepresenting the underlying read outcome.
- Preferences commit atomically at the service boundary: persist a candidate first; only on successful persistence replace in-memory settings and notify listeners. On error, retain old preferences and keep the settings dialog open with a localized user-visible error.
- Regression tests inject settings-store write failures into recent-list and preferences flows, and verify listener behavior; manual JavaFX window/session verification is still required.
- Obtain explicit agreement on the dedicated branch before changing application code for DEF-013.


### Integration notes (2026-12-10)

- DEF-013's workspace window manager code now incorporates DEF-012's already-merged stable read boundary, localized error dialogs and originating window ownership, while retaining best-effort recent-workspace settings writes.
- On startup the read `try/catch` ends **before** `showWorkspace`. Updating recent workspaces occurs in its own protected `try/catch` after the window is shown; settings persistence errors cannot be mistaken for failed workspace restoration.
- Recent-workspace removal on missing-file paths is also best effort; the Clear Recent menu action catches settings-write failures.
- Preferences are saved before changing the in-memory state, and listener failures are isolated so remaining listeners are notified without reporting an already-committed preference change as a save failure.
- Added a regression test for a listener throwing after successful persistence, verifying that the committed settings remain active and subsequent listeners are notified. Earlier persistence-failure tests remain.
- The EN/DA message catalogs include both `workspace_open_error_*` and `settings_save_error_*` key families, without duplicates.
- **Status:** Changes committed on the DEF-013 branch; the owner merged `develop` into DEF-013, after which review identified a conflict-resolution regression: DEF-013's workspace recent-list guards and settings i18n keys were dropped. These have now been restored on this branch, while DEF-012's read-error handling and originating-window ownership remain intact. JDK 27 CI and the combined manual workspace-flow review are still outstanding.
