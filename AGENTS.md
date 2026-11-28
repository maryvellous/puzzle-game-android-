# AGENTS.md — Lava Blobs

- Consultare ramo di lavoro e [README](README.md). Il solo progetto Android è app/.
- Fonti operative: [stato tecnico](docs/TECHNICAL_ROADMAP.md), [specifica audio](docs/AUDIO_ENGINE_V2_MATERIAL_BLOOP.md), [piano prodotto e playtest](docs/PRIVATE_PLAYTEST.md). La storia Git conserva gli esperimenti precedenti.
- Baseline approvata 29 novembre 2026: PR #27, UI Preview #31, 59.8 FPS con 11–15 blob sul Redmi (shape 15); CI completa #289 e preview #33 verdi. Ripartire da main dopo il merge, leggere [piano recupero prestazioni](docs/PERFORMANCE_RECOVERY_PLAN.md) e [playtest](docs/PRIVATE_PLAYTEST.md). Fase 3 sospesa: non ottimizzare ulteriormente senza evidenze. Prossimi temi: tutorial contestuale, bilanciamento, musica, collaudo pacchetto normale e consegna privata.
- Preservare solver, comportamento sonoro, campioni, fusioni complete, salvataggi. UI, silhouette dei contenitori e bilanciamento possono evolvere intenzionalmente: distinguere modifiche di prodotto da refactor. Non disattivare gate per far passare cambiamenti.
- Commit mirati, test proporzionati; distinguere codice scritto, CI, collaudo dispositivo e distribuzione. JDK 17, SDK 35, Gradle 8.9.
- Nessun force-push, merge o pubblicazione non autorizzati; non esporre segreti, non cancellare dati utente. CI lava-blobs.yml, consegna firmata manuale su main, artifact-only per default. Non distribuire preview debug o campioni audio come sound pack.
