# Review: fysik (sealed/vented) og math-modulet

- **Dato:** 2026-11-28
- **Reviewer:** Claude (Opus 5.5), på opfordring af Nikolaj
- **Kodegrundlag:** `develop` @ `b1d4933`. Java-kilderne for `enclosurefx-math`, `enclosurefx-physics`, `enclosurefx-physics-sealed` og `enclosurefx-physics-vented` er identiske med `enclosurefx-development` @ `c45e81f`, som reviewet blev udført på.
- **Status:** Kun fund. Ingen kode er ændret.
- **Opfølgning:** Rettelserne i #1 og #2 er gennemgået og verificeret numerisk. Se [Opfølgning 1](#opfølgning-1--efter-1-og-2) nederst, som har den aktuelle status og de opgaver, der står tilbage (R1–R5). [Opfølgning 2](#opfølgning-2--sammenligning-med-bc-10nw64-og-valg-af-f3-reference) har sammenligningen med B&C's datablad og opgaverne R6–R7.

## Metode

- Manuel gennemgang af formler og netværksmodeller mod Thiele/Small- og Small (1972/1973)-litteraturen.
- Numerisk efterregning i Python (numpy) af centrale modeller: vented-polynomiet mod det fysiske netværk, og sealed Qtc mod netværket.
- Math-, domain- og physics-modulerne blev kompileret standalone med JDK 21 (projektet targeter 27). Derefter blev der kørt probes og benchmarks direkte mod `Decimal128`, `DoubleEvaluator` og `BigDecimalEvaluator`.
- **Ikke verificeret:**
  - Maven-testsuiten er ikke kørt (ingen netværksadgang i sessionen).
  - Der er ikke sammenlignet med eksporterede WinISD/VituixCAD-kurver.
  - Filtermodellerne (Butterworth, Bessel og Linkwitz-Riley) er ikke gennemgået i dybden.

---

## Del 1 — Fysik

### Verificeret korrekt

| Område | Resultat |
|---|---|
| `ThieleSmallFormulas` (Qts, Cms, Mms, Rms, Bl, Qes/Qms) | Korrekt |
| `DriverCharacteristicFormulas.referenceEfficiency`: η0 = 4π²fs³Vas/(c³Qes) | Korrekt (halvrum) |
| `EffectiveDriverResolver`, serie/parallel | Korrekt skalering. Qes, Qms og fs bevares, Vas → n·Vas, parallel: Re/n, Le/n, Bl uændret |
| `PortFormulas`: Helmholtz-tuning og påkrævet længde | Korrekt |
| End correction-koefficienter (pr. diameter) | FREE 0,30665·D = 0,6133·r (Levine–Schwinger, uflanget), FLUSH 0,42441·D = 0,8488·r = 8/(3π)·r (flanget). Korrekt |
| `VentedLossFormulas`, Q → R/G-konvertering ved ωB | Matcher Small (1973): Qa i serie med Cb, Ql parallel, Qp i serie med Mv (ωB·Mv = 1/(ωB·Cb)) |
| `VentedEnclosureFormulas` a0–a4, b3, b4 inkl. Qa/Ql/Qp | **Eksakt** i forhold til netværket, se nedenfor |
| `DriverElectromechanicalCalculator`, `SealedDriverSmallSignalCalculator` | Ze = Re + jωLe + Bl²/Zm, I = U/Ze, v = Bl·I/Zm. Korrekt |
| `VentedEnclosureNetworkCalculator` | Zbox = (Rab + 1/jωCb) ‖ (Rap + jωMv) ‖ (1/Gl). Korrekt |
| Port-partikelhastighed | vp = vv′·Sd/Sp. Korrekt |
| Elektrisk effekt | P = Re(U·I*) med RMS-fasorer. Korrekt |

**Numerisk check af vented-polynomiet.** Polynomiet blev sammenlignet med netværket (driver + box + port + leak, Le = 0) ved 400 frekvenser (1 Hz–1 kHz) og seks kombinationer af Qa/Ql/Qp: tabsfri, kun Ql = 7, kun Qa = 100, kun Qp = 30, (10, 7, 30) og (5, 3, 10). Den maksimale afvigelse var **0,0000 dB / 0,0000 rad**, når leak-flowet medregnes i den udstrålede volumenhastighed.

### Fund (alvorligste først)

#### F1. Sealed ignorerer filterkæden i SPL, excursion, response og group delay

`SealedParallelCalculationsOrchestrator` sender kun `filters` til `SealedCurrentCalculator` og `SealedPowerCalculator`. `SealedSplCalculator`, `SealedExcursionCalculator`, `SealedFrequencyResponseCalculator` og `SealedGroupDelayCalculator` tager ikke filtre. Vented anvender `DriverExcitationCalculator` og `VentedSystemTransferFunctionCalculator` konsekvent.

**Konsekvens:** Med aktive filtre (fx HPF) viser sealed forkert SPL, udsving og gruppeløbetid.

#### F2. Sealed excursion er RMS, vented excursion er peak

`VentedExcursionCalculator` ganger med √2 (`SQRT_2`), mens `SealedExcursionCalculator` returnerer |v|/ω direkte. Inputspændingen er RMS, og Xmax er peak.

**Konsekvens:** Sealed undervurderer udsvinget i forhold til Xmax med en faktor √2 (3 dB).

#### F3. `SealedEnclosureFormulas.effectiveQtc` er forkert for den implementerede loss-model

Koden bruger 1/Qtc′ = 1/Qtc + 1/Qa + 1/Ql.

Box-loss er modelleret som en parallel konduktans G = ωc·Cb/Q. Omregnes den til serieækvivalent ved fc, får man

```
1/Qtc' = 1/Qtc + α / ((α + 1) · Q)
```

Den nuværende formel overvurderer altså tabet med en faktor (α+1)/α.

| α = 2 | Q = 5 | Q = 10 | Q = 20 |
|---|---|---|---|
| Kodens Qtc′ | 0,615 | 0,655 | 0,677 |
| Netværk \|H(fc)\| | 0,643 | 0,670 | 0,685 |
| Korrigeret formel | 0,641 | 0,669 | 0,685 |
| Max afvigelse, response-graf vs. SPL-netværk, 20–500 Hz | 0,60 dB | 0,36 dB | 0,24 dB |
| Max afvigelse, 10–500 Hz | 1,36 dB | 0,36 dB | 0,25 dB |

**Konsekvens:** `SealedFrequencyResponseCalculator` (analytisk 2.-ordens med denne Qtc′) og `SealedSplCalculator` (netværk) er indbyrdes uenige.

#### F4. Sealed modellerer Qa som parallel konduktans (fysisk en leak)

`EffectiveSealedEnclosureValuesResolver` lægger både Qa og Ql ind som parallel konduktans over Cb. Vented modellerer korrekt Qa som Rab i serie med Cb (Small). Under fc opfører sealed sig derfor som en utæt kasse: der er en resistiv grænse ved lave frekvenser.

| Q = 5, α = 2 | Parallel (nu) | Serie (Small) |
|---|---|---|
| \|H\| @ 10 Hz | −27,38 dB | −28,70 dB |
| \|H\| @ 3 Hz | −42,83 dB | −49,55 dB |

**Forslag:** Brug serie-Rab for Qa i sealed, så den svarer til vented. Behold parallel G for Ql.

#### F5. Vented SPL ignorerer Le, sealed SPL medtager Le

Vented SPL beregnes som `voltageSensitivity + 20·log10(U/2,83) + |H_poly(jω)|` uden Le, mens vented impedans bruger netværket med Le. Sealed SPL bruger netværket med Le.

**Konsekvens:** For subwoofere er effekten lille. For mid-bas kan afvigelsen nå 1–2 dB i toppen af båndet (fx Le = 0,5 mH og Re = 6 Ω ved 1 kHz giver ωLe ≈ 3,1 Ω).

#### F6. Vas og (Cms, Sd) bruges i forskellige beregningsveje uden konsistenstjek

- Sealed Qtc/fc-formler, vented α og polynomiet bruger **Vas**.
- Netværket (impedans, excursion, port velocity og sealed SPL) bruger **Cms og Sd** (Cb/Cms).
- `ThieleSmallResolver` udleder Cms ↔ Mms via fs, men **ikke Cms ↔ Vas via Sd** (Vas = ρc²Sd²Cms).
- Når både Vas og Mms/Cms er opgivet, og databladet er inkonsistent, kan graferne modsige hinanden.
- Hvis Mms og Cms begge mangler, eller Le mangler, returnerer hele beregningen tom.
- Bl og Rms genberegnes ikke, når de er opgivet. De kan derfor også være inkonsistente med fs/Mms/Re/Qes/Qms.

**Forslag:** Udled Cms fra Vas og Sd. Vælg en primær kilde, eller vis en advarsel, når de afviger mere end x %.

#### F7. `VentedAcousticPressureCalculator` udelader leakage-flowet (bruges kun i tests)

Den bruger `Uacoustic = Ud − Up`. Polynomiet stemmer kun med netværket, når leak-flowet også trækkes fra (`totalBoundaryVolumeVelocity` findes, men bruges ikke). Klassen bruger desuden fuldrum (4π), mens resten af koden bruger halvrum (2π).

| Qa, Ql, Qp | Max afvigelse vs. polynomium (Ud − Up) | Med leak |
|---|---|---|
| (–, 7, –) | 14,15 dB | 0,0000 dB |
| (10, 7, 30) | 14,15 dB | 0,0000 dB |
| (5, 3, 10) | 21,38 dB | 0,0000 dB |

Afvigelsen ligger ved lave frekvenser. Klassen bruges ikke i produktion, men testene kan fastlåse en forkert reference.

#### F8. Mindre punkter

- `REFERENCE_SPL_1W = 112.1` er hardcoded. Den eksakte værdi ud fra `AIR_DENSITY` og `SPEED_OF_SOUND` er 10·log10(ρc/(2π·p_ref²)) ≈ 112,16 dB. Det giver ~0,06 dB forskel mellem vented SPL (η0-baseret) og sealed SPL (netværk).
- Default-termineringer: `Port.empty*()` bruger inlet = Flush og outlet = Free. Normalt er den indre ende uflanget (free) og den ydre ende ved baffle flanget (flush). Summen er den samme, så tuningen påvirkes ikke, men semantikken er byttet om.
- `FlaredTermination.flareRadius` og `WallAdjacentTermination.wallCount` påvirker ikke fysikken. Kun den gemte koefficient bruges.
- `EnclosureLosses.detailedEquivalentQb` (1/Qa + 1/Ql + 1/Qp) er en approksimation og ikke eksakt. Det er dokumenteret i koden, men værd at nævne i UI.
- Group delay beregnes som en central differens på et log-spacet grid. Det har en lille bias, som er acceptabel.

---

## Del 2 — Math-modulet

### Overblik

| Backend | Strategi | Default |
|---|---|---|
| `DoubleEvaluator` | `FAST` | **Ja** (`ApplicationPreferences.DEFAULT_CALCULATION_PRECISION`) |
| `Decimal128Evaluator(20)` | `PRECISE` | |
| `BigDecimalEvaluator(MathContext(40))` | `ULTRA_PRECISE` | |

### Benchmark: fuldt vented-sweep

Testcasen er `FrequencySweeps.AUDIO` (5 Hz–20 kHz, 24 pkt/oktav = 288 punkter) med 6 grafer: SPL, group delay, impedans, excursion, port velocity og power. Driveren er `TestDrivers.eighteenSound10NW650Supplied()` i 30 L, Fb = 60 Hz, Sp = 114 cm², Qa = 70, Ql = 7, Qp = 60.

| Backend | Tid (3 kørsler) | Nøjagtighed mod BigDecimal(40) |
|---|---|---|
| double | 8–17 ms | ≥ 12 betydende cifre i alle målte punkter |
| Decimal128 | 1070–1150 ms | **Dårligere end double**: X @ 20 kHz `1.203593030917e-9` vs. `…914`, SPL @ 5 Hz `13.817192239784` vs. `…781` |
| BigDecimal(40) | 95–118 ms | Reference |

Mikrobenchmarks (pr. operation, efter warm-up):

| Operation | Decimal128 | BigDecimal(34) |
|---|---|---|
| multiply | ~1,6–2,2 µs | ~22–83 ns |
| divide | ~1,5 µs | ~120–260 ns |
| sqrt | ~30–50 µs | ~3–20 µs |
| ln | ~140–170 µs | – |
| atan2 | ~80 µs | – |

**Konklusion:** `PRECISE` er ~100× langsommere end `FAST` og ~10× langsommere end `ULTRA_PRECISE`, og den er ikke mere præcis end double. T/S-inputs har 2–3 betydende cifre, og double stemmer med 40-cifret reference til ≥ 12 cifre.

### Korrekthedsfejl i `Decimal128` (bekræftet med probes)

#### M1. Overflow giver et forkert resultat uden fejl, når resultatet er negativt (kritisk)

`multiply` og `divide` bruger `Integer256.toInteger128Magnitude()`, som accepterer størrelser op til 2¹²⁸−1. Derefter negeres der kun, hvis resultatet ikke allerede er negativt (`if (!result.isNegative()) result = result.negate()`). En størrelse i [2¹²⁷+1, 2¹²⁸) med negativt fortegn returneres derfor som et forkert tal, og der kastes ingen exception.

| Udtryk (skala 20) | Forventet | Faktisk |
|---|---|---|
| `(-1.3e9) * (1.4e9)` | −1,82e18 (overflow) | `-1582823669209384634.63374607431768211456` |
| `(-2.5e9) * (1e9)` | −2,5e18 (overflow) | `-902823669209384634.63374607431768211456` |
| `(-1e18) / 0.5` | −2e18 (overflow) | `-1402823669209384634.63374607431768211456` |
| `(1.3e9) * (1.4e9)` | overflow | `ArithmeticException` ✓ |

`fromWideProduct` (fma/productSum) bruger `toSignedInteger128()` og er korrekt.

#### M2. Typen er fixed-point og ikke decimal128

`Decimal128` er `Integer128` med en fast skala (default 20). IEEE 754 decimal128 er flydende med 34 cifre, så `PRECISION = 34` er misvisende.

- **Range:** max |x| ≈ 1,7e18 ved skala 20. `ln`, `exp`, `atan`, `atan2` og ikke-heltals-`pow` hæver skalaen til 30, og så er max ≈ 1,7e8.
  - `ln(1e9)`, `log10(5e10)`, `10^8.5` og `exp(20)` kaster `Decimal128 overflow`.
  - `exp(-30)` kaster `Integer128 overflow`, fordi mellemliggende Taylor-led vokser.
- **Relativ præcision for små tal:** Alt under ~1e-5 har færre betydende cifre end double.
  - `(3e-8)²` = `0.00000000000000090000` (5 betydende cifre).
  - `(3e-11)²` = `0`.
  - `hypot(1e-11, 1e-11)` = `0` (kvadrerer før kvadratrod).

Med de nuværende fysiske størrelser (Cb ~1e-4, Le ~1e-3, excursion ned til ~1e-9 m) holder det i praksis, men marginen er lille og skjult.

#### M3. `exp` har ingen range-reduktion

`expInternal` er en ren Taylor-serie. For |x| ≳ 19 overflower mellemleddene xⁿ/n! ved arbejdsskala 30. `BigDecimalEvaluator.expInternal` gør det rigtigt med halvering og kvadrering.

#### M4. `root`/`sqrt` er Newton-iteration med en dårlig startværdi

Startværdien er `max(x, 1)`. For store og små argumenter halveres fejlen kun ved hvert skridt, indtil man er tæt på roden. Resultatet bliver korrekt, men det tager mange iterationer.

### Performance-årsager i `Decimal128`

1. **`Integer256.divideAndRemainder` er bit-for-bit long division.** Den kører 256 iterationer og laver nye `Integer128`- og `Integer256`-objekter i hver (`setBit`, ny remainder). Den bliver kaldt i **hver** `multiply` (division med 10^skala) og **hver** `divide`. Det er her, det meste af tiden går. 10²⁰ fylder kun 67 bit, så en limb-baseret division (Knuth D) eller division med `Math.multiplyHigh`/`Long.divideUnsigned` ville være størrelsesordener hurtigere.
2. **Strenge parses i varme løkker:**
   - `create(long, scale)` går via `Long.toString` og `parse`, og kaldes i alle serie-led (`ln`, `exp`, `atan`, `sin`, `cos`, `root`) og i `pow`.
   - `withScale(lavere)` går via `toPlainString` og `parse`, og kaldes i hver `ln`, `exp`, `atan` og `atan2`.
3. **`ln` reducerer med gentagne `sqrt`** ned til ≤ 1,1, og hver `sqrt` er en langsom Newton-iteration. `ln2` og `ln10` findes allerede som konstanter, så det er billigere at reducere med 2ᵏ eller 10ᵏ.

### Øvrige evaluatorer og hjælpeklasser

- **`BigDecimalEvaluator`** er matematisk korrekt, med range-reduktion i exp og mantisse/eksponent-split i ln. `lnNearOne` kører på en mantisse i [1, 10), hvor z = (m−1)/(m+1) kan nå 0,82, og så skal der bruges ~250 led ved 50 cifre. Reducerer man med 2ᵏ, så mantissen ligger nær 1, bliver den markant hurtigere.
- **`DoubleEvaluator`** er korrekt. `toValue` går via `Double.toString` og `BigDecimal`, så NaN og ±Infinity giver en `NumberFormatException` i stedet for en meningsfuld fejl.
- **`ComplexMath`:** Smith-division er korrekt, og der er en direkte vej for BigDecimal.
- **`PolynomialMath`:** Horner i jx er korrekt.
- **Value-træet laver en streng-runde hvert punkt.** Hver beregnet værdi går gennem `toValue` (streng til BigDecimal) og parses igen af den næste calculator (fx small-signal → SPL). Konstanter som `FormulaConstants.TWO_PI` evalueres som et træ i hvert punkt. Med double koster det kun et par ms, men det er den dominerende overhead ud over selve aritmetikken.

---

## Anbefalinger (prioriteret)

1. **Fysik F1–F4:** Bring sealed på linje med vented. Det betyder filterkæde i alle outputs, peak-excursion, korrekt `effectiveQtc` (eller fjern den analytiske response og brug netværket) og serie-Rab for Qa.
2. **Math M1:** Ret fortegnsfejlen ved overflow i `Decimal128.multiply`/`divide` (brug signed narrowing, ligesom `fromWideProduct`). Tilføj regressionstests med eksemplerne ovenfor.
3. **`PRECISE`-strategien:** Den mindst invasive løsning er at bruge `BigDecimalEvaluator(MathContext.DECIMAL128)` (34 cifre, flydende, ~10× hurtigere end nuværende `Decimal128`). Hvis `Decimal128` skal beholdes, skal den have en flydende eksponent (eller en eksplicit og dokumenteret range), en hurtig division, range-reduktion i ln og exp, og ingen streng-parsing i hot paths.
4. **F5/F6:** Én sandhed for driverparametre: udled Cms fra Vas/Sd, og lav konsistenstjek eller advarsler. Vented SPL bør enten bruge netværket (med Le) eller have dokumenteret, at Le ignoreres.
5. **F7:** Ret `VentedAcousticPressureCalculator` (medtag leak, og afklar halvrum eller fuldrum), eller fjern den. Gennemgå de tilhørende tests.
6. Tilføj referencetests mod eksporterede WinISD/VituixCAD-kurver for 2–3 kendte drivere.

---

## Opfølgning 1 — efter #1 og #2

- **Dato:** 2026-11-28
- **Kodegrundlag:** `develop` @ `ae2475d` (*Fix/sealed vented physics consistency (#2)*), oven på `a4bf0b9` (*Refactor/remove decimal128 (#1)*).
- **Bemærk:** Denne review-branch indeholder kun dokumentet og er ikke opdateret med #2. Kode-arbejde på opgaverne nedenfor skal tage udgangspunkt i `develop`.

### Metode

- Gennemgang af diffen `a4bf0b9..ae2475d` for physics-, physics-sealed-, physics-vented- og domain-modulerne.
- Modulerne blev kompileret standalone (JDK 21) og kørt med `DoubleEvaluator` på `FrequencySweeps.AUDIO` (5 Hz–20 kHz, 288 punkter).
- Outputtet blev sammenlignet punkt for punkt med en uafhængig Python-model af det samme netværk. Modellen bygger loss-elementerne selv ud fra Q-værdierne og bruger ikke projektets kode.
- Testcases med `TestDrivers.eighteenSound10NW650Supplied()`, sealed 30 L og vented 30 L / Fb 40 Hz / Sp 114 cm²:
  1. Qa/Ql/Qp = 70/7/60 uden filter
  2. Qa/Ql/Qp = 5/3/10 uden filter (hårde tab)
  3. Qa/Ql/Qp = 70/7/60 med Butterworth højpas, 4. orden, 30 Hz
- **Ikke verificeret:** Maven-testsuiten er ikke kørt, og der er ikke sammenlignet med WinISD/VituixCAD.

### Status på fundene

| Fund | Status | Hvor |
|---|---|---|
| F1 Sealed ignorerede filtre | ✅ Rettet | SPL, excursion, response og group delay tager `filters`. `SealedParallelCalculationsOrchestrator` sender dem videre |
| F2 Sealed excursion var RMS | ✅ Rettet | `SealedExcursionCalculator` ganger med √2 (peak) |
| F3 `effectiveQtc` havde forkert formel | ✅ Rettet | 1/Qtc′ = 1/Qtc + α/(1+α)·(1/Qa + 1/Ql). Response beregnes nu fra netværket og ikke fra Qtc |
| F4 Sealed Qa var parallel | ✅ Rettet | `boxAbsorptionResistance` i serie med Cb, `boxLeakageConductance` parallelt |
| F5 Vented SPL ignorerede Le | ✅ Rettet | `VentedPhysicalTransferFunctionCalculator` (netværk med Le og Ud − Up − Uleak) |
| F6 Vas og Cms blev ikke krydstjekket | ⚠️ Delvist | `ThieleSmallResolver` udleder Cms fra Vas/Sd, når Mms mangler, og Le er valgfri (0). Der er stadig ingen konsistenstjek. Se R1 og R2 |
| F7 `VentedAcousticPressureCalculator` | ✅ Rettet | Leak-flow er med, og den bruger halvrum (2π) |
| F8 112,1 dB hardcoded | ✅ Rettet | `REFERENCE_SPL_1W` udregnes fra ρ, c og p_ref |
| F8 Inlet/outlet byttet om | ✅ Rettet | `Port`: inlet = Free, outlet = Flush |
| F8 `flareRadius`/`wallCount` ubrugt | ⏳ Uændret | Se R4 |
| M1–M4 Decimal128 | ✅ Fjernet | `PRECISE` = `BigDecimalEvaluator(MathContext.DECIMAL128)` |

### Numerisk verifikation

Største afvigelse mellem projektets output og den uafhængige model:

| Størrelse | Case 1 | Case 2 | Case 3 (HP-filter) |
|---|---|---|---|
| Sealed SPL | 2,8e-14 dB | 2,8e-14 dB | 2,3e-7 dB¹ |
| Sealed peak-udsving (relativt) | 6,7e-16 | 6,7e-16 | 2,7e-8¹ |
| Sealed frekvensgang | 7,1e-15 dB | 7,1e-15 dB | 2,3e-7 dB¹ |
| Sealed Cb, fc, Rab, Gl | identiske | identiske | identiske |
| Vented peak-udsving, port-hastighed, \|Z\| (relativt) | ≤ 1,3e-15 | ≤ 1,3e-15 | ≤ 2,7e-8¹ |
| Vented frekvensgang | 5,7e-14 dB | 8,5e-14 dB | 2,3e-7 dB¹ |
| Group delay, 10 Hz–1 kHz (absolut)² | ≤ 0,017 ms | ≤ 0,006 ms | ≤ 0,035 ms |
| **Vented SPL** | **−0,236 dB konstant** | **−0,236 dB konstant** | **−0,236 dB konstant** |

¹ Skyldes afrundingen af Butterworth-koefficienterne i referencemodellen.
² Toppe på 2–34 ms. Forskellen kommer fra differensmetoden, ikke fra modellen.

Afvigelsen i vented SPL er forklaret fuldt ud i R1.

### Opgaver, der står tilbage

#### R1. Vented SPL tager niveauet fra databladets η0, sealed fra netværket (vigtigst)

- **Sealed SPL** (`SealedSplCalculator`) er netværkets tryk: p = ρ·ω·|Sd·v|/(2πr).
- **Vented SPL** (`VentedSplCalculator`, linje 34 og 43) er `voltageSensitivity + 20·log10(U/2,83) + |H|`.
  - Formen |H| kommer fra netværket (Bl, Mms, Cms, Sd).
  - Niveauet `voltageSensitivity` kommer fra η0 = 4π²fs³Vas/(c³Qes), altså databladets Vas og Qes.

Når databladet ikke er internt konsistent, ligger de to forskelligt. For `eighteenSound10NW650Supplied()` er det præcis:

| Kilde | Opgivet | Fra de øvrige parametre | Bidrag |
|---|---|---|---|
| Bl | 14,0 T·m | √(2π·fs·Mms·Re/Qes) = 13,706 | +0,185 dB |
| Vas | 48,0 L | ρc²·Sd²·Cms = 48,58 L | −0,052 dB |
| **I alt** | | | **−0,236 dB** |

Samme driver ligger altså 0,24 dB forskudt i pasbåndet mellem sealed og vented.

**Forslag:** Lad vented SPL bruge netværkets tryk direkte, som sealed gør. `VentedAcousticPressureCalculator` beregner allerede ρ·ω·|Ud − Up − Uleak|/(2πr). Filterkæden skal med, som i `VentedExcursionCalculator`. Den viste sensitivity kan blive ved med at komme fra η0, men skal dokumenteres som en databladsværdi.

**Acceptkriterier:**
- Sealed og vented SPL for samme driver stemmer overens inden for 1e-9 dB over 1 kHz, hvor kassen er uden betydning.
- For `eighteenSound10NW650Supplied()` stiger vented SPL med +0,236 dB i forhold til i dag.
- Filtertestene består uændret.

#### R2. Advarsel om inkonsistente driverparametre

Når både den opgivne og den afledte værdi findes, bør brugeren få at vide, hvis de afviger. Det gælder:
- Bl mod √(2π·fs·Mms·Re/Qes)
- Vas mod ρc²·Sd²·Cms
- Qts mod Qes·Qms/(Qes + Qms)
- Rms mod 2π·fs·Mms/Qms

Grænsen kunne fx være 2 %. Det er en beslutning om domæne og UI: hvilken parameter er primær, og hvordan vises advarslen? **Nikolaj beslutter**, før der implementeres.

#### R3. `effectiveQtc` er et estimat

Formlen er korrekt, men den forudsætter Le = 0 og bruger databladets Vas og Qts. For case 1 giver den 0,433, mens netværkets |H(fc)| er 0,418. Hvis værdien vises i UI'et, skal det fremgå, at den er et estimat (fx "≈ Qtc"). Response og SPL bruger ikke værdien.

#### R4. `flareRadius` og `wallCount` påvirker ikke fysikken

`FlaredTermination.flareRadius` og `WallAdjacentTermination.wallCount` gemmes, men det er kun den gemte end correction-koefficient, der bruges. Der skal træffes et valg: enten udledes koefficienten af dem, eller også dokumenteres de som ren metadata.

#### R5. Visning af Equivalent Qb (UI, ikke fysik)

`LossesPaneController` viser `EnclosureLosses.detailedEquivalentQb(...)` med fuld præcision, fx `7,5000000000000000002`. Værdien bør formateres som de øvrige felter (2–3 decimaler).

---

## Opfølgning 2 — sammenligning med B&C 10NW64 og valg af F3-reference

- **Dato:** 2026-11-28
- **Kodegrundlag:** `develop` @ `ae2475d`

### Sammenligning med producentens datablad

B&C angiver i databladet for 10NW64 (8 Ω) en anbefalet bass reflex-kasse med kurve og nøgletal:
- **Kasse:** 26 L netto, Fb 59 Hz, QB 7, port 69,0 cm² × 14,8 cm
- **Nøgletal:** F3 = 58,4 Hz og F10 = 47,3 Hz

Driverparametre fra <https://bcspeakers.com/en/products/lf-driver/10/8/10NW64>: Fs 59 Hz, Re 5,2 Ω, Qes 0,27, Qms 4,3, Qts 0,26, Vas 22 L, Sd 320 cm², Mms 47 g, Bl 18,3 T·m, Le 0,65 mH.

Parametrene er internt konsistente:
- Cms udregnet fra fs og Mms giver 154,8 µm/N.
- ρc²·Sd²·Cms giver 22,46 L (opgivet 22 L).
- Bl udregnet fra fs, Mms, Re og Qes giver 18,32 (opgivet 18,3).

Tre ting blev sammenlignet: EnclosureFX (aflæst fra skærmbillede), en uafhængig Python-model af samme netværk (Le = 0,65 mH, Ql = 7, 2,83 V) og B&C's kurve (aflæst fra datablad-billedet, ca. ±0,3 dB).

| | EnclosureFX | Uafhængig model | B&C |
|---|---|---|---|
| Portlængde | 14,76 cm | — | 14,8 cm |
| F3 / F6 / F10 (re. 0 dB-asymptote) | 59,4 / 53,1 / 48,0 Hz | 59,3 / 53,1 / 48,0 Hz | 58,4 / — / 47,3 Hz¹ |
| Top | ≈ −2,4 dB @ ~63 Hz | −2,47 dB @ 64 Hz | |
| Dyk | ≈ −3,7 dB @ ~100 Hz | −3,86 dB @ 97 Hz | |
| Maks. | ≈ +0,2 dB @ ~500 Hz | +0,23 dB @ 493 Hz | |
| Ved 2 kHz | ≈ −4,9 dB | −4,94 dB | |

¹ B&C oplyser ikke deres reference. Se nedenfor.

**Formen sammenlignet med B&C:** Begge kurver er forskudt til samme niveau (median-offset).
- **Under 150 Hz:** Afvigelsen er ≤ 0,3 dB. Det gælder ved 37, 40, 45, 50, 56, 60, 63, 67, 80 og 100 Hz, og det er inden for aflæsningsnøjagtigheden.
- **Over 150 Hz:** Modellen stiger mere end B&C's kurve, med +0,7 dB ved 200 Hz og +1,2 dB ved 300–400 Hz med Le = 0,65 mH. Med Le = 0 falder afvigelsen til +0,4 dB. Afvigelsen hører til induktansmodellen og ikke til kassen (se R7).
- **Absolut niveau:** Modellens asymptote er 96,25 dB SPL ved 2,83 V, og Parts Express angiver 96 dB/2,83 V/1 m. B&C's kurve ligger ca. 1,1 dB lavere. Hvilken indgangsreference B&C bruger i deres "1W/1m"-simulering, fremgår ikke.

**Konklusion:** Der er ingen tegn på fejl i kassefysikken. Forskellen i F3 og F10 skyldes valget af reference, og afvigelsen over 150 Hz skyldes induktansmodellen.

### R6. Brugervalg af reference for F3/F6/F10 (feature)

**Problem:** "−3 dB" giver kun mening i forhold til en reference, og den er forskellig fra program til program og fra producent til producent. EnclosureFX bruger i dag den teoretiske 0 dB-asymptote. Det giver brugerne andre tal end databladene, uden at nogen af dem regner forkert.

#### Hvordan andre gør

| Kilde | Reference for −3 dB | Dokumentation |
|---|---|---|
| Thiele/Small, alignment-tabeller | Passbåndsasymptoten for den normaliserede overføringsfunktion: det niveau, responsen nærmer sig over resonansen, med η0 som passbåndseffektivitet. Det er EnclosureFX' nuværende definition | Small, JAES 1972–73 |
| Producenter og anmeldere (målte højttalere) | Højttalerens gennemsnitlige niveau i passbåndet, ofte formuleret som "−3 dB i forhold til det højere frekvensområde" | fx Arendal: <https://helpcenter.arendalsound.com/hc/en-us/articles/28921984086545> |
| Professionelle specifikationer | Den nominelle sensitivitet (et fast niveau) | QSC-whitepaper: <https://www.qsys.com/resource-files/whitepapers/q_wp_sys_amp_3dbor6db.pdf> |
| Danley | Understreger, at −3 dB intet betyder uden en angivet reference | <https://danleysoundlabs.com/?p=5201> |
| WinISD, VituixCAD | Viser f3/f6/f10 (VituixCAD fik data-labels for f3, f6 og f10 i Enclosure-værktøjet), men **definitionen er ikke dokumenteret** i de kilder, der er fundet | Skal afgøres eksperimentelt: samme driver og kasse i begge programmer, aflæs F3 og sammenlign med metoderne nedenfor |
| B&C datablad | Ikke oplyst. F3 = 58,4 og F10 = 47,3 passer ikke præcis med én af metoderne nedenfor. De ligger mellem A og B, svarende til en reference ca. 0,2–0,55 dB under asymptoten | Datablad 10NW64 |

#### Foreslåede metoder (brugeren vælger)

Alle metoder bruger den kurve, der vises: response med filtre, når filtre er aktive. `f_low` er den laveste systemresonans, altså Fb for vented og Fc for sealed.

| Metode | Reference L_ref | Hvordan den findes |
|---|---|---|
| **A. Asymptote** (nuværende, standard) | 0 dB i den normaliserede response | Analytisk. Ingen søgning. Kan også udtrykkes som SPL: 10·log10(ρc/(2π·p_ref²)) + 10·log10(η0) + 20·log10(U/√Re). Ved Le = 0 og uden tab er det højfrekvens-grænsen for \|H\| |
| **B. Passbåndsgennemsnit** | Effektgennemsnit over et frekvensbånd | L_ref = 10·log10( mean_k 10^(L_k/10) ), hvor L_k er værdierne på et log-fordelt grid i båndet [f_a, f_b]. Standardbånd: f_a = 2·f_low, f_b = 8·f_low, afgrænset af sweep-grænserne og eventuelle aktive lavpasfiltre (f_b ≤ 0,5·cutoff). Båndet skal kunne justeres af brugeren |
| **C. Maksimum** | Højeste niveau i [f_low, f_b] | Max af kurven. Konservativ: den giver den højeste F3 ved alignments med top |
| **D. Niveau ved referencefrekvens** | Kurvens niveau ved en brugervalgt frekvens f_ref | Interpoleret i log-f. Svarer til, hvordan nogle målinger refererer til et fast punkt |

Effektgennemsnit (B) er valgt frem for et gennemsnit i dB, fordi en smal top eller et smalt dyk så ikke trækker referencen uforholdsmæssigt. Forskellen er lille her (−1,16 mod −1,33 dB), men metoden skal ligge fast og dokumenteres.

#### Regel for krydsningspunktet (vigtig)

**F_x er den laveste frekvens, hvor responsen, set nedefra, når op til L_ref − x dB.** Det er det første opadgående kryds på rolloff-flanken, og der interpoleres lineært i log-f mellem sweep-punkterne.

Den alternative regel, "frekvensen over hvilken responsen forbliver ≥ L_ref − x", må **ikke** bruges som standard. For 10NW64 med metode A ligger dykket ved 97 Hz på −3,86 dB, altså under −3 dB, og så bliver F3 efter den regel 142,6 Hz i stedet for 59,3 Hz. Hvis responsen i passbåndet falder under L_ref − x, bør UI'et i stedet markere det, fx "passbånd falder 3,9 dB under referencen ved 97 Hz".

#### Visning

- Etiketten skal vise referencen, fx `F3 59,3 Hz (re. asymptote)` eller `F3 56,2 Hz (re. passbånd 118–472 Hz)`.
- Hvor valget gemmes (app-præference eller per design), og hvad standardværdien er, **besluttes af Nikolaj**.

#### Acceptkriterier (10NW64, 26 L, Fb 59 Hz, Ql 7, Le 0,65 mH, 2,83 V, intet filter)

Referenceværdier fra den uafhængige model. Tolerance ±0,2 Hz og ±0,02 dB:

| Metode | L_ref (normaliseret) | F3 | F6 | F10 |
|---|---|---|---|---|
| A asymptote | 0,00 dB | 59,3 Hz | 53,1 Hz | 48,0 Hz |
| B effektgennemsnit 118–472 Hz | −1,16 dB | 56,2 Hz | 51,5 Hz | 46,6 Hz |
| C maksimum 59 Hz–1 kHz | +0,23 dB | 60,4 Hz | 53,4 Hz | 48,2 Hz |
| D niveau ved 200 Hz | −1,71 dB | 55,1 Hz | 50,8 Hz | 46,0 Hz |

Desuden skal metode A give det samme som i dag (59,4 / 53,1 / 48,0 Hz i appen, hvor forskellen på 0,1 Hz skyldes grid og interpolation), og "forbliver over"-reglen må ikke blive brugt.

### R7. Induktansmodel over et par hundrede Hz (udvidelse, ikke rettelse)

> **Opdateret:** Se [tillægget om induktansmodellen](2026-11-29-tillaeg-induktansmodel.md). Test mod B&C viser, at deres databladskurve sandsynligvis er simuleret uden Le, så afvigelsen nedenfor ikke skyldes en manglende model i EnclosureFX. Tillægget har implementeringsplan, datakilder (DATS V3 måler Wright-parametre) og verifikationsplan.

En simpel serie-Le (frekvensuafhængig) giver ved 10NW64 en response, der stiger 0,7–1,2 dB mere i 200–400 Hz end B&C's kurve. Med Le = 0 er afvigelsen 0,4 dB. Svingspoler har frekvensafhængige tab (hvirvelstrømme), som typisk modelleres semi-induktivt:
- LR-2-modellen: Le i serie med (R2 ‖ L2)
- Wright-modellen: Z = Kr·ω^Er + j·Kx·ω^Ex, som bruges i Klippel/LPM-data, fx Kickers publicerede parametre

Forslag: tilføj en valgfri udvidet induktansmodel i `DriverElectromechanicalCalculator`, så Ze = Re + Z_L(ω), og behold den simple Le som standard. Det påvirker impedans, SPL og excursion ens i sealed og vented, fordi begge bruger den samme calculator. Det kræver nye driverparametre i domænet og UI'et. Omfanget **besluttes af Nikolaj**.
