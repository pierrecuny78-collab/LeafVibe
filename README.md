# LeafVibe

LeafVibe est le produit central. La cible produit est **une seule application LeafVibe avec quatre pages internes** : LeafSoul, LeafPulse, LeafDream et LeafExplore. Il n'y aura pas de cinquième application ni de produit séparé nommé LeafFlow.

> **État de migration :** le dépôt contient actuellement quatre modules Android d'application séparés (LeafSoul, LeafPulse, LeafDream, LeafExplore), écrits en Java avec interfaces Android natives. La cible unifiée Kotlin / Jetpack Compose / Material 3 et l'intégration Llama décrites ci-dessous sont planifiées et ne doivent pas être considérées comme déjà livrées. Les modules existants sont conservés pendant la migration.

## Les quatre pages LeafVibe

| Page interne | Responsabilité |
|---|---|
| LeafSoul | Situation personnelle, émotions, besoins et notes |
| LeafPulse | Énergie, rythme, habitudes et actions |
| LeafDream | Idées, envies, créativité et projets |
| LeafExplore | Intérêts, découvertes et expériences |

Chaque page présente d'abord des actions principales pour décrire la situation, puis une note libre. Les quatre espaces alimentent un bilan transversal explicable et contrôlable. Les faits saisis, observations, hypothèses IA et actions réalisées restent clairement séparés.

## Llama sur ordinateur et téléphone

Le fonctionnement visé est local-first :
- **Ordinateur** : moteur local (Ollama ou llama.cpp server) prioritaire lorsqu'il est détecté sur le réseau local.
- **Téléphone** : moteur local Android de secours, avec modèle quantifié adapté à la mémoire.
- **Automatique** : test de l'ordinateur, basculement vers le téléphone en cas d'indisponibilité, puis retour à l'ordinateur lors d'une disponibilité confirmée.
- Si aucun moteur n'est prêt, les notes et les quatre pages continuent de fonctionner sans analyse IA. Aucune réponse IA n'est simulée.

Le serveur ordinateur ne doit pas être exposé à Internet. L'envoi de notes à l'ordinateur doit être annoncé et soumis au consentement. Les analyses Llama ne posent aucun diagnostic.

## Architecture cible

Kotlin, Jetpack Compose, Material 3, navigation interne, Room local, import/export JSON et un seul APK Android LeafVibe. Voir [architecture unifiée et Llama](docs/ARCHITECTURE-UNIFIEE-LLAMA.md).

## État technique actuel

- Modules présents : `:LeafSoul`, `:LeafPulse`, `:LeafDream`, `:LeafExplore` et `:leafcore`.
- Les quatre modules applicatifs sont actuellement des APK séparées ; leurs interfaces sont des activités Java Android Views.
- Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17, compileSdk 35, minSdk 23.
- GitHub Actions construit actuellement quatre APK debug et les publie en artefact.
- La migration vers un seul APK n'est pas encore réalisée sur cette branche de travail.

## Historique fonctionnel existant

Les anciens modules ont déjà des journaux locaux, échelles subjectives, historiques, recherche, export/import JSON, routines, canevas de projet, quêtes et dialogues guidés. Ces fonctions doivent être préservées lors de la migration, pas simplement supprimées.

