# Lava Blobs — Android

Puzzle game *cozy* con blob morbidi che si deformano, collidono e si fondono dentro recipienti di forme diverse.

**Versione di sviluppo:** 1.1.0 (versionCode 18), package `com.maryvellous.lavablobs`. Progetto attivo: `app/`. Consolidamento verificato dalla [CI #253](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46097012021), baseline collaudata #238. PR #27 approvata dall'autrice il 29 novembre 2026 per diventare la nuova baseline main; distribuzione separata.

## Stato e documenti di riferimento

- **Baseline approvata:** [43aca8e](https://github.com/maryvellous/puzzle-game-android-/tree/baseline/late-game-approved-2026-11-28), Aggregation Preview #238. Il playtest indica maggiore fluidità e assenza del frittino percepito durante la prova.
- **Specifica vigente:** [la materia diventa suono](docs/AUDIO_ENGINE_V2_MATERIAL_BLOOP.md). Un solo percorso di gameplay: eventi fisici → scheduler → aggregazione dopo gating → mixer PCM refined → AudioTrack.
- **Preview diagnostica:** package separato `com.maryvellous.lavablobs.audioaggregation`, stesso motore della build normale; banner e trace locale solo nella preview. I vecchi profili bypass e approved sono controlli offline; l'esperimento cubico e la variante APK bypass sono ritirati.
- **Stato tecnico e risultati:** [TECHNICAL_ROADMAP.md](docs/TECHNICAL_ROADMAP.md). I report superati restano nella storia Git.
- **Anteprima prodotto attuale:** `uiPreview` (`com.maryvellous.lavablobs.uipreview`), Home a carosello verticale e console, HUD Console, dodici recipienti storia arrotondati. [Stato operativo e passaggio di sessione](docs/PRIVATE_PLAYTEST.md). UI Preview #31 approvata: Home con logo ricostruito da forme morbide, ottimizzazioni fisiche e checkpoint asincroni; 59.8 FPS con 11–15 blob sul Redmi nel livello 1. [Piano e risultati](docs/PERFORMANCE_RECOVERY_PLAN.md).

## Gameplay e UX attuali

- **Fisica soft-body:** membrane con 24 nodi, pressione, molle e adesione temporanea; solver approvato, da preservare.
- **12 livelli** con recipienti diversi e obiettivi, più modalità infinita con tre recipienti a scelta. I valori di bilanciamento sono nel codice; le soglie sono ancora soggette a playtest.
- **Lanci:** rilascio rapido nel recipiente oppure pulsante **TRASCINA** con anteprima e annullamento sul vassoio. **SCUOTI** usa gli impulsi fisici; lo scuotimento via accelerometro funziona in primo piano.
- **POP:** solo in modalità infinita, disponibile ogni 2.000 punti (soglia provvisoria); rimuove un blob dopo selezione corretta. Il Game Over verifica l'ingresso disponibile, con conto alla rovescia.
- **Punteggio:** fusioni a partire da 10 punti, fattore 1,6 con arrotondamento; drop tier 1–5 con probabilità 45/28/16/8/3%.
- **Aspetto:** tre palette, recipienti irregolari, UI morbida. Home con carosello, Continua nella console, temi in popup e aiuto. Il titolo Home è ora costruito con contorni morbidi espliciti, senza font, con animazione lenta e palette attiva; ricostruzione nuova, non recupero del logo originale.
- **Salvataggi e privacy:** partita e progressi persistono **localmente** sul telefono, senza account, backend né telemetria remota. **COPIA DATI PARTITE** esporta manualmente JSON delle ultime 50 partite; `activeSeconds` esclude periodi di inattività prolungata.

## Audio della versione 1.1.0

- Un unico mixer PCM Java e AudioTrack; effetti finiti, nessun loop di contatto.
- Slider dopo il limiter: il bilanciamento interno resta invariato.
- Conservare i quattro Bloop originali e lo swoosh approvato.

**Provenienza audio:** [Bloop 1](https://pixabay.com/sound-effects/film-special-effects-bloop-1-184019/), [Bloop 2](https://pixabay.com/sound-effects/film-special-effects-bloop-2-186531/), [Bloop 3](https://pixabay.com/sound-effects/film-special-effects-bloop-3-186532/), [Bloop 4](https://pixabay.com/sound-effects/film-special-effects-bloop-4-186533/) — floraphonic, Pixabay Content License. [Swoosh](https://freesound.org/people/migoreng1/sounds/786514/) — migoreng1, CC0. Controllare sempre la licenza per eventuale distribuzione; non distribuire i Bloop derivati come sound pack autonomo.

## Sviluppo

Richiede **JDK 17**, **Android SDK 35** e **Gradle 8.9**.

```bash
gradle --no-daemon :app:testDebugUnitTest :app:testAggregationPreviewUnitTest :app:testReleaseUnitTest
gradle --no-daemon :app:assembleDebug :app:assembleAggregationPreview :app:assembleRelease
```

La CI ordinaria è `.github/workflows/lava-blobs.yml`. La distribuzione di `com.maryvellous.lavablobs` è **solo manuale** su main tramite `.github/workflows/lava-blobs-production.yml`: per default produce un artefatto APK firmato con checksum; un GitHub Release richiede la scelta esplicita `publish_release=true`. Nessun fallback debug per distribuzione. Non avviare senza richiesta esplicita.

**Firma APK:** un certificato debug generato da runner diversi potrebbe impedire l'aggiornamento sopra l'APK installata. Per la distribuzione, una firma persistente obbligatoria richiede i secret `LAVA_KEYSTORE_BASE64`, `LAVA_SIGNING_STORE_PASSWORD`, `LAVA_SIGNING_KEY_ALIAS`, `LAVA_SIGNING_KEY_PASSWORD`. Mai versionare keystore o password. **Non suggerire disinstallazioni senza avvertire del rischio di perdita dei salvataggi.**

## Criteri di verifica

La CI verde dimostra test e compilazione, **non** la qualità sonora, la fluidità o l'esperienza su un telefono. Da verificare sul dispositivo: collisioni nei recipienti concavi, salvataggio/ripresa, countdown del Game Over, leggibilità e bilanciamento; per la V2, anche sincronizzazione fisica/audio, latenza, assenza di crepitii e gerarchia delle fusioni.

Per le decisioni di implementazione dell'audio **leggere la specifica V2**, non ricostruire requisiti dalle PR o dagli script storici.

## Preparazione playtest privato
Preparazione tester approvata per main nella [PR #28](https://github.com/maryvellous/puzzle-game-android-/pull/28): obiettivi storia 500 punti, POP ogni 1.000 in Infinita; extra invariati. Home → Aiuto oppure Pausa → Esporta dati partite condivide un file JSON locale (storico e sessione attiva). Nessun invio automatico. Profilazione frame/solver temporaneamente disattivata nelle build giocabili, gate CI invariati.

CI preview #40 e completa #297 verdi. Condivisione del file su Android e APK firmata da collaudare prima della consegna.

## Combo e recupero in Infinita — preparazione tester
Ramo `feature/combo-pop-recovery`, partito da main `546d9a9`. L'autrice vuole terminare le meccaniche prima di collaudarle insieme.
- Combo: dalla seconda fusione entro 1 s di tempo simulato compare BLOB! ×2, poi ×3, ×4 ecc., composto da particelle tonde con spruzzo in palette. Assemblaggio .16 s, almeno 1.5 s pienamente leggibile, fade .30 s; ogni nuova combo rinnova l'effetto, riduzione animazioni rispettata. Bonus incrementale 5 × (streak − 1), aggiunto al punteggio reale prima del calcolo POP, non retroattivo. Primo merge senza bonus; punteggio base invariato. Stato combo, bonus cumulato e massimo salvati; report ruleset 2 / scoringVersion 3. Record precedenti conservati, confronti fra regole diverse da interpretare. Fixture storiche confrontano punteggio base (score meno bonus), stati geometrici e trace audio ancora identici; test separati verificano bonus e soglia POP. Timing/visibilità da collaudare.
- Infinita: a game over con almeno un POP, mostra «Usa un POP e continua». Selezione annullabile sul recipiente congelato senza overlay; tocco valido su un blob consuma una carica, ripristina countdown e riprende la stessa partita conservando punteggio, fusioni, durata e altre cariche. Tocco vuoto non consuma. Se l'ingresso resta bloccato, il countdown ricomincia normalmente. Nessuna carica gratuita, nessun recupero in storia.
- Il game over recuperabile non chiude il log e viene salvato; si può riprendere dopo chiusura app. Home/Riprova o sostituzione esplicita del salvataggio recuperabile registrano la fine; nessun duplicato nella stessa sessione. Export distingue `recoveryPending` nelle sessioni attive. Test unitari sulle regole, timing, consumo, annullamento logico, finalizzazione e round-trip; visuale, input e lifecycle da verificare sul telefono insieme alle altre novità.
- Nessun merge o pubblicazione impliciti. Tutorial e musica non implementati in questo intervento.

Anteprima PR #29: BLOB HUG! è un effetto particellare senza bonus per sovrapposizioni persistenti delle membrane; riconoscimento sperimentale, da calibrare durante il collaudo congiunto. Non altera fisica/audio.

Onboarding PR #29: quattro passaggi contestuali non bloccanti — seleziona livello storia, lancia (tap/drag), fondi e scuoti. Avanzamento a eventi reali, skip/ripeti da Aiuto, stato persistente. Da collaudare insieme alle nuove meccaniche.

Alpha: nessuna musica; pulsante e slider musicali rimossi finché non saranno disponibili le tracce originali. Volume degli effetti sonori invariato.

Infinita è una modalità dei medesimi dodici livelli: sblocchi storia condivisi, geometrie identiche, record indipendenti; nessuna nuova partita sui tre profili legacy (ripresa salvataggi preservata).
