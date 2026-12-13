# Architecture cible — LeafVibe unifié + Llama Android et PC

Statut : architecture décidée et plan de migration. La migration de l'application et les moteurs Llama ne sont pas encore implémentés ni compilés.

## Décision confirmée

- **Priorité immédiate : Android**, directement sur le Samsung Galaxy A15.
- **Préparation parallèle : PC**, comme moteur complémentaire facultatif, sans rendre le PC obligatoire.
- **Produit final : une seule application Android LeafVibe**, avec quatre espaces internes et leurs icônes originales. Les anciennes APK ne doivent pas être lancées depuis l'interface finale.

## Les quatre espaces internes

1. **LeafSoul** — émotions, situation personnelle, besoins et notes.
2. **LeafPulse** — énergie, rythme, habitudes et actions.
3. **LeafDream** — idées, envies, créativité et projets.
4. **LeafExplore** — intérêts, découvertes, capacités perçues et expériences.

Chaque tuile ouvre une page interne de LeafVibe. Les modules Android actuels servent de base de migration afin de préserver leurs fonctions, contenus et icônes. Ils ne sont pas supprimés avant validation de l'application unique.

Chaque page conserve ses actions principales, ses notes libres, son historique consultable/modifiable et son export/import. Les notes manuscrites au doigt ou au stylet pourront compléter la saisie texte, sans remplacer celle-ci.

## Llama : Android d'abord, PC préparé en complément

### Mode Android — fonctionnement principal
- Préparer un moteur local Android, avec llama.cpp via JNI/NDK ou un runtime Android compatible.
- Prévoir un modèle GGUF quantifié compact, téléchargé séparément depuis les réglages plutôt qu'intégré dans l'APK (le modèle serait trop volumineux pour une APK légère).
- Sur le Galaxy A15 et ses 4 Go de RAM, commencer par un modèle de petite taille, limiter le contexte et proposer un réglage de consommation mémoire. Les performances et la compatibilité devront être mesurées sur l'appareil réel.
- Les notes, historiques et bilans restent accessibles hors ligne, même si le modèle n'est pas installé ou si l'analyse IA est désactivée.
- Afficher clairement l'état : « Llama sur ce téléphone », « modèle à télécharger », « chargement » ou « analyse indisponible ».

### Mode PC — préparation complémentaire
- Préparer un petit service local compatible avec Ollama ou llama.cpp server sur l'ordinateur.
- Prévoir une configuration manuelle de l'adresse locale, un test de connexion et un choix explicite du modèle.
- Le PC peut exécuter un modèle plus lourd et servir de moteur complémentaire lorsque l'utilisateur l'active.
- Ne pas exposer le serveur à Internet, ne pas configurer de redirection de port et ne pas envoyer de données sans consentement explicite.
- Le mode PC ne doit jamais être nécessaire au fonctionnement quotidien de LeafVibe.

### Choix du moteur et confidentialité
- Réglage initial : **Téléphone uniquement**.
- Modes disponibles à terme : « Téléphone uniquement », « PC uniquement » et « Demander à chaque fois ». Pas de bascule silencieuse.
- Avant un envoi au PC, afficher la destination et un aperçu des informations qui seront transmises ; demander confirmation à chaque session ou selon une autorisation explicite révocable.
- Le bilan doit distinguer les faits saisis, les observations calculées et les hypothèses/suggestions de Llama. Les suggestions ne sont jamais présentées comme des faits ni comme un diagnostic médical ou psychologique.

## Analyse transversale des quatre espaces

Le bilan LeafVibe peut relier les informations autorisées provenant des quatre pages et faire ressortir :
- besoins et priorités exprimés ;
- émotions et variations déclarées ;
- actions souhaitées, réalisées ou abandonnées ;
- idées, envies et découvertes qui se recoupent ;
- contradictions ou informations manquantes à clarifier ;
- suggestions concrètes, classées par utilité et faisabilité.

L'utilisateur choisit les pages et périodes incluses. Chaque suggestion peut être acceptée, modifiée, ignorée ou supprimée. Aucun transfert entre pages ne se fait sans aperçu et validation.

## Cible technique de l'application unique

- Créer un module Android unique `:app`, avec Kotlin, Jetpack Compose et Material 3.
- Construire un accueil LeafVibe et quatre pages internes.
- Garder les quatre icônes existantes comme icônes des tuiles ; créer une icône principale LeafVibe seulement si elle existe déjà dans les ressources ou après validation.
- Organiser le code en UI, ViewModels, domaines, dépôts et stockage.
- Utiliser une base locale Room commune, avec séparation logique Soul, Pulse, Dream et Explore.
- Conserver import/export JSON versionné et prévoir la migration des sauvegardes existantes.
- Conserver les modules Java actuels pendant la migration pour ne perdre aucune fonctionnalité.

## Plan de réalisation

1. Cartographier les fonctionnalités, données, ressources et icônes des quatre modules existants.
2. Créer le socle `:app` et le hub LeafVibe avec navigation interne.
3. Migrer les quatre espaces et leurs fonctions sans supprimer les modules sources.
4. Ajouter le stockage commun et l'import des données JSON, avec contrôle des doublons.
5. Intégrer le moteur Llama Android et son téléchargement/gestion de modèle.
6. Préparer le service PC local et l'écran de connexion facultative.
7. Ajouter les consentements, l'aperçu des données envoyées et les tests hors ligne.
8. Modifier GitHub Actions pour produire **une seule APK LeafVibe**, avec tests et sommes SHA-256.
9. Comparer les fonctionnalités et icônes, puis tester l'APK sur le Galaxy A15 avant de la déclarer prête.

## Critères d'acceptation

- Une seule APK installable nommée LeafVibe.
- Quatre pages internes accessibles depuis l'accueil, avec leurs icônes originales.
- Aucun lancement des anciennes APK depuis les pages.
- Notes, historiques, recherche, sauvegardes et fonctions existantes conservés.
- Llama fonctionne sur Android sans PC ni connexion Internet une fois le modèle téléchargé.
- Le PC est un complément optionnel, activé explicitement.
- Aucun contenu personnel n'est envoyé au PC sans aperçu et accord.
- Les états sans modèle, sans réseau, mémoire insuffisante et moteur indisponible sont gérés honnêtement.
- APK compilée par CI et testée sur appareil réel avant annonce de validation.

## Hors périmètre

- Pas de cinquième espace ni d'application nommée LeafFlow.
- Pas de cloud ou de compte obligatoire.
- Pas de partage automatique ni de diagnostic.
