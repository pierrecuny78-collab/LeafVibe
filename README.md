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

Sur Android, LeafVibe vérifie d'abord `http://127.0.0.1:8080/health`. Si Lama n'est pas déjà actif, le bouton **Lancer une discussion à quatre** demande à Termux d'exécuter `~/bin/leaf-lama-start.sh`, attend le serveur puis lance les quatre réponses. Aucun démarrage n'est effectué à l'ouverture de LeafVibe, à l'ouverture d'une page ou avec Reset. Les demandes dans les pages individuelles ne démarrent pas le moteur automatiquement.

Préparation unique dans Termux :

```bash
mkdir -p ~/.termux
grep -q '^allow-external-apps = true

```text
http://127.0.0.1:8080/v1/chat/completions
```

Dans ce cas, le trafic passe par la boucle locale et ne nécessite pas de sélection Wi-Fi.

Pour un serveur sur un ordinateur du même réseau, choisir Wi-Fi et saisir son IP privée, par exemple :

```text
http://192.168.1.20:8080/v1/chat/completions
```

HTTP est limité par l'application aux adresses de boucle locale et aux IP privées/lien-locales. HTTPS est accepté pour les autres hôtes. Ne pas exposer un serveur llama.cpp sans protection à Internet, ne pas configurer de redirection de port et utiliser uniquement un réseau local de confiance.

**Limite actuelle :** le moteur Llama et le modèle GGUF ne sont pas embarqués dans l'APK. Ils restent installés dans Termux et sont démarrés à la demande par le bouton de discussion à quatre. La génération d'une image de schéma n'est pas fournie par cette API texte ; les détails peuvent être reformulés et structurés en texte.

## Notes et transferts

Chaque page dispose d'un carnet local chiffré. Les catégories sont Question, Réponse, Détails / reformulation et Exemples concrets. Le carnet permet de créer, modifier, partager, transférer vers une ancienne APK Leaf installée et supprimer une note. Le transfert affiche une confirmation et transmet les champs structurés lorsque disponibles.

Les données de LeafVibe sont stockées avec Android Keystore et EncryptedSharedPreferences. En cas d'indisponibilité du coffre, l'application échoue sans basculer vers un stockage en clair.

## Build et validation

- Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17, compileSdk 35, minSdk 23.
- GitHub Actions exécute les vérifications, compile les cinq APK, vérifie les fichiers produits et publie les APK, l'archive ZIP et les SHA-256.
- Une compilation CI ne remplace pas un essai d'installation et de connexion Lama sur le Galaxy A15 réel.
 ~/.termux/termux.properties 2>/dev/null || echo 'allow-external-apps = true' >> ~/.termux/termux.properties
termux-reload-settings
chmod +x ~/bin/leaf-lama-start.sh
```

Dans Android, autoriser LeafVibe à exécuter des commandes dans Termux : **Paramètres > Applications > LeafVibe > Autorisations > Autorisations supplémentaires > Exécuter des commandes dans Termux**. Termux doit être installé et le script `~/bin/leaf-lama-start.sh` doit exister. Si Android ou Termux refuse la commande, LeafVibe affiche une erreur et n'invente aucune réponse.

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
