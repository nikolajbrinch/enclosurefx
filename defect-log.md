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
| EFX-DEF-003 | P1 | OPEN / configuration confirmed; load impact unverified | Executor saturation and incomplete cancellation |
| EFX-DEF-004 | P1 | IMPLEMENTED / AWAITING VERIFICATION | Workspace save is not atomic |
| EFX-DEF-005 | P1 | OPEN / confirmed in code | Save failures have no user-facing error handling |
| EFX-DEF-006 | P1 | CLOSED / NOT A DEFECT — BY DESIGN | Intentional permissive decimal input grammar |
| EFX-DEF-007 | P2 | MERGED / PR #9; review and JDK 21 stub tests reported | Executor ownership and capacity per workspace |
| EFX-DEF-008 | P2 | OPEN / blocking call confirmed | Kernel shutdown may block JavaFX thread |
| EFX-DEF-009 | P2 | OPEN / confirmed risk | JDBC transaction cleanup may mask original failure |
| EFX-DEF-010 | P3 | OPEN / endpoint semantics to confirm | Audio frequency sweep does not guarantee exact 20 kHz endpoint |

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
**Status:** OPEN / configuration confirmed; load behavior needs reproduction  
**Source:** `enclosurefx-kernel/.../DefaultKernel.java`, `DeferredExecution.java`  
**Suggested branch:** `fix/efx-def-003-kernel-scheduling`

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

**Dependency:** EFX-DEF-001/002 for visible result state and errors.

---

## EFX-DEF-004 — Non-atomic workspace save

**Priority:** P1  
**Status:** IMPLEMENTED / AWAITING VERIFICATION on `fix/efx-def-004-atomic-workspace-save`  
**Source:** `enclosurefx-serialization/.../JacksonWorkspaceSerializer.java`, `write()`  
**Suggested branch:** `fix/efx-def-004-atomic-workspace-save`

### Problem

Jackson previously wrote directly to the destination workspace file. Serialization, disk or process failure could truncate or corrupt the previous valid document.

### Proposed fix

Serialize to a temporary file **in the target directory**, close it, then replace the target with `Files.move(..., ATOMIC_MOVE, REPLACE_EXISTING)`. Unsupported atomic moves fail safely with no non-atomic fallback. Settings persistence stays in EFX-DEF-005; the current package-private helper remains in the serialization module. Power-loss durability (`fsync`/directory syncing) is a separate concern.

### Acceptance criteria

- Serialization failure preserves the original workspace.
- Failed replacement preserves the previous document and cleans up temporary files.
- Successful saves remain readable, correctly versioned documents.
- Unsupported atomic moves fail without fallback; fault-injection test.
- Symlink destinations retain their links; dangling links fail.
- Existing POSIX permissions and supported ACLs are preserved on a best-effort basis.
- Metadata-copy failures are logged and do not independently fail the save.
- Read-only DOS files refuse a normal save.

### Implementation

- `JacksonWorkspaceSerializer.write()` writes a temporary file before atomic replacement; serialization and I/O failures retain their causes in `WorkspaceSerializationException`.
- `AtomicFileWriter` uses `ATOMIC_MOVE` and `REPLACE_EXISTING` and removes temporary files after success or failure. Cleanup exceptions are suppressed onto the primary failure.
- Existing symbolic links are resolved to the real destination; dangling symbolic links fail safely.
- New foundational `enclosurefx-platform` JPMS/Maven module owns `OperatingSystem` and `FileSystemCapabilities`. Application and UI import the same OS detector; duplicate application implementation was removed.
- `FileSystemCapabilities.detect(path)` reports file-store type and support for POSIX, ACL, DOS and user-defined views via Java NIO; this is advisory, not proof that a particular metadata write will succeed.
- `AtomicFileWriter` detects available views and attempts POSIX permissions and ACL preservation independently. Metadata failures are logged with Log4j as WARN without aborting the atomic save, and detected capability information is logged at DEBUG.
- Existing DOS read-only files are explicitly rejected. Ownership, group changes, extended attributes/Finder tags, and full native Windows security metadata are not copied.
- No changes to application settings persistence (EFX-DEF-005), save-error UI, or durability (`fsync`).

### Verification

The user reported that the existing test suite was green **before** the platform-capabilities and best-effort metadata changes described above. These latest changes have not yet been verified in a complete build/CI run. Existing regression tests cover atomic replacement, failures, POSIX permissions and symlinks. New tests cover capability discovery for existing/new files, metadata-copy failure without save failure, ACL preservation when supported, and DOS read-only behavior. Full JDK 27 CI and cross-platform Linux/macOS/Windows verification remain to be confirmed. SMB/NFS shares require separate manual testing because capability support does not guarantee metadata write access.

Interrupted/crashed processes can leave a hidden temporary file; power-loss durability is not guaranteed. Metadata preservation is best effort and may result in different ACLs/permissions if copying is rejected.

---

## EFX-DEF-005 — Save errors and settings persistence

**Priority:** P1  
**Status:** OPEN / confirmed in code  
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
**Status:** MERGED into `develop` via PR #9 (`ad0848f530909e0d0f8a405616d08027c6b39233`); review and JDK 21 stub tests reported  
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

Both tests in `ApplicationContextKernelTest` were executed by the reviewer with JDK 21 using a stub instead of JUnit; both passed in five consecutive runs. The isolation test subsequently gained `@Timeout(10)` and explicit latch release in `finally`; no later test run was reported. PR #9 was merged into `develop` (merge commit `ad0848f530909e0d0f8a405616d08027c6b39233`). Full JDK 27 build/CI outcome has not been independently confirmed here. The JavaFX wiring was reviewed statically, not tested end-to-end.

**Follow-up:** EFX-DEF-008 (shutdown responsiveness) and EFX-DEF-003 (queue/cancellation scheduling).


---

## EFX-DEF-008 — Potentially blocking application kernel shutdown

**Priority:** P2  
**Status:** OPEN / blocking call confirmed; measured delay unknown  
**Source:** `EnclosureFxApplication.stop()` closes `ApplicationContext`, which closes the shared kernel; `DefaultKernel.close()` calls `executor.close()`  
**Suggested branch:** `fix/efx-def-008-nonblocking-shutdown`

### Problem

After DEF-007, closing an individual workspace cancels only its own calculations and no longer shuts down the kernel. `ExecutorService.close()` can still wait for running tasks during application shutdown via `EnclosureFxApplication.stop()` and `ApplicationContext.close()`. Shutdown latency and termination semantics remain to be defined and tested.

### Proposed fix

Define application shutdown behavior for the shared kernel, including cancellation of outstanding calculations, bounded termination and any potentially blocking waits. Ensure that disposed workspaces receive no UI updates. Do not reintroduce per-workspace kernel shutdown.

### Acceptance criteria

- Closing a workspace never initiates shutdown of the shared kernel (covered by DEF-007).
- No UI updates occur after disposal.
- Application shutdown behavior is responsive or explicitly bounded and documented, with a deterministic test using a deliberately slow task.

**Dependency:** EFX-DEF-007 establishes application ownership; finish DEF-003 scheduling/cancellation decisions before finalizing shutdown policy.

---

## EFX-DEF-009 — JDBC transaction cleanup may mask failures

**Priority:** P2  
**Status:** OPEN / confirmed risk  
**Source:** `enclosurefx-persistence-jdbc/.../TransactionManager.java`, `inTransaction()`  
**Suggested branch:** `fix/efx-def-009-transaction-cleanup`

### Problem

Restoring `setAutoCommit(original)` in `finally` can throw an `SQLException`, hiding a primary work/rollback failure or turning a committed transaction into an apparent failure during cleanup.

### Proposed fix

Preserve the primary failure and attach rollback/cleanup exceptions as suppressed. Separate commit outcome from cleanup failures; guarantee ThreadLocal removal. Check pooled versus non-pooled JDBC connection semantics and avoid suppressing meaningful close failures.

### Acceptance criteria

- Primary transaction failure remains primary.
- Cleanup and rollback errors are retained as suppressed causes.
- ThreadLocal cleanup occurs in every path.
- A successfully committed transaction followed by cleanup error has documented reporting semantics.
- Tests inject failures in work, commit, rollback and auto-commit restoration.

---

## EFX-DEF-010 — Audio frequency sweep endpoint

**Priority:** P3  
**Status:** OPEN / endpoint contract unconfirmed  
**Source:** `FrequencySweeps.AUDIO`, `FrequencySweep.frequencies()`  
**Suggested branch:** `fix/efx-def-010-frequency-endpoint`

### Problem

The sweep is configured for 5–20,000 Hz at 24 points/octave, but multiplicative stepping stops when the next sample exceeds the maximum. This does **not guarantee** that exactly 20,000 Hz is sampled.

### Proposed fix

First specify whether `maximum` is an inclusive sample or only an upper limit. If inclusive, append the exact endpoint when missing (without duplication), preserving strictly increasing frequencies across numeric backends.

### Acceptance criteria

- Endpoint semantics are documented and tested.
- Frequency samples are increasing with no duplicates.
- The endpoint is included when that is the chosen contract.
- Test multiple ranges and precision evaluators.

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
| 4 | EFX-DEF-004 | Protect workspace files |
| 5 | EFX-DEF-005 | Report save errors; protect settings |
| 6 | EFX-DEF-003 | Improve scheduling and cancellation |
| 7 | EFX-DEF-008 | Avoid blocking shutdown |
| 8 | EFX-DEF-007 | Reconsider executor ownership |
| 9 | EFX-DEF-009 | Harden JDBC transaction lifecycle |
| 10 | EFX-DEF-010 | Define frequency endpoint semantics |

Open defects require implementation and regression testing on separately agreed branches. EFX-DEF-001 and EFX-DEF-002 are merged, with recorded PR/CI evidence and owner-reported review and JDK 21 test runs; see their sections for details and the DEF-002 workflow caveat. EFX-DEF-006 is closed by design decision. No merge or release publication is authorized by this document.
