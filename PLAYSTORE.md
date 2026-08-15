# Publication de Score Max sur le Play Store

Guide complet pour générer un AAB signé et le publier sur Google Play.

---

## Vue d'ensemble

Tu vas devoir :

1. Créer un keystore (signature numérique) **à conserver précieusement**
2. Configurer le projet pour utiliser ce keystore
3. Générer un AAB (Android App Bundle) signé
4. Tester l'AAB localement avec bundletool (optionnel mais conseillé)
5. Créer un compte Google Play Developer (25 $ une fois)
6. Créer la fiche de l'app sur la Play Console
7. Préparer les assets (icône, screenshots, feature graphic)
8. Mettre en ligne une politique de confidentialité
9. Remplir le Data Safety Form
10. Uploader l'AAB en Internal Testing puis Production

Compte une demi-journée pour la première fois.

---

## 1. Créer un keystore

Le keystore est le fichier qui prouve à Google que les futures updates viennent bien de toi. **Si tu le perds, tu ne pourras plus jamais mettre à jour Score Max.** C'est le secret le plus critique du projet.

Depuis un terminal :

```bash
keytool -genkey -v \
  -keystore scoremax-upload.jks \
  -keyalg RSA -keysize 2048 \
  -validity 10000 \
  -alias scoremax
```

Réponds aux questions (nom, organisation, ville, etc. — peut être minimal pour usage perso, mais doit être cohérent et donc réutilisable). Note bien :
- Le mot de passe du keystore (storePassword)
- Le mot de passe de l'alias (keyPassword) — souvent le même

**Sauvegarde immédiate** :
- Le `.jks` dans un cloud privé chiffré (Drive, Dropbox + chiffrement, Bitwarden Send, etc.)
- Une copie sur un USB chiffré rangé physiquement
- Les mots de passe dans un gestionnaire de mots de passe

---

## 2. Configurer le projet

À la racine du projet (à côté du `app/`), crée le fichier `keystore.properties` :

```properties
storeFile=../scoremax-upload.jks
storePassword=TON_MDP_KEYSTORE
keyAlias=scoremax
keyPassword=TON_MDP_ALIAS
```

`storeFile` est un chemin **relatif au module `app/`**, d'où le `../` (le `.jks` est donc à la racine du projet).

Vérifie que `keystore.properties` et `*.jks` sont bien dans le `.gitignore` (déjà fait).

Le `app/build.gradle.kts` lit automatiquement ces credentials et les applique au build de release.

---

## 3. Générer l'AAB signé

### Option A : depuis Android Studio

1. Build → Generate Signed App Bundle / APK
2. Sélectionne **Android App Bundle**
3. Le keystore est déjà configuré via `keystore.properties`, donc tu peux laisser et cliquer Next
4. Sélectionne le variant `release`
5. Finish

L'AAB sort dans `app/release/app-release.aab` (ou `app/build/outputs/bundle/release/`).

### Option B : depuis le terminal

```bash
./gradlew bundleRelease
```

L'AAB sort dans `app/build/outputs/bundle/release/app-release.aab`.

---

## 4. Tester l'AAB localement (optionnel)

L'AAB n'est pas directement installable sur un téléphone. Il faut passer par bundletool, l'outil officiel Google.

Télécharge bundletool depuis https://github.com/google/bundletool/releases (dernier `.jar`).

Génère un fichier d'APKs adapté à ton téléphone connecté en USB :

```bash
java -jar bundletool.jar build-apks \
  --bundle=app/build/outputs/bundle/release/app-release.aab \
  --output=scoremax.apks \
  --connected-device \
  --ks=scoremax-upload.jks \
  --ks-key-alias=scoremax
```

Il te demandera les mots de passe.

Puis installe sur le device :

```bash
java -jar bundletool.jar install-apks --apks=scoremax.apks
```

Lance l'app, vérifie que tout fonctionne (parties, dés, roue, partage en image, etc.). Si quelque chose casse uniquement en release (jamais en debug), c'est en général ProGuard/R8 qui a stripé une classe utilisée par réflexion. Pour Score Max c'est peu probable car la logique est côté JavaScript.

---

## 5. Compte Google Play Developer

https://play.google.com/console/signup

- Compte développeur personnel ou organisation
- Frais d'inscription unique de 25 $
- Vérification d'identité (passeport ou carte d'identité)
- Adresse postale physique requise (sera potentiellement publique selon le réglage)
- Délai de validation : entre quelques heures et 48h

---

## 6. Créer l'app dans la Play Console

Console Play → Toutes les applications → Créer une application.

Champs à remplir :
- **Nom de l'app** : Score Max
- **Langue par défaut** : Français
- **Type** : Application
- **Gratuite ou payante** : Gratuite
- Cocher les déclarations sur les programmes et les règles

Une fois l'app créée, tu auras un dashboard avec une checklist des choses à compléter avant la publication. Suis-la dans l'ordre.

---

## 7. Fiche du Store (Store Listing)

Dans **Présence sur le Store → Fiche du Play Store principale**.

Champs obligatoires :

- **Description courte** (80 car max) : par exemple :
  > Compteur de scores universel pour tous tes jeux de société. 100% local, sans pub.
- **Description longue** (4000 car max) : décris les fonctionnalités principales. Mots-clés naturels (jeux de société, score, tarot, belote, skyjo, yams).
- **Icône** : 512×512 PNG (32 bits avec alpha). Tu peux upscaler ton `icon.png` 256×256 en 512×512 avec n'importe quel outil.
- **Feature graphic** : 1024×500 PNG ou JPG. Bannière qui apparaît en haut de la fiche. Mets le logo Score Max sur fond vert sombre dégradé.
- **Captures d'écran téléphone** : minimum 2, jusqu'à 8. Format conseillé 1080×1920 ou 1080×2400 (portrait). Tu peux les générer en faisant tourner l'app sur émulateur Android Studio puis en prenant des screenshots des écrans principaux (accueil, partie en cours en vue Tuiles, vue Graphique, Roue de la chance, Stats joueurs).
- **Captures tablette 7"** et **10"** : optionnelles mais conseillées si tu veux que l'app soit listée pour tablettes.

---

## 8. Politique de confidentialité

**Obligatoire**. Doit être hébergée publiquement sur le web (pas un PDF, pas dans l'app). Une simple page web suffit.

Pour Score Max, le contenu est trivial puisqu'on ne collecte rien :

```text
Politique de confidentialité de Score Max

Score Max ne collecte aucune donnée personnelle.
Toutes les données (joueurs, parties, scores, paramètres) sont stockées
exclusivement en local sur votre appareil et ne sont jamais transmises
à un serveur ou à un tiers.

L'application ne contient aucun traceur, aucun outil d'analytics,
aucune publicité. Elle ne dispose pas de la permission Internet et
ne peut donc pas effectuer de requête réseau.

La permission VIBRATE est utilisée uniquement pour le retour haptique
local (vibration du téléphone) et ne donne accès à aucune donnée.

L'export de vos données via la fonction "Exporter en JSON" produit un
fichier que vous contrôlez entièrement et que vous seul décidez de
partager.

Contact : ton-email@example.com
```

Hébergement gratuit conseillé :
- **GitHub Pages** : crée un repo public `scoremax-privacy`, ajoute un `index.html` ou `README.md` avec le texte ci-dessus, active Pages dans Settings. URL finale : `https://ton-username.github.io/scoremax-privacy/`
- **Notion** publique : page partagée publiquement
- **Netlify Drop** : drag-drop d'un dossier avec un `index.html`

Une URL fiable et stable est mieux qu'une qui peut disparaître.

---

## 9. Data Safety Form

Console → Politique → Sécurité des données.

Pour Score Max, déclarer :
- **Votre application collecte-t-elle ou partage-t-elle des données utilisateur** : **Non**
- Pas de données collectées, pas de partage avec des tiers
- Ce qui rend ce formulaire très court

Google peut éventuellement te demander de prouver que tu ne collectes vraiment rien (rare). Si ça arrive, ton manifest sans permission Internet est l'argument principal.

---

## 10. Classification du contenu

Console → Politique → Classification du contenu.

Questionnaire IARC. Pour une app de scores, toutes les réponses devraient être "Non" (pas de violence, pas de contenu suggestif, etc.). Tu obtiendras une classification PEGI 3 / Tout public.

---

## 11. Public cible

Console → Politique → Public cible et contenu.

- Tranche d'âge cible : choisis raisonnablement (par exemple 13+ ou 18+ selon ce que tu veux). Si tu inclus les enfants (<13 ans), il y a des règles supplémentaires (Designed for Families). Le plus simple est de ne pas cibler les enfants.

---

## 12. Permissions de l'application

Tu n'as que `VIBRATE` qui est une "normal permission", auto-accordée, donc rien à justifier. Si Google le demande quand même, indique : "Retour haptique sur les actions importantes (ajout de score, fin de partie, lancement de roue/dés)."

---

## 13. Play App Signing — recommandé

Play App Signing : Google gère la clé de signature finale, et toi tu utilises ta clé comme "upload key". Si tu perds ta clé, tu peux en générer une nouvelle via la Play Console (Google a toujours la clé de signature finale).

Sans Play App Signing : tu es seul responsable. Si tu perds ta clé, tu ne pourras **plus jamais** publier d'update et tu devras republier sous un nouveau package name.

**Active Play App Signing dès la première upload**. C'est l'option par défaut maintenant.

---

## 14. Upload de l'AAB

Console → Tester et publier → Test → **Tests internes** (Internal testing).

C'est la track la plus rapide à activer (quelques minutes au lieu de plusieurs jours). Tu invites toi-même comme testeur via une liste d'emails.

1. Crée une nouvelle release sur Internal testing
2. Upload `app-release.aab`
3. Renseigne les release notes (peut être minimal : "Première version")
4. Save → Review release → Start rollout to Internal testing
5. Une fois propagé (~10-30 min), récupère le lien d'opt-in pour testeurs et installe sur ton téléphone via cet email
6. Vérifie que tout marche

Quand tu es satisfait, promeut la release Internal testing → Closed testing → Open testing → Production. Ou directement Internal → Production si tu es confiant.

---

## 15. Validation Google

La première soumission de Production prend en général **entre quelques heures et plusieurs jours**. Google fait une vérification manuelle.

Si refus : email avec la raison. Tu corriges et re-soumets. Causes typiques :
- Politique de confidentialité manquante ou inadéquate
- Fiche store incomplète
- Screenshots de mauvaise qualité ou trompeurs
- Permission non justifiée

Pour Score Max, c'est très propre (pas de tracking, pas d'IA, pas d'achat in-app), ça devrait passer du premier coup.

---

## 16. Versioning pour les updates

À chaque nouvelle version :

```kotlin
// app/build.gradle.kts
defaultConfig {
    versionCode = 2          // entier strictement croissant
    versionName = "1.1"      // affiché à l'utilisateur, semver libre
}
```

`versionCode` doit être strictement croissant à chaque upload. Tu ne peux jamais re-uploader le même `versionCode`. Si tu fais une erreur sur un AAB déjà uploadé, incrémente.

Puis re-build, re-upload sur Internal testing pour tester, puis promeut.

---

## Récap des fichiers critiques

À la racine du projet :
- `keystore.properties` — **gitignored**
- `scoremax-upload.jks` — **gitignored**, **backup obligatoire**
- `app/build.gradle.kts` — déjà configuré pour lire les properties

Sur ton téléphone / cloud :
- Backup chiffré du `.jks`
- Mots de passe dans un gestionnaire

Le jour où tu changes d'ordinateur, il te suffira de cloner le repo + recopier `keystore.properties` et `scoremax-upload.jks` à la racine. Le projet est prêt à builder.

---

## TL;DR pour la première fois

```bash
# 1. Créer le keystore (une seule fois)
keytool -genkey -v -keystore scoremax-upload.jks \
  -keyalg RSA -keysize 2048 -validity 10000 -alias scoremax

# 2. Créer keystore.properties à la racine (cf. exemple plus haut)

# 3. Générer l'AAB
./gradlew bundleRelease

# 4. L'AAB est dans app/build/outputs/bundle/release/app-release.aab
# 5. Upload sur Play Console → Internal testing
```

Bonne chance.
