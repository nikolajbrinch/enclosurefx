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
| `type` | `driver` or `passive-radiator`, see below. |
| `status` | Assessment of the data. It does not decide whether the driver is in the application. |
| `edition` | Optional. Tells drivers with the same name and impedance apart, see below. |
| `nominalImpedance` | `null` when no source states it. The collected VituixCAD file does not. |
| `productCodes` | Optional. EAN and the manufacturer's part number, see below. |
| `verifiedBy` | What confirms the values, see below. |
| `default` | The dataset to use. `null` when none can be chosen. |
| `datasets` | The known sets of values, each from one source. Collected records are removed when they are no longer needed. |
| `rejected` | Source records that are demonstrably wrong, with the reason. |

`status` is one of:

- `unreviewed`: not started. The file only holds the values of the original records, and the driver still has to be checked.
- `verified`: one published source gives everything a simulation needs: Fs, Re, the Q values, Vas, Sd and Xmax. A value may follow
  from others in the same dataset, for example Sd from Vas, Fs and Mms. Other missing values are left out, and the file holds no
  record from the VituixCAD or WinISD files.
- `unverified`: reviewed, but the values could not be confirmed, because no usable source was found, or because the source only
  has some of them. The rest, for example Xmax, is then missing or only known from a collected record. What the source does state is kept as its own dataset.
- `conflict`: the sources or the values contradict each other and it cannot be resolved.

`unreviewed` and `unverified` are not the same. An `unreviewed` driver may still be confirmed, nobody has looked yet.
An `unverified` driver has been looked up, but not fully confirmed. Both are in the catalogue, and the application must show
them as two different states, so that neither is mistaken for a `verified` driver.

### Passive radiators

A passive radiator has a cone and a suspension, but no motor. It is used in an enclosure instead of a port, so it is a part of
the enclosure and never the driver that is powered. `type` tells the two apart. Nothing else, such as the name, a note or
a missing value, may be used for that.

- A passive radiator can have `fs`, `qms`, `vas`, `sd`, `xmax`, `mms`, `cms` and `rms`. They are for the unit without added mass.
- It never has `re`, `le`, `qes`, `qts`, `bl`, `pe` or `voiceCoils`, and `nominalImpedance` is `null`. They do not exist for it,
  which is not the same as unknown.
- Some sources give values that only make sense for a passive radiator, such as the largest mass that can be added. They get
  their own names here when the first one is added, and are never put in a driver parameter.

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
- The collected VituixCAD and WinISD records (`kind` `database`) are temporary. When a driver has a source of its own with the
  values a simulation needs, the collected records are removed from the file. They only remain in drivers that are not
  `verified`. A `verified` driver never holds one.
- A passive radiator needs no Xmax to be `verified`. What the collections call Xmax for one is its mechanical limit.
- A value that contradicts the other values of its own source is left out, and the dataset's `note` says which.
- `kind` tells what sort of source it is, see "Fixed values".
- Numbers are stored as text in the unit of the source. Other source fields are kept in `extra`.
- `voiceCoils` gives the number of coils and whether Re, Le and Bl are for `series` or `parallel` connection.

## Fixed values

These fields only have the values listed here. They are written exactly as shown, in lower case unless the table says otherwise.
Any other value is an error in the file. A new value is added here before it is used.

| Field | Values | May be `null` or left out |
|---|---|---|
| `format` | `enclosurefx-driver` | no |
| `version` | `1` | no |
| `type` | `driver`, `passive-radiator` | no |
| `status` | `unreviewed`, `verified`, `unverified`, `conflict` | no |
| `verifiedBy` (list) | `manufacturer`, `dealer-datasheet`, `archived-datasheet`, `database`, `dealer`, `transcription` | empty list unless `verified` |
| `productCodes.type` | `ean`, `mpn` | no |
| `datasets.kind` | `datasheet`, `datasheet-copy`, `dealer`, `transcription`, `database`, `measurement` | no |
| `origin.format` | `wdr`, `vituixcad-drivers`, `datasheet-pdf`, `web-page`, `datasheet-database`, `comparison-table` | no |
| `origin.variant` | `plain`, `parstate`, `legacy-main` for `wdr`; `columns-29` for `vituixcad-drivers`; `low-frequency`, `coaxial` for `comparison-table` | `null` for the other formats |
| `origin.encoding` | `ascii`, `utf-8`, `cp1252` | left out for data from the web |
| `voiceCoils.wiring` | `series`, `parallel` | `null` when the source does not state it |
| Names in `parameters` and `calculatedInSource` | `fs`, `re`, `le`, `qms`, `qes`, `qts`, `vas`, `sd`, `xmax`, `mms`, `cms`, `rms`, `bl`, `pe` | left out when unknown |

| `kind` | Meaning |
|---|---|
| `datasheet` | The manufacturer's own page, data sheet or manual. |
| `datasheet-copy` | The manufacturer's document, hosted by a dealer or an archive. |
| `dealer` | Values written on a dealer's page. |
| `transcription` | The manufacturer's values, copied by someone else into a list, an article or a post. |
| `database` | A record from a collection, for example VituixCAD or WinISD. |
| `measurement` | Measured on a real unit by someone other than the manufacturer. |

Each parameter has a fixed set of units:

| Parameter | Units |
|---|---|
| `fs` | `Hz` |
| `re` | `ohm` |
| `le` | `mH`, `H` |
| `qms`, `qes`, `qts` | no unit |
| `vas` | `l`, `m3` |
| `sd` | `cm2`, `m2` |
| `xmax` | `mm`, `m` |
| `mms` | `g`, `kg` |
| `cms` | `mm/N`, `um/N`, `m/N` |
| `rms` | `kg/s` |
| `bl` | `Tm` |
| `pe` | `W` |

`nominalImpedance` always has the unit `ohm`. Its value is a number and not a fixed value, because manufacturers also state
impedances such as 2.5 and 7.2 ohm.

These rules hold between the fields:

- `verifiedBy` has at least one value when `status` is `verified`, and is empty otherwise.
- `default` is `null` when `status` is `conflict`, and otherwise the `id` of a dataset in the file.
- Every parameter value is a number greater than 0.
- `manufacturer` is text and not a fixed value, but it has only one spelling, and all its files are in one folder.

`model`, `aliases`, `edition`, `note`, `reason`, `extra`, `datasets.id` and `origin.version` are free text. Nothing may be
derived from their wording.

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
3. `dealer`: values copied by a dealer.
4. `transcription`: manufacturer values quoted in an article or forum post. Used only for discontinued drivers.
5. `database`: values copied by, for example, loudspeakerdatabase. It can support another source, but is not enough on its own.

speakerboxlite does not count as confirmation: its old Fane values equal the VituixCAD file, including the wrong ones.
The chosen dataset is also checked for internal consistency (Fs, Qes, Qts and Vas from the other parameters).

## Catalogue rules

`catalog-rules.json` lists the statuses to include and can be changed without touching the driver files.
A driver without a `default` can never be included. The generator should report how many drivers
were included and left out per status.
