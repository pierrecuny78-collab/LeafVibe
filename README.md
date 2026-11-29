# LeafVibe

Monorepo Android : quatre applications indépendantes, une base technique commune.

| APK | Modules | Objectif |
|---|---|---|
| LeafSoul | LeafMood + LeafMind | Humeur, émotions, pensées, connaissance de soi |
| LeafPulse | LeafMotion + LeafAlive | Énergie, mouvement, activités, bien-être quotidien |
| LeafDream | LeafDream | Imagination, créativité, rêves et projets |
| LeafExplore | LeafDiscovery + LeafQuest + LeafAdventure + LeafJourney | Découvertes, défis, aventures et parcours personnel |

## Principes
- Local-first et utilisable hors connexion.
- Aucune inscription obligatoire.
- Données privées stockées sur l'appareil.
- Sauvegarde/export JSON prévu dans la feuille de route.
- Aucune culpabilisation ni diagnostic médical.
- APK installables séparément.

## Build
Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17, compileSdk 35, minSdk 23.
GitHub Actions compile les quatre variantes debug sur chaque push et à la demande.
