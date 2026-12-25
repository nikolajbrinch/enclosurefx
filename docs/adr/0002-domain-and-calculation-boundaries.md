# ADR-0002: Domain boundaries and model-directed calculations

- **Status:** Proposed — documents established design direction; does not approve new implementation
- **Date:** 2026-11-29
- **Scope:** Driver and design domain boundaries, physical calculations, provenance and model-directed composition

## Context

EnclosureFX grew from an iterative prototype into a modular engineering application. Earlier discussions mixed current design constraints, exploratory ideas, old defects and implementation status in one onboarding file. Product capabilities and current work are now maintained in [README.md](../../README.md) and [backlog.md](../../backlog.md), respectively. This ADR records the **long-lived engineering rationale**, without treating older discussions as evidence of implemented functionality.

## Domain boundary

Conceptually:

```text
Workspace (presentation and user session)
  └── LoudspeakerDesign (analysis/simulation context)
        ├── Loudspeaker (physical enclosure and driver configuration)
        ├── Signal
        └── Filters
```

- `Loudspeaker` represents physical speaker configuration; `LoudspeakerDesign` owns the signal and simulation configuration. Presentation state such as graph visibility and window bounds belongs with the workspace, not the physical model.
- Domain state should favor immutable records, typed quantities and explicit updates through application commands. JavaFX controllers coordinate edits and rendering, not authoritative physical calculations.
- Physical quantities use canonical units in the domain. Display units and formatting should not change persisted physical meaning.
- Parameters distinguish absent, supplied, derived and measured values. In particular, imported manufacturer/measurement values must not be silently overwritten merely because an independently derived parameter disagrees.

These are conceptual boundaries. Exact interfaces, placement and behavior must be checked against the current source before modifying them.

## Driver resolution

The configured number and wiring of identical drivers (single, series, parallel) should be resolved into an effective driver **before** the physical calculators, where practical. Under the established idealized model for `n` identical units:

| Quantity | Idealized effective scaling |
| --- | --- |
| `Vas`, `Sd`, `Mms`, `Rms` | `× n` |
| `Cms` | `÷ n` |
| `Fs`, `Qes`, `Qms`, `Qts`, `Xmax` | unchanged |
| `Re`, `Le` | `× n` in series, `÷ n` in parallel |
| `Bl` | `× n` in series; unchanged by the existing idealized parallel convention |

These are modelling conventions for **identical drivers**, not rules for arbitrary mixed wiring. Confirm the equivalent circuit and definitions before changing `EffectiveDriverResolver` or calculations.

Catalogue **ownership** (`SYSTEM` versus `USER`) is distinct from data **provenance** (manufacturer datasheet, independent measurement, derivation) and **import format** (WinISD, VituixCAD, a future DATS export). A file's format does not determine whether its values are measured or manufacturer supplied.

### Driver catalogue boundary

The dependency direction is:

```text
enclosurefx-application
    -> enclosurefx-driver-catalog
         -> enclosurefx-driver-persistence
              -> enclosurefx-driver-catalog-domain
         -> enclosurefx-driver-io
              -> enclosurefx-driver-catalog-domain
         -> enclosurefx-driver-catalog-domain
              -> enclosurefx-domain
```

The catalogue service module owns driver query, maintenance, synchronisation
and import/export operations. Persistence owns the repository contracts and
their implementations; the application assembles services with repositories
and manages the database lifetime. The offline bundle generator only needs
driver IO and the catalogue domain, not database access.

The catalogue domain owns `DriverCatalogEntry`, `DriverSource`, `DriverCatalogData`
and the existing versioned catalogue identity and normalization rules. It owns
product identifiers, aliases, source datasets and provenance, and depends on
the physical domain, not the other way around. The physical `Driver` remains in
the domain; workspace and simulation modules do not depend on the catalogue.

Future adapters, such as an embedded HTTP API for automation, should use the
same service boundaries as the application rather than calling database
repositories or depending on JavaFX controllers. Transport, authentication
and remote access policy are separate decisions.

A design's `DriverSelection` retains a `DriverId catalogId` and an independent
physical `Driver` snapshot. The ID identifies the database catalogue entry;
the snapshot is the input to the simulation and is serialized with the design.
A catalogue update or deletion must not silently change the saved snapshot.
No catalogue metadata or database lookup is required to deserialize a workspace.
Matching existing catalogue entries retain their database UUID when synchronizing;
the strategy for persistent identity across independent installations and
curated masterdata revisions remains a separate decision.

The first driver database format 1.0 retains the physical driver row
and adds relational catalogue metadata, datasets and product codes. Dataset
and product-code positions preserve source order; source-specific structures
are stored as JSON without converting source measurements to simulation units.
Catalogue writes and synchronization update both the physical row and the
metadata in the same transaction. The database refuses unsupported versions
and older pre-release schemas that lack the required tables, even if they
carry version 1.0. There is no automatic
migration or deletion yet. Export and retain USER
entries before explicitly recreating a pre-release database. A future USER
bundle import/restore must preserve their UUIDs and handle collisions.

## Mathematical model boundary

**Model configuration selects the calculation; mathematical functions evaluate it.**

```text
Design and model configuration
    -> resolve driver and relevant parameters
    -> select and compose calculation functions
    -> evaluate a frequency sweep
    -> return typed results
    -> render in JavaFX
```

- Different enclosure and filter models may require different mathematical functions. Avoid embedding the choice of model inside every calculation function, or reimplementing physics in plotting and UI code.
- A sealed enclosure and a vented enclosure have different physical networks, but can share driver electromechanics and numerical infrastructure.
- Active filters compose as **complex** transfer functions. Keep the phase and the distinction between an active signal filter and a passive electrical load. Cone and port acoustic contributions require consistent complex sign and reference conventions.
- Simplified formulas and model-derived outputs are not interchangeable without checking assumptions. For example, ideal sealed `Fc = Fs × sqrt(1 + Vas/Vb)` and `Qtc = Qts × sqrt(1 + Vas/Vb)` do not automatically include all electrical and enclosure-loss effects.
- Ports have physical length and effective acoustic length after end corrections. A stored flare radius, termination type or adjacency field should not be assumed to affect the physics unless the calculator uses it.
- Treat the reference for SPL, cutoff frequency, input voltage, Qb losses and impedance explicitly. Agreement with a manufacturer's plotted response is not proof of identical modelling assumptions.

For detailed review evidence and suggested verification fixtures, follow the [backlog](../../backlog.md). Do not use this ADR to supersede the verified implementation or claim that future models are implemented.

## Calculation precision and verification

Retain the distinction between exact/symbolic domain values and backend evaluation. The former custom `Decimal128` class was removed; current precision strategies use Double and BigDecimal-based evaluators, including `MathContext.DECIMAL128`. Do not revive deleted implementation based on older notes.

Physics changes require unit-aware formula derivations and independent numeric or measured fixtures. Tests that derive expected values from the same implementation under test are not independent validation. Measurement curves should retain instrument/source provenance and, when available, both impedance magnitude and phase.

## Persistence and UI implications

The persistence document/DTO boundary is separate from the domain. Polymorphic port geometries and terminations require explicit serialization conventions and migration tests. First-run driver catalogue import, versioned updates and routine selector reads are separate lifecycle operations; a UI dialog should not trigger a full catalogue rebuild as normal behavior.

Programmatic JavaFX refresh should not be interpreted as a user edit. Editing, focus/commit, dirty/savepoint and undo/redo contracts must be preserved; see [UI edit/commit contract](../ui-edit-commit-contract.md). Older suggestions about database engines or UI defects are **not current decisions** until verified in source.

## Consequences

- Clear responsibility boundaries make alternative acoustic calculations and precise testing feasible.
- Measurement provenance, units and reference conventions are part of correctness, not optional metadata.
- Any future model extension must demonstrate a specific benefit without degrading the existing physical calculation path.
- This ADR intentionally contains **no project status report or feature delivery promise**; [backlog.md](../../backlog.md) remains authoritative for outstanding work.
