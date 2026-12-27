# Prompt: use driver-data in the catalogue

Temporary file. Delete it when the work is done.

---

You are working on EnclosureFX. `driver-data/` holds the reviewed master data for loudspeaker drivers. The task is to make
the driver generator and the application use all of it.

Read `AGENTS.md`, `driver-data/README.md` and `enclosurefx-driver-generator/README.md` first. `driver-data/README.md` defines
the format and takes precedence over this text if they differ.

## Rules

- Never merge, tag or delete branches. Ask before you create a branch, open a pull request or publish anything.
- Present the design of each step and wait for approval before you implement it.
- One step at a time, each a small and complete change in the area it concerns. No unrelated refactoring, and no special
  cases for single drivers or manufacturers in the code.
- Do not edit `driver-data/drivers/`. If data looks wrong, report the file and the reason.
- Never mix values from different datasets without showing it, and never invent a value.

## Where things stand

`feature/driver-data-integration` already has `MasterCatalogReader`, `MasterDriverMapper`, `DriverCatalogData`, bundle version 2
and database schema 1.1. Continue from there. Check the code before you rely on this summary.

`driver-data/` is on the branch `data/driver-data` and is not in `feature/driver-data-integration`. Agree with the owner how
the generator gets it. Until then, use `--master-data` with a checkout of that branch.

Only `drivers/`, `same-driver.json` and `catalog-rules.json` are data. The files `manglende-*.md`, `mulige-udgaver.md`,
`ubekraeftede.md` and this one are work lists and must not be read by the generator.

The data has 4,829 files: 3,965 `verified`, 855 `unverified`, 0 `unreviewed` and 9 `conflict`. Numbers in this document are
from 2026-12-27, and the data still grows. Do not hard-code them.

## Step 1: strict reading

`MasterDriverMapper` looks up the parameters it knows and ignores the rest, so a misspelled parameter name loses data silently.
This has happened in the data once.

- An unknown parameter name in any dataset must stop the import with the file, the dataset and the name.
- Check units and values in all datasets, not only in the default one.

Many fields have fixed values. "Fixed values" in the README is the complete list, with the meaning of each value, the units of
each parameter and the rules between fields. Read them as enums, so that the rest of the program never compares text:

- Make one enum per field: type, status, verification source, product code type, dataset kind, origin format, origin variant,
  encoding, coil wiring, parameter and unit. `verifiedBy` and `kind` share some words but are different fields, so do not merge them.
- Give each enum constant the exact text from the file, and look it up by that text. Do not derive it from the constant's Java
  name, and do not accept other letter cases or spellings.
- An unknown value must stop the import with the file, the field and the value. Never replace it with a default or "other".
- `null` is not a value in the enum. A `voiceCoils.wiring` that is `null` means that the source does not state it, and a
  `nominalImpedance` that is `null` means unknown. Keep both visible as unknown all the way to the user.
- Let each parameter enum know its allowed units, and convert to SI in one place. `vas` in `cm2` must be an error.
- Check the rules between fields, for example that a `verified` driver has a `verifiedBy`.
- Keep the enum all the way into the bundle, the database and the application. Store the same text as in the files, not the
  position of the constant, so that a new value cannot change the meaning of old data. Texts for the user belong in the interface.
- `manufacturer`, `model`, `aliases`, `edition` and notes are text. Do not make enums of them and do not derive anything from
  their wording. Impedance is a number, not an enum.

Add a test that reads the whole `driver-data/`.

## Step 2: same driver in several files

`driver-data/same-driver.json` lists files that describe the same driver: 42 groups with 94 files. `MasterCatalogReader` does not
read it yet. Join the groups when the data is read, as one separate stage between reading and mapping:

- `primary` gives name, impedance, status, default dataset and driver id.
- `model` and `aliases` of the files in `same` become aliases. Search must find the driver by all of them.
- All datasets and product codes are kept. In 32 of the 42 groups the files use the same dataset ids, and `DriverCatalogData`
  rejects duplicate ids, so an id must include the file it comes from.
- An unknown path, a file in more than one group, or a `primary` without a default dataset must stop the import.
- Do not find duplicates automatically. Different models can have equal values, for example JBL 2226G, 2226H and 2226J.
  The quality-based duplicate selection for the old sources must not run on this data.

## Step 3: editions and recognising drivers

Some manufacturers have changed a driver without changing its name. The optional field `edition` tells such versions apart, see
"Editions" in the README. No file uses it yet. It will be added to the data when the application can read it.

- Read, store and show `edition`. A driver is identified by `manufacturer`, `model`, `nominalImpedance` and `edition` together.
  Two files with the same combination must stop the import.
- Three pairs share the first three today. Two of them will get an edition: `peerless/wf-210` and `peerless/wf-210-8`, and
  `seas/l26roy` and `seas/l26roy-x1001-04`. A third pair, `seas/w21ex-002` and `seas/w21ex002`, is probably one driver and will be
  settled in the data. None of the three may stop the import before that. Propose how to handle them until then.
- `edition` is not a part of the name. Show it next to the name, like the impedance.
- Recognise a driver, for example in an imported file, by manufacturer and `model` or `aliases`. This can give several drivers.
  Use impedance, product code and edition to narrow them down when the file states them.
- If more than one driver is left, show them all with their values and let the user choose. Never choose one silently. Values
  may be used to sort the list, but not to decide.
- Projects that are already saved must keep the driver they refer to, also when it later gets an edition.

## Step 4: missing values

Some default datasets lack values that follow from the others. `ThieleSmallResolver` fills some of them today. For about 95
more drivers, Fs, Vas and Qts can be calculated if these relations are added. All are standard Thiele/Small relations in SI units:

| Missing | From | Relation |
|---|---|---|
| Fs | Mms, Cms | `1 / (2π √(Mms · Cms))` |
| Vas | Cms, Sd | `ρ c² · Cms · Sd²` |
| Qes | Fs, Mms, Re, Bl | `2π Fs · Mms · Re / Bl²` |
| Cms | Fs, Mms | `1 / ((2π Fs)² · Mms)` |

- Use the density and speed of sound that the application already uses.
- Only fill missing values. Never replace a stated value, also when it does not fit the others.
- Mark the results as calculated, as the resolver does now. Repeat until nothing more can be filled, and make sure the order
  of the rules cannot change the result.
- A `verified` driver has every value the simulation needs, stated or calculated with these relations. For example, 79 of them
  lack Sd and 31 lack Re in the file. Test this for all `verified` drivers. Many of the others lack one, mostly Xmax, Sd or Re. Show them, but say
  what is missing instead of simulating.

Some sources state a moving mass or a Bl that contradicts their own other values. These are left out of the data, so they must be
calculated from Fs, Vas and Sd, and from Qes, Re and Mms. Some drivers also lack Sd or Re, which follow from:

| Missing | From | Relation |
|---|---|---|
| Sd | Vas, Cms | `√(Vas / (ρ c² · Cms))` |
| Re | Fs, Mms, Bl, Qes | `Qes · Bl² / (2π Fs · Mms)` |

The collected VituixCAD and WinISD records have been removed from drivers that have a source of their own. Do not add them again
from the old source files, and do not require that every old record is found in `driver-data/`.

`le` is missing in the default dataset of about 1,070 drivers, and only 27 of them have it in another dataset. Propose how to offer that
value. It must be shown with its own source, and a dataset with other values for the driver is not a safe donor. Also check
that a missing Le is not treated as 0 without the user being told.

About 70 `unverified` drivers have all their Thiele/Small values from a source of their own, but no Xmax from it. For about
20 of them Xmax is found in a collected record (`kind` `database`). Nobody has confirmed that value. Leave Xmax empty by default.
If the user chooses to use it, show it as unconfirmed with its source. A `verified` driver never has a collected record, so a file
that breaks this must stop the import.

## Step 5: what the user sees

- `verified`, `unverified` and `unreviewed` must look different, with a short explanation of each. `unverified` means that no
  source was found, or that the source only has some of the values. It does not mean that the values are wrong. When an `unverified`
  driver has a dataset that is not of the kind `database`, show which values that source confirms.
- `unverified` drivers are in the catalogue and can be found, chosen and simulated like the others when they have the values
  that are needed. The status must be visible in the driver list, in the details and on a driver that is used in a project.
  Let the user filter the list by status, with all shown by default.
- `conflict` drivers have `default: null` and are left out by `catalog-rules.json`.
- Show the nominal impedance next to the name. Several drivers have the same `model` and differ only in impedance or edition. 265 drivers
  in the catalogue have no stated impedance. Show that as unknown, do not guess it from Re.
- Show the source of the values: `kind`, the address or file, and the note. About 930 drivers have several datasets.
  Let the user see them and choose another one than the default.
- `kind: measurement` is a measurement of one unit. Never present it as the manufacturer's values.
- `voiceCoils` says how many coils there are and whether the values are for `series` or `parallel`. `wiring: null` is unknown.
- 63 files have `type: passive-radiator`, see "Passive radiators" in the README. They must not be offered as drivers. Read them,
  keep them in the database with their type, and leave them out of the driver list for now. Do not report their missing Re,
  Qes, Qts, Bl and impedance as missing values, because a passive radiator does not have them.
- Simulating an enclosure with a passive radiator comes later. It will be an alternative to the port and not a driver, with its own
  parameters and an added mass. Do not build it now, but do not make choices that prevent it, for example a passive radiator
  stored as a driver with empty fields.

## Step 6: rebuilding the bundle

`unverified` drivers will be verified a few at a time after the first bundle is made. Each time, only `driver-data/` changes, and
a new bundle is built from it. This must be an ordinary, repeatable task that needs no code changes:

- One command validates all of `driver-data/`, builds the candidate and writes a report. Add the command to the generator's README.
- The same data must always give the same bundle, byte for byte.
- The report compares the candidate with the shipped bundle: the number of drivers per status, new drivers, removed drivers, drivers
  with a new status, and drivers with changed values. It must be easy to see what the owner approves before the bundle is replaced.
- The bundle states which version of the data it was built from, for example the commit, and the application can show it.
- An update must keep the driver ids. `DriverService.synchronize` already finds the existing driver by manufacturer, model and
  impedance, so a new status or new values are safe. But an impedance that goes from unknown to known, a corrected name or a new
  `edition` gives another identity. The old driver is then deleted and a new one is added with another id. Verification will often
  do exactly this. Propose a solution, for example an id based on the file's path in `driver-data/`, which does not change.
- `CatalogIdentityResolver.driverKey` only accepts a whole number of ohms. Seven drivers have another value, for example 7.2, 2.5
  and 0.75, and will stop the import. The new solution must accept them.
- Drivers that share manufacturer, model and impedance, see step 3, overwrite each other in `synchronize` today without an error.
- USER drivers are never changed by an update.
- A project keeps the values it was saved with, because `DriverSelection` holds a copy. When the catalogue has other values or
  a new status for the driver, tell the user and offer to update the project. Never do it silently.

Test it with two small sets of data, where a driver goes from `unverified` to `verified` with new values and a known impedance.

## Step 7: price lookup

`productCodes` holds EAN and the manufacturer's part number (`mpn`) for 518 files so far.

- Look prices up by code, never by model name alone, and only when the user asks for it.
- Never store prices in `driver-data/`, the bundle or a project.
- A driver without codes has no price lookup. Say so.
- Propose which price source to use, with its terms and cost, before you write any code.

## Before a public release

The values come from data sheets, dealers and collections such as VituixCAD and WinISD. List the sources and what is needed to
redistribute them. This is a decision for the owner.

## Start here

Read the code and the data, and answer with:

1. What already works, and where this document is wrong.
2. A proposed design for steps 1 and 2, and for the driver ids in step 6, because they are hard to change after the first release.
3. Questions that must be settled first.

Do not change any files yet.
