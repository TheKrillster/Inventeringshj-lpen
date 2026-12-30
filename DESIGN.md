# Inventeringshjälpens stil

Samma familj som Hempanelen och Skivbacken, men ett arbetsverktyg för lagret. Tydlighet går före stil.

## Idén
- **Antalet är huvudsaken.** Det är alltid det största på skärmen: "148 rör."
- **Tejpen är signaturen.** En rak, signalgul bit som golvtejp på ett lager. Den markerar det valda materialet, varje föremål på fotot och huvudknappen.
- **Svaret först, som en mening.** "Etiketten säger 660." följt av skillnaden på tejp.

## Färg
| Namn | Ljust | Mörkt | Används till |
|---|---|---|---|
| Botten | #ECE7DA | #0B0A09 | hela ytan |
| Text | #171412 | #F1EBDE | siffror, rubriker, ramar |
| Dämpad | #5E584E | #9A9285 | etiketter och förklaringar |
| Tejp | #F6C400 | #FFD000 | markeringar, huvudknapp, skillnad mot etiketten |
| På tejp | #121010 | #121010 | text ovanpå tejp |

- Hempanelen har orange och en sol, Skivbacken koboltblått och en kvadrat. Tejpgult och tejpbiten hör till Inventeringshjälpen.
- Temat väljs av användaren: Ljust, Mörkt eller Telefonen. Det följer inte solen, eftersom ljuset på ett lager inte följer klockan.

## Markeringar på fotot
- **Hittad av appen:** gul tejpbit med mörk siffra.
- **Tillagd av dig:** mörk tejpbit med gul kant och gul siffra.
- Tejpbiten är mindre än föremålet så att man ser det runt om. Utzoomat visas bara tejpen, siffrorna kommer när man zoomar in.

## Text
- Outfit (assets/fonts, OFL), statiska .ttf från Google Fonts eftersom appen inte använder WebView. 600 till stort, 500 till resten, 700 till siffrorna på tejpen.
- Stort (26 sp och uppåt): spärrning -0,035 em och ordmellanrum +0,05 em, radhöjd 0,9.
- Mycket stora siffror är exakt lika höga: `Look.raka()` skalar runda siffror så att de inte sticker upp över de raka (samma som `rakaSiffror()` i Hempanelen).

## Form och tryck
- Raka hörn, tunna linjer, inga skuggor, inga kort, inga pillerknappar.
- Knappar minst 60 dp höga och breda nog för handskar. Huvudvalet är fyllt med tejp, resten har tunn ram.
- Känslighet med − och + i stället för ett smalt reglage.

## Rörelse
- Inga animationer man måste vänta på. Skärmbyten sker direkt. Jubba-gubben är ett påskägg och stoppar ingenting.

## Aldrig
- Ritade lådor, streckkoder, robotar, emoji eller blänk.
- Riktiga foton från jobbet, riktiga artikel- eller batchnummer i repot. Repot är publikt.
