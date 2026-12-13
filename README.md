# LeafVibe

LeafVibe est l'application centrale de l'écosystème Leaf. Cette branche contient une APK unifiée **LeafVibe** avec quatre espaces internes : LeafSoul, LeafPulse, LeafDream et LeafExplore. Les quatre anciennes APK autonomes sont conservées comme applications de compatibilité et destinataires possibles des transferts.

## APK produites par la CI

- `LeafVibe-v1.0.0.apk` : application centrale, quatre pages internes, discussions Lama, prompts et carnets chiffrés.
- `LeafSoul-v0.7.0.apk`, `LeafPulse-v0.7.0.apk`, `LeafDream-v0.7.0.apk`, `LeafExplore-v0.7.0.apk` : anciennes applications autonomes, conservées pour consulter leurs carnets et recevoir des notes transférées.
- `LeafVibe-5-APKs.zip` : archive des cinq APK et de leurs sommes SHA-256.

## Discussion avec Lama

- Aucun appel au moteur n'est effectué à l'ouverture d'une page.
- L'utilisateur choisit une page, un prompt prédéfini, écrit sa question puis appuie sur **Démarrer la discussion**.
- Le bouton **Reset** efface le brouillon et la réponse affichée ; il ne démarre aucun traitement.
- Les prompts couvrent la réponse claire, l'approfondissement, la reformulation, les exemples quotidiens et le plan d'action.
- La connexion se configure séparément : serveur local Termux, Wi-Fi vers une IP privée du réseau local, données mobiles ou adresse HTTPS.
- Le bouton de test effectue uniquement un GET `/health` et ne lance pas de conversation.

### Démarrage automatique de Lama depuis la discussion à quatre

LeafVibe vérifie d'abord `http://127.0.0.1:8080/health`. Si Lama n'est pas actif, le bouton d'envoi de la discussion commune demande à Termux d'exécuter `~/bin/leaf-lama-start.sh`, puis attend que le serveur soit prêt. Aucun démarrage n'a lieu à l'ouverture de l'application ou lors d'un reset.

Préparation unique dans Termux : activer `allow-external-apps = true` dans `~/.termux/termux.properties`, puis rendre `~/bin/leaf-lama-start.sh` exécutable. Dans Android, autoriser LeafVibe à exécuter des commandes dans Termux. Termux doit être installé.

### Discussion multi-champs et orientation

L'écran de discussion commune propose cinq champs (question principale, contexte, détails, résultat souhaité, précisions) et un choix de style de réponse. Les champs remplis sont envoyés ensemble uniquement après appui sur **Envoyer les éléments à Lama**. Lama fournit une réponse et suggère LeafSoul (émotions/besoins), LeafPulse (énergie/rythme/habitudes), LeafDream (créativité/projets) ou LeafExplore (découverte/apprentissage). La proposition n'est pas un transfert automatique : l'utilisateur confirme et choisit l'application Leaf autonome installée dans le sélecteur de transfert. Les notes et l'historique restent dans le stockage chiffré de LeafVibe jusqu'à cette action.

Les quatre APK autonomes restent des applications distinctes à installer sur Android. Le transfert s'appuie sur le partage Android `ACTION_SEND` vers le package correspondant ; elles ne partagent pas automatiquement une base de données. Le premier test doit confirmer que chaque APK installée reçoit bien le texte.

Le choix « Proposer un schéma » demande au modèle local un schéma textuel Mermaid. Le modèle Qwen utilisé par llama.cpp est un modèle texte : il ne génère pas lui-même un fichier image. Une génération d'image réelle nécessitera un moteur d'image séparé ou un service compatible, qui n'est pas inclus dans cette version.

### Adresse locale sur le téléphone

Pour un serveur llama.cpp lancé dans Termux sur le même téléphone :

```text
http://127.0.0.1:8080/v1/chat/completions
```

Dans ce cas, le trafic passe par la boucle locale et ne nécessite pas de sélection Wi-Fi.

Pour un serveur sur un ordinateur du même réseau, choisir Wi-Fi et saisir son IP privée, par exemple :

```text
http://192.168.1.20:8080/v1/chat/completions
```

HTTP est limité par l'application aux adresses de boucle locale et aux IP privées/lien-locales. HTTPS est accepté pour les autres hôtes. Ne pas exposer un serveur llama.cpp sans protection à Internet, ne pas configurer de redirection de port et utiliser uniquement un réseau local de confiance.

**Limite actuelle :** le moteur Llama n'est pas embarqué dans l'APK. LeafVibe se connecte à un serveur compatible llama.cpp / API OpenAI. Le serveur doit être démarré séparément. La génération d'une image de schéma n'est pas fournie par cette API texte ; les détails peuvent être reformulés et structurés en texte.

## Notes et transferts

Chaque page dispose d'un carnet local chiffré. Les catégories sont Question, Réponse, Détails / reformulation et Exemples concrets. Le carnet permet de créer, modifier, partager, transférer vers une ancienne APK Leaf installée et supprimer une note. Le transfert affiche une confirmation et transmet les champs structurés lorsque disponibles.

Les données de LeafVibe sont stockées avec Android Keystore et EncryptedSharedPreferences. En cas d'indisponibilité du coffre, l'application échoue sans basculer vers un stockage en clair.

## Build et validation

- Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17, compileSdk 35, minSdk 23.
- GitHub Actions exécute les vérifications, compile les cinq APK, vérifie les fichiers produits et publie les APK, l'archive ZIP et les SHA-256.
- Une compilation CI ne remplace pas un essai d'installation et de connexion Lama sur le Galaxy A15 réel.
