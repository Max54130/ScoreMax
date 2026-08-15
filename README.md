# Score Max

App Android perso de comptage de scores. Pas de réseau, pas de tracker, pas de pub.
Toute l'app tient dans un fichier HTML chargé par un WebView Android minimal.

---

## 🚀 Démarrer le projet dans Android Studio

### 1. Prérequis

À installer sur ton ordi avant de commencer :

- **Android Studio** version Hedgehog (2023.1.1) ou plus récente
  → https://developer.android.com/studio
- **JDK 17** (normalement embarqué avec Android Studio récent, vérifier dans `File → Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK`)
- Un téléphone Android (ou un émulateur via Android Studio)

### 2. Récupérer le projet

Dézippe `scoremax.zip` quelque part de propre, par exemple :

```
~/AndroidStudioProjects/scoremax/
```

Tu dois te retrouver avec cette arborescence (clé : la présence de `settings.gradle.kts` à la racine, et d'un dossier `app/`) :

```
scoremax/
├── app/
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

### 3. Ouvrir dans Android Studio

- Android Studio → `File → Open` → sélectionne le dossier `scoremax/` (pas un fichier dedans, le dossier)
- Android Studio détecte que c'est un projet Gradle et propose de sync. Accepte.
- Premier sync = quelques minutes (Gradle télécharge AGP 8.7.2, Kotlin 2.0.20, AndroidX). Café.
- Si Android Studio te propose d'updater AGP, **refuse** pour la première fois pour pas casser la config. Tu pourras le faire plus tard.

### 4. Générer les icônes adaptive

L'icône fournie est en xxxhdpi seul. Pour avoir un rendu parfait sur tous les écrans Android, il faut générer les versions adaptive (foreground + background séparés, animation au tap, etc.) :

- Clic-droit sur `app/src/main/res` dans le panneau Project
- `New → Image Asset`
- **Icon Type** : Launcher Icons (Adaptive and Legacy)
- **Foreground Layer** :
  - Asset Type : Image
  - Path : `app/src/main/res/mipmap-xxxhdpi/ic_launcher.png` (le PNG fourni)
  - Resize : ajuster autour de 70-80% pour que le contenu rentre bien dans la zone safe d'une icône adaptive
- **Background Layer** :
  - Asset Type : Color
  - Color : `#0A1816` (le vert sombre du logo)
- Next → Finish (Android Studio génère toutes les tailles : mdpi, hdpi, xhdpi, xxhdpi, xxxhdpi)

### 5. Lancer sur un appareil

**Option A : sur ton téléphone Android (recommandé)**

1. Sur ton téléphone : Paramètres → À propos → tape 7 fois sur "Numéro de build" pour activer les options développeur
2. Paramètres → Système → Options pour les développeurs → active **Débogage USB**
3. Branche le téléphone à l'ordi en USB. Sur le téléphone, accepte l'autorisation de débogage qui apparaît
4. Dans Android Studio, ton téléphone apparaît dans la barre du haut (à côté du bouton Run vert)
5. Clique sur Run (▶) ou Maj+F10. L'app s'installe et se lance en quelques secondes

**Option B : sur un émulateur**

1. Android Studio → `Tools → Device Manager` → Create Device
2. Choisir un Pixel 7 par exemple, image système API 34 ou 35
3. Lancer l'émulateur (peut prendre 1 minute au premier démarrage)
4. Run dans Android Studio

### 6. Construire l'APK pour installer manuellement

Si tu veux récupérer un APK pour l'installer sans Android Studio (ou le partager) :

1. `Build → Generate Signed App Bundle / APK`
2. Choisir **APK**
3. **Create new keystore** (au premier coup, garde le fichier `.jks` quelque part de safe, c'est ce qui prouvera que les futures versions viennent de toi)
   - Path : `~/.android-keys/scoremax.jks` par exemple
   - Password : mets-toi un mot de passe que tu peux retrouver
   - Alias : `scoremax`
   - Validity : 25 ans
   - Certificate : ton nom suffit
4. Build variant : `release`
5. L'APK final apparaît dans `app/release/app-release.apk`. Tu peux l'envoyer sur ton téléphone (par mail, AirDroid, USB...) et l'installer (autoriser "sources inconnues" pour la première installation).

### 7. Publier sur le Play Store

Voir le guide complet **[PLAYSTORE.md](./PLAYSTORE.md)** : keystore, configuration signing, génération AAB, fiche store, politique de confidentialité, validation Google.

---

## 📂 Structure du projet

```
scoremax/
├── app/
│   ├── build.gradle.kts                       config gradle de l'app
│   ├── proguard-rules.pro                     règles d'obfuscation (release)
│   └── src/main/
│       ├── AndroidManifest.xml                déclaration de l'app, zéro permission
│       ├── assets/
│       │   ├── index.html                     ★ TOUTE LA LOGIQUE APP EST ICI
│       │   └── icon.png                       logo embarqué pour le splash
│       ├── java/com/scoremax/app/
│       │   └── MainActivity.kt                wrapper WebView Kotlin (50 lignes)
│       └── res/
│           ├── mipmap-xxxhdpi/ic_launcher.png logo source pour Asset Studio
│           ├── values/
│           │   ├── strings.xml                app_name = "Score Max"
│           │   └── themes.xml                 theme natif (couleurs status bar)
│           └── xml/
│               ├── network_security_config.xml  bloque tout trafic réseau
│               ├── backup_rules.xml
│               └── data_extraction_rules.xml
├── build.gradle.kts                           config gradle racine
├── settings.gradle.kts                        nom du projet
└── gradle.properties                          options JVM Gradle
```

---

## ✏️ Modifier l'app au quotidien

Tout ce qui touche à l'UI, aux modèles de jeu, aux écrans, aux calculs de score, est dans **`app/src/main/assets/index.html`**.

C'est un fichier unique avec :
- Du CSS (style global, glassmorphism, palette)
- Du HTML (uniquement le squelette `#app` et `#splash`)
- Du JS (toute la logique : Storage, Players, Templates, Games, render*, etc.)

**Pour itérer rapidement** sans recompiler à chaque fois : ouvre le HTML directement dans Chrome ou Firefox sur ton ordi. Tout fonctionne (localStorage, export/import JSON, dropdowns, splash, graphique). Quand tu es content du résultat, tu rebuildes l'APK.

---

## 🔒 Garanties zéro tracking

- **`AndroidManifest.xml`** : aucune permission demandée. Pas même `INTERNET`. Donc même un appel réseau accidentel échouerait au runtime.
- **`network_security_config.xml`** : trafic en clair interdit, pas de certificat user installable.
- **`MainActivity.kt`** : `shouldOverrideUrlLoading` bloque toute navigation hors de `appassets.androidplatform.net` (l'origin local servi par WebViewAssetLoader).
- **`localStorage`** : les données restent dans le profil WebView de l'app, qui est isolé (chaque app Android a son propre cookie/storage jar).
- **Aucune dépendance tierce** sauf AndroidX Core/Activity/AppCompat/Webkit (Google, pas de Firebase/Crashlytics/Analytics).

---

## 🔨 Stack technique

- **Kotlin** + **Jetpack** (juste Activity / WebView), `minSdk 26`, `targetSdk 35`
- **AndroidX WebKit** pour `WebViewAssetLoader` (sert les assets sur une origin stable)
- **HTML/CSS/JS vanilla** dans le WebView, pas de framework
- **localStorage** pour la persistance
- **AGP 8.7.2** + **Kotlin 2.0.20**
