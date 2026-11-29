# Roadmap LeafVibe

## Livré

### 0.2.0 — Socle hors ligne
- [x] Quatre APK indépendantes avec identités graphiques distinctes.
- [x] Capture rapide, historique local, échelle subjective.
- [x] Navigation vers les autres applications installées.

### 0.3.0 — Contrôle des données
- [x] Modification et suppression individuelle des entrées.
- [x] Export/import JSON par le sélecteur de fichiers Android.
- [x] Fusion sans doublons d'identifiants, avec confirmation.
- [x] Limites de taille et validation du schéma.

### 0.4.0 — Passerelles entre Leaf
- [x] Partage Android de texte vers une application compatible.
- [x] Confirmation à la réception avant insertion dans le brouillon.
- [x] Aucun transfert privé automatique.

### 0.5.0 — Premiers outils spécifiques
- [x] Tableau de bord local et indicateurs du journal.
- [x] Besoins personnels dans LeafSoul.
- [x] Routine quotidienne dans LeafPulse.
- [x] Catégories d'idées dans LeafDream.
- [x] Progression de quête dans LeafExplore.

### 0.6.0 — Organisation et continuité
- [x] Recherche instantanée dans les historiques des quatre applications.
- [x] Partage d'une entrée déjà enregistrée depuis son menu.
- [x] Sauvegarde JSON des préférences fonctionnelles en plus du journal.
- [x] Fusion de sauvegarde qui préserve les réglages locaux déjà présents.
- [x] Routine LeafPulse personnalisable jusqu'à dix actions.
- [x] Canevas de projet et catégorie persistante dans LeafDream.
- [x] Quêtes LeafExplore personnalisables de deux à huit étapes.
- [x] Vérifications statiques CI sur les intégrations et les quatre icônes distinctes.

## Livré — 0.7.0
- [x] LeafSoul : parcours guidé de transition émotionnelle en trois étapes, sans injonction à aller mieux.
- [x] LeafPulse : pauses chronométrées de 1, 2 ou 5 minutes, arrêtées à la fermeture.
- [x] LeafDream : générateur d'associations créatives inattendues.
- [x] LeafExplore : missions classées par six thèmes.
- [x] Contrôles CI des nouvelles fonctions et compilation des quatre APK.

## Prochaines versions

### 0.7.0 — LeafSoul plus visuel
- [ ] Calendrier émotionnel mensuel et vue « année en pixels ».
- [ ] Vocabulaire émotionnel et activités personnalisables.
- [ ] Tendances explicables, avec prudence sur les petits échantillons.
- [ ] Verrouillage facultatif de l'espace privé.

### 0.8.0 — LeafPulse plus complet
- [ ] Routines matin / journée / soir.
- [ ] Fréquences configurables et historique hebdomadaire.
- [ ] Minuteur fiable avec notifications facultatives et permission explicite.
- [ ] Modèles de routines modifiables.

### 0.9.0 — LeafDream atelier visuel
- [ ] Tableau d'idées en cartes déplaçables.
- [ ] Liens entre idées, projets, étapes et ressources.
- [ ] Ajout de photos/fichiers via le sélecteur Android.
- [ ] Vues tableau, liste et chronologie.

### 0.10.0 — LeafExplore aventures
- [ ] Collections de découvertes et carnet de lieux.
- [ ] Créateur d'aventures multi-étapes avec indices et questions.
- [ ] Carte et position uniquement avec permission et contrôle utilisateur.
- [ ] Parcours hors ligne et reprise d'une aventure.

### LeafFlow — interaction transversale
- [ ] Boîte de réception locale des contenus partagés.
- [ ] Transformer une idée LeafDream en action LeafPulse en un geste.
- [ ] Transformer une émotion LeafSoul en note ou activité sans diagnostic.
- [ ] Envoyer une quête LeafExplore vers LeafPulse comme routine temporaire.
- [ ] Historique commun facultatif, jamais activé sans consentement.

## Qualité et sécurité
- [x] Build CI des quatre APK et vérification des fichiers produits.
- [x] Contrôles statiques sur les passerelles, sauvegardes et icônes.
- [ ] Tests unitaires des imports, doublons, limites et données corrompues.
- [ ] Tests d'installation et d'utilisation sur Galaxy A15 (Android réel).
- [ ] Vérification d'accessibilité, tailles de texte et rotation.
- [ ] Vérification des scénarios de sauvegarde/restauration entre appareils.

## Principes non négociables
- Local-first, utilisable hors connexion.
- Pas de compte obligatoire, de télémétrie intrusive ni de partage automatique.
- Pas de diagnostic médical ou de promesse thérapeutique.
- Demander les permissions uniquement au moment où une fonction les nécessite.
- Ne pas déclarer une fonction testée sur téléphone avant un véritable essai.
