# LeafVibe 0.7.0 — fonctions signatures

## Principes de conception
Les applications connues servent de références fonctionnelles, sans recopier leur interface ni leur modèle commercial. LeafVibe conserve quatre expériences séparées, une identité visuelle par application, une base commune, le fonctionnement hors ligne et la maîtrise locale des données.

## Inspirations et adaptation
- Daylio : capture rapide, humeur, activités, journal et visualisation. LeafSoul s'en inspire pour le journal personnel, mais ajoute un parcours guidé de transition en trois étapes.
- Finch : petites actions de soin personnel et progression douce. LeafPulse propose une pause à durée choisie, sans série punitive.
- Outils de créativité et tableaux d'idées : LeafDream introduit un générateur d'associations inattendues et un canevas de développement.
- Aventures à étapes et missions ludiques : LeafExplore ajoute un choix thématique pour proposer une mission adaptée à l'envie du moment.

## Fonctions livrées

### LeafSoul
Le parcours guidé demande d'abord d'accueillir et nommer son état, puis de choisir une direction (apaisement, élan, lien, clarté ou distraction douce), et enfin propose une petite action. L'utilisateur peut interrompre le parcours. Le texte n'est placé dans le journal que s'il choisit explicitement de le noter.

### LeafPulse
L'utilisateur choisit une pause de 1, 2 ou 5 minutes. Le compte à rebours est annulé lorsque la fenêtre se ferme pour éviter un minuteur fantôme.

### LeafDream
Deux banques de mots sont combinées aléatoirement pour produire un défi créatif. Le résultat ouvre un canevas libre avec des questions pour prolonger l'idée.

### LeafExplore
Le sélecteur thématique propose curiosité, créativité, mouvement doux, apprentissage, lien humain ou observation, puis tire une mission courte dans le thème choisi.

## Qualité et limites
- Les fonctions sont locales et ne requièrent pas de compte.
- Aucun parcours ne constitue un diagnostic ni un traitement.
- Les missions de mouvement sont optionnelles et adaptables.
- La CI vérifie la présence des fonctions, la cohérence des quatre icônes et compile les APK.
- Un build réussi ne remplace pas un test manuel sur Galaxy A15.
