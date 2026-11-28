# ADR-0001: Trunk-based development, versioning and release strategy

- **Status:** Accepted (strategic direction; implementation details noted below remain open)
- **Date:** 2026-11-27
- **Scope:** EnclosureFX development, versions, releases, and platform distribution
- **Implementation:** Initial automation implemented on feature branch; release build and publication not yet end-to-end verified

## Context

EnclosureFX is a Java/JavaFX desktop application built with a multi-module
Maven reactor and distributed as platform-specific applications. We want
reproducible, traceable releases without imposing the traditional Maven
Release Plugin's requirement to select a *next development version* whenever
we publish the current version.

We will deliver a continuously updated application, similar in support
policy to an evergreen browser: the latest stable version is the supported
version. We do not intend to maintain old major/minor release lines in
parallel. We also want alpha, beta and release-candidate distributions before
a stable version, with enough build identity to diagnose installations.

The repository already uses GitHub Actions, the Maven Wrapper, BellSoft
Liberica JDK 27.0.1.1+5, `jlink`, and `jpackage` for macOS DMG and Windows
MSI packaging. Existing implementation is not assumed to implement this
release strategy merely because this ADR is checked in.

## Decision

### 1. Development and integration

- Use **trunk-based development with GitHub Flow**.
- `main` is the only permanent development branch; short-lived feature
  branches are integrated through pull requests after review and passing CI.
- Keep trunk buildable. CI verifies the Maven reactor across supported
  platforms, separately from packaging/distribution.
- Do not introduce permanent `develop`, `release/*`, `hotfix/*`, or
  maintenance branches.
- Integrations and repository mutations require an explicit human decision;
  release automation must not merge pull requests or silently modify `main`.

### 2. Evergreen support and release selection

- The **latest stable release** is the supported release. Fixes are made
  forward on trunk and shipped in a new release; there are no maintained
  historical release lines.
- A release is an explicit decision to publish a **particular commit already
  on `main`**. Ordinary commits do not automatically become releases.
- No next version is selected when the current release is published. There
  is no mandatory `release:prepare` / next-`SNAPSHOT` cycle.
- Each published release has an immutable version tag pointing to the
  selected commit. Never move or reuse a published tag.

### 3. Semantic Versioning

- Use **Semantic Versioning 2.0.0** for user-facing product releases.
- Use `v`-prefixed Git tags: `v0.1.0-alpha.1`,
  `v0.1.0-beta.1`, `v0.1.0-rc.1`, `v0.1.0`.
- Alpha, beta, and RC are real prereleases and are marked as such in
  GitHub Releases. Stable releases are not prereleases.
- SemVer build metadata may express traceability, for example
  `0.1.0-rc.1+build.184.g7a31f0c`. Build metadata does **not** participate
  in SemVer precedence. Commit SHA and CI run identity are recorded
  independently and must not be used as substitute release numbers.
- Treat a release tag and its published payload as immutable; a different
  payload requires a new release identity, not replacement of old binaries.

### 4. Responsibility split

- **GitHub** controls release intent, selected commit, Git tags, release
  metadata, publication and approval gates.
- **Maven Wrapper** (`./mvnw`) is the sole Maven entry point for CI, local
  builds and releases. Keep tool and dependency versions pinned.
- **Maven** compiles, tests, and constructs the modular application and runtime.
  Use Maven **CI-friendly version properties** as the intended mechanism
  to supply a concrete release version without requiring a prediction of the
  next version on `main`.
- **`jpackage`** creates platform-specific installation packages;
  the full SemVer identity must remain available as application/build
  metadata even where the platform package version is more restrictive.
- **Do not use Maven Release Plugin** for SCM commits, tagging, or calculating
  the next development version.
- Do not add Release Please or JReleaser by default. Reconsider them only
  if they materially reduce future release complexity.

### 5. Release lifecycle and artifacts

The intended responsibilities are:

1. **CI:** validate PRs and trunk with the pinned JDK and Maven Wrapper.
2. **Prepare Release:** explicitly choose and validate a SemVer and a commit
   from `main`; verify eligibility and uniqueness. Preparation must not
   silently merge or write to `main`.
3. **Build/Publish Release:** build from the fixed commit with the requested
   version, verify that the application/package identities agree, test all
   relevant targets, and publish GitHub Release assets after required checks
   and approvals.

Release assets include Windows MSI, macOS DMGs for supported architectures,
and later native Linux installers if agreed. Runtime-image artifacts may be
kept separately for diagnostics. Publish checksums and machine-readable
provenance (at minimum version, commit SHA, CI run, JDK/toolchain identity).
Avoid publishing partially built or unverified releases.

## Consequences

- Versions and tags describe what was *released*, not what trunk might
  release next.
- There is one forward-moving code line and no long-lived maintenance model.
- Release automation must guard against version mismatch between Git,
  Maven, application metadata and native installers.
- Prereleases can be distributed without changing trunk's default development
  version or maintaining a prerelease branch.
- CI and packaging failures are separate signals; a successful Maven
  verification is not proof of a successful installer.

## Resolution of the original implementation questions (27 November 2026)

The six issues from the first revision are now resolved as a **design** and
initially implemented in `.github/workflows/release.yml` and the associated
build scripts. This does **not** imply that installer upgrade behavior,
signing, or the end-to-end publication path have been verified.

1. **Maven:** One CI-friendly `${revision}` in all 17 POMs. Default
   `0.0.0-SNAPSHOT`; the release injects `-Drevision=<SemVer>`. Internal
   module dependencies remain aligned. The application does not currently
   publish modules as Maven artifacts; reconsider flattening if it does.
2. **Windows:** Stable and Preview use distinct fixed UpgradeCodes and
   installation identities. Stable uses numerical `MAJOR.MINOR.PATCH`;
   Preview uses monotonically increasing `1.0.<release workflow run number>`.
   The workflow enforces MSI component limits. Native upgrade tests remain
   a release-readiness gate, not a proven property of a successful package.
3. **Release transaction:** An explicit manual workflow selects a commit
   already in trunk, validates SemVer and uniqueness, tests and packages
   first, then uses a protected `release` environment for publication.
   The final job creates a draft GitHub Release/tag and publishes after
   artifacts are present. No workflow relies on a tag created by
   `GITHUB_TOKEN` to trigger another workflow; failed publication after
   tag creation requires human recovery, never a tag move.
4. **Build identity:** Maven-filtered `build-info.properties` records
   the source identity, release version, CI run and Java version. GitHub
   release assets include `build-info.json`, SHA-256 checksums and
   provenance attestations. The About dialog is separate UI work.
5. **Signing and approval:** GitHub Environment `release` must be
   configured by maintainers with required reviewers; publication is
   opt-in, `publish=false` by default. Windows signing and macOS
   signing/notarization are explicit pre-production distribution work.
6. **SemVer:** Only stable `MAJOR.MINOR.PATCH` and
   `-alpha.N`/`-beta.N`/`-rc.N` releases are supported initially.
   Version selection is manual and must advance SemVer order; no automatic
   bump from commit messages. During 0.x, minor represents substantial
   functionality/compatibility work, patch repairs; 1.x follows strict
   compatibility guarantees.

See `docs/releasing.md` for operations, limits, and mandatory settings.
**Outstanding verification:** the dry-run release workflow from `main`
after authorized integration, installer upgrade/uninstall tests, protected
environment configuration, signing and notarization.

## Rejected alternatives

- **Traditional Maven Release Plugin flow:** couples publication to POM
  mutations, SCM commits and an advance decision about the next version.
- **Git Flow / permanent release branches:** introduces parallel lines of
  development and maintenance unnecessary for evergreen support.
- **Automatic release from each merge to main:** removes explicit human
  selection of which commit and version should be published.
- **Conflating build identifiers with release versions:** breaks the
  distinction between SemVer precedence and build provenance.

## References

- Semantic Versioning 2.0.0: https://semver.org/
- Maven CI-friendly versions: https://maven.apache.org/maven-ci-friendly.html
- GitHub Actions workflows: https://docs.github.com/en/actions
- `docs/cli-build.md` — existing Maven Wrapper build entry points
