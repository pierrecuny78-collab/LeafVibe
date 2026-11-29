# LeafVibe — évolutions 0.3.0

## Données personnelles (implémenté)
- Modifier le texte d'une entrée sans toucher à son niveau.
- Supprimer une entrée après confirmation.
- Exporter les données locales au format JSON via le sélecteur de documents Android.
- Importer un fichier JSON après confirmation et aperçu du nombre d'entrées.
- Import fusionnant les entrées : identifiants déjà présents ignorés, aucune donnée existante remplacée.
- Limite de lecture import : 2 Mio ; limite locale : 5 000 entrées.
- Version de schéma explicite (1), validation des champs et limitation des scores à 1–5.
- Aucune permission de stockage globale nécessaire : Android Storage Access Framework donne accès uniquement au fichier choisi par l'utilisateur.

## Interactions inter-applications
- Chaque APK garde son stockage privé.
- Les raccourcis lancent une autre APK si elle est installée.
- Aucun accès silencieux aux journaux des autres applications.
- Le partage de données entre applications restera explicite, sélectionné et confirmé par l'utilisateur.

## À traiter ensuite
1. Migrer le stockage JSON/SharedPreferences vers Room avec migration et tests.
2. Ajouter recherche, filtres, favoris et catégories.
3. Ajouter export CSV/PDF facultatif et restauration avec aperçu détaillé.
4. Mettre en place des tests unitaires et instrumentation (import corrompu, doublons, texte Unicode, fichiers trop gros, rotation).
5. Améliorer l'accessibilité et le parcours de première ouverture.
6. Proposer des suggestions contextuelles entre Leaf sans transmission automatique de notes.
