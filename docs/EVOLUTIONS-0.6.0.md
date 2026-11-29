# LeafVibe 0.6.0 — journal, parcours et échanges

## Recherche produit

Les références consultées servent de repères de conception, pas de modèles à recopier :
- Daylio présente une capture rapide, un calendrier, des activités personnalisables et des statistiques ; LeafSoul évolue vers un suivi simple, local et non médical.
- Fabulous organise les habitudes en routines et checklists ; LeafPulse ajoute des routines librement modifiables sans série punitive.
- Milanote rassemble notes, images, recherches et tâches dans des tableaux ; LeafDream prépare la transformation des idées en projets structurés avant l'atelier visuel.
- Geocaching Adventure Lab utilise des aventures guidées en plusieurs lieux, avec des étapes ordonnées ou libres ; LeafExplore apporte un créateur de quêtes local avant l'ajout futur de cartes et de lieux.

## Améliorations réellement ajoutées

### Base commune
- Tableau de bord affiché au-dessus du contenu : nombre d'éléments, activité sur sept jours, moyenne des évaluations.
- Recherche instantanée dans les historiques, portant sur date, type et texte.
- Menu d'une entrée : modifier, partager vers un autre Leaf, supprimer.
- Le partage reste un partage Android explicite. Le destinataire confirme l'ajout au brouillon ; rien n'est sauvegardé automatiquement.
- Export JSON version 2 : journal + réglages Leaf pris en charge.
- Import compatible avec les anciens fichiers version 1 et les fichiers version 2.
- Les préférences déjà présentes sur le téléphone ne sont pas écrasées par une fusion d'import.

### LeafSoul
- Sélection des besoins personnels avant enregistrement.
- Historique recherchable et tableau de bord pour observer ses propres notes, sans interprétation médicale.

### LeafPulse
- Routine du jour modifiable, jusqu'à dix actions.
- Une action par ligne ; progression liée au libellé de l'action et conservée par date.
- Le minuteur de pause est annulé lorsque la fenêtre est fermée, pour éviter de laisser tourner un compte à rebours inutile.

### LeafDream
- Catégorie choisie conservée entre les ouvertures.
- Canevas plus complet : idée de départ, raison, résultat, étapes, ressources et date de revue.

### LeafExplore
- Quête personnalisable de deux à huit étapes.
- Progression cochable, sauvegardée localement et réinitialisable avec confirmation.

## Contrôles de livraison
- Script `scripts/verify-leafvibe.sh` : vérifie la présence des passerelles, tableaux de bord, sauvegardes, menus de partage, icônes dans les en-têtes et quatre icônes de lanceur distinctes.
- GitHub Actions exécute ce contrôle avant la compilation des quatre APK.
- La compilation n'est pas un test de fonctionnement sur appareil réel ; l'installation sur Galaxy A15 reste à valider.

## Limites assumées
- Les statistiques sont descriptives et ne démontrent aucune causalité.
- Les quêtes Explore actuelles sont locales ; aucune base de lieux ni carte en direct n'est incluse.
- LeafDream ne dispose pas encore d'un tableau de cartes déplaçables ou de pièces jointes.
- Le partage entre apps utilise le sélecteur Android, pas une synchronisation automatique.
