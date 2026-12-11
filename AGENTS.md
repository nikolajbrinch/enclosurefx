## EnclosureFX — Agent Instructions

Read [README.md](README.md) for the application, its capabilities and build instructions. Read [ADR-0001](docs/adr/0001-development-versioning-and-release-strategy.md) for the GitHub Flow and release decisions, [ADR-0002](docs/adr/0002-domain-and-calculation-boundaries.md) for durable domain and mathematical modelling decisions, and relevant technical documentation and source before significant changes.

Repository documentation is contextual rather than a substitute for inspecting the current implementation and tests.

Do not assume that decisions from the original Ghettoblaster project automatically apply to EnclosureFX.

If documentation conflicts with the current implementation, investigate before changing either one.

General Development Principles

Prefer:

* simple and explicit code
* clear domain models
* separation of acoustic calculations from UI code
* testable calculations
* immutable data where practical
* small focused classes
* descriptive names over abbreviations
* correctness over premature optimization

Avoid introducing abstractions, frameworks, or dependencies unless they solve a concrete problem.

Preserve existing project conventions unless there is a good reason to change them.

Architecture

Keep the application separated conceptually into:

1. Domain model
    * Drivers
    * Enclosures
    * Ports
    * Passive radiators
    * Thiele/Small parameters
    * Simulation parameters
    * Results and response data
2. Calculation / simulation engine
    * Acoustic calculations
    * Electrical calculations where relevant
    * Enclosure models
    * Frequency-domain calculations
    * Derived parameters
3. Application layer
    * Project state
    * Commands / operations
    * Persistence
    * Coordination between UI and domain model
4. JavaFX UI
    * Views
    * Controllers / view models
    * Charts
    * Input validation
    * User interaction

The JavaFX layer must not become the authoritative implementation of acoustic calculations.

Do not duplicate acoustic formulas inside controllers, views, chart code, or UI bindings.

Acoustic Calculations

Acoustic and loudspeaker calculations are core functionality and must be treated as engineering code.

For formulas:

* use SI units internally where practical
* make units explicit in variable and method names when ambiguity is possible
* document non-obvious equations
* identify the source or derivation of important formulas when known
* avoid unexplained constants
* keep numerical calculations deterministic
* consider numerical stability and edge cases

UI display units may differ from internal units.

Unit conversion should happen at well-defined boundaries rather than being scattered throughout the code.

When changing an existing formula, first determine why the current implementation behaves as it does.

Do not silently “correct” an equation solely because another implementation or online source uses a different formulation. Determine whether assumptions, units, conventions, or models differ.

Verification

Whenever practical, calculation code should have automated tests.

Tests for engineering calculations should include:

* known reference values
* realistic loudspeaker parameters
* boundary conditions
* invalid inputs
* unit conversions
* regression cases for previously discovered bugs

When implementing functionality comparable to WinISD, VituixCAD, published literature, or another trusted engineering tool, reference results may be used for verification.

A difference from another application is not automatically a bug; investigate modelling assumptions before changing the implementation.

JavaFX

Keep business and engineering logic independent of JavaFX wherever practical.

JavaFX controllers should primarily coordinate UI behavior.

Prefer reusable UI components for concepts that appear in multiple places.

Charts and visualizations should consume calculated result data rather than perform the underlying simulation themselves.

Keep expensive calculations off the JavaFX Application Thread when they could noticeably block interaction.

User Experience

EnclosureFX is an engineering application, but the UI should help users understand what they are doing rather than merely expose parameters.

Prefer:

* sensible defaults
* immediate validation
* clear units
* understandable error messages
* visual feedback
* interactive graphs where useful
* progressive disclosure of advanced parameters

Do not remove engineering detail merely to simplify the UI. Instead, organize complexity so that both normal and advanced workflows are practical.

Dependencies

Before adding a dependency:

1. Check whether the project already has functionality that solves the problem.
2. Determine whether the dependency is actively maintained and appropriate for a desktop Java application.
3. Consider whether the functionality is simple enough to implement locally.
4. Avoid large dependencies for trivial functionality.

Do not replace existing libraries without understanding why they were selected.

Refactoring

Refactoring is encouraged when it improves clarity, testability, or correctness, but avoid unrelated large-scale rewrites while implementing a focused feature.

Before a substantial architectural refactor:

1. Understand the existing design.
2. Identify the concrete problem.
3. Preserve observable behavior unless changing it is intentional.
4. Ensure tests cover important behavior.
5. Document significant architectural decisions.

Working With Existing Code

Before modifying an area of the codebase:

1. Inspect the relevant classes.
2. Search for usages.
3. Look for related tests.
4. Check documentation and project context.
5. Understand the existing data flow.

Do not infer architecture from filenames alone.

When discovering behavior that appears intentional but is undocumented, preserve it until its purpose is understood.

Git and Scope

**Use GitHub Flow:** `main` is the permanent trunk; work on short-lived, explicitly agreed branches from `main`. Obtain explicit user permission before repository changes. Never edit `main` directly, never merge or tag, and never create/delete a branch or publish a release without specific approval. Changes are proposed by pull request for human review and integration. If an agreed branch disappears or changes, inspect history and ask before recreating or changing scope.

Keep changes focused on the requested task.

Do not modify unrelated files simply to make them stylistically consistent.

Do not perform broad formatting changes together with functional changes.

Do not delete apparently unused code without checking references and understanding why it exists.

Never discard existing user changes merely because they are unrelated to the current task.

Before Finishing a Task

Where applicable:

1. Compile the project.
2. Run relevant tests.
3. Check for compiler warnings or obvious runtime errors.
4. Review the diff for unintended changes.
5. Verify important calculations against known/reference values.
6. Update documentation when behavior or architecture changed.

If something cannot be verified, state explicitly what remains unverified.

Documentation

Keep documentation close to the code and update it when significant behavior changes.

Use:

* AGENTS.md for instructions about how agents should work in the repository
* docs/adr/ for recorded design decisions and rationale; GitHub Issues for ongoing work
* docs/ for detailed technical documentation

Record durable engineering knowledge in repository documentation and track actionable work in GitHub Issues.

Uncertainty

Do not invent missing requirements or project history.

When information is missing:

* inspect the repository first
* inspect existing documentation
* infer only when the evidence is strong
* clearly identify assumptions
* ask for clarification when the decision could materially affect architecture, calculations, or user-visible behavior

For low-risk implementation details, prefer a reasonable solution consistent with the existing codebase rather than blocking progress unnecessarily.

Primary Goal

Build EnclosureFX as a reliable engineering tool.

Prioritize, in order:

1. Correct calculations
2. Clear domain modelling
3. Verifiable behavior
4. Maintainable architecture
5. Good user experience
6. Performance where it materially affects usability

When these goals conflict, make the tradeoff explicit rather than hiding it.