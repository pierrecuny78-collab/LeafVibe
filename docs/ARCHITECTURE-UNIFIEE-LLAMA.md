# Architecture cible — LeafVibe unifié + Llama local

Statut : décision d'architecture et plan de migration. Ce document ne prétend pas que la migration ou l'intégration Llama est déjà réalisée.

## Décision produit

LeafVibe devient l'unique application à ouvrir. Elle contient exactement quatre espaces internes :
1. **LeafSoul** — situation personnelle, émotions, besoins et notes.
2. **LeafPulse** — énergie, rythme, habitudes et actions.
3. **LeafDream** — idées, envies, créativité et projets.
4. **LeafExplore** — intérêts, découvertes, capacités perçues et expériences.

Chaque tuile ouvre une page interne de LeafVibe. Les pages ne lancent pas les anciens APK LeafSoul, LeafPulse, LeafDream ou LeafExplore. Les anciens modules sont des sources à migrer progressivement, pas des applications à ouvrir dans le parcours cible.

Chaque page commence par des actions principales permettant de décrire/évaluer la situation, puis propose une note libre. Les réponses et notes restent consultables et modifiables. Un bilan transversal peut relier les quatre espaces, mais doit distinguer explicitement :
- faits saisis par l'utilisateur ;
- observations calculées à partir des données ;
- hypothèses/suggestions de Llama ;
- actions proposées, acceptées, réalisées ou ignorées.

Aucune page ni analyse ne pose de diagnostic médical ou psychologique. Les interprétations de Llama sont des pistes à vérifier, jamais des faits.

## Cible technique

- Une seule application Android LeafVibe, avec navigation interne à quatre pages.
- Kotlin, Jetpack Compose et Material 3 pour la nouvelle interface.
- Architecture en couches : UI / ViewModels / domaines / dépôts / stockage.
- Base locale Room commune avec séparation logique par domaine (Soul, Pulse, Dream, Explore) et historique transversal.
- Les données sont locales par défaut, hors ligne, sans compte obligatoire.
- Export/import JSON versionné et sauvegarde restaurable.
- Les anciens modules Java Android Views restent présents pendant la migration afin de préserver les fonctionnalités et les icônes ; ils ne sont pas déclarés supprimés tant que l'app unique n'a pas remplacé et validé leur contenu.

## Llama : ordinateur + téléphone, avec basculement automatique

### Ordinateur (moteur prioritaire lorsqu'il est disponible)
- Exécuter un moteur local compatible, par exemple Ollama ou llama.cpp server, sur l'ordinateur de l'utilisateur.
- Exposer l'API uniquement sur le réseau local de confiance, avec port configurable et authentification/token si le moteur le permet.
- Le moteur ne doit pas être publié directement sur Internet ni exposé par redirection de port.
- LeafVibe découvre ou mémorise explicitement l'adresse du moteur local et vérifie sa disponibilité avant chaque session.

### Téléphone (secours local)
- Intégrer un moteur mobile local (cible technique : llama.cpp via JNI/NDK ou runtime Android compatible) et un modèle GGUF quantifié adapté à la mémoire disponible.
- Sur un téléphone à mémoire limitée, proposer un modèle compact, limiter le contexte et permettre à l'utilisateur de télécharger/retirer le modèle. Ne jamais supposer que le modèle est déjà installé.
- Si l'ordinateur n'est pas joignable, si le délai expire ou si le serveur répond en erreur, basculer vers le modèle local du téléphone lorsque celui-ci est prêt.

### Ordre de sélection et transparence
1. Tester le moteur ordinateur connu sur le réseau local.
2. S'il répond, l'utiliser et afficher « Llama — ordinateur ».
3. Sinon, vérifier le moteur local du téléphone et afficher « Llama — téléphone ».
4. Si aucun moteur n'est prêt, garder toutes les pages, notes et historiques disponibles et afficher clairement « Analyse IA indisponible » ; ne pas simuler une réponse.
5. Revenir au moteur ordinateur lors d'une prochaine requête lorsque sa disponibilité est confirmée. Ne pas interrompre une réponse en cours sans prévenir.

Les réglages permettent de choisir « Automatique », « Ordinateur uniquement » ou « Téléphone uniquement », de tester la connexion et de consulter le moteur actif. Aucun contenu privé n'est envoyé à l'ordinateur sans consentement explicite et indication claire de la destination. Le mode téléphone reste local.

## Flux de données entre les quatre pages

- Les quatre domaines partagent un identifiant de profil local et des événements horodatés.
- Un bilan transversal lit uniquement les catégories autorisées par l'utilisateur.
- Les suggestions de transfert sont proposées avec aperçu et destination ; aucune modification d'une autre page n'est appliquée sans validation.
- Une note peut être liée à plusieurs domaines sans être dupliquée.
- L'utilisateur peut corriger, supprimer ou exclure une information du bilan.

## Migration sans perte

1. Créer le module unique `:app` et le socle Kotlin/Compose/Material 3.
2. Construire le hub LeafVibe et les quatre pages internes avec navigation, actions de situation et note libre.
3. Migrer les fonctions et données de chaque ancien module en conservant les comportements déjà livrés (journaux, historique, recherche, export/import, routines, canevas et quêtes).
4. Ajouter Room et un importateur depuis les sauvegardes JSON existantes ; vérifier doublons et compteurs avant toute suppression.
5. Ajouter le service Llama ordinateur, puis le moteur local Android et le basculement.
6. Modifier GitHub Actions pour produire une seule APK LeafVibe, exécuter les tests et publier les sommes SHA-256.
7. Ne retirer les anciens modules APK qu'après comparaison fonctionnelle et validation de l'APK unique sur téléphone.

## Critères d'acceptation

- Une seule icône/app LeafVibe ouvre le produit.
- Les quatre tuiles ouvrent quatre pages internes ; aucune ne lance un autre APK.
- Chaque page propose les actions de situation, une note libre, son historique et un état de progression.
- Le bilan global explique la provenance de chaque élément et distingue observation et hypothèse.
- Le basculement ordinateur/téléphone est testé avec ordinateur disponible, ordinateur hors ligne, délai dépassé, modèle mobile absent et deux moteurs indisponibles.
- Les notes restent utilisables sans réseau ni moteur IA.
- Les données ne quittent pas le téléphone sans consentement explicite.
- L'APK unique est compilée par CI et testée sur un appareil Android réel avant d'être annoncée comme validée.

## Hors périmètre de la première étape

- Pas de cinquième application ni de produit nommé LeafFlow.
- Pas de lancement des quatre APK séparées depuis les pages.
- Pas de cloud obligatoire, de compte obligatoire, de télémétrie intrusive ou de diagnostic.
