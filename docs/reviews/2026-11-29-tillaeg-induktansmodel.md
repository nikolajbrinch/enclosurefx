# Tillæg: svingspolens induktansmodel (R7)

- **Dato:** 2026-11-29
- **Hører til:** [`2026-11-28-physics-and-math-review.md`](2026-11-28-physics-and-math-review.md), opgave R7
- **Kodegrundlag:** `develop` @ `ae2475d`
- **Status:** Analyse og plan. Ingen kode er ændret. Omfanget besluttes af Nikolaj.

## 1. Spørgsmål

Kan en semi-induktiv model af svingspolen (LR-2 eller Wright) forklare, hvorfor EnclosureFX' response for B&C 10NW64 stiger 0,7–1,2 dB mere i 200–400 Hz end B&C's databladskurve? Og er sådan en model værd at implementere?

## 2. Test mod B&C's databladskurve

Opsætning: B&C 10NW64 (8 Ω) med producentens parametre (Fs 59 Hz, Re 5,2 Ω, Qes 0,27, Qms 4,3, Mms 47 g, Bl 18,3 T·m, Sd 320 cm², Le 0,65 mH ved 1 kHz) i B&C's anbefalede kasse (26 L, Fb 59 Hz, Ql 7), 2,83 V.

Fremgangsmåde:
- Responsen blev beregnet med det samme netværk som EnclosureFX.
- Kun induktansmodellen blev varieret.
- Semi-induktive modeller blev kalibreret til samme reaktans ved 1 kHz som Le = 0,65 mH (4,08 Ω), fordi B&C kun opgiver Le ved 1 kHz.
- Resultatet blev sammenlignet med B&C's kurve, aflæst i 18 punkter fra 37 til 400 Hz (ca. ±0,3 dB), efter en median-niveaujustering.

| Induktansmodel | RMS-afvigelse | Maks. | Ved 200 Hz | Ved 400 Hz |
|---|---|---|---|---|
| Simpel Le 0,65 mH (EnclosureFX i dag) | 0,50 dB | 1,20 dB | −0,68 dB | −1,20 dB |
| **Ingen induktans (Le = 0)** | **0,17 dB** | **0,34 dB** | −0,12 dB | −0,34 dB |
| Wright, Er 0,85, Ex 0,75, R/X(1 kHz) 0,45 | 0,33 dB | 0,70 dB | −0,66 dB | −0,13 dB |
| Wright, Er 0,80, Ex 0,70, R/X(1 kHz) 0,90 | 0,32 dB | 0,94 dB | −0,41 dB | +0,94 dB |
| LR-2, Le1 0,36 mH, L2 1,0 mH, R2 4,0 Ω | 0,45 dB | 1,03 dB | −1,00 dB | +0,19 dB |
| LR-2, Le1 0,54 mH, L2 2,0 mH, R2 3,0 Ω | 0,50 dB | 1,50 dB | −0,65 dB | +1,50 dB |

(Wright- og LR-2-parametrene er typiske, gættede værdier. B&C opgiver dem ikke.)

### Konklusion

- B&C's kurve passer bedst helt uden induktans. Afvigelsen er da på niveau med aflæsningsnøjagtigheden.
- Det tyder kraftigt på, at **B&C's databladskurve er simuleret uden Le**. Det er ikke bevist, men det er den mest sandsynlige forklaring.
- Afvigelsen skyldes altså en forenkling hos B&C og ikke en manglende model i EnclosureFX.
- **Databladskurver kan ikke bruges til at validere en induktansmodel.** Det kræver en målt impedanskurve.

Under 150 Hz flyttede ingen af modellerne responsen mere end ca. 0,3 dB. Induktansmodellen har derfor næsten ingen betydning for kasse-tuning og subwoofere.

## 3. Er det værd at implementere?

Ja, som en valgfri udvidelse:
- **Rigtige svingspoler er semi-induktive.** På grund af hvirvelstrømme falder den effektive induktans med frekvensen, og der kommer en frekvensafhængig resistiv del oven i. En simpel Le passer kun ved den frekvens, den er målt ved (typisk 1 kHz).
- **Det påvirker impedans, SPL og udsving fra et par hundrede Hz og op.** Det betyder noget for mid-bas og delefilterarbejde, men lidt for subwoofere.
- **Begrænsningen er data, ikke kode.** De fleste datablade opgiver kun Le ved 1 kHz. Uden parametre skal brugeren blive på den simple model.

### Hvor kommer parametrene fra?

| Kilde | Model | Bemærkning |
|---|---|---|
| **DATS V3** (Dayton Audio) | Wright: `Kr, Xr, Ki, Xi` | Dayton angiver, at DATS V3 måler "advanced Wright Model parameters (Kr, Xr, Ki, Xi)". Den måler også de almindelige T/S-parametre. Vas og Mms kræver ekstra masse eller en testkasse. Impedans og fase kan eksporteres (`.zma`/`.txt`, i hvert fald i Daytons WT3-software) |
| Klippel LPM-rapporter (fx Kicker) | Wright: `Krm, Erm, Kxm, Exm` | Fittede, internt konsistente sæt |
| Målt impedans (`.zma`) | LR-2 eller Wright | Kan fittes direkte til kurven. Det er den mest robuste vej, fordi definitionen så er vores egen |

**Advarsel om Wright-konventioner:** Navne og variabler varierer: `Kr/Xr/Ki/Xi` (Dayton) mod `Krm/Erm/Kxm/Exm` (Klippel). Der er også forskel på, om ω eller f indgår, og i hvilke enheder. En bruger på diyAudio fik dårlig overensstemmelse, da han regnede med de Wright-parametre, Dayton publicerer i deres ZMA-filer, mod den impedans, der stod i de samme filer. Med Leachs model og egne fittede værdier passede det. **Importerede Wright-parametre skal derfor altid tjekkes mod den målte ZMA, før de bruges.** Konventionen skal ligge fast og dokumenteres i koden.

## 4. Implementeringsplan

Fysikken ligger ét sted. Både sealed (`SealedDriverSmallSignalCalculator`) og vented (`VentedDriverSmallSignalCalculator`) sender Le ind i `DriverElectromechanicalCalculator`, hvor

```
Ze = Re + jωLe + Bl²/Zm
```

Det bliver til

```
Ze = Re + Z_L(ω) + Bl²/Zm
```

| Del | Omfang | Indhold |
|---|---|---|
| Fysik | Lille | `VoiceCoilInductance` (sealed interface) med `impedance(ω)`: `Simple(Le)` = jωLe, `Lr2(Le, L2, R2)` = jωLe + (jωL2·R2)/(R2 + jωL2), og `Wright(Kr, Er, Kx, Ex)` = Kr·ω^Er + j·Kx·ω^Ex med en dokumenteret konvention |
| Serie- og parallelkobling | Lille | `EffectiveDriverResolver` skalerer i dag Le med n (serie) og 1/n (parallel). Det samme gælder for alle impedans-størrelser (Le, L2, R2, Kr, Kx). Eksponenterne Er og Ex skaleres ikke |
| Domæne og persistens | Mellem | Driverens induktansmodel i domænet og projektfilen. Eksisterende filer indlæses som `Simple(Le)` |
| Import | Mellem | Wright fra DATS og Klippel-tekst, med konvertering af konvention. Senere eventuelt fitting fra `.zma` |
| UI | Mellem | Valg af model i driver-editoren og felter for parametrene, vist progressivt (avanceret) |

**Uændret adfærd:** `Simple(Le)` skal give bit-identiske resultater i forhold til i dag i alle eksisterende tests. Qes, η0 og sensitivity bruger Re og påvirkes ikke.

## 5. Verifikationsplan

1. **Regression:** Alle eksisterende tests består uændret med `Simple(Le)`.
2. **Analytisk:**
   - Ved Le = 0 og R2 → ∞ eller Kr = Kx = 0 skal modellerne give præcis Re + Bl²/Zm.
   - LR-2 med R2 → ∞ skal give en simpel induktans Le + L2.
3. **Måling (facit):** En driver målt med DATS V3:
   - Impedans i fri luft eksporteres som `.zma`, sammen med T/S- og Wright-parametrene.
   - EnclosureFX' impedans med en meget stor lukket kasse, som svarer til fri luft, sammenlignes med ZMA'en.
   - **Acceptkriterium (forslag):** |Z| inden for ±3 % og fase inden for ±3° fra 0,5·fs til 5 kHz med den bedste model. Afvigelsen for `Simple(Le)` dokumenteres som baseline.
4. **Konsistens:** Wright-parametre fra DATS mod en Wright-model fittet direkte til samme ZMA. Afviger de, er konventionen forkert fortolket.

## 6. Beslutninger til Nikolaj

- Skal R7 implementeres nu eller efter R6 (valg af F3-reference)? **Anbefaling: efter R6.**
- Hvilke modeller skal med? **Anbefaling: Simple og Wright**, fordi Wright er det, DATS V3 og Klippel leverer. LR-2 kan komme med senere sammen med ZMA-fitting.
- Hvilken driver skal være referencemåling?

## Kilder

- B&C 10NW64: <https://bcspeakers.com/en/products/lf-driver/10/8/10NW64>
- DATS V3, Wright-parametre: <https://daytonaudio.com/dats>
- Daytons WT3-software, eksport af `.txt`/`.zma`: manual via <https://archive.org/download/manualsonline-id-6cee68ee-5485-4e5c-9443-39b789c01998/6cee68ee-5485-4e5c-9443-39b789c01998.pdf>
- Wright- og Leach-modeller mod Daytons publicerede parametre: <https://www.diyaudio.com/community/posts/7438808>
- J. R. Wright, *An Empirical Model for Loudspeaker Motor Impedance*, JAES 1990. W. M. Leach, *Loudspeaker Voice-Coil Inductance Losses: Circuit Models, Parameter Estimation, and Effect on Frequency Response*, JAES 2002.
