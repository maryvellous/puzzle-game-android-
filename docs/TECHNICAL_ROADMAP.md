# Stato tecnico e passaggio alla fase di prodotto
**29 novembre 2026 · baseline approvata dall'autrice**

## Stato
[PR #27](https://github.com/maryvellous/puzzle-game-android-/pull/27), approvata per l'integrazione in main il 29 novembre. Sorgente verificata: [5569e3c](https://github.com/maryvellous/puzzle-game-android-/commit/5569e3cebe4fe1c7d77b7db50cdd6b560b26b02a), [CI #253](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46097012021), merge CI 07d52d59b89dc767cc647ab56239a7c0f6b9c1cd. Baseline percettiva [43aca8e](https://github.com/maryvellous/puzzle-game-android-/tree/baseline/late-game-approved-2026-11-28), CI #238: maggiore fluidità e nessun frittino percepito durante la prova. Non è una misura strumentale FPS/underrun. Nessuna distribuzione eseguita.

**Baseline di lavoro approvata:** PR #27, UI Preview #31 (rev `62815f15319ee0b8e461368ab36c639acc5454b8`), [CI preview #31](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46180964017), [CI completa #289](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46181033933). Home, HUD, 12 recipienti e recupero prestazioni approvati per main. Ripartire da main per i prossimi interventi.

## Priorità operativa — fluidità Android
Report iniziale shape 14: 43.2 FPS con 8–10 blob, 25.3 con 11–15. Preview #31, shape 15: 60.1 e 59.8 FPS; giudizio dell'autrice «è perfetto», merge autorizzato. [Piano e misure](PERFORMANCE_RECOVERY_PLAN.md). F0–F2 accettate come baseline; F3 non necessaria per ora. Confronto indicativo tra forme diverse; ulteriori prove controllate e durabilità in caso di kill restano follow-up, non blocchi al merge.

## Interventi di recupero prestazioni
- Diagnostica per fasi, finestre recenti e percentili; ricerca ray-crossing pareti e nearest edge conservativo. CI #20 e #25: stati/eventi identici, miglioramenti JVM documentati nel piano.
- Checkpoint: snapshot immutabile e worker seriale latest-wins; test concorrenza/barriere aggiunti. Verificare su Android, inclusa finestra di durabilità al process kill. CI finale #31 e completa #289 verdi; collaudo Android approvato.

## Interventi conclusi
| Area | Risultato |
|---|---|
| Trasporto | Eventi immutabili con timestamp/generazione, FIFO preallocata con riserva, scheduling sample-offset e budget dispatch. |
| Runtime | AudioSession, owner unico AudioTrack, reset/pause/mute coordinati, preparazione PCM condivisa. |
| Audio | Aggregazione dopo gating, pool voci, mixer e limiter refined; factory unica di gameplay. CUBIC e APK bypass ritirati. |
| Fisica | Cache metriche e geometria pareti, pruning conservativo, riuso accumulatori e coppie, invariati 24 nodi/cinque passaggi e ordine proiezioni. |
| UI/sessione | SimulationClock e GameSessionController separati; runtime legacy inutilizzato rimosso. |
| CI | Fixture densa, replay condiviso, test/build debug, preview e release, confronto con baseline. |
| Distribuzione | Workflow manuale main-only, firma persistente obbligatoria, artifact-only di default, checksum e verifica APK. |

## Evidenze
- #238: tutti i test e build verdi, 18 trace e 34.126 eventi identici al riferimento originale; p99 tick JVM ridotto circa 19–22% sullo stesso runner. Non è una misura sul telefono.
- #253: tutti i test, confronto denso, replay e build verdi; WAV e stem conservati identici al codice #238 compilato separatamente. Release CI non firmata.
- [Fixture densa #253](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46097012021/artifacts/15243438320) · [Replay #253](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46097012021/artifacts/15243846383) · [Preview diagnostica #253](https://github.com/maryvellous/puzzle-game-android-/actions/runs/46097012021/artifacts/15243766942).
- Il riferimento storico f14cf96 serve alla verifica degli stati e dei trace densi; 43aca8e al confronto del PCM. Non modificare i gate conservativi per ottenere una CI verde. Se una forma/obiettivo cambia intenzionalmente, aggiornare scenario ed evidenza esplicitamente.

- CI UI #5: equivalenza stati/tracce sui tre recipienti arrotondati rispetto a bde5213; p99 JVM peggiora in due scene, migliora in una. Non dimostrata accelerazione generalizzata. UI Preview 3 rallenta con 8–10 blob secondo il collaudo dell'autrice. Causa sconosciuta; #4 con diagnostica ancora da provare sul telefono.

## Limiti residui e gate
- I test non certificano prestazioni GPU, latenza reale o underrun Android. Correggere regressioni riproducibili, non ottimizzare per principio.
- Coda finita: osservazioni possono essere respinte; overflow autorevole invalida la sessione, eventi startup contati ma non riprodotti; errore device terminale senza recovery automatica. Non promettere assenza assoluta di perdite o GC.
- Decoder Android MediaCodec e desktop FFmpeg non necessariamente bit-identici. Conservare test dei profili offline, asset e licenze.
- Prima della consegna: approvazione prodotto, smoke test pacchetto normale, versione crescente, verifica firma e distribuzione esplicitamente autorizzata. Secret reali non ancora verificati. Merge autorizzato; distribuzione separata.

## Diagnostica su regressione
Temporaneamente disattivata nelle build giocabili nella baseline preparazione tester tramite `PERFORMANCE_DIAGNOSTICS=false`; se necessario riabilitare in una build interna. Menu Pausa → Copia dati prestazioni: `FrameProfile` aggrega tempi per numero di blob. Chiedere export dopo aver riprodotto il rallentamento; separare tempo fisica/tick, Canvas CPU, intervalli frame, UI e salvataggi. Nessuna telemetria remota; non misura il tempo GPU.
LavaPerf e LavaV2Audio: frame gap, tick, canvas CPU submission, p99 dispatch/render/write, coda, underruns, limiter e voci. I p99 a bucket sono stime; write include pacing device. Preview: cache audio-trace-v1.csv e audio-trace-v1.meta (massimo 30 s/32768 eventi per generazione), export locale via run-as del package .audioaggregation; non telemetria, non output PCM. Consultare [specifica audio](AUDIO_ENGINE_V2_MATERIAL_BLOOP.md).

## Storia
[Registro completo fino al consolidamento](https://github.com/maryvellous/puzzle-game-android-/blob/5569e3cebe4fe1c7d77b7db50cdd6b560b26b02a/docs/TECHNICAL_ROADMAP.md), [audit originale](https://github.com/maryvellous/puzzle-game-android-/blob/5569e3cebe4fe1c7d77b7db50cdd6b560b26b02a/docs/TECHNICAL_DEBT_AUDIT.md), [piano aggregazione](https://github.com/maryvellous/puzzle-game-android-/blob/5569e3cebe4fe1c7d77b7db50cdd6b560b26b02a/docs/AUDIO_AGGREGATION_PLAN.md). Conservati nella storia Git, non più fonti operative.

## Preparazione tester — 29 novembre
- PR #28 approvata per main: 500 punti per livello storia (extra invariati), POP ogni 1000 punti in infinita (salvataggi esistenti ricalcolano cariche al ripristino preservando quelle utilizzate). Export JSON locale tramite share sheet, provider privato con grant temporaneo di sola lettura. Nessun invio automatico; profiler disabilitato per default e mantenuto per CI. CI preview #40 e completa #297 superate. Verifica Android del file condiviso ancora richiesta prima della consegna.

## Combo e recupero in Infinita — preparazione tester
Ramo `feature/combo-pop-recovery`, partito da main `546d9a9`. L'autrice vuole terminare le meccaniche prima di collaudarle insieme.
- Combo: dalla seconda fusione entro 1 s di tempo simulato compare BLOB! ×2, poi ×3, ×4 ecc., composto da particelle tonde con spruzzo in palette. Assemblaggio .16 s, almeno 1.5 s pienamente leggibile, fade .30 s; ogni nuova combo rinnova l'effetto, riduzione animazioni rispettata. Bonus incrementale 5 × (streak − 1), aggiunto al punteggio reale prima del calcolo POP, non retroattivo. Primo merge senza bonus; punteggio base invariato. Stato combo, bonus cumulato e massimo salvati; report ruleset 2 / scoringVersion 3. Record precedenti conservati, confronti fra regole diverse da interpretare. Fixture storiche confrontano punteggio base (score meno bonus), stati geometrici e trace audio ancora identici; test separati verificano bonus e soglia POP. Timing/visibilità da collaudare.
- Infinita: a game over con almeno un POP, mostra «Usa un POP e continua». Selezione annullabile sul recipiente congelato senza overlay; tocco valido su un blob consuma una carica, ripristina countdown e riprende la stessa partita conservando punteggio, fusioni, durata e altre cariche. Tocco vuoto non consuma. Se l'ingresso resta bloccato, il countdown ricomincia normalmente. Nessuna carica gratuita, nessun recupero in storia.
- Il game over recuperabile non chiude il log e viene salvato; si può riprendere dopo chiusura app. Home/Riprova o sostituzione esplicita del salvataggio recuperabile registrano la fine; nessun duplicato nella stessa sessione. Export distingue `recoveryPending` nelle sessioni attive. Test unitari sulle regole, timing, consumo, annullamento logico, finalizzazione e round-trip; visuale, input e lifecycle da verificare sul telefono insieme alle altre novità.
- Nessun merge o pubblicazione impliciti. Tutorial e musica non implementati in questo intervento.
