# LeafVibe — évolutions 0.4.0

## Échanges contrôlés entre applications

Les quatre applications Leaf acceptent désormais un partage Android de type texte.
- Chaque écran propose « Partager un contenu avec un autre Leaf ».
- Android affiche son sélecteur de partage : l'utilisateur choisit l'application destinataire.
- L'application destinataire affiche une confirmation avant d'insérer le texte dans son éditeur.
- Le texte reçu n'est jamais enregistré automatiquement : il faut encore choisir de l'enregistrer.
- Les contenus sont limités à 10 000 caractères et l'aperçu de confirmation est tronqué.

Cette passerelle repose sur `LeafHandoff` dans `leafcore`. Elle utilise le mécanisme de partage Android standard et ne nécessite ni compte, ni serveur, ni connexion réseau.

## Durcissement du journal

- Plafond de 5 000 entrées par application : les plus anciennes sont retirées lors d'un nouvel ajout au-delà du plafond.
- Limite de 10 000 caractères pour un texte ajouté ou modifié.
- Les imports ignorent les textes vides ou trop longs et restent limités au plafond existant.
- Les données restent dans le stockage privé de chaque application ; le partage inter-application est une action explicite.

## Limites connues et prochaines étapes

- Le partage Android dépend des applications installées et de la sélection faite dans le sélecteur système.
- Les données ne sont pas encore synchronisées entre les journaux : le partage insère un brouillon dans l'éditeur de destination.
- Pas de synchronisation cloud, d'IA, de géolocalisation ou de réseau ajouté.
- Les APK doivent encore être installés et testés sur un appareil réel, notamment pour vérifier le sélecteur Android et les quatre icônes.
- Les prochaines évolutions prioritaires : tableaux de bord dédiés, calendrier/timeline, catégories personnalisables, pièces jointes locales et tests automatisés du format de sauvegarde.
