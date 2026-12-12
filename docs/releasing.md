# Building and releasing EnclosureFX

See [ADR-0001](adr/0001-development-versioning-and-release-strategy.md).
This is an **evergreen, trunk-based** desktop application. Releases are
selected manually; only the newest stable release is supported. There is no
Maven Release Plugin, no long-lived release branch and no automatic next version.

## Development builds

Use the repository Maven Wrapper; its Maven version is pinned in
`.mvn/wrapper/maven-wrapper.properties` and GitHub Actions selects
**BellSoft Liberica JDK 27.0.1.1+5**. All 17 POMs use Maven's CI-friendly
`${revision}` property, defaulting on trunk to `0.0.0-SNAPSHOT`. This is a
**neutral placeholder, not a forecast of the next release**.

```sh
sh scripts/enclosurefx.sh verify
```

Release builds override the version without modifying POM files:

```sh
ENCLOSUREFX_VERSION=0.1.0-rc.1 sh scripts/enclosurefx.sh verify
```

Internal project dependencies must use `${project.version}` or
`${revision}`, never literal snapshot versions. Java application metadata is
filtered into `enclosurefx-app/src/main/resources/build-info.properties`
by Maven at build time (version, source SHA, CI run, JDK).

We do **not** publish Maven modules to a public Maven repository. If that
changes, evaluate `flatten-maven-plugin` before publishing a CI-friendly
version POM.

## Release SemVer

Allowed release versions: `MAJOR.MINOR.PATCH`, optionally
`-alpha.N`, `-beta.N` or `-rc.N`, with positive numeric prerelease
sequence numbers and no leading zeros. Version selection is manual. Tags are
`v` + SemVer. Examples:

- `v0.1.0-alpha.1`, `v0.1.0-beta.1`, `v0.1.0-rc.1`
- `v0.1.0`, `v0.1.1`, `v0.2.0`

For the 0.x series, bump **minor** for substantive functionality or
intentional compatibility changes; bump **patch** for corrections. On 1.x,
use SemVer's compatibility rules. Changes between prereleases may be
published with another prerelease increment. We **do not** infer releases
from Conventional Commit prefixes.

Build metadata such as `+build.184.g7a31f0c` is tracked separately
as Git SHA, GitHub run ID, checksums and `build-info.json`; it does not
affect SemVer precedence and is not included in Maven coordinates or MSI
versions. Never reissue a published tag/version with different bytes.

`scripts/release/version.py` validates the requested version, ensures
strictly increasing SemVer against existing release tags, and maps the
version to a native installer version. Its tests run with Python stdlib
only (`python3 -m unittest discover -s scripts/release`).

## Stable and Preview installation channels

Native installers do not support arbitrary SemVer prerelease strings as
package versions. The release workflow derives a numeric package version:

| Release | Channel | Native numeric package version |
| --- | --- | --- |
| `0.1.0-alpha.1` | Preview | `1.0.<release workflow run number>` |
| `0.1.0-rc.1` | Preview | `1.0.<release workflow run number>` |
| `0.1.0` | Stable | `0.1.0` |

For Windows, the first version component must be <=255, and the other
numeric components <=65535. Preview run numbers are capped at 65535.
This sequence is monotonic as long as the **release workflow identity is
not reset/renamed**. Replacing that counter requires an explicit migration
plan to prevent MSI downgrades.

The channels have distinct application names, install locations and
**fixed Windows UpgradeCodes**:

- Stable: `EnclosureFX`, `021E81C6-02C4-52ED-8049-FE9161B2A0BA`
- Preview: `EnclosureFX Preview`, `50305FA3-C0FD-5990-B803-3BA045925DB2`

The corresponding macOS bundle IDs are `org.enclosurefx.app` and
`org.enclosurefx.preview`. Preview packages do not replace Stable.
Preview upgrades and stable upgrades must be **tested with actual native
install/uninstall steps before public production distribution**; CI package
creation alone does not establish upgrade correctness. MSI ProductCode
and UpgradeCode handling remains with `jpackage`/WiX.

## Manual GitHub Actions release

`.github/workflows/release.yml` takes these manual inputs:

- `version`: SemVer without `v`
- `commit_sha`: optional full SHA; blank selects current HEAD of `main`
- `publish`: **false by default** (build and verify only)

The job confirms that the commit is already on `main`, the tag is absent,
and the version is newer than existing version tags. It then verifies all
four production targets from **that exact commit** and creates five installers,
using the Maven Wrapper and pinned Liberica JDK:

| Platform | Release asset |
| --- | --- |
| Linux x64 | `EnclosureFX-<version>-linux-x64.deb` |
| Linux x64 | `EnclosureFX-<version>-linux-x64.rpm` |
| Windows x64 | `EnclosureFX-<version>-windows-x64.msi` |
| macOS ARM64 | `EnclosureFX-<version>-macos-arm64.dmg` |
| macOS x64 | `EnclosureFX-<version>-macos-x64.dmg` |

Linux ARM64 remains **experimental** in the development build workflow and
is **not** a release asset. Release verification uses macOS 27 on ARM64,
while the ARM64 DMG is packaged on macOS 26 pending resolution of the JDK
`jpackage` / macOS 27 `hdiutil` issue.

The unprotected `assemble` job runs **for both publish modes**. It downloads
the four platform artifact groups, checks an **exact five-file manifest**,
rejects missing/extra/empty installers, generates `SHA256SUMS.txt` and
`build-info.json`, verifies SHA-256, and uploads a
`release-candidate-verified` artifact for review.

With `publish=false`, the workflow **only builds and verifies the candidate**.
It does not create Git refs or GitHub Releases. This is the required first
release test after the workflow is on a runnable branch and the selected
commit is already on `main`.

With `publish=true`, the **publish job** waits at the protected GitHub
Environment `release`, downloads the already-validated candidate and rechecks
its SHA-256 before attesting the files and creating/publishing a GitHub Release
and its tag. No other job receives write permission. If any verification,
packaging or assembly job fails, publication cannot run.

**Current status:** The release workflow is prepared for the permanent `main`
branch, but its release-specific execution, environment approval and actual
publishing have **not** yet been tested. CI success for ordinary build
installers is not evidence that the release workflow has passed. First run
`version=0.1.0-alpha.1` with `publish=false` after the selected commit is on
`main`. Do not select `publish=true` without separate authorization.

### Mandatory repository settings before public releases

1. In GitHub **Settings → Environments**, configure `release` with
   **required reviewers**; restrict who can approve. Without this setting
   GitHub may create an unprotected environment automatically. Setting
   `publish=true` alone is not a suitable authorization policy.
2. Restrict permission to run the release workflow and protect tags
   matching `v*` against modification/deletion (rulesets).
3. Confirm action permissions for release publication and attestations,
   and decide whether public unsigned binaries are acceptable.
4. Sign Windows MSI (Authenticode) and macOS app/DMG, including Apple
   notarization, before labelling distribution production-ready.
5. Manually smoke-test package launch and MSI Preview/Stable side-by-side
   installation, update and removal on supported Windows/macOS versions.

Because tags and releases are immutable, an interrupted final publish can
leave a draft and a tag. **Do not force-push or reuse the tag.** Investigate
and recover the existing draft with human approval or issue a new version.
Do not rely on `GITHUB_TOKEN`-created tags triggering another workflow.

### Implementation status

The release workflow defines a manual five-installer pipeline for `main`.
Before the initial release, its full `publish=false` flow must pass after
the maintainer has ported the application to `main`. The `assemble` job
verifies the exact five-file manifest and produces `SHA256SUMS.txt`,
`build-info.json` and the `release-candidate-verified` artifact, even for
`publish=false`. A committed workflow is not evidence of a published
release. Signing/notarization and native upgrade smoke tests remain
unimplemented; release-environment approvals and distribution rights must
be verified before any public `publish=true` run.
