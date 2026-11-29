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

## Version 0.2.0 — interactive offline MVP
All four apps now have quick prompts, a private timestamped journal, a subjective 1–5 scale, newest-first history, confirmed clear-history, and shortcuts to the other installed Leaf apps. App backup is disabled until manual export/import is ready.

See [architecture and privacy](docs/ARCHITECTURE.md) and [roadmap](docs/ROADMAP.md).

## Version 0.3.0 — gestion des données personnelles
Les quatre applications proposent désormais la modification et la suppression individuelles des entrées, ainsi que l'export et l'import JSON par le sélecteur de fichiers Android. L'import fusionne les données, ignore les identifiants déjà présents et demande confirmation. Voir [évolutions 0.3.0](docs/EVOLUTIONS-0.3.0.md) et [roadmap](docs/ROADMAP.md).

## Version 0.3.0 — quatre expériences Leaf enrichies
- LeafSoul : pause guidée par les cinq sens et choix d'un besoin immédiat.
- LeafPulse : générateur de micro-actions et pause chronométrée.
- LeafDream : déclencheurs créatifs et canevas de mini-projet.
- LeafExplore : générateur de mini-quêtes et checklist de sortie.
- Chaque application affiche désormais dans son interface le même logo que son icône Android.
- Les quatre APK passent en version 0.3.0. GitHub Actions vérifie la présence des quatre fichiers et publie leurs empreintes SHA-256.

Étude et décisions produit : [Recherche et design 0.3.0](docs/RECHERCHE-ET-DESIGN-0.3.0.md).


## Version 0.5.0 — expérience enrichie

- Tableau de bord local dans chacune des quatre applications : nombre d'éléments, activité sur les sept derniers jours et moyenne des évaluations.
- LeafSoul : sélection de besoins personnels en multi-sélection.
- LeafPulse : routine quotidienne à cases à cocher, progression et conservation locale par journée.
- LeafDream : collections d'idées (idée libre, projet, rêve, inspiration, apprentissage, fabrication) ; la catégorie est conservée dans le journal.
- LeafExplore : progression de quête en trois étapes, sauvegardée localement et réinitialisable.
- Historique : affichage du type/catégorie de chaque élément.
- Les quatre applications réutilisent chacune leur propre ressource `R.mipmap.ic_launcher` dans l'en-tête, identique à l'icône du lanceur Android.

Les fonctions restent hors ligne. La compilation Android ne remplace pas un essai d'installation sur appareil réel.
