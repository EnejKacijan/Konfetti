# Konfetti v Android aplikaciji

Pri tej nalogi sem preizkusil [Konfetti](https://github.com/DanielMartinus/Konfetti), knjižnico za risanje in animiranje konfetov. Zanimalo me je, kako bi uporabniku po dodajanju pesmi v glasbeno knjižnico prikazal kratko potrditev. V ločeni aplikaciji sem najprej primerjal štiri učinke.

<p>
  <img src="slike/zacetek.png" width="30%" alt="Začetni zaslon z izbiro učinkov">
  <img src="slike/parada.png" width="30%" alt="Konfeti priletijo z leve in desne strani">
  <img src="slike/zvezde.png" width="30%" alt="Zvezde s šestimi kraki">
</p>

## Zagon

Projekt odpri v Android Studiu in počakaj, da Gradle prenese odvisnosti. Potrebuješ Android SDK 37 in telefon ali emulator z Androidom 7.0 (API 24) ali novejšim. Izberi modul `app` in pritisni **Run**. Aplikacija deluje brez internetne povezave.

Za gradnjo in lokalne teste v PowerShellu v korenski mapi projekta zaženi `.\gradlew.bat assembleDebug testDebugUnitTest`. Za preizkus uporabniškega vmesnika na priključeni napravi uporabi `.\gradlew.bat connectedDebugAndroidTest`.

## Uporaba

Izberi učinek in pritisni **Sproži konfete** ali se dotakni predogleda. S pritiskom na posamezno barvo jo izključiš ali znova vključiš. Z drsniki spremeniš število konfetov, hitrost in trajanje izpusta. **Ustavi** prekine animacijo, **Ponastavi** pa povrne začetne vrednosti izbranega učinka in vse barve.

| Učinek | Kaj se spremeni v kodi |
| --- | --- |
| Izbruh | Konfeti poletijo iz središča v vse smeri. |
| Dež | Za vsak konfet se izbere naključna začetna točka na zgornjem robu. |
| Parada | Dva izvora izstrelita vsak polovico konfetov proti sredini. |
| Zvezde | Obliko delca določa število krakov, ki ga vpiše uporabnik. |

Za primerjavo izberi **Izbruh**, nastavi 150 konfetov in izpust 0,3 s. Nato pri enakem številu podaljšaj izpust na 3 s. Pri prvi nastavitvi skoraj vsi konfeti poletijo hkrati, pri drugi prihajajo postopoma. Že izpuščeni delci se premikajo tudi po koncu izpusta.

## Vključitev knjižnice

Ker pri vajah za vmesnik uporabljam XML, sem v [app/build.gradle.kts](app/build.gradle.kts) dodal odvisnost `implementation("nl.dionsegijn:konfetti-xml:2.2.0")`. V [activity_main.xml](app/src/main/res/layout/activity_main.xml) sem nad sliko postavil pogled `KonfettiView`.

Najkrajši primer izbruha je takšen.

```kotlin
val party = Party(
    position = Position.Relative(0.5, 0.5),
    speed = 5f,
    maxSpeed = 22f,
    emitter = Emitter(300).max(150)
)
binding.konfettiView.start(party)
```

`Party` določi videz in gibanje delcev. `Position.Relative` določi položaj glede na širino in višino pogleda. V tem primeru sta obe vrednosti 0,5, zato se izbruh začne na sredini. `Emitter` v 300 milisekundah ustvari največ 150 delcev.

Nastavitve učinkov so v [Effect.kt](app/src/main/java/si/pora/konfetti/Effect.kt). [MainActivity.kt](app/src/main/java/si/pora/konfetti/MainActivity.kt) prebere vrednosti z zaslona in zažene animacijo. Pri paradi počaka, da se zaključita oba izpusta, preden spet pokaže začetno sliko.

## Primer napake

Izberi **Zvezde**, vpiši **2** in sproži animacijo. Funkcija `Shape.Polygon.star(2)` vrže izjemo `IllegalArgumentException`, ker za zvezdo potrebuje vsaj tri krake. Aplikacija izjemo prestreže in označi polje. Vpiši **6** in poskusi znova. Zgornjo mejo 12 krakov sem določil v aplikaciji, saj se pri majhnih zvezdah več krakov težko razloči.

[Zaslonska slika opozorila pri dveh krakih](slike/napaka.png)

Če izključiš vse barve, te aplikacija pred zagonom opozori, da moraš izbrati vsaj eno. Upošteva tudi sistemsko nastavitev za odstranjevanje animacij.

## Uporaba pri vajah

V aplikaciji **MusicLibrary** sem dodal izbruh ob uspešnem dodajanju pesmi. V metodi `saveSong` sta v veji za novo pesem naslednja klica.

```kotlin
app.addSong(song).await()
showConfetti()
```

Če shranjevanje ne uspe, se druga vrstica ne izvede. Tudi pri urejanju obstoječe pesmi in ob preklicu obrazca ni konfetov. Običajno besedilno obvestilo se ohrani. Za preizkus na glavnem zaslonu izberi **Dodaj** (Add), vpiši podatke o pesmi in pritisni **Shrani** (Save).

V [prikazu sprememb v MusicLibrary](uporaba/MusicLibrary.patch) so vidni dodana odvisnost, nastavitev različice Kotlina, pogled v XML-ju in funkcija `showConfetti()`. Demo Konfetti deluje samostojno.

<img src="slike/pesem.png" width="32%" alt="MusicLibrary po dodajanju pesmi">

## Zakaj Konfetti

Knjižnica že poskrbi za premikanje, vrtenje in izginjanje delcev. Isti učinek lahko uporabim na različnih velikostih zaslona, ker začetno točko podam v relativnih koordinatah. Na voljo sta izvedbi za XML in Jetpack Compose.

Slabost je dodatno delo pri izrisu, zlasti pri velikem številu zvezd. Če uporabnik zaporedoma zažene več animacij, se delci lahko prekrivajo in zakrivajo vsebino. Zato v demu pred vsakim novim zagonom prejšnjo animacijo odstranim z `reset()`. V glasbeni knjižnici sem izbral kratek izbruh, da ostane seznam berljiv.

### Zahtevnost

Če je na zaslonu aktivnih **n** delcev, mora knjižnica v vsakem koraku posodobiti položaj, zasuk in prosojnost vsakega delca. Pri omejenem številu krakov je časovna zahtevnost posamezne sličice **O(n)**, prostorska pa **O(n)**, saj se za vsak aktiven delec hrani njegovo stanje. Če bi bilo vseh 150 delcev aktivnih 60 sličic, bi to pomenilo 9.000 posodobitev delcev. Ocena temelji na delovanju razreda `PartySystem` v [izvorni kodi knjižnice](https://repo.maven.apache.org/maven2/nl/dionsegijn/konfetti-core/2.2.0/konfetti-core-2.2.0-sources.jar).

### Licenca, razširjenost in vzdrževanje

- Knjižnica uporablja [licenco ISC](LICENSE-Konfetti.txt).
- [AppBrain](https://www.appbrain.com/stats/libraries/details/konfetti/konfetti) je 28. 12. 2026 knjižnico zaznal v več kot 2.000 aplikacijah na Google Play. To je ocena števila aplikacij, ki jo uporabljajo. Natančno število razvijalcev in končnih uporabnikov ni javno znano.
- [GitHub](https://github.com/DanielMartinus/Konfetti) je ob pregledu 29. 12. 2026 navajal 21 sodelujočih računov, med njimi tudi avtomatizirane račune. Zadnja sprememba glavne veje je bila 18. 10. 2026 ob prehodu na [različico 2.2.0](https://github.com/DanielMartinus/Konfetti/releases/tag/v2.2.0). Razvijalci napake prijavljajo prek razdelka Issues, spremembe kode pa predlagajo s pull requesti.

## Drugi primeri uporabe

1. Ob koncu kviza se ob vseh pravilnih odgovorih prikažejo zvezde.
2. V igri izbruh označi nov osebni rekord.
3. Števec korakov ob doseženem dnevnem cilju sproži dež konfetov.
4. V učni aplikaciji se ob zaključku poglavja prikaže kratka animacija.
5. Ob zadnji opravljeni nalogi na seznamu priletijo konfeti z obeh strani.
6. V aplikaciji za varčevanje uporabnik doseže znesek, ki si ga je zastavil.
7. Ko uporabnik v zbirki zbere vse značke, se čez zaslon razpršijo zvezde.
