# driver-data

Master data for loudspeaker drivers: one JSON file per driver, with the origin of every value.

This folder is not packaged with the application. The application reads the generated `bundled-drivers.json.gz`.
The generator that builds that file from this folder does not exist yet, so nothing here affects the application today.

    driver-data/
      catalog-rules.json                      which drivers the catalogue includes
      same-driver.json                        which files describe the same driver
      drivers/<manufacturer>/<model>.json     one file per driver
      sources/                                original files, never edited (planned)
        winisd/                               .wdr
        matt/                                 .wdr and _meta.yml
        vituixcad/2025-10-31/                 one folder per edition of the collected file

The original files are still in `enclosurefx-application/src/main/resources/drivers`. They move to `sources/`
together with the import code. Until then, `sources/...` paths in the JSON files refer to that folder
(`sources/vituixcad/2025-10-31/` is `vituixcad/`).

## Driver

| Field | Meaning |
|---|---|
| `status` | Assessment of the data. It does not decide whether the driver is in the application. |
| `edition` | Optional. Tells drivers with the same name and impedance apart, see below. |
| `nominalImpedance` | `null` when no source states it. The collected VituixCAD file does not. |
| `productCodes` | Optional. EAN and the manufacturer's part number, see below. |
| `verifiedBy` | What confirms the values, see below. |
| `default` | The dataset to use. `null` when none can be chosen. |
| `datasets` | Every known set of values, each from one source. |
| `rejected` | Source records that are demonstrably wrong, with the reason. |

`status` is one of:

- `unreviewed`: not started. The file only holds the values of the original records, and the driver still has to be checked.
- `verified`: agrees with a published source.
- `unverified`: reviewed, but the values could not be confirmed, because no usable source was found.
- `conflict`: the sources or the values contradict each other and it cannot be resolved.

`unreviewed` and `unverified` are not the same. An `unreviewed` driver may still be confirmed, nobody has looked yet.
An `unverified` driver has been looked up without result. Both are in the catalogue, and the application must show
them as two different states, so that neither is mistaken for a `verified` driver.

### Names

- `manufacturer` and `model` are written as the manufacturer writes them. This is checked when a driver is reviewed.
- Other spellings from the source records are kept in `aliases`.
- The impedance is not part of `model` unless the manufacturer makes it so. Versions of the same model with different
  impedance are separate drivers with the same `model`, told apart by `nominalImpedance`. Their file names end with the impedance.

### Editions

Some manufacturers change a driver without changing its name. Such versions are separate drivers with the same `model`, told
apart by `edition`. A driver is identified by `manufacturer`, `model`, `nominalImpedance` and `edition` together.

- `edition` is never part of `model` or `aliases`, so that a driver is still recognised by the name printed on it.
- `edition` is text, not a year. Use what the manufacturer uses to tell the versions apart, normally a type or order number.
  If there is none, use a short description, for example `data sheet 2017`. The date of a data sheet is not the date of a change.
- The field is left out when only one version is known. When there are several, all of them have it.
- File names end with the impedance, if it is needed, and then the edition.

| Situation | Files |
|---|---|
| The manufacturer has given the new version another name (`Sovereign 10-300` and `Sovereign 10-300/2`) | Separate drivers with different `model`, no `edition` |
| Same name, and it is documented that the driver has been changed | Separate drivers with the same `model` and different `edition` |
| Same name and almost the same values | One driver with several datasets |
| Same name, different values, reason unknown | One driver with several datasets and a `note`, until the reason is known |

Different values alone do not show that a driver has been changed. They may also come from an error or another way of measuring.

### Product codes

`productCodes` makes it possible to look a driver up in shops. The field is left out when no code is known, which is
normal for discontinued drivers. Each code has `type`, `value`, and the `url` and `retrieved` date it was read from.

| `type` | Meaning |
|---|---|
| `ean` | 13 digits with a valid check digit. A 12-digit UPC is stored with a leading zero. |
| `mpn` | The manufacturer's own part or order number, written as the source writes it. |

- Codes belong to one impedance, like the file. A code that may cover several versions is not stored.
- Codes come from the manufacturer or a dealer, not from marketplace listings. A dealer's own item number is not an `mpn`.
- Codes are never calculated, even when a manufacturer builds its EAN from the part number.
- A driver may have several codes of the same type.
- Prices are not stored here. They change too often, so the application looks them up.

## Same driver in several files

Some drivers have several files, because the source records use different names for them. The files are not merged.
`same-driver.json` lists the groups, and they are joined when the data is read.

| Field | Meaning |
|---|---|
| `primary` | The file that gives the driver its name, impedance, status and default dataset. |
| `same` | The other files that describe the same driver. |
| `reason` | Why they are the same driver. |

When the data is read, each group becomes one driver:

- `model` and `aliases` of the files in `same` become aliases of the driver.
- All datasets and product codes are kept. Dataset ids are only unique within a file, so they are identified by file and id.
- Values from different datasets are never mixed. Differences between editions are expected and are not an error.
- A path that does not exist, or a file that is in more than one group, must stop the import with an error.

Groups are written by hand and are never derived from the data. Equal values do not show that two models are the same driver,
and versions with different impedance are separate drivers.

## Dataset

- A dataset comes from one source. Values from different sources are never mixed.
- Existing values are never corrected in place. A better source is added as a new dataset, and `default` points to it.
- An older datasheet edition is not wrong. It is kept as its own dataset.
- When the published source is incomplete, `default` may point to a complete dataset that agrees with it.
- `kind`: `datasheet`, `datasheet-copy`, `measurement`, `database`, `dealer`, `transcription`.
- Numbers are stored as text in the unit of the source. Other source fields are kept in `extra`.
- `voiceCoils` gives the number of coils and whether Re, Le and Bl are for `series` or `parallel` connection.

## Origin

| Field | Meaning |
|---|---|
| `format` | What the file is. Determined from its content, not its extension. |
| `variant` | How the file is structured within the format. |
| `version` | The edition stated by the source, or its date. `null` when the source states none. |
| `encoding` | Character encoding, for files. |
| `duplicates` | Other source files with the same values. |
| `file`, `record` | File in `sources/`, and the record within a collected file. |
| `url`, `retrieved` | For data from the web. |

| `format` | `variant` | Recognised by | Count |
|---|---|---|---|
| `wdr` | `plain` | `[Driver]` without `ParState` | 1,101 |
| `wdr` | `parstate` | `[Driver]` with `ParState` | 442 |
| `wdr` | `legacy-main` | `[Main]` and `[Parameters]` before `[Driver]` | 1 |
| `vituixcad-drivers` | `columns-29` | Collected tab-separated file with 29 columns | 1,879 records |
| `datasheet-pdf`, `web-page`, `datasheet-database` | | Read from the web | |
| `comparison-table` | `low-frequency`, `coaxial` | Sheet in a manufacturer's spreadsheet of all models | |

A `.wdr` file contains no version number, so `version` is `null`. An unknown variant must stop the import with an error.

### Calculated values

`ParState` has one character per field: `E` entered, `C` calculated by WinISD, `N` empty.
The positions were determined from the files (counted from 0): Qts 0, Fs 1, Pe 2, Re 4, Le 5, BL 8, Xmax 9, Cms 11, Qms 12, Qes 13, Rms 14, Mms 16, Sd 17, Vas 19.
Calculated values are not stored; their names are listed in `calculatedInSource`.
Only `ParState` decides this, never the number of digits: a Vas entered in cubic feet is saved in m³ with many decimals.
Files without `ParState` do not say which values were calculated, so all their values are stored.

### New edition of the VituixCAD file

1. Add the file under `sources/vituixcad/<latest date in the Updated column>/`. Keep the previous edition.
2. Compare with the previous edition by manufacturer and model: new, changed and removed records.
3. New records become new drivers with status `unreviewed`.
4. Changed records are proposed for review. The dataset refers to the old edition until the change is approved.
5. Removed records change nothing; they are only noted.

Current edition: latest `Updated` is 2025-10-31, sha256
`b241a434b29dc2b742dd6d93483ac1db1afdd0b421b28be9abbdb73299c8c4de`.

## Verification

Sources in order of preference:

1. `manufacturer`: the manufacturer's own page, datasheet or manual.
2. `dealer-datasheet`, `archived-datasheet`: the manufacturer's document hosted by a dealer or an archive.
3. `database`, `dealer`: values copied by, for example, loudspeakerdatabase or a dealer.
4. `transcription`: manufacturer values quoted in an article or forum post. Used only for discontinued drivers.

speakerboxlite does not count as confirmation: its old Fane values equal the VituixCAD file, including the wrong ones.
The chosen dataset is also checked for internal consistency (Fs, Qes, Qts and Vas from the other parameters).

## Catalogue rules

`catalog-rules.json` lists the statuses to include and can be changed without touching the driver files.
A driver without a `default` can never be included. The generator should report how many drivers
were included and left out per status.
