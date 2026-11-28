# UI-EDIT-01 — deterministic edit/commit contract

This contract applies to editable fields. It intentionally distinguishes *editing* from
*model mutation*. Commands remain user intents; model transformations, provenance
and snapshot history stay in their existing application/domain layers.

## State and transitions

- **Baseline:** the current value rendered from the model when editing starts, and
  subsequently the value accepted by the last successful commit. Numeric equality
  is semantic, not a comparison of the displayed strings.
- **Focus gained:** the user may start editing. Merely focusing does not convert
  `Calculated` to `Supplied` or dispatch a command.
- **Text edit:** update the editor text only; do not modify the model.
- **Enter, focus lost or pending-edit flush:** invoke the same `tryCommit`.
  A valid candidate equal to the baseline is a no-op; a different candidate
  dispatches exactly one command and advances the baseline.
- **Invalid input:** retain the typed value, mark it invalid and dispatch nothing.
  The previous baseline remains available on the next focus/commit attempt.
- **Programmatic model refresh:** update the field and its baseline without
  dispatching a command. Its provenance remains model-owned.
- **Repeated Enter / Enter followed by blur:** no extra command unless the user
  changes the value again.
- **Undo/Redo:** restore a full model snapshot, refresh the editors and their
  baselines; never synthesize an edit from the refresh.

## Acceptance cases

| Sequence | Result |
| --- | --- |
| Tab in, Tab out | No command, no dirty state |
| Focus, Enter | No command, no provenance change |
| 30 → 40 → 30, Enter | No command |
| 30 → 40, Enter, Enter, blur | Exactly one command |
| 30 → 40, Enter, 30, Enter | Two commands, two history steps |
| 30 → 30.0, Enter | No command |
| Formatted/rounded model number, focus, blur | No command |
| Calculated(30), Enter | Remains Calculated(30) |
| Calculated(30), edit to 40, Enter | Supplied(40) |
| Model sets Calculated(35) | Display refresh only |
| Invalid text, Enter | No command; validation remains |
| Save while actively editing a valid changed number | One commit before save |

## Implementation locations

- `QuantityField` provides typed, unit-aware commit handling and protects
  round-trips through rounded display text.
- `TextFieldCommit<T>` handles plain JavaFX TextFields, with a parsed,
  semantic `EditBaseline<T>` and shared Enter/blur/flush handling.
- The controller still chooses which command to dispatch and how the numeric
  domain value is constructed. Only an actual change dispatches it.
- `WorkspaceSession` provides a final semantic no-op check and records
  successful changes as atomic design snapshots.

## Scope and verification

Covered controller fields: enclosure tuning, port end correction, Qa/Ql/Qp,
signal voltage, design name; unit-aware quantity controls use `QuantityField`.
Selector/spinner controls and platform-specific focus behavior require separate
UI regression validation. Tests cannot be considered green until run with the
project's Java 27 toolchain.

## Keyboard Undo/Redo in model-backed editors

EnclosureFX uses **one Undo/Redo history** for model changes. A Scene-level
`KEY_PRESSED` capture filter routes `Shortcut+Z` and
`Shortcut+Shift+Z` to workspace history when the focused control is a
`QuantityField` or a model-backed plain `TextField` registered with
`TextFieldCommit`.

- Pending text is **discarded**, not committed, before navigating model history.
- `Escape` discards pending editor text without navigating history.
- If no workspace Undo/Redo step is available, the shortcut is still consumed;
  it must not replay an earlier JavaFX local editor-history entry.
- Other, non-model-backed text controls retain native JavaFX editor Undo/Redo.
- Focus loss and Enter commit only actual model changes, including preserving
  supplied/calculated provenance for no-op edits.

Keyboard Undo, Redo, and Escape/reset have been verified in the running
application by the user (10 November 2026). Platform-specific and context-menu
regressions are separate checks; they do not change the agreed interaction model.
