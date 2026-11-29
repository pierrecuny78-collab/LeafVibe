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


## Version 0.6.0 — tableaux de bord, recherche et parcours personnalisés

- Les quatre applications affichent un tableau de bord vivant avec le volume du journal, les entrées des sept derniers jours et une moyenne d'évaluation.
- Recherche instantanée dans l'historique par date, catégorie et texte.
- Une entrée enregistrée peut être partagée vers un autre Leaf depuis son menu, avec le sélecteur Android et une confirmation à la réception.
- Les sauvegardes JSON passent au schéma 2 : elles conservent aussi les réglages Leaf pris en charge. Les imports de schéma 1 restent acceptés et les préférences locales déjà présentes ne sont pas écrasées.
- LeafPulse : routine quotidienne personnalisable (jusqu'à 10 actions), cases liées au nom de l'action et pause chronométrée annulée à la fermeture.
- LeafDream : catégorie d'idée mémorisée et canevas de projet en étapes.
- LeafExplore : quêtes personnalisables de 2 à 8 étapes, progression locale et réinitialisation.
- Chaque application conserve son icône de lancement propre, réutilisée dans l'en-tête. Le contrôle CI vérifie que les quatre icônes de base sont distinctes et que les liens de partage sont présents.

La version reste locale et hors ligne. Les fonctionnalités de géolocalisation, cartes, tableaux graphiques déplaçables et pièces jointes restent dans la feuille de route. La compilation CI et les contrôles statiques ne remplacent pas un test manuel sur téléphone.


## Version 0.7.0 — quatre outils plus spécialisés

- **LeafSoul** : parcours guidé en trois temps pour accueillir son état actuel, choisir une direction souhaitée et sélectionner une petite action. Le parcours ne promet pas de supprimer une émotion et laisse la possibilité de s'arrêter.
- **LeafPulse** : minuteur de pause au choix (1, 2 ou 5 minutes), annulé dès la fermeture.
- **LeafDream** : générateur d'associations inattendues pour débloquer la créativité, avec un canevas pour développer la piste.
- **LeafExplore** : missions de découverte classées par curiosité, créativité, mouvement doux, apprentissage, lien humain ou observation.
- Les quatre applications restent autonomes, hors ligne, avec leurs icônes de lanceur propres également affichées dans leur interface.
- Le contrôle CI vérifie la présence de ces quatre nouvelles fonctions avant la compilation.

Références de conception : [Daylio](https://daylio.net/) pour la capture d'humeur et les activités ; [Habitica](https://habitica.com/) pour les actions et la progression ludique. LeafVibe adapte ces idées à un usage personnel, sans classement social, pression de série ou partage automatique.
