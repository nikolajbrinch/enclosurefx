# EnclosureFX

> Onboarding-kontekst for Codex.
>
> Dette dokument opsummerer de beslutninger og den retning, der er etableret for **EnclosureFX** i projektets samtaler. Nyere beslutninger er prioriteret over ældre, når retningen har ændret sig. Hardwaredetaljer fra Ghettoblaster er kun medtaget, hvor de forklarer et krav til EnclosureFX.
>
> **Usikkerhedskonvention:** `TODO` eller `Uafklaret` betyder, at projektmaterialet ikke fastlægger en endelig beslutning.

## Formål og vision

EnclosureFX er en desktop-applikation til design og simulering af højttalere, skrevet i Java/JavaFX. Den voksede ud af Ghettoblaster-projektets behov for at kunne undersøge drivere, kabinetter, porte, filtre og signalniveauer uden at være bundet til ét eksisterende værktøj.

Målet er funktionelt at ligge i området mellem **WinISD** og dele af **VituixCAD**, men med en arkitektur hvor akustiske modeller og beregninger er eksplicitte domæneobjekter og kan udvides. Fokus er især kabinetdesign og de beregninger, der følger af driver + kabinet + port + signal + filtre.

Et vigtigt langsigtet mål er, at beregningsmotoren ikke skal træffe designbeslutninger. **Modellens konfiguration afgør, hvilke matematiske led der indgår; beregningsmotoren evaluerer dem.** Dette er vigtigt, fordi forskellige programmer kan bruge forskellige modeller eller varianter af samme beregning.

Den seneste arkitektoniske retning går endnu længere: matematiske funktioner bør kunne beskrives deklarativt, potentielt som expressions lagret i et repository/settings, parses med ANTLR og omsættes til den samme generelle metode-/funktionskæde som de indbyggede beregninger. Det skal gøre det muligt senere at understøtte flere enclosure-typer og alternative modeller uden at hardcode hele beregningsgrafen i Java.

## Funktionalitet

Funktionalitet, der allerede er implementeret eller konkret planlagt:

- Oprette og redigere et højttalerdesign/workspace.
- Vælge en driver fra en driverdatabase.
- Redigere/arbejde med Thiele/Small-parametre.
- Understøtte manglende og supplied parameterværdier eksplicit.
- Konfigurere én eller flere identiske drivere som single/series/parallel.
- Modellere mindst sealed og vented kabinetter.
- For vented: tuning, portgeometri, porttermineringer og losses.
- Signaldefinition.
- Filterliste med enable/disable og redigering.
- Beregne frekvensrespons/transfer response.
- Beregne group delay.
- Beregne small-signal/SPL.
- Beregne port velocity.
- Seneste fokus: lade aktive filtre/delefiltre indgå i selve beregningskæden.
- Driverimport, bl.a. fra VituixCAD-driverdata.
- Gemme og åbne workspaces.
- Flere workspaces via flere vinduer; ét workspace pr. vindue.
- Kopiere designs mellem workspaces er ønsket.
- Goal seeking / optimering er planlagt, ikke færdig.

Langsigtede funktioner omfatter bl.a. “Find suitable driver”, flere enclosure-modeller, alternative beregningsmodeller og mere generisk optimering.

## Domænemodel og akustiske begreber

### Overordnet model

Den etablerede sondring er:

```text
Workspace
  └── LoudspeakerDesign
        ├── Loudspeaker
        │     ├── Enclosure
        │     └── DriverSelection / DriverConfiguration
        ├── Filters
        └── Signal
```

`Loudspeaker` er den **fysiske højttaler-aggregate**. `LoudspeakerDesign` er design-/simulationskonteksten omkring den og indeholder ting som filtre og signal.

Tidligere modeller, hvor driverkonfigurationen lå mere direkte i `Loudspeaker`, er blevet videreudviklet. Den nyere retning er, at en driver kan være fraværende:

```java
Optional<DriverSelection>
```

og at den konkrete effektive driver først resolves, når en driver faktisk er valgt.

### Driver

Der har været følgende centrale typer:

```java
public interface Driver {
    String manufacturer();
    String model();
    NominalImpedance nominalImpedance();
    ThieleSmallParameters parameters();
    DriverLimits limits();
}
```

og en konkret immutable record:

```java
public record LoudspeakerDriver(
    String manufacturer,
    String model,
    NominalImpedance nominalImpedance,
    ThieleSmallParameters parameters,
    DriverLimits limits
) implements Driver {}
```

`ThieleSmallParameters` omfatter bl.a.:

- `Fs`
- `Qes`
- `Qms`
- `Qts`
- `Vas`
- `Re`
- `Le`
- `Sd`
- `Mms`
- `Cms`
- `Bl`
- `Rms`

Der findes typed quantities/value wrappers frem for rå doubles som domæne-API.

`ParameterValue` repræsenterer bl.a. forskellen mellem en parameter, der mangler, og en parameter, der er supplied. `ParameterValue.map(...)` skal bevare denne semantik.

### DriverConfiguration og EffectiveDriver

Driverkonfiguration understøtter single, series og parallel. Der har både været diskuteret en rekursiv model og en simplere count-baseret model; den nyere kodekontekst bruger single/series/parallel og en resolver til en `EffectiveDriver`.

For `n` identiske drivere er den senest diskuterede effektive model:

- `Vas × n`
- `Sd × n`
- `Mms × n`
- `Rms × n`
- `Cms ÷ n`
- `Fs`, `Qes`, `Qms`, `Qts`: uændrede
- `Xmax`: uændret
- continuous/peak power: `× n`

Elektrisk:

- serie: `Re × n`, `Le × n`, `Bl × n`
- parallel: `Re ÷ n`, `Le ÷ n`, `Bl` uændret

`count >= 1` skal valideres.

`EffectiveDriverResolver` bør være grænsen mellem den brugerdefinerede konfiguration og de fysiske beregninger. Calculators bør så vidt muligt modtage den resolved/effective driver i stedet for selv at forstå serie/parallel-topologi.

### Enclosure

Mindst følgende enclosure-kategorier er etableret:

- `Sealed`
- `Vented`

Sealed har losses såsom `Qa`, `Qi`, `Qp`.

Vented har mindst:

- `fb`
- `Port`
- losses

Portmodellen har geometri og terminering.

Kendte termineringer:

**Inlet**
- Free
- Flush
- Flared
- UserDefined
- WallAdjacent

**Outlet**
- Free
- Flush
- Flared
- UserDefined

Portgeometri er mindst:

- rectangular
- circular

### Fremtidige enclosure-typer

Følgende er eksplicit nævnt som manglende/fremtidige:

- transmission line
- horn

Det er en vigtig motivation for den nyere generiske beregningsarkitektur: enclosure-typerne ligner strukturelt hinanden, men deres matematiske funktioner er forskellige.

## Beregninger og formler

### Grundprincip

Beregninger skal være **rene beregninger**, ikke beslutningstagere. Domænemodellen/configuration bestemmer, hvilken model der skal anvendes.

Den ønskede retning er derfor:

```text
model/configuration
    ↓
resolve applicable calculation/functions
    ↓
compose calculation chain
    ↓
evaluate sweep
```

Forskellige modeller skal kunne injiceres, så fx WinISD-lignende og VituixCAD-lignende filter-/kabinetmodeller ikke behøver at være samme implementation.

### Sealed

Der har været anvendt klassiske sealed-relationer:

```text
α   = Vas / Vb
Qtc = Qts * sqrt(1 + α)
Fc  = Fs  * sqrt(1 + α)
```

Sealed-beregninger har været placeret i/omkring `org.enclosurefx.physics.calculations.sealed`.

Der findes/har eksisteret en `SealedLoudspeakerCalculator`, og beregningerne er blevet testet mod kendte referenceværdier.

### Vented

Vented transfer function, group delay, small-signal/SPL og port velocity er implementeret eller under aktiv udvikling.

Den konkrete formelsamling bør verificeres mod den aktuelle kode, før dette dokument bruges som matematisk specifikation. **TODO: dokumentér de aktuelle vented equations direkte fra source**, inklusive losses og port-end-corrections.

### Sweep

Der bruges et frekvenssweep i området omtrent:

```text
5 Hz – 20 kHz
24 points/octave
```

Der har været ønske om senere at introducere en egentlig `Sweep` record og sende den gennem beregningerne i stedet for at sprede sweep-parametre. Det var bevidst udsat.

### SPL / signal

SPL har været beregnet med 2.83 V-reference i relevante visninger/beregninger.

Signal er en selvstændig del af `LoudspeakerDesign`, så beregninger som excursion og port velocity kan afhænge af faktisk input frem for kun normaliseret transfer response.

### Filtre

Den nyeste konkrete retning er, at filtre modelleres som **komplekse transferfunktioner**.

For enabled filtre:

```text
H_filter(f) = ∏ H_i(f)
```

Filterkæden placeres før driver/enclosure-responsen.

Den samlede response kan konceptuelt skrives:

```text
H_total(f) = H_filter(f) × H_enclosure(f)
```

Konsekvenser:

- magnitude påvirker SPL
- magnitude påvirker excursion
- magnitude påvirker port velocity
- fase skal bevares, så group delay fortsat kan beregnes korrekt
- rå højttalerimpedans ændres ikke af et aktivt signalfilter

Passive R/L/C-netværk er **ikke** det samme som denne aktive filtermodel og bør senere være en separat model.

### Generisk matematisk pipeline

Seneste arkitekturidé er at flytte endnu mere af fysikken fra idiomatisk, hardcoded Java over i en generisk funktions-/expression-model.

Tanken er omtrent:

```text
mathematical expression strings
        ↓
ANTLR parser
        ↓
method/function calls / closures
        ↓
composable calculation chain
```

Expressions kan potentielt ligge i et repository eller settings og dermed være redigerbare.

Det skal ikke forstås som, at hele domænemodellen skal være strings. Domænemodellen beskriver fortsat højttaleren; expressions beskriver matematikken, som den konfiguration vælger.

**Uafklaret:** konkret DSL-grammatik, type-system, expression storage-format, versionering, sikkerhed/validering og hvor meget der skal være brugerredigerbart.

## Arkitektur

### Lagdeling

Den gennemgående retning er separation mellem:

```text
domain
physics / calculations
application/actions
persistence
ui
```

Domænet skal ikke afhænge af JavaFX.

Physics skal ikke indeholde UI- eller persistence-logik.

Persistence-adapters skal afhænge af persistence-kontrakter/repositories, ikke af UI/application-detaljer.

UI ændrer ikke mutable domæneobjekter direkte. Domænet er i høj grad immutable records/value objects.

### Immutable update-flow

UI-flowet er tænkt som:

```text
JavaFX control change
    ↓
controller / action
    ↓
immutable domain update
    ↓
replace current LoudspeakerDesign
    ↓
refresh/recalculate
```

Det er baggrunden for `DesignActions` og for at controllers ikke selv skal eje forretningslogikken.

### Calculation composition

Nyere retning:

```text
LoudspeakerDesign
    ↓
configuration determines applicable model
    ↓
effective driver resolution
    ↓
calculation/function chain
    ↓
frequency sweep
    ↓
series for graph/output
```

Dette skal gøre calculations generelle og enclosure-/filtervariationer injicerbare.

## Java / JavaFX-struktur

Projektet har bevæget sig mod nyere Java/JavaFX; samtalerne nævner Java 25/26 og JavaFX 25→26. Ældre arkitekturnoter nævner Java 21. **Aktuel target-version bør verificeres i build-filen.**

### Kendte klasser/records/interfaces

Domæne:

- `Driver`
- `LoudspeakerDriver`
- `ThieleSmallParameters`
- `DriverLimits`
- `NominalImpedance`
- `ParameterValue`
- `Loudspeaker`
- `LoudspeakerDesign`
- `DriverConfiguration`
- `EffectiveDriver`
- `EffectiveDriverResolver`
- enclosure-typer
- `Port`
- port geometry/termination-typer
- `Filter`
- `Signal`

UI:

- `DesignInspectorController`
- `GeneralPaneController`
- `DriverPaneController`
- `EnclosurePaneController`
- `PortPaneController`
- `LossesPaneController`
- `SignalPaneController`
- `FilterPaneController`
- `DriverConfigurationDialog`
- `FilterListCell`
- `FilterListCellContent`
- `DesignActions`

Eksempel på den aktuelle inspector-struktur:

```java
@FXML private GeneralPaneController generalPaneController;
@FXML private DriverPaneController driverPaneController;
@FXML private EnclosurePaneController enclosurePaneController;
@FXML private PortPaneController portPaneController;
@FXML private LossesPaneController lossesPaneController;
@FXML private SignalPaneController signalPaneController;
@FXML private FilterPaneController filterPaneController;
@FXML private VBox inspector;

private LoudspeakerDesign design;
private DesignActions designActions;
private boolean refreshing;
```

`refreshing` bruges til at forhindre, at programmatisk opdatering af controls under refresh bliver fortolket som brugerinput.

Der har eksisteret/eksisterer en `updateDesign`-mekanisme, men nyere kode viste, at den muligvis ikke længere blev kaldt. Se **Kendte problemer**.

### JavaFX control-strategi

I modsætning til klassisk Swing er retningen ikke at subclass'e alle standardcontrols for at få domænefunktionalitet ind i dem. Brug i stedet:

- FXML composition
- controllers
- cell factories/custom cell content
- formattere/adapters
- actions
- reusable custom controls kun hvor det faktisk giver en UI-komponent

`FilterListCellContent` bør være “dum”; dependencies som formatter/evaluator wires højere oppe, fx gennem `FilterListCell`.

## UI og UX

### Hovedlayout

Der har været iterationer i layoutet.

En ældre struktur havde `MainView` som `BorderPane` med inspector/Accordion og `GraphArea`.

Den nyere ønskede overordnede desktopstruktur er:

- venstre: workspace/design-liste
- center: grafer
- højre: context-sensitive inspector

Der er også diskuteret en hybrid inspector med Properties/Optimization og ikke-eksklusive accordion-sektioner.

Ét workspace hører til ét vindue. Flere workspaces betyder flere vinduer.

### Inspector

Inspector er opdelt i pane-controllers:

- General
- Driver
- Enclosure
- Port
- Losses
- Signal
- Filters

Felter, der ikke giver mening for den valgte enclosure-type, bør ikke vises. Et konkret eksempel er, at **port dimensions ikke skal vises i sealed mode**.

### Editing

Designværdier skal være redigerbare direkte i inspector.

Der har været et vigtigt UX-krav om, at man skal kunne skrive i tomme felter og først committe ændringen ved relevant commit-event, fx:

- når feltet forlades
- når panelet forlades
- før Save

UI-refresh må ikke blive opfattet som user edit.

Driver Inspector bør kunne vise/redigere T/S-parametre med live validation/recalculation. Der har også været ønske om markering af original vs. modificeret værdi.

### Units

Domænet gemmer quantities i SI-enheder, men UI'et skal ikke være låst til SI-display.

Eksempel: en højttalerdiameter kan være naturlig at vise/indtaste i inches, selv om resten af dimensionerne vises i mm.

Derfor skal UI-formattering/indtastning håndtere:

```text
physical quantity
stored SI value
display/input unit
```

uden at persistence behøver gemme en separat fysisk værdi for hver display-unit.

**Uafklaret:** hvor brugerens foretrukne unit pr. felt/quantity skal persisteres. Det er ikke tilstrækkeligt kun at persistere SI-værdien, hvis UI skal huske fx inches.

`FilterDescription` blev diskuteret som non-static/injected og kan bruge `ValueEvaluator` eller på længere sigt en generel `QuantityFormatter`.

## Grafer og visualisering

Graferne er centrale og skal ligne tekniske højttalerværktøjer mere end almindelige business charts.

Kendte krav/observationer:

- frekvensakse skal kunne være logaritmisk
- JavaFX charting kan godt bruges til log graphs, hvis akseskaleringen håndteres korrekt
- kurver/series havde visuelt for tykke streger og bør styles tyndere
- legend nederst skal kunne slås fra
- flere beregnede series skal kunne vises i samme graph area
- graph data bør være output fra calculations, ikke indeholde fysik i UI-laget

Der er tidligere diskuteret graph libraries, men ingen definitiv ekstern graph library-beslutning fremgår som nødvendig. **Uafklaret:** om standard JavaFX charts forbliver endelig løsning.

Et sweep-objekt bør på sigt gøre graph resolution/range til eksplicit konfiguration.

## Dataformater og persistence

### Workspace-format

Workspace er blevet serialiseret som JSON med format/version `1`.

Persistence DTO/document-laget er separat fra domænet.

Et konkret problem har været Jackson polymorf deserialisering af abstrakte/sealed dokumenttyper. Fx kræver `PortGeometryDocument` subtypeinformation for rectangular/circular, og termination-hierarkierne tilsvarende type-discriminator.

Kendte serialization-hierarkier:

```text
PortGeometryDocument
  ├── Rectangular...
  └── Circular...

PortTerminationDocument
  ├── inlet variants
  └── outlet variants
```

Inlet tillader også `WallAdjacent`, outlet gør ikke.

### Driverdatabase

Projektet startede med/brugte Nitrite DB 5.1.0 til driverdata.

Senere blev retningen ændret til **H2**. Begrundelsen var bl.a., at H2 er en rigtig embedded database med JDBC som naturlig Java-grænse og persistent lokal storage.

Den nyere beslutning er derfor:

> **H2 er den primære database-retning; Nitrite er historik.**

Der blev diskuteret memory-mapped storage/performance, men dette er ikke dokumenteret som et krav.

### Database bootstrap/import

Driverimport skal ikke køres ved hver startup.

Nyere retning:

```text
startup
  ↓
verifyDb()
  ├── database exists/current → continue
  └── database missing/outdated → create/import/delegate
```

Database-/bundle-version bør **ikke** nødvendigvis ligge inde i databasen; den kan ligge i settings, så versionen kan læses før databasen åbnes.

Selve bundle-importen bør være en del af databaseoprettelse/upgrade, ikke almindelig startup.

### VituixCAD import

Projektet har arbejdet med `VituixCAD_Drivers.txt` som driverkilde.

Importen skal mappe til EnclosureFX' eget `Driver`/`LoudspeakerDriver`-domæne og typed T/S-parametre.

Importen skal testes både for parsing og for korrekt mapping af quantities/parametre.

## Eksterne biblioteker

Kendte eller diskuterede dependencies:

- **JavaFX** — UI.
- **Jackson** — workspace/document JSON serialization/deserialization.
- **H2** — nyere beslutning for embedded driverdatabase.
- **Nitrite 5.1.0** — tidligere databasevalg; betragtes nu som historik/migration.
- **ANTLR** — planlagt til parsing af en fremtidig matematisk expression/DSL-model.
- **Maven** — nævnt i tidligere arkitekturkontekst som buildstruktur.

Der findes desuden egne numeriske abstractions omkring decimaler/evaluering.

### Numeric representation

Domæne/math har arbejdet med decimal-baserede værdier og `MathContext`.

Der har været diskussion om `MathContext` precision omkring 20 og om en Decimal128-lignende variant kunne være 20, 30 eller 34 digits.

Projektet har også diskuteret `FastDecimal`/evaluator-abstraktion og mulighed for at bruge double, hvor plot-performance gør det relevant.

Den principielle retning er vigtigere end et bestemt precision-tal:

- domæneværdier skal ikke degraderes unødigt til rå `double`
- calculations skal kunne abstrahere evaluator/numeric implementation
- plotting kan tillade en mere performanceorienteret repræsentation

**Uafklaret:** endelig standardprecision og præcis grænse mellem decimal og double.

## Vigtige designbeslutninger

### 1. Immutable domain

Domænet modelleres primært med immutable records/value objects. UI'et muterer ikke objekterne direkte; en edit skaber en ny design-state via actions.

### 2. Physical speaker vs. simulation design

`Loudspeaker` er den fysiske model. `LoudspeakerDesign` tilføjer simulation/configuration som filters og signal.

Dette er en vigtig grænse og bør ikke kollapses igen.

### 3. Driver topology resolves før fysik

Single/series/parallel er en designkonfiguration. Physics bør arbejde på en resolved `EffectiveDriver`, hvor det er muligt.

### 4. Missing values er domænesemantik

Manglende T/S-parametre er ikke bare `null`. `ParameterValue` bevarer forskellen mellem missing og supplied.

### 5. SI i domænet, units i UI

Persistence/domæne skal ikke duplikeres for hver display-unit. Unit-valg er en præsentationsbekymring, selv om brugerens unit-preference muligvis skal persisteres separat.

### 6. Calculations træffer ikke designbeslutninger

Configuration vælger modellen; calculations evaluerer den.

Dette er en af de vigtigste nyere beslutninger.

### 7. Beregningsmodeller skal kunne variere

EnclosureFX skal ikke antage, at der findes én universel implementation af fx filtre eller enclosure response. Alternative modeller skal kunne injectes/composes.

### 8. Mod generiske expressions

Den nyeste retning er at kunne repræsentere matematiske led som parsebare expressions og bygge closures/funktionskæder derfra.

Dette er endnu ikke færdigimplementeret, men bør påvirke ny kode: undgå unødigt at hardcode orchestration ind i calculators.

### 9. H2 erstatter Nitrite som database-retning

Gamle noter om Nitrite skal ikke læses som den aktuelle beslutning.

### 10. Databaseimport kun ved behov

Driverbundle skal ikke parses/importeres ved hver app-start. `verifyDb()` skal afgøre, om bootstrap/migration er nødvendig.

### 11. Workspace pr. window

Et vindue ejer ét workspace; flere workspaces åbnes som flere vinduer.

### 12. Aktive filtre er transfer functions

Filtre indgår som kompleks gain/phase i signalvejen. Passive elektriske netværk er et senere, separat problem.

## Beslutninger der stadig er åbne

- `TODO`: endelig DSL/grammar for matematiske expressions.
- `TODO`: om expressions lagres i DB, settings, resources eller et særskilt repository.
- `TODO`: hvor stor en del af standardberegningerne der skal være data-driven vs. compiled Java.
- `TODO`: versionering/migration af expression definitions.
- `TODO`: endelig numeric precision / `MathContext`.
- `TODO`: præcis decimal-vs-double-strategi gennem hele calculation pipeline.
- `TODO`: endelig graph library; JavaFX charts er brugbare, men ikke nødvendigvis låst.
- `TODO`: konkret `Sweep` record/API.
- `TODO`: persistence af brugerens unit-displayvalg.
- `TODO`: præcis model/API for goal seeking og optimization.
- `TODO`: hvordan alternative beregningsmodeller vælges i UI/settings.
- `TODO`: transmission-line- og horn-domænemodel.
- `TODO`: passiv crossover/RLC-model.
- `TODO`: stable typed IDs, undo/redo og copy/paste-detaljer er diskuteret, men aktuel implementation skal verificeres.
- `TODO`: aktuel Java- og JavaFX-version skal læses fra build-konfigurationen.

## Kendte problemer

### UI commit/update-flow

Der er observeret, at `DesignInspectorController.updateDesign(...)` eller tilsvarende update-path muligvis ikke længere bliver kaldt efter refactoring.

Det skal afklares, så edits fra alle panes faktisk ender i `LoudspeakerDesign`.

### Refresh vs. user edit

Programmatisk `setValue(...)` på JavaFX controls kan trigge listeners. `refreshing`-flaget er indført for at forhindre, at refresh bliver til en ny edit.

Alle pane-listeners skal respektere dette mønster.

### Conditional pane visibility

Portfelter må ikke vises/bruges i sealed mode. Samme princip gælder andre controls, der kun er gyldige for bestemte modeltyper.

### Jackson polymorphism

Sealed/abstract persistence interfaces kræver eksplicit subtypeinformation. Port geometry og termination har allerede ramt dette problem.

### Driver DB import

Import ved hver startup er forkert og skal erstattes af database verification/bootstrap/versioning.

### Quantity/UI mismatch

Domænet gemmer SI, men UI skal kunne bevare brugerens valgte display/input-unit. Den persistence-del er ikke endeligt løst.

### Graph styling

Default series lines er for kraftige, og default legend/layout er ikke nødvendigvis passende til tekniske plots.

### Calculation architecture transition

Der findes allerede konkrete Java calculators samtidig med den nyere idé om en generisk expression pipeline. Ny kode skal undgå at skabe endnu en parallel arkitektur uden først at beslutte migrationsgrænsen.

## Idéer til senere

- Transmission-line enclosures.
- Horn enclosures.
- Flere alternative alignment-/transfermodeller.
- Goal seeking.
- “Find suitable driver”.
- Optimering med mulighed for at tilføje resultatet som nyt design eller åbne nyt workspace.
- Copy/paste af designs mellem workspaces.
- Undo/redo.
- Stable typed IDs.
- Passive crossover/RLC networks.
- Import/brug af flere eksterne driverformater.
- Brugerredigerbare mathematical model definitions.
- Mere avanceret graphing og comparison overlays.
- Gemte unit/display preferences.
- Flere simulator-kompatibilitetsmodeller, hvor det er nyttigt at kunne sammenligne fx WinISD- og VituixCAD-lignende resultater.

## Nuværende status

Den seneste kendte status er omtrent:

- JavaFX UI kører.
- Driverdatabase/import har fungeret; en driver kan vælges og design kan gemmes.
- Workspace JSON/persistence findes.
- Driver selection/configuration findes.
- `EffectiveDriver`/resolver findes eller er under integration.
- Sealed physics findes.
- Vented physics og relevante graph outputs findes i betydeligt omfang.
- Graph area findes og viser beregnede kurver.
- Inspector er opdelt i pane-controllers.
- Filter UI/list findes med enable/disable.
- Signal er modelleret.
- H2 er valgt som nyere database-retning, men migration/`verifyDb()` skal færdiggøres.
- Næste beregningsfokus er/var at få filtre/delefiltre korrekt ind i calculation pipeline.
- Arkitekturen er samtidig ved at blive generaliseret, så calculations kan sammensættes ud fra modellens konfiguration og senere muligvis expressions/ANTLR.

Den konkrete source tree er ikke vedlagt som projektfil her, så status for enkelte klasser/metoder skal verificeres mod repository før større refactorings.

## Næste oplagte skridt

1. **Færdiggør filterintegration i physics pipeline.**  
   Definér den komplekse `H_filter(f)`-kæde og brug den konsekvent i response, SPL, excursion, port velocity og group delay, uden at ændre rå impedance.

2. **Stabilisér calculation orchestration.**  
   Gør det eksplicit, at configuration vælger beregningsleddene, og at calculators/functions kun evaluerer dem. Undgå ny special-case orchestration i UI eller individuelle calculators.

3. **Definér første version af den generiske function/expression abstraction.**  
   Start lille: repræsenter eksisterende Java-metodekald som en composable function chain. Først derefter introduceres ANTLR/string expressions, så der er én runtime-model og ikke to.

4. **Få inspector commit-flow helt korrekt.**  
   Verificér `DesignInspectorController`, alle pane-listeners, `refreshing`, blur/commit og Save, så ingen edits tabes og refresh ikke skaber edits.

5. **Færdiggør H2 bootstrap.**  
   Implementér `verifyDb()`, database/bundle version i settings og import kun ved create/upgrade. Fjern startup-import som normal vej.

6. **Gør unit-formattering til en samlet UI-service.**  
   Bevar SI i domænet, men centralisér parsing/formatting og beslut hvordan display-unit preferences persisteres.

7. **Introducér `Sweep` som value object**, når calculation signatures alligevel ændres i forbindelse med filter/generic-pipeline arbejdet.

8. **Dokumentér aktuelle vented-formler fra source og lav reference-tests.**  
   Sammenlign relevante outputs med kendte referencecases fra WinISD/VituixCAD, men undgå at gøre deres konkrete implementation til domænelogik.

9. **Udvid først derefter enclosure-modellen** med transmission line/horn. Den generiske calculation architecture bør være stabil nok til, at disse bliver nye modeller/funktionskæder frem for store special cases.

---

### Kort mental model for en ny Codex-session

Når du arbejder i EnclosureFX, så tænk:

```text
immutable design model
        ↓
resolve driver + model configuration
        ↓
compose pure mathematical functions
        ↓
evaluate over a frequency sweep
        ↓
return typed calculation results
        ↓
JavaFX renders them
```

UI'et må ikke blive physics engine. Physics må ikke vælge design. Persistence må ikke blive domænemodellen. Display-units må ikke lække ind som alternative fysiske værdier.

Den langsigtede retning er en **konfigurationsdrevet, composable beregningsmotor**, hvor Java-implementerede funktioner og senere ANTLR-parsede mathematical expressions kan passe ind i samme model.
