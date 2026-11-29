# Progettazione UI/UX, level design e collaudo privato
**Aggiornamento 29 novembre 2026 — preparazione tester.**

Obiettivo: consegnare una build Android collaudata a tre tester scelti dall'autrice, senza pubblicazione pubblica.

## Stato operativo e prossimo intervento

Preparazione tester [PR #28](https://github.com/maryvellous/puzzle-game-android-/pull/28), merge autorizzato: obiettivi principali dei 12 livelli a 500 punti, POP ogni 1000 punti in Infinita, extra invariati, progressi conservati. Esportazione volontaria JSON con storico (ultime 50 partite concluse o interrotte tramite restart) e sessione attiva/pausa separata se presente, versione, modello e SDK Android, regole correnti; nessuna telemetria, nessun RNG, nodi o identificativo univoco. Home → Aiuto e Pausa → Esporta dati partite → condivisione Android; cache privata, URI di sola lettura, pulizia dopo 7 giorni al successivo export. Nessun tasto o profiling delle prestazioni attivo nelle build giocabili (`PERFORMANCE_DIAGNOSTICS=false`); test e diagnostica interna conservati. Testare condivisione su Android e soglie, poi pacchetto normale firmato; release non autorizzata. Tutorial e musica restano separati.

Baseline approvata il 29 novembre 2026: [PR #27](https://github.com/maryvellous/puzzle-game-android-/pull/27), UI Preview #31, rev `62815f15319ee0b8e461368ab36c639acc5454b8`. [Build collaudata](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46180964017) · [CI completa #289](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46181033933). L'autrice ha dichiarato «è perfetto» e autorizzato il merge di tutto su main. Nessuna distribuzione autorizzata.

**Logo Home — intervento completato, incluso nella baseline approvata.** In `29624f4` è stata sostituita la costruzione da font con forme morbide esplicite, otto lettere con lobi e contatori, quattro colori del tema e deformazione animata. La ricerca ha verificato il primo commit Home `fef76ad`, i rami `feature/lava-blobs-android` e `perf/lava-blobs-first-pass-20261103` e la condivisione `b204e70`: tutti usano contorni di font, quindi il logo originale composto da blob non è stato trovato. La nuova versione è una ricostruzione, non un recupero. Verifica specifica di tutte le palette non documentata. La fisica, audio, scoring e layout non sono stati modificati.

**Requisito storico del logo (riferimento di design).** L'autrice ha chiarito che il titolo precedente era composto da blob, non da caratteri di font deformati. La versione rifiutata `BlobTitle.drawHome` usava `getTextPath` e `PathMeasure`: è proprio l'approccio rifiutato. Il risultato appare storto e non percepibilmente animato. Cercare il titolo originale nella storia Git, nelle vecchie implementazioni e nelle eventuali risorse disponibili prima di disegnarne uno nuovo. Non dichiarare di averlo recuperato se non è stato trovato. Ripristinare l'identità materiale: lettere costruite da forme/blob morbidi, leggibili anche da ferme, non wordart. Usare 3–4 colori della palette attiva per il logo e un altro per lo sfondo, animazione lenta ma visibile, deformazione lieve e senza rotture. Rispettare riduzione animazioni di sistema; verificare le tre palette e più frame della sequenza. Il nuovo logo è incluso nella versione complessivamente approvata; non è stato riportato un collaudo separato delle tre palette.

**Fluidità — collaudo accettato.** [Piano di recupero](PERFORMANCE_RECOVERY_PLAN.md): 59.8 FPS e 3.73 ms/tick con 11–15 blob su shape 15, checkpoint UI medio .22 ms. L'autrice giudica il gioco perfetto e autorizza il merge. F3 sospesa. Restano utili prove su altri recipienti, persistenza e process kill; confronto con baseline shape 14 non controllato.

**Gate merge:** OK esplicito ricevuto il 29 novembre. Consegna ai tester e pubblicazione richiedono ancora autorizzazione separata. La build attuale è isolata (`com.maryvellous.lavablobs.uipreview`), non sovrascrive il gioco principale. Per aggiornare la preview verificare compatibilità della firma; non imporre disinstallazioni che cancellino i dati. La nuova geometria ha invalidato le partite storia salvate prima della revisione dei raccordi, non record/sblocchi.

## Combo e recupero in Infinita — preparazione tester
Ramo `feature/combo-pop-recovery`, partito da main `546d9a9`. L'autrice vuole terminare le meccaniche prima di collaudarle insieme.
- Combo: dalla seconda fusione entro 1 s di tempo simulato compare BLOB! ×2, poi ×3, ×4 ecc., composto da particelle tonde con spruzzo in palette. Assemblaggio .16 s, almeno 1.5 s pienamente leggibile, fade .30 s; ogni nuova combo rinnova l'effetto, riduzione animazioni rispettata. Bonus incrementale 5 × (streak − 1), aggiunto al punteggio reale prima del calcolo POP, non retroattivo. Primo merge senza bonus; punteggio base invariato. Stato combo, bonus cumulato e massimo salvati; report ruleset 2 / scoringVersion 3. Record precedenti conservati, confronti fra regole diverse da interpretare. Fixture storiche confrontano punteggio base (score meno bonus), stati geometrici e trace audio ancora identici; test separati verificano bonus e soglia POP. Timing/visibilità da collaudare.
- Infinita: a game over con almeno un POP, mostra «Usa un POP e continua». Selezione annullabile sul recipiente congelato senza overlay; tocco valido su un blob consuma una carica, ripristina countdown e riprende la stessa partita conservando punteggio, fusioni, durata e altre cariche. Tocco vuoto non consuma. Se l'ingresso resta bloccato, il countdown ricomincia normalmente. Nessuna carica gratuita, nessun recupero in storia.
- Il game over recuperabile non chiude il log e viene salvato; si può riprendere dopo chiusura app. Home/Riprova o sostituzione esplicita del salvataggio recuperabile registrano la fine; nessun duplicato nella stessa sessione. Export distingue `recoveryPending` nelle sessioni attive. Test unitari sulle regole, timing, consumo, annullamento logico, finalizzazione e round-trip; visuale, input e lifecycle da verificare sul telefono insieme alle altre novità.
- Nessun merge o pubblicazione impliciti. Tutorial implementato successivamente; musica rinviata dopo l'alpha.

## BLOB HUG! — effetto emergente
- Osservatore UI di sola lettura, campionamento massimo ogni .12 s simulati, solo blob di taglie diverse; filtro sui centri e verifica dei nodi effettivamente interni alle membrane. Sovrapposizione significativa per almeno .9 s; nuova segnalazione per la stessa coppia soltanto dopo separazione di almeno .48 s. Non è una classificazione geometrica perfetta dell'incastro: soglie iniziali da calibrare su scene reali.
- Effetto BLOB HUG! e cuore di particelle, stesso renderer combo, circa 1.96 s totali; le combo hanno priorità, al massimo un hug in attesa/visualizzazione. Nessun bonus, nessun intervento su fisica o audio, nessuna nuova statistica esportata. Rispetto riduzione animazioni. Test su sovrapposizione breve/persistente, tangente, stessa taglia, riarmo e immutabilità del mondo.
- CI precedente #53 e completa #313 verdi (combo e recupero POP); nuova CI e prova Android dell'hug necessarie. Non dichiarare riconoscimento calibrato o fluidità confermata prima della prova.

## Prima della consegna ai tester
1. Tutorial contestuale implementato. L'autrice ha deciso di rimandare la colonna sonora originale a dopo l'alpha: rimossi pulsante Musica, relativo hit target e slider in Pausa; restano volume effetti, Aiuto e Pausa. Collaudo finale ora senza musica.
2. Un'unica prova integrata su Android: 500 punti e sblocco, extra, onboarding completo, salto/ripeti e persistenza, combo/bonus e leggibilità, hug (falsi positivi e frequenza), POP normale e recupero (annulla, chiusura e riapertura), export JSON ricevuto, salvataggi e fluidità/audio in late game.
3. Correggere solo difetti emersi; integrare PR #29 dopo OK. Nuova versione firmata da main, superiore alla 1.1.1 (19) richiesta separatamente; verificare firma, APK non debug e checksum. Stato della richiesta 1.1.1 da verificare nel workflow production.
4. Consegna privata ai tre tester dopo autorizzazione, con istruzioni brevi e richiesta volontaria del JSON; raccogliere feedback per bilanciamento.

## Decisioni di prodotto e stato dei quattro filoni

Il level design è integrato nei quattro filoni, non una fase isolata.

| Filone | Stato attuale e decisioni |
|---|---|
| Home | Implementata: carosello verticale con snap animato, invito grande «Scegli il livello» con freccia animata, visibile all'apertura della Home e rimosso alla navigazione del carosello, console bianca fissa, switch Infinita, Temi (popup dismissibile toccando fuori), aiuto, esportazione dati. Continua partita a tutta larghezza nella console, sopra i tre comandi, solo con salvataggio. Miniature con geometrie effettive. Nuovo logo incluso nella baseline approvata. |
| Forme | 18 livelli storia, profili 14–31, raccordi ellittici reali su entrambe le basi, 80 fasce/162 segmenti; disegno e collisioni condividono il contorno. Tratto d'ingresso piatto funzionale. Fixture 0–13 conservate per regressioni e ripresa dei vecchi salvataggi. Infinita riutilizza i 18 profili storia con gli stessi sblocchi. Ciambella rinviata su richiesta: non introdurre ostacoli interni ora. Obiettivo principale 500 punti per ogni livello nella baseline preparazione tester; extra invariati. POP ogni 1000 in Infinita. |
| HUD | Console scelta dall'autrice. [Mockup definitivo](mockups/console.html). Superficie bianca neutra indipendente dal tema; pulsanti con colori intermedi (mai colore 1); prossimo blob adiacente all'ingresso, indicatore chiaro e countdown; punteggio/obiettivi; Scuoti e Extra o POP sopra la scala delle nove taglie, senza numeri, contorni o target evidenziato. Pausa effettiva e conferma riavvio, aiuto, risultato e prossimo livello; effetti sonori regolabili; musica e relativi controlli esclusi dall'alpha. Adattamento visivo con trasformazione touch inversa, senza alterare capacità fisica. |
| Tutorial/onboarding | Aiuto sintetico già implementato: «Unisci abbastanza blob per raggiungere l'obiettivo prima che finisca lo spazio», scala completa e comandi. Invito Home grande e temporaneo presente. Tutorial contestuale implementato sul ramo PR #29: quattro passaggi non bloccanti, salta/ripeti, avanzamento a eventi reali, stato locale persistente. Verifica Android ancora aperta. |

## Evidenze e limiti

- Baseline audio/fisica approvata `43aca8e` (#238), consolidamento `5569e3c` (#253).
- `1a7d454`: mockup Console scelto. `a3bc41a` / `0d9679d`: nuove Home, HUD e forme. `03bf694`: suggerimento, wordmark deformato (respinto) e layout adattivo. `bde5213`: raccordi arrotondati. `b063794`: Continua nella console, spaziatura intermedia, ricerca pareti a gruppi e corridoi conservativi; controllo ingresso per la mira solo se attiva.
- [CI UI #5](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46105070804): stati e trace audio delle tre scene dense arrotondate identici a `bde5213`. Prestazioni JVM contrastanti (p99 vecchio → nuovo in ms: 4,908→6,570; 4,935→6,446; 5,824→5,400). Nessun miglioramento generale provato, nessun benchmark Android.
- `96d4493`: maggiore respiro verticale e diagnostica dispositivo. Build e regressione verdi, APK sopra. Titolo sostituito in `29624f4` dopo la Preview 4; fluidità successivamente risolta nel collaudo #31.
- L'ultima revisione del solver resta quella di `b063794`; non modificare fisica, motore audio, capacità o scoring per un fix estetico. Preservare confronto bit-per-bit e gate di CI.

## Regressione audio e lifecycle

- Preview .audioaggregation: banner AUDIO · REFINED CLUSTER · PRONTO; build normale senza banner.
- A volume costante: lancio, vetro, gel, squish, fusioni/cascate, POP, quiete 15–20 s, contenitore pieno e shake. Confrontare con #238.
- Slider 100/50/0%, mute, pause/resume, Home, restart, checkpoint e game over; nessun evento stantio.
- In presenza di problemi, log LavaPerf e LavaV2Audio nello stesso intervallo; vedi [stato tecnico](TECHNICAL_ROADMAP.md). Nessun trace remoto.

## Gate della build per i tester

- UI/level design approvati, CI verde, collaudo finale sul dispositivo: installazione, lancio e shake, late game, volume/mute, pausa e ripresa, checkpoint, chiusura, game over, risultati e sblocco livelli.
- Incrementare versionCode e definire versionName prima della consegna; verificare package e compatibilità della firma. Nessuna disinstallazione non concordata: può cancellare i dati.
- Verificare i quattro secret di signing persistente e il certificato; conservarne backup sicuro fuori repo. Non condividere chiavi/password. La build firmata non è ancora verificata con i secret reali.
- Su main eseguire manualmente `Prepare signed Lava Blob Android` con `publish_release=false` solo dopo autorizzazione. Il workflow produce APK non debuggabile e SHA256SUMS.txt; non crea un GitHub Release. Il proprietario scarica lo ZIP, verifica il checksum, estrae l'APK e lo invia direttamente ai tester. Un artefatto Actions non è un canale di distribuzione privato garantito (accesso dipende dai permessi del repository).
- Per aggiornamenti usare lo stesso package e certificato, versionCode crescente. Non distribuire una preview debug come versione definitiva. Nessun upload pubblico automatico, nessuna telemetria aggiuntiva.

## Feedback dei tre tester

Lasciare giocare senza spiegare tutte le meccaniche in anticipo; raccogliere impressioni spontanee e problemi concreti.

- Dispositivo e versione Android; livello/modalità e versione APK.
- Cosa era chiaro o poco intuitivo? Dove si sono bloccati? Quanto è sembrato facile/difficile?
- Fluido? Suono gradevole? Scatti o crepitii? In quale scena?
- Se si verifica un bug, descrivere cosa è successo e come riprodurlo; screenshot o video solo se utile e volontario.
- Chiedere ai tester di condividere volontariamente il file JSON tramite Esporta dati partite; storico e sessione corrente, nessuna raccolta automatica. Verificare ricezione e lettura del file.

Classificare bug bloccanti, problemi UX, bilanciamento e preferenze personali. Correggere prima i difetti riproducibili; tenere separati feedback e idee nuove.

### Verifica PR #28
CI [preview #40](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46202372838) e [completa #297](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46202372730) superate. Merge autorizzato; resta da verificare sul telefono condivisione/ricezione del JSON e pacchetto firmato. Nessuna pubblicazione autorizzata.

Main separata: richiesta privata firmata 1.1.1 (19) in [release-requests/private-1.1.1-19.md](https://github.com/maryvellous/puzzle-game-android-/blob/main/release-requests/private-1.1.1-19.md); esclude PR #29. L'esito della firma e l'artefatto devono essere verificati in Actions, nessuna pubblicazione pubblica.

## Onboarding — quattro azioni reali
- Home: 1/4 seleziona un livello storia; non viene avanzato per semplice scorrimento o scelta annullata. Avanzamento all'apertura del livello, non in Infinita.
- In partita: 2/4 tocca il recipiente o trascina il prossimo blob (solo lancio riuscito); 3/4 unisci due blob della stessa taglia per fare punti (evento di fusione reale); 4/4 scuoti il telefono o premi Scuoti (soltanto se ci sono blob). Completamento con breve conferma. Suggerimenti compatti, evidenza del vassoio o del pulsante Scuoti; nessun blocco del gioco, nessuna modifica al solver o RNG. Celebrazioni hanno precedenza sul suggerimento.
- Stato persistente locale `onboarding_step_v1`; Salta disponibile in Home e partita, Ripeti tutorial in Aiuto Home o ripeti i tre passaggi di gioco in Aiuto partita. Nessun reset della partita richiesto. Installazioni già esistenti senza flag vedono il tutorial una volta. Test unitari ordine eventi, skip/ripeti e persistenza logica; prova grafica, input e lifecycle sul telefono ancora necessaria.
- CI hug #57 e completa #317 verdi; nuova CI onboarding da verificare. Main non modificata.

Decisione alpha: colonna sonora originale da sviluppare in seguito (pianoforte morbido, basso ed eventualmente altri strumenti, massimo 3–4, niente percussioni); non esporre controlli musicali finché non esiste una colonna sonora. Preferenze esistenti non cancellate. Verificare i tre pulsanti in alto e il volume effetti nella schermata Pausa. CI onboarding #64/#324 verde prima di questo intervento; nuova CI da verificare.

### Icona ufficiale alpha
Approvata dall'autrice: 05A — Presa morbida, lava/magenta (Tema 3). Fondo #322E32, blob #FB6204 e #A20096; nessun volto, testo, riflesso o gradiente. Contorni originali conservati, scala 94% come default del laboratorio. Sorgente [SVG](design/lava-blob-icon-05a.svg); adaptive icon Android con foreground vettoriale e background separati, dichiarata in manifest anche come roundIcon; minSdk 26. Controllare ritaglio e riconoscibilità nel launcher reale al collaudo; non richiede modifica dei dati partita. Inclusa in PR #29, main invariata.

### Nomi dei livelli — alpha
Nomi brevi, una parola, coerenti con le silhouette: Vaso, Coppa, Ampolla, Caraffa, Fiala, Onde, Bolla, Clessidra, Goccia, Ovale, Nodo, Lobi, Serpente, Trifoglio, Saetta, Morsa, Conchiglia, Cactus. Infinita: stessi diciotto nomi e profili della storia (modalità indicata separatamente). Fixture interne di confronto A/B/C invariate. Solo etichette: ID, profili geometrici, obiettivi, progressi e regole invariati.

### Infinita — stessi livelli sbloccati
Lo switch Home conserva la posizione del carosello: stessi diciotto recipienti, nomi e profili, stessi lucchetti della storia. Soltanto la storia sblocca livelli. Infinita non ha obiettivi/extra, conserva POP, record e recupero; ID stabili -100..-117 indipendenti dai record storia. Le vecchie tre geometrie Infinita (-1..-3) non sono più selezionabili per nuove partite; eventuale checkpoint storico rimane riprendibile esattamente nella geometria originale, record/log precedenti conservati ma non trasferiti ai nuovi recipienti, non comparabili. Slot unico e conferma sostituzione invariati. Export aggiunge storyLevel (1-based) per entrambe le nuove modalità, level mantiene ID storico. Test per sblocchi condivisi, corrispondenza profili, assenza collisioni ID, round-trip nuovo/legacy; prova Android dello switch e dello sblocco resta necessaria.

### Ritocco celebrazioni dopo UI #81
Feedback visivo: il testo a griglia di puntini risultava simile a un display LED e il bonus toccava il bordo del recipiente. Sostituito con lettering vettoriale pieno e spesso, palette e bordo morbido dei blob, lieve deformazione indipendente delle lettere, gocce in arrivo e spray laterale; moltiplicatore e bonus in testo continuo leggibile. Layout adattato allo spazio reale fra HUD e recipiente, in linea quando lo spazio verticale è ridotto. Stesso renderer per BLOB HUG!, stessa durata e punteggio; nessuna modifica al solver o all'audio. Da verificare visivamente sul Redmi, in particolare recipiente alto e combo x3.

Feedback UI #83: fusioni ravvicinate rendevano la scritta intermittente. Separati orologio ingresso e durata: l'ingresso parte solo quando non esiste una combo visibile; ogni successivo bonus aggiorna numeri e rinnova la tenuta, senza riavviare particelle o deformazione. Testo BLOB! fermo dopo ingresso, spazi numerici fissi anche al cambio di cifre; HUG invariato. Test ComboContinuityTest; ricollaudo visivo necessario.

### Sei recipienti sperimentali per i tester

Append-only: livelli 13–18 (profili 26–31), Serpente (corridoio a S), Trifoglio (tre camere), Saetta (asse a zig-zag), Morsa (due strozzature), Conchiglia (camera asimmetrica), Cactus (tasche alternate). Obiettivo 500, extra provvisori da calibrare con i JSON dei tester. Nessuna modifica ai primi 12 livelli, solver, audio o scoring; stesso contorno per collisioni e miniature, ingresso dal basso, nessun ostacolo interno. Infinita eredita i nuovi recipienti e sblocchi. Test geometrici e oracle collisioni estesi; CI e prova Android da verificare prima della consegna firmata.

### Onboarding visivo — revisione per alpha

Coach mark condiviso Home/partita: oscuramento selettivo, bordo pulsante sulla carta effettiva, ingresso e Scuoti, mini-dimostrazioni procedurali di lancio, fusione e telefono agitato. La superficie di gioco rimane leggibile e interattiva; nessun blocco di input, progressione soltanto da azioni reali. Card 1–4 con avanzamento, Salta sempre visibile anche durante BLOB!/HUG (celebrazioni spostate sotto la card solo durante il tutorial), ripetizione da Aiuto. Rispetta animazioni disattivate dal sistema. Nessuna modifica a solver, audio, scoring o salvataggi. Su dispositivo verificare leggibilità, sovrapposizioni su schermi corti, palette, lancio, fusione, shake, skip e replay. CI e collaudo Android da verificare.

### Home — invito alla scelta del livello

Feedback su Redmi: il sottotitolo piccolo lasciava inutilizzato lo spazio sopra il carosello. Sostituito con un titolo centrato adattivo (25–38 unità canvas), freccia vettoriale animata e layout che usa il vuoto sopra la card. Alla prima navigazione verticale o cambio di carta, fade/slide di 200 ms e risalita delle card; nessun flag persistente, invito riproposto a ogni nuova Home anche con salvataggi e in Infinita. Rispetta animazioni disattivate. Coach mark e console conservati, senza freccia tutorial duplicata. Verificare sul dispositivo apertura, swipe, navigazione con frecce, ripresa da livelli successivi, schermi corti, palette e tutorial attivo/saltato. Nessun intervento su fisica, audio o progressi; main invariata fino all'approvazione dell'alpha.
