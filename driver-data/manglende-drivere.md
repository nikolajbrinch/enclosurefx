# Manglende drivere

Midlertidig arbejdsliste over drivere, som forhandlerne fører, men som ikke er i basen. Slet filen, når listen er tom.

Sidst opdateret 2026-12-27.

## SoundImports

Læst: side 9-38 af omkring 60 på https://www.soundimports.eu/en/audio-components/woofers/

| Mærke | Mangler |
|---|---|
| Accuton | AS190-4-251 |
| Beyma | 3FR30V2, 18LEX1000Fe (se også Axiomedia) |
| Bliesma | M74B-6 |
| CSS | W5-06 |
| Dayton Audio | CE36-8, CE40P-8, DML25-4, E150MR-4 (siden åbner ikke), RC180-55, CE32A-4, CE32A-8, slaveenhederne CE70PR-4, DS115-PR, DSA115-PR, E150HE-PR, E180HE-PR og RSS460-PR |
| Dynavox | 204204, 204206, 206157, 206158, 206159, 206160 (forhandleren viser ikke værdierne for dem, der er åbnet) |
| ETON | 4-512/C8/25 RP |
| FaitalPRO | 5FE125-8F |
| GRS | 4SMP-4, 5SBM-8 (lukket mellemtone), begge uden værdier hos forhandleren, 5AS-4 (prøv docs.soundimports.eu/5AS-4.pdf), A25-10 (forhandleren viser ikke værdierne) |
| HiVi | D10.8 (forhandleren viser ikke Q-værdierne) |
| Markaudio | CHN-50P (siden hos SoundImports åbner ikke) |
| Monacor | SPM-200X/4, MSH-115, SP-310CX |
| Morel | TiCW954Ft og UW1254 (forhandleren viser ikke værdierne), MW1258, UW1054 (forhandleren mangler Fs), PowerSlim 6 Integra, PowerSlim 6 Carbon |
| Peerless | SDF-250F75PR01-06, GBS-135F25AL02-04 |
| PRV Audio | 6CX380-4 Slim |
| Radian | 6CRN38LT6 |
| Redcatt | omkring 10 modeller, 152FINDX8, CX12F140F |
| RS Speakers | W 140.38, slaveenheden Passivo 6,5x10 |
| SB Acoustics | SB12PFCR-00 (slaveenhed) |
| SB Audience | ROSSO-6C200D (se `manglende-opslag.md`) |
| Scan-Speak | 16W/4434G00, 16W/4538G05, 11M/4631G05, 18W/4545-03 (forhandleren bruger værdierne fra 18W/4545-00) |
| SEAS | M64F001 (dome), C16NX001/F, C16NX001/X, Exotic W8 X2-08, L26ROY3, RW220 (L0022-04S), RM120 (L0021-04S), FL8RCND/S |
| Sure Electronics | AA-SP15116 |
| Tang Band | T3-2190S, W3-315E, T0-2008S, T1-2121SD (forhandleren viser ikke værdierne), T1-1931S (lukket modul, databladet har kun Fs) |
| Visaton | W 100 X (dobbelt svingspole, forhandlerens tal er tvetydige), FR 8 WP og FR 131.30 (producenten oplyser ikke T/S-værdier), FR 8, FR 13 (fundet på visaton.de) |
| Volt | CX165, VM527 |
| Wavecor | FR070WA03 |

## Franske og italienske forhandlere og producenter

Fundet ved søgning 2026-12-25, men ikke lagt ind endnu:

| Mærke | Mangler |
|---|---|
| Fane | Studio 5FRK (datablad hos Thomann: https://images.static-thomann.de/pics/atg/atgdata/document/specs/315245.pdf), Colossus 18-1500 og AXA 15B-300 (datablade hos toutlehautparleur.com: `COL_18-1500-8.pdf` og `AX_15-300B-8.pdf`) |
| Sica | 8 E1 2 CS, 8 ohm (Z005161: forhandleren skriver Re 3 ohm, men Qes og BL kræver ca. 6,4 ohm, så der skal et datablad til). Desuden 5 E 1,25 CS (Z002601), 6 M 1,5 CS (Z004040), 6 M 1,5 CP, 6 H 1,5 CP (Z004037), 10 L 2,5 SL (Z006900) og 12 S 2,5 CS, 4 ohm (Z007930). Siderne hos en.toutlehautparleur.com har værdierne |
| Audax | HM100Z10 (næsten ens med HM100Z0, som har modstridende værdier) |
| Precision Devices | de øvrige udgåede modeller på https://www.precision-devices.com/products/archived-products/ |
| PHL | 1343NdU, 1752NdU, 3411NdS, 3860NdSM, 5011MNdU, 7081 og de øvrige datablade på phlaudio.com (`<model>_SpecSheet.pdf`) |
| Ciare | de øvrige modeller på http://oem.ciare.com/ |

## Audiophonics

Ikke læst endnu: https://www.audiophonics.fr/en/speakers-c-25.html (492 produkter, også diskanter og excitere). Mærker, der kan give noget nyt:
Dayton Audio, Monacor, Supravox, Tang Band, Atohm og Fountek.

- Woofere: https://www.audiophonics.fr/en/woofer-c-6368.html (84 produkter på 3 sider, alle tre sider er læst)
- Atohm C150 DCR 04 og C150 DCR 08: ikke fundet i wooferlisten. Kan ligge under mellemtone og full range.
- Monacor SPH-220HQ: siden viser ingen T/S-værdier.
- SP-252C: siden er ikke åbnet.
- Supravox 400-2000 EXC: feltspole med ét sæt værdier for hver spænding (9, 12 og 15 V). Formatet har ikke noget felt til det.

Værdier, der ikke passer indbyrdes, så driveren er ikke lagt ind:

| Driver | Problem | Kilde |
|---|---|---|
| Atohm LD230 CR04 | Vas er 24,4 l, men Sd og Cms giver 30 l | https://www.toutlehautparleur.com/media/catalog/product/datasheet/atohm/LD230_CR04-4.pdf |
| Dayton Audio 12MB400N-8 (Odeum 12N) | Vas er 128,1 l, men Sd og Cms giver 111 l | https://www.daytonaudio.com/images/resources/295-642-dayton-audio-apollo-12n-specifications.pdf |
| Dayton Audio Odeum 8N | Qes og Vas passer ikke med Mms, BL og Sd | https://www.audiophonics.fr/en/woofer/dayton-audio-odeum-8n-p-22431.html |
| Monacor SPH-250KE | Vas er 204 l, men Mms og Sd giver 180 l | https://www.audiophonics.fr/en/woofer/monacor-sph-250ke-speaker-driver-woofer-100w-8-ohm-90db-p-854.html |
| Monacor SPH-300KE | Vas er 250 l, men Mms og Sd giver 279 l | https://www.audiophonics.fr/en/woofer/monacor-sph-300ke-speaker-driver-woofer-kevlar-120w-8-ohm-90db-p-858.html |

Dayton Audio 10MB250N-8 (Odeum 10N) mangler også. Siden hos Parts Express kunne ikke læses.

## Axiomedia

Italiensk forhandler: https://www.axiomedia.it/en/. For Tang Band og full range har siden Thiele-Small-værdier. For Beyma og FaitalPRO viser den kun Fs, Qts og Xmax, så resten skal hentes fra databladet.
Kun første side af hver kategori kan læses automatisk. Side 2 og frem kræver en browser.

- Læst: første side af midwoofers, woofers, subwoofers, coaxials og passive radiators. Side 2 ligger på `?page=2`.
- Beyma mangler: 12CMV3, 15LEX1200ND, 15LEX1600FE-4, 5CX200ND/N
- FaitalPRO mangler: 12FE300 (4 ohm), 12HX240, 12HX500, 15HX500, 8HX200, 15HP1030 (4 ohm), 15HP1060 (4 ohm). Producentens datablad findes for dem alle, men tabellen kan ikke læses automatisk.
- Slaveenheder mangler: Scan-Speak 26W/0-00-00, RS Speakers PR6X10, SB Acoustics SB12PAC-00, SB12PFC-00, SB16PFC-00, SB23MFCL-00 og SB29RNX-00
- Læst: første side af full range (20 af 116) og Tang Band (20 af 102, mest diskanter).
- Tang Band: https://www.axiomedia.it/en/brand/4/tb-speaker
- Ikke læst endnu: midwoofers (/en/6/midwoofers), woofers (/en/7/woofers), subwoofers (/en/8/subwoofers), midranges (/en/5/midranges), coaxials (/en/10/coaxials) og passive radiators (/en/9/passive-radiators).

## Electro-Voice

Producentens egne datablade ligger på https://products.electrovoice.com/binary/ og kan bruges direkte.

- Databladet findes, men adressen kendes ikke: DL12X, DL15X, DL15BFH, DL18W (har kun en afskrift), EVX-150, EVX-150A, EVX-156, EVX-180, EVX-1800
  og Series II- og Pro-line-udgaverne af EVM-12L, EVM-12S, EVM-15B, EVM-15L og EVM-18B.
- Force 10, Force 12, Force 15: se `manglende-opslag.md`.

## Gauss og McCauley

- Gauss (4280, 4281, 4283, 4580, 4582, 4583A, 4583F, 4843B, 4880A, 4882A, 4883B, 4883XR): se `manglende-opslag.md`.
- McCauley (6222, 6224, 6232, 6234, 6254, 6328, 6338, 6342): producentens sider kan kun åbnes i en browser, se `manglende-opslag.md`.

Værdierne på listen fra 1999 bruges kun som kontrol. For flere Electro-Voice-drivere afviger de tydeligt fra databladene.

## mwisbest/winisddrivers

https://github.com/mwisbest/winisddrivers er lagt ind som 81 drivere med status `unreviewed`. 64 af dem er siden bekræftet.
Disse 17 mangler stadig en kilde (2 og 4 ohm er hver sin driver):

| Mærke | Mangler kilde |
|---|---|
| Adire Audio | Brahma 10-D2 M2.5, Brahma 10-D4 M2.5, Brahma 12-D2 M2.5, Brahma 15-D4 M2.5 |
| Audison | APS 10 D |
| Creative Sound Solutions | SDX10 |
| Focal | ES 165 K2 |
| Infinity | Kappa 20mx, Kappa 303S, Kappa 90csx, Reference Flex 8D (2 ohm) |
| JBL | Club WS1000 |
| JL Audio | 15W0v3-4 |
| MISCO | 6.5" XBL2 |
| OneAudio | WB3.e |
| Purifi Audio | PTT6.5W04-01A |

Fundet, men ikke læst endnu:

- JBL Stadium 1024 og 1224, P1222 og andre JBL-modeller, som mangler i basen: https://www.cieri.net/Documenti/JBL/FullFileList.html
- CSS SDX10 findes i en nyere version med andre værdier: https://www.css-audio.com/products/css-sdx10-10-xbl-2-subwoofer
- JBL Club 1024 og 1224 (2 og 4 ohm) mangler i basen. Alle værdier står i manualen:
  https://dk.jbl.com/on/demandware.static/-/Sites-masterCatalog_Harman/default/dw1b620c66/pdfs/JBL%20Club%20Subwoofer_Owners%20Manual_A_V2_LD.pdf
- Infinity og JBL Club WS: se `manglende-opslag.md`.

## Lautsprechershop: værdier der ikke passer indbyrdes

Forhandleren fører dem, men de oplyste værdier modsiger hinanden, så de er ikke lagt ind. De kræver producentens datablad:

- Tang Band: W1-1070SE, W2-1625, W3-1364, W3-594A, W4-655SA, W5-1611SA, W6-1914S
- Fostex: FE208NS, FW168HS, W300A2
- Scan-Speak: 18W/8535-05, 21W/8555-02
- BMS: 5N155, 8S215, 8N515
