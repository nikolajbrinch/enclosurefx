# EnclosureFX — backlog

> **Opdateret 29. november 2026.** Aktuel kode-reference: `develop` @ `3d1e73d`. Denne fil er den **aktive opgaveliste**, ikke en kronologisk arbejdslog.
>
> Historiske beslutninger, oprindelige beskrivelser, uafklarede idéer og detaljerede acceptkriterier er bevaret i [backlog-arkivet](docs/archive/backlog-2026-11-29-pre-cleanup.md). Undlad at udlede aktuel status af arkivets daterede branch- og testpåstande. Supplerende fysikreferencer findes på `review/physics-math-findings-20261128`: [hovedreview](https://github.com/nikolajbrinch/enclosurefx/blob/review/physics-math-findings-20261128/docs/reviews/2026-11-28-physics-and-math-review.md) og [induktanstillæg](https://github.com/nikolajbrinch/enclosurefx/blob/review/physics-math-findings-20261128/docs/reviews/2026-11-29-tillaeg-induktansmodel.md).
>
> **Status:** DONE = implementeret og afsluttet for aftalt scope; ACTIVE = aktuelt arbejde; VERIFY = implementeret/delvist implementeret, men mangler konkret verifikation; TODO = opgave endnu ikke udført; RESEARCH = kræver undersøgelser/beslutning; DEFERRED = eksplicit parkeret. Historiske idéer uden godkendt scope er ikke automatisk udviklingsopgaver.

## 1. Igangværende arbejde og umiddelbare blokeringer

| ID | Status | Hvad mangler |
| --- | --- | --- |
| **BUILD-CI-01** | **DONE (build workflow)** | [GitHub Actions run 46205163702](https://github.com/nikolajbrinch/enclosurefx/actions/runs/46205163702) på commit `218fa93`: alle fire verify-jobs og alle fire package-jobs grønne. Linux jlink-tarball, Windows MSI, macOS ARM64/x64 DMG. Dette lukker **ikke** Linux-native pakker eller release. |
| **PKG-LINUX-01** | **TODO — TRIN 1** | Tilføj native Linux `.deb` og `.rpm` via `jpackage`, baseret på eksisterende jlink-runtime, med appikon, desktop integration, versionering og installerbar pakke. Build begge på egnede Linux-runnere med nødvendige native værktøjer; udgiv dem som CI-artifakter; kontrollér navn, indhold og ikke-tom fil. Installer/opgradér/afinstallér på relevante DEB-/RPM-distributioner før story er fuldt DONE. |
| **RELEASE-01** | **TODO — TRIN 2** | Udvid manuel `.github/workflows/release.yml` til Linux DEB og RPM **ud over** Linux runtime, Windows MSI og to macOS DMG. Verificér artefaktnavne, SemVer og native-version for prereleases, exact expected artifact manifest, checksums/provenance, rettigheder og release approval. Prøv først en **ikke-publicerende** release-build på et berettiget commit. Sikkerhedsregel: release må kun vælge et commit, der allerede er på `main`; ingen automatisk merge. |
| **RELEASE-TEST-01** | **TODO — TRIN 3** | Gennemfør en **rigtig manuel prerelease**, eksempelvis `0.1.0-alpha.1` (kun hvis tag/version er ledig), efter godkendelse af artefakter og brugerens særskilte godkendelse af offentlig publicering. Verificér publiceret GitHub Release, tag på det valgte main-commit, alle installerfiler, SHA-256 og attestation samt prøveinstallation/opgradering. **Blokeret indtil de nødvendige workflowændringer er på main gennem brugerens egen mergeproces.** |
| **PHYS-REG-01** | **VERIFY** | Bekræft ren Maven-reactor build og test efter SPL-refaktoreringen og præcisionsparitet. Dette er testlukning af allerede mergede fysikændringer, **ikke** en ny fysikfeature. |
| **PKG-03/04/06** | **VERIFY** | CI bekræfter oprettelse af Windows MSI og macOS DMG på begge arkitekturer; installer-/upgrade-/clean-machine-test på faktiske distributionsmiljøer er særskilt udestående. |

**Arbejdsorden:** 1) Linux DEB/RPM; 2) release-workflow inkl. sikker ikke-publicerende verifikation; 3) reel prerelease efter særskilt releasegodkendelse. Den eksisterende build-workflow er grøn; Linux-distribution og release er åbne opgaver. Der ændres ikke på `main` eller `develop` under backlog-arbejdet.

## 2. Afsluttede arbejder — ikke længere åbne stories

| ID / scope | Status og evidens |
| --- | --- |
| **NUM-01/02/03** præcisionsstrategier | **DONE (implementation).** `CalculationPrecision`, `PrecisionStrategies` og Fast/Precise/UltraPrecise findes på `develop`. Fast = Double; Precise = BigDecimal `MathContext.DECIMAL128` (34 decimalcifre); UltraPrecise = højere BigDecimal-præcision. Kun konkrete fremtidige test-/ydelsesfejl genåbner scope. |
| **NUM-04/05/06** oprindelige `Decimal128`/`Integer128`-opgaver | **SUPERSEDED / CLOSED.** Den specialbyggede fixed-point-backend blev fjernet ved PR **#1** (`a4bf0b9`). Gamle optimerings- og korrekthedsopgaver mod de slettede klasser er ikke aktive. |
| **Sealed/vented physics fixes** | **DONE (implementation)** via PR **#2** (`ae2475d`): fælles elektromekanik, fysiske transferfunktioner, sealed filter/excursion, Qa/Ql-tabskorrektioner, port/lydtryksreferencer og relevante tests. Fuld ekstern validering forbliver en særskilt måle-/verifikationsopgave. |
| **Vented physical SPL** | **DONE (implementation)** via PR **#3** (`3d1e73d`): absolut SPL fra akustisk tryk og kompleks filtreret excitation frem for databladssensitivitet. Det manglende testkonstruktørkald hører under **PHYS-REG-01/BUILD-CI-01**. |
| **LOSS-01/02** combined/detailed Qb | **DONE (feature).** Valg af Qb versus Qa/Ql/Qp, bevaring af detaljerede værdier, derived equivalent Qb og persistence/undo findes. Fysisk ekvivalens i alle grænsetilfælde er særskilt **LOSS-03**. |
| **GRAPH-MATRIX-01** | **DONE, user-accepted.** De seks grafmatricer, otte grafslots og non-dirtying visningstilstand er implementeret. |
| **GRAPH-01/02/03**, **WORK-SEL-01** | **DONE, tidligere user-accepted.** Graffarver, swatches, persistence, valg/visning og dobbeltklik-isolering. |
| **UI-I18N-01/03**, **UI-UNDO-01/03**, **UI-EDIT-01**, **UI-DIRTY-01**, **UI-KEY-01**, **CMD-DEBUG-01** | **DONE, tidligere user-accepted.** Oversættelser, Undo/Redo/savepoints, input-commit/Escape, Save As dirty-state, Cmd+Q og logging. Ny dokumenteret regression oprettes som ny bug, ikke som uafsluttet original story. |
| **MODEL-TRANS-01**, **PKG-01/02** | **DONE for tidligere godkendt scope.** Model transformation/autoritative input, JDK 27 baseline og jlink. Ikke bevis for at den aktuelle CI er grøn. |
| **ELEC-01/02**, kernediagrammer | **IMPLEMENTED.** Current/Power findes blandt grafslots; eventuelle specifikke formel- eller visningsproblemer kræver særskilt bevis og er ikke automatisk den gamle featureopgave. |
| **Port end-correction diameterbasis** | **DONE (implementation).** `PortFormulas` og migrations-/regressionstests findes; fysisk validering af flares/vægtilstødning står fortsat under **PHYS-PORT-01 / PORT-05**. |

## 3. Fysik og datakvalitet

- [ ] **PHYS-F3-01 — DEFERRED. Valgbar reference for F3/F6/F10.** Beregn analysemetrikker uafhængigt af den fysiske respons. Metoder: **A** normaliseret 0 dB-asymptote (nuværende default), **B** effektniveau-gennemsnit over konfigurerbart passbånd, **C** maksimum i et valgt bånd, **D** niveau ved valgt referencefrekvens. Anvend **første opadgående krydsning fra lavfrekvenssiden** for `L_ref − 3/6/10 dB`, interpolér i log-f; vis særskilt advarsel om senere passbåndsdyk. Respektér aktive filtre. Vis referencekonvention i UI. Beslut om valget er per app eller per design.
  - **Uafhængig 10NW64-fixture:** 26 L, Fb 59 Hz, Ql 7, Le 0,65 mH, 2,83 V, uden filter. A: 0 dB → **59,3 / 53,1 / 48,0 Hz**; B: −1,16 dB (118–472 Hz) → **56,2 / 51,5 / 46,6 Hz**; C: +0,23 dB (59 Hz–1 kHz) → **60,4 / 53,4 / 48,2 Hz**; D: −1,71 dB (200 Hz) → **55,1 / 50,8 / 46,0 Hz**. Foreslået tolerancer ±0,2 Hz og ±0,02 dB; A skal bevare den nuværende app-adfærd (~59,4/53,1/48,0). Et dyk ved ~97 Hz må ikke give den forkerte “stays above” F3 på ~142,6 Hz.
- [ ] **PHYS-LE-01 — DEFERRED/RESEARCH. Semi-induktiv svingspoleimpedans.** Design en udskiftelig elektrisk model i den fælles `DriverElectromechanicalCalculator`: `Ze = Re + Z_L(ω) + Bl²/Zm`. Bevar `Simple(Le)` som default og **bit-identisk** med dagens resultater. Foreløbig kandidat er **Wright** (fordi DATS V3 og Klippel kan levere parametre); undersøg LR-2 senere efter behov. Dokumentér Wrights `Kr/Xr/Ki/Xi` versus `Krm/Erm/Kxm/Exm`, frekvenskonvention (`f` eller `ω`), enheder, passivitet, modelområde og skalering af serielle/parallelle drivere (koefficienter skaleres, eksponenter ikke). Kræver domæne, UI, persistens og migration. **Ingen udledte Wright-parametre fra en enkelt Le.**
  - **B&C-tillæggets fortolkning:** 18 visuelt aflæste punkter, 37–400 Hz, median-niveaujustering, ~±0,3 dB aflæsningsusikkerhed: RMS-afvigelse **0,50 dB** med simpel Le=0,65 mH; **0,17 dB** med Le=0; **0,32–0,33 dB** med to *gættede* Wright-eksempler; **0,45–0,50 dB** med to *gættede* LR-2. Det **antyder**, men beviser ikke, at B&C har brugt induktansfri simulering. Wright er ikke dermed bevist bedre. B&C-grafen **kan ikke validere** coil-modellen; det kræver målt kompleks impedans. Under ~150 Hz var de undersøgte forskelle små (~0,3 dB eller mindre).
- [ ] **PHYS-IMPEDANCE-01 — RESEARCH. Mål og verificér elektriske modeller.** Brug DATS V3 frit-luft impedans/fase og T/S som reproducerbar testfixture for `Simple` og Wright. Foreslåede, **ikke besluttede** tolerancer: ±3 % på |Z| og ±3° fase fra 0,5×Fs til 5 kHz; sammenlign residualer, måleusikkerhed og korrekt frekvenskonvention. Test limiting cases og begge enclosure-modeller; emulér frit-luft-netværk korrekt, ikke blot ved at antage at en endelig stor lukket kasse er identisk.
- [ ] **PHYS-TS-01 — TODO. Non-destruktiv T/S-datakvalitet.** Sammenlign opgivne og afledte Bl, Vas, Qts, Rms samt relevante værdier, med kilde/proveniens, afrunding og måleusikkerhed. Advarsler, **ikke** tavse overskrivninger. Claude foreslog 2 % som *mulig* tolerance, ikke besluttet. Skeln inputkorrektion fra beregnede fallbackværdier.
- [ ] **PHYS-QTC-01 — TODO. Korrekt mærkning af approximativ sealed Qtc.** `effectiveQtc` kan være et estimat (review-eksempel ~0,433 mod ~0,418 netværksværdi). Angiv forudsætninger/reference, og vis fx `≈ Qtc` hvis relevant; ændr ikke respons for at få estimatet til at passe.
- [ ] **LOSS-03 — VERIFY. Qb-tabsmekanismer.** Dokumentér og test Qa/Ql/Qp samt combined Qb's **approximation**, limiting cases og forskel på sealed/vented. Et fælles ekvivalent Q er ikke bevis for identiske fysiske netværk.
- [ ] **VERIFY-BC-01 / PHYS-VERIFY-01 — VERIFY. B&C 10NW64 producentreference.** Publiceret 26 L, Fb 59 Hz, Qb 7, port 69 cm² × 14,8 cm, F3=58,4 Hz, F10=47,3 Hz. Vores model og uafhængig Python-model giver F3/F6/F10 ~59,3/53,1/48,0 Hz ved 0 dB-reference og ~14,76 cm portlængde; relativ respons under ~150 Hz matcher producentens aflæste kurve inden for omtrent ±0,3 dB efter niveauforskydning. **F3-referencen og B&C's coil-model er ikke dokumenteret af B&C.** Bevar denne verificerede *sammenligning* og tilføj en versioneret fixture/test før story kan lukkes som automatiseret regression.
- [ ] **SEALED-01/02 — TRIAGE.** Efterse eksisterende Fc/Qtc/F3-visning og afklar om invers volumen-/alignment-søgning er ønsket som del af goal-seek; undgå dobbelt scope.
- [ ] **DRIVER-EBP-01 — TODO.** Afled `EBP = Fs/Qes` i driver-selector som forklarende heuristik, ikke hårdt enclosure-kriterium.

## 4. Driverimport, målinger og porter

- [ ] **DRIVER-DATS-01 — DEFERRED. DATS V3 driver- og måleimport.** Importér først **reelle** DATS V3 `.zma`/`.txt` eksportprøver: kompleks impedans (frekvens, |Z|, fase), samt T/S- og Wright-`Kr/Xr/Ki/Xi`-parametre **når de faktisk indgår i fil/rapport**. DATS V3 dokumenterer Wright-parametre og `.zma`/`.txt` eksport, men ikke at alle felter findes i alle filer. Fri-luft T/S-måling og ekstra Vas/Mms-måling med added-mass/testkasse er forskellige trin. Bevar råt input/kurve, enheder, målebetingelser, enhed/software, original proveniens og import-preview; håndtér fraværende/inkonsistente felter uden tavs overskrivning. Definér identity, reimport, lagring og migration. `.tzz` er ikke første scope.
  - **Wright-gate:** Konvertér kun importerede koefficienter efter dokumenteret Dayton-vs-Klippel og `ω`-vs-`f`-konvention; reproducer målt |Z| og fase før brug. Fitting af Wright fra ZMA er en **separat** fremtidig opgave. Kilder: [Dayton DATS V3](https://daytonaudio.com/dats), [DATS V3 Quick Start](https://www.daytonaudio.com/images/resources/dats%20v3%20quick%20start.pdf), Claudes [tillæg](https://github.com/nikolajbrinch/enclosurefx/blob/review/physics-math-findings-20261128/docs/reviews/2026-11-29-tillaeg-induktansmodel.md).
- [ ] **CAT-01/02/03/06/07/08/09 — TRIAGE/TODO.** Dokumentér og verificér bundled WinISD/VituixCAD/Matt-import og drift (deterministisk katalog, sidecars, ejerskab `SYSTEM`/`USER` versus data-proveniens, manglende fysiske mekaniske felter, og gennemsigtig lossless import/roundtrip). Bevar måleoprindelse og identitet. Læs de individuelle acceptkriterier i arkivet før scopebeslutning.
- [ ] **CAT-05 — VERIFY.** Er der en brugbar, sikker sletning af `USER`-drivere i Driver Selector? UI-binding og referencer skal verificeres, ikke blot `DriverService.delete`.
- [ ] **CAT-10 / UI-QTY-01/02 — TODO.** Brug konsistente quantity-aware felter i T/S-editor, locale/formattering, validering og per-felt decimalvisning uden datatab.
- [ ] **UI-QB-01 — VERIFY.** `QbFormattingTest` tester at den symbolske Qb kan vises numerisk; review observerede stadig uhensigtsmæssigt mange decimaler i `LossesPaneController`. Kontrollér reel UI-visning og rund **kun præsentationen**, ikke det domænemæssige `Value`.
- [ ] **PHYS-PORT-01 / PORT-04/05/06 — RESEARCH.** Brug validerede end-corrections og tydelig fysisk vs effektiv portlængde. `flareRadius` og `wallCount` er ifølge review gemt, men styrer ikke selv den fysiske koefficient; afklar geometrisk model kontra metadata. Dokumentér grænser for cirkulær, rektangulær/slot og vægtilstødende geometri.
- [ ] **PORT-01/02/03/07/08 — TRIAGE/DEFERRED.** Udbyg portgeometri/cross-section kun hvor nuværende implementering mangler funktionalitet; flere porte og andre tværsnit er særskilt scope.
- [ ] **MEAS-01 / EPIC-07 — TODO/RESEARCH.** Import REW, overlays af REW/DATS-kurver, målesæt, sammenligning af målt Fb og beregnet tuning, model/port-verifikation og evt. portlængdejusteringer. Målt SPL er ikke en direkte måling af membranudsving.
- [ ] **VERIFY-01/02/03/04/05/06/07 — VERIFY/RESEARCH.** Fortsæt uafhængige matematiske referencer, Small/Benson tabsmekanismer, syntetiske WinISD/VituixCAD-fixtures og tolerancepolitik. Tidligere fejlrettelser er afsluttet; disse skal omsættes til *konkrete manglende* regressionstests frem for brede nyimplementeringer.

## 5. UI, workspace og ydelse

- [ ] **VIEW-MENU-01** — native Enter/Exit Full Screen i View og platformkorrekte genveje.
- [ ] **VIEW-PANELS-01** — vis/skjul Design List og Inspector som non-dirtying præsentation.
- [ ] **ABOUT-DIALOG-01** — separat About-dialog/artwork, ikke kun pakket appikon.
- [ ] **UI-I18N-02 / SET-01–05** — uafhængigt valg af UI-sprog og regional formattering, globale units, settings og quantity-kontrol. **TRIAGE:** en del indstillings- og præcisionsfunktionalitet findes allerede; verificér delscope før udvikling.
- [ ] **CACHE-01/02/03** — undgå fuld fysikgenberegning ved valg/grafvisning; cache immutable results efter design-ID og beregningsindhold, håndtér asynchronous generations/cancellation korrekt. Profilér før delresultatcache.
- [ ] **WORK-03 / WORK-01/02** — test saved workspace, MRU, vindue, dirty-state, migration og gamle fixtures. Allerede godkendt Undo/Save As genåbnes ikke.
- [ ] **PERSIST-01/02 / START-01–07** — afklar driver-service/DB-livscyklus, transactional import, schema-versioner, første-run, bundled opgraderinger og recovery. **TRIAGE:** undersøg aktuelle persistence-moduler først.
- [ ] **UI-FONT-01–04 / UX-03** — platformfonte, scaling, HiDPI og tema-/layoutregressioner. JavaFX Metal high-resolution/display-problemet og `-Dprism.maxTextureSize=16384` skal vurderes separat fra en app-CSS-defekt.
- [ ] **UI-UNDO-02 / MODEL-TRANS-02 / UI-KEY-02 / UX-02** — eventuelle nye editor-kommandoer, videre input-koblinger, tastaturergonomi og responsiveness; tidligere accepteret Undo/Redo skal ikke redesignes uden en konkret defekt.

## 6. Fremtidige modeller, signal og optimering

- [ ] **EPIC-01 function-composition / equation DSL — RESEARCH.** Modellens konfiguration vælger sammensatte beregningsfunktioner, ikke hver funktion selv. Eventuelle ANTLR-udtryk skal versioneres/valideres. Undgå at omskrive fungerende Java-beregninger uden en konkret fordel.
- [ ] **HPF-01 / EXCUR-01** — worst-case excursion og constraint-baseret højpasvalg med dokumenteret RMS-voltage og sikkerhedsmargin; ikke simpel Fb-cutoff-regel.
- [ ] **PHASE-01 / BR-01** — kompleks phase response samt separate cone/port-bidrag og korrekt kompleks sum. Forveksl ikke fase/gruppeforsinkelse med en feature, der allerede er implementeret.
- [ ] **PASSIVE-01 / LIMIT-01 / ELEC-03–05** — passiv HF-beskyttelse, limiter, referencegrænser for termisk rating, spænding/strøm, PSU og flerkanalsbelastning; modelantagelser tydeligt markeret.
- [ ] **GOAL-01–04 / GOAL-11/12** — objektiv-/constraint-model, deterministisk goal-seek, design-space search, præcisionsstrategi, cirkulær portrealisation og oprettelse af designs fra benchmark-resultater.
- [ ] **CONC-01–03 / NUM-07–10** — systematisk beregningsorkestrering, cancellation, parallelisme, benchmarks, aktuel Double/BigDecimal-paritet, JaCoCo og testede optimeringer. **Slettet Decimal128 er ikke del af dette scope.**
- [ ] **Yderligere enclosure-modeller — DEFERRED.** Passive radiators, transmission lines, horns, unsealed og fysisk kabinet/baffle/radiation/diffraktion, som særskilte modeller frem for tavse rettelser til dagens lumped system.
- [ ] **PKG-05/07 / BUILD-02** — verificér installerede data paths, ikonografi og eventuelt konsekvent JPMS/module-path tests. Ikonarkitektur og MSI/DMG er delvist implementeret; resterende scope skal først verificeres.

## 7. Backlog-arbejdsregler

- Bevar **story-ID** og henvisninger til detaljer i [arkivet](docs/archive/backlog-2026-11-29-pre-cleanup.md); split kun punkter ved et tydeligt selvstændigt acceptkriterium. En historisk idé er ikke en godkendt story.
- Markér ikke noget **DONE** alene fordi en klasse eksisterer eller en test er skrevet. Skeln implementation, brugeraccept, automatiske tests og producent-/målevalidering.
- Hold **data/proveniens**, **modelantagelser**, **numerisk implementering**, **analysemetrikker** og **UI-visning** adskilt. Undgå at “få kurven til at passe” ved skjult ændring af T/S-parametre.
- Brug **kun på forhånd aftalt branch og udtrykkelig tilladelse** til nye ændringer. Ingen direkte ændringer på `develop`/`main`, ingen merges.

