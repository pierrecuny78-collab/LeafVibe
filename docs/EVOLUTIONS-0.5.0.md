# LeafVibe — évolutions 0.5.0

## Une identité cohérente, quatre outils réellement différents

Chaque application conserve son icône adaptative propre (symbole et palette dédiés) et affiche la même ressource `R.mipmap.ic_launcher` dans son en-tête. Le pictogramme visible dans l'application est donc celui du lanceur Android.

## Fonctions ajoutées

### Socle commun
- Tableau de bord privé calculé à partir du journal local : total des éléments, activité sur les sept derniers jours, moyenne des évaluations.
- Historique plus explicite : date, catégorie/type, texte et score.
- Aucun compte, serveur ou envoi automatique ajouté.

### LeafSoul
- Sélection multiple de besoins personnels (repos, sécurité, écoute, lien social, autonomie, clarté, reconnaissance, mouvement, créativité).
- Les besoins choisis sont ajoutés au texte du moment avant enregistrement.

### LeafPulse
- Routine quotidienne à cinq actions simples.
- Cases cochables, compteur de progression et sauvegarde locale par date.
- Les tâches ne sont pas imposées et ne créent pas de série punitive.

### LeafDream
- Catégories d'idées : idée libre, projet, rêve, inspiration, apprentissage, fabrication.
- La catégorie sélectionnée est enregistrée comme type de journal et visible dans l'historique.

### LeafExplore
- Parcours personnel en trois étapes.
- Progression cochable, persistante localement, avec réinitialisation confirmée.

## Vérifications et limites

- Les ressources icône de chaque application sont conservées et utilisées dans l'en-tête.
- Les nouvelles données de routine et de progression utilisent le stockage privé Android de chaque application.
- La compilation CI est la vérification suivante ; les interactions Android et le rendu sur Galaxy A15 nécessitent un test réel.
- Les tableaux visuels riches, calendriers, pièces jointes, filtres avancés et tests automatisés restent à développer.
