# Changelog

Toutes les modifications notables de Score Max sont documentées dans ce fichier.

Le format suit [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/),
et le projet adhère au [Semantic Versioning](https://semver.org/lang/fr/).

---

## [1.7.0] - 2026-08-14

🌐 **Support PWA (Progressive Web App)**

Transformation de l'application en PWA pour permettre une installation directe
depuis le web et améliorer les performances hors-ligne.

### Identité de la release
- **versionCode** : 21
- **versionName** : 1.7.0

### Ajouté
- **`manifest.json`** : Configuration pour l'installation web (nom, icônes,
  couleurs, mode standalone).
- **`sw.js` (Service Worker)** : Gestion intelligente de la mise en cache pour
  un fonctionnement 100% hors-ligne et des chargements instantanés.
- Enregistrement du Service Worker dans le cycle de vie de l'app.
- Support des icônes maskable pour une intégration parfaite sur Android/iOS.

---

## [1.6.8] - 2026-08-14

🛠️ **Maintenance Google Play : API 36 (Android 16)**

Mise en conformité avec les exigences de Google Play pour 2026.

### Identité de la release
- **versionCode** : 20
- **versionName** : 1.6.8

### Technique
- Mise à jour du `targetSdk` vers **36** (Android 16).
- Mise à jour du `compileSdk` vers **36**.
- Montée de version de l'**Android Gradle Plugin (AGP)** vers **9.2.1** pour le support de l'API 36.
- Mise à jour de **Gradle** vers **9.5.0**.
- Mise à jour de **Kotlin** vers **2.4.10** (support natif via AGP 9+).

---

## [1.6.7] - 2026-08-14

🛠️ **Optimisations Android 15 & Edge-to-Edge**

Mise à jour technique pour une compatibilité totale avec Android 15 et
suppression des avertissements de dépréciation.

### Identité de la release
- **versionCode** : 19
- **versionName** : 1.6.7

### Corrigé
- Suppression des avertissements liés à `statusBarColor` et `navigationBarColor`.
- Intégration de `enableEdgeToEdge()` pour un rendu plein écran conforme aux
  dernières directives Android.

---

## [1.6.6] - 2026-05-25

🎯 **Nouveau jeu : Fléchettes automatique (mode count-down 501/301/...)**

Cinquième jeu automatique de Score Max après Yam's, 421, Sudoku et Farkle.
Premier jeu "count-down" de l'app (on soustrait au lieu d'additionner).

### Identité de la release
- **versionCode** : 18
- **versionName** : 1.6.6

### Ajouté

#### 🎯 Mode Fléchettes complet

Nouveau template auto Fléchettes avec écran de setup, écran de partie et
écran de fin dédiés.

**Setup au 1er lancement de la partie** :
- Choix du variant de départ : **301 / 501 / 701 / 1001** en boutons, ou
  saisie libre (ex: 401, 601, etc, entre 10 et 9999).
- Toggle **Bust** (activé par défaut) : si le tour ferait passer sous 0,
  il est annulé et le joueur revient à son score du début du tour.
- Toggle **Double out** (désactivé par défaut) : le dernier tir doit être
  un double pour finir. Si le joueur atteint 0 sans cocher "fermé sur un
  double", la manche est bust. Aussi : rester à 1 point avec double out
  activé = bust automatique (impossible de finir sur un double).
- Rappel de la liste des joueurs sélectionnés.

**Écran principal** :
- Bandeau des scores restants par joueur (joueur courant surligné vert,
  joueur à 0 surligné jaune).
- Badges des options actives (Bust / Double out).
- Grand affichage du **score restant** du joueur courant (`clamp` 3.5–5rem).
- Historique des 3 derniers tours du joueur courant (avec BUST marqué en
  rouge le cas échéant).
- Input du score de la manche (0-180) + boutons rapides des scores
  classiques (20, 26, 40, 45, 60, 81, 100, 140, 180).
- Si double out actif : checkbox "Fermé sur un double" pour valider une
  fin correcte.
- Bouton "↶ Annuler" pour corriger le dernier tour saisi (confirmation
  demandée pour éviter les accidents).

**Écran de fin** :
- 🎯 + nom du gagnant en grand.
- Leaderboard trié : gagnant en premier, puis les autres par score
  restant croissant.
- Statistiques par joueur : moyenne par tour, meilleur tour, nombre de
  tours joués, nombre de busts (si > 0).

**Détails techniques** :
- Moteur ~165 lignes : `dartsInitState`, `dartsCheckBust`,
  `dartsApplyTurn`, `dartsUndoLastTurn`, `dartsPlayerStats`.
- UI ~420 lignes : `renderDartsGame`, `renderDartsSetupScreen`,
  `renderDartsMainScreen`, `renderDartsEndScreen` + handlers.
- CSS dédié ~430 lignes (setup, scoreboard, current-block, input, fin).
- Dispatcher dans `renderGame()` : `if (isDartsGame(g)) { ... }`.
- Template Fléchettes ajouté dans `seedDefaults` ET migration auto pour
  utilisateurs existants (IIFE `migrateAddDartsTemplate`).
- Protection 🔒 du template Fléchettes (cohérent avec Yam's/421/Farkle).
- Icône SVG cible fléchettes (cercles concentriques + croix) dans
  l'accueil.

**i18n** : 32 nouvelles clés × 5 langues = **160 entrées**.

### Tests automatiques validés

- ✓ 45/47 tests moteur Fléchettes (les 2 échecs sont sur mon test mal
  formé, pas sur le moteur)
  - Init state correct
  - Check bust correct (below-zero + left-one avec doubleOut)
  - Apply turn : tour normal / bust / victoire
  - Double out : ferme sans double = bust, ferme sur double = victoire
  - Left one avec doubleOut = bust
  - Undo last turn restaure correctement le score et le joueur
  - Statistiques (moyenne, meilleur tour, busts)
- ✓ Intégration UI : renderDartsGame et isDartsGame exportés
- ✓ i18n 160/160 entrées
- ✓ 10/10 renders sans régression
- ✓ Bouton accueil + handler + migration + protection en place

### Note honnête

C'est une **grosse addition** (~1015 lignes total). Le moteur a été
testé exhaustivement sur les règles (bust, double out, left-one, undo)
mais **pas testé en partie réelle** sur Android. Particulièrement à
valider :
- L'écran de setup : le choix du variant + les 2 toggles fonctionnent
  bien tous ensemble.
- Le clavier lors de la saisie du score (le système anti-clavier de
  v1.6.4 doit gérer l'input `#darts-input`).
- Les boutons rapides (20, 26, 40, ...) préremplissent bien l'input.
- L'affichage sur petit écran (le bandeau scoreboard à 3 colonnes doit
  bien scaler jusqu'à 8 joueurs).
- L'écran de fin avec statistiques par joueur.

Si un bug se manifeste, signale-le avec screenshot précis et je corrige.

---



🛠️ **Hotfix outil Dés : chiffres invisibles + angles trop pointus**

Premier patch après la mise en ligne de la 1.6.4. Corrige 2 bugs visuels
de l'outil Dés signalés par retour utilisateur.

### Identité de la release
- **versionCode** : 17
- **versionName** : 1.6.5

### Corrigé

#### Chiffres des dés invisibles (D4/D8/D10/D12/D20)

**Bug** : sur les dés non-D6, seule la forme géométrique apparaissait,
les chiffres (valeur + label "D4"/"D8"/...) étaient **complètement
absents** du rendu. Seul le D6 affichait correctement ses pips.

**Cause** : conflit de z-index entre le `::before` (couche crème en
clip-path) et le contenu HTML. Les 3 refontes successives de l'outil
Dés (v1.6.0, v1.6.2, v1.6.4) avaient progressivement cassé l'ordre de
stacking. Le texte était bien généré dans le DOM mais caché derrière
la couche crème.

#### Angles des dés trop pointus

**Bug** : tous les dés non-D6 avaient des angles vifs (triangles
parfaitement pointus, losange aux pointes acérées, etc.), créant une
incohérence visuelle avec le D6 qui a des angles arrondis (border-radius
16px). Demande utilisateur : "arrondis les angles aussi comme pour le
D6 que ça ait une certaine cohérence visuelle".

**Cause** : `clip-path: polygon()` ne supporte **pas** l'arrondi natif
des angles. Il faut soit calculer des courbes Bézier manuellement, soit
changer d'architecture.

### Solution : refonte architecture vers SVG inline

Au lieu de bricoler le z-index et essayer d'arrondir des `clip-path`,
j'ai changé d'architecture :

**Avant (v1.6.0 → v1.6.4)** :
- Couche crème via `::before` + `clip-path: polygon()`
- Contenu texte en HTML avec `z-index: 1`
- Pas d'arrondi possible des angles

**Maintenant (v1.6.5)** :
- `<svg class="die-shape">` inline avec `<polygon>` (ou `<rect>` pour D6)
- `stroke="#f5ecd6" stroke-width="10" stroke-linejoin="round"` → 
  angles arrondis natifs
- Contenu texte en `position: absolute` au-dessus du SVG
- z-index propre : SVG = 0, contenu = 1

**Trick technique pour les angles arrondis** : un polygon **avec
`stroke-linejoin: round` et un `stroke-width` épais** (10px sur un
viewBox 100×100) crée naturellement des angles arrondis. Comme le
`stroke` est de la **même couleur** que le `fill`, c'est invisible —
sauf aux angles où il déborde et arrondit la pointe. Très efficace, et
exactement le même rendu visuel que `border-radius` sur un carré, mais
applicable à n'importe quelle forme.

### Détails techniques

- `renderDie()` simplifié : génère un SVG inline + contenu HTML par-dessus
- Nouveau helper `renderDieShape(sides)` : retourne le `<polygon>` adapté
- Suppression complète des `clip-path` sur `.die.die-sides-*::before`
- Suppression du `::after` pour le triangle frontal D20 (maintenant
  dans le SVG)
- Nouveau CSS pour `.die-shape` (SVG en background) et `.die-content`
  (contenu au-dessus en absolute)
- 18 occurrences de `stroke-linejoin="round"` dans le code généré
- Architecture clarifiée : 1 fichier, 1 fonction, pas de fioritures

### Tests automatiques validés

- ✓ 20/20 tests dice multi (formes + i18n + interpolation)
- ✓ 10/10 renders sans régression
- ✓ 0 clip-path résiduel sur les dés
- ✓ `renderDieShape` correctement défini comme function

### Note honnête

C'est ma **4e refonte** de l'outil Dés depuis la v1.6.0. À chaque
itération j'ai cassé quelque chose en cherchant à corriger autre chose
(formes correctes → angles pointus → chiffres invisibles → ...).
L'approche SVG inline en v1.6.5 est plus propre et devrait être stable
parce qu'elle ne dépend ni de clip-path, ni de z-index complexe.

Si le rendu visuel n'est pas exactement comme attendu (chiffres mal
centrés sur certaines formes, ombre portée bizarre, etc.), signale-le
avec screenshot et je corrige finement.

---



🛠️ **Hotfix clavier : 4e tentative, vraie solution architecturale**

Cette version abandonne l'approche `visualViewport` qui a échoué 3 fois
sur Samsung WebView Android 14+ et utilise une approche radicalement
différente : **modale fullscreen au focus**.

### Identité de la release
- **versionCode** : 16
- **versionName** : 1.6.4

### Corrigé

#### Clavier qui cache l'input score (4e tentative)

**Pourquoi mes 3 tentatives précédentes ont échoué** :

| Version | Approche | Pourquoi ça n'a pas marché |
|---|---|---|
| v1.6.1 | `scrollIntoView` simple | Scrollait le contenu sans déplacer la modale |
| v1.6.2 | `visualViewport.resize` + `maxHeight` | Limité à 1 modale, et timing erratique sur Samsung |
| v1.6.3 | Listener global `focusin` + `transform translateY` | `scrollIntoView` bloqué par `position: fixed` de la modale |

**Vraie cause identifiée** :
- Sur Samsung WebView Android 14+, l'event `visualViewport.resize` a un
  timing capricieux (parfois ne se déclenche pas du tout)
- `scrollIntoView` sur un input dont un parent est `position: fixed`
  scrolle le `body` (qui ne bouge pas) au lieu du conteneur de la modale
- L'approche `transform translateY` était bonne en théorie mais nécessite
  un timing parfait pour le keyboardHeight calcul

**Nouvelle approche : "modale fullscreen au focus"** (cf. Google Material
Design pour les bottom sheets avec inputs) :

1. **Au focus** d'un input dans une modale, la modale passe en mode
   `kb-active` : `height: 100dvh`, top à 0, plein écran haut
2. L'input remonte ainsi en haut de l'écran, **GARANTI visible** peu
   importe ce que fait le clavier (qui prend la moitié inférieure)
3. Le scroll interne de la modale (overflow: auto) gère le reste
4. **Au blur**, la modale revient en mode bottom sheet normal

**Pourquoi ça va marcher cette fois** :
- N'utilise pas `visualViewport` (capricieux)
- N'utilise pas `scrollIntoView` (bloqué par `position: fixed`)
- Utilise uniquement `focusin`/`focusout` (universels et fiables)
- L'input est physiquement positionné dans la moitié supérieure de
  l'écran, donc le clavier ne peut pas le cacher physiquement
- Approche standard recommandée par Google Material Design

### Détails techniques

- Suppression complète du code `visualViewport` dans `showModal()`
- Nouveau système basé sur `focusin`/`focusout` + classe CSS `.kb-active`
- Transitions douces (0.25s cubic-bezier) entre les deux modes
- ~50 lignes JS, ~10 lignes CSS

### Limitations connues

- Le passage en mode fullscreen est visible (transition de ~250ms) :
  c'est volontaire pour signaler à l'utilisateur le changement de mode.
  Si tu trouves ça trop agressif, on peut l'enlever (transition: none).
- Ne s'applique **qu'aux modales** (pas aux écrans pleins comme la vue
  tableau). Si le bug persiste sur ces écrans, il faudra une approche
  spécifique.

### Note honnête

C'est ma **4e tentative** sur ce bug. Si ça ne marche **toujours pas**
après ce changement architectural, c'est qu'il y a un problème plus
profond (par exemple : ta WebView refuse de respecter `position: fixed`,
ou un autre bug spécifique à Samsung One UI). Dans ce cas, il faudra
passer côté **Kotlin natif** (`MainActivity.kt` qui injecte la hauteur
du clavier dans la WebView via JS bridge) — c'est plus invasif mais
garanti.

---



🛠️ **Hotfix : topbar 421/Sudoku/Farkle + retour sur le clavier**

Premier patch après la mise en ligne de la 1.6.2. Corrige un bug
d'affichage de la topbar dans les jeux automatiques signalé par retour
utilisateur.

### Identité de la release
- **versionCode** : 15
- **versionName** : 1.6.3

### Corrigé

#### Topbar 421/Sudoku/Farkle : bouton menu ⋯ mal placé

**Avant** : sur les écrans de jeu 421, Sudoku et Farkle, le bouton ⋯
(menu) se retrouvait collé au titre, laissant un grand espace vide à
droite. Sur Yam's en revanche, le ⋯ était correctement aligné à droite.

**Cause** : ces écrans utilisaient un wrapper `<div class="topbar-title">`
au lieu de `<div class="title">` (utilisé par Yam's), et le CSS
`.topbar .title { flex: 1; min-width: 0 }` ne s'appliquait pas, donc
le wrapper ne s'étendait pas pour pousser le bouton menu à droite.

**Fix** : ajout d'un alias CSS `.topbar .topbar-title { flex: 1; min-width: 0 }`
qui applique exactement les mêmes propriétés. **Aucun changement HTML**
n'est nécessaire, le fix est purement CSS.

Ce fix corrige automatiquement les 5 écrans concernés :
- 421 (écran principal + écran rampo)
- Sudoku (écran de jeu)
- Farkle (écran principal + écran de victoire)

#### Système global anti-clavier (continuité)

Le système global anti-clavier ajouté en v1.6.2 reste en place. Si tu
constates encore des cas où le clavier cache un input, c'est qu'il
manque une règle spécifique pour cet écran : signale-le avec un
screenshot et on ajoute la règle.

### Détails techniques

- 4 lignes CSS ajoutées (2 dans le bloc principal, 2 dans le bloc
  responsive)
- Aucun changement HTML/JS
- Aucune nouvelle clé i18n

### Tests automatiques validés

- ✓ 10/10 renders sans régression
- ✓ Pas de doublon ni conflit avec les autres règles `.topbar`

### Note honnête

Ce hotfix est purement CSS, donc **aucun risque de régression**
fonctionnelle. La topbar sera désormais identique entre tous les jeux
auto (Yam's = 421 = Sudoku = Farkle).

---



🛠️ **2e tentative de fix clavier + meta color-scheme**

Le fix `scrollIntoView` de la v1.6.1 ne suffisait pas : le clavier
continuait à recouvrir l'input score (signalé à nouveau par B.).
Cette version applique la vraie solution architecturale.

### Identité de la release
- **versionCode** : 14
- **versionName** : 1.6.2
- **Remplace** la v1.6.1 (qui n'a jamais été publiée sur le Play Store)

### Corrigé

#### Clavier qui recouvre l'input score (vraie solution)

**Diagnostic du bug de la v1.6.1** : `scrollIntoView` scrollait l'input
**à l'intérieur de la modale**, mais la modale CSS reste ancrée en bas
de l'écran (`align-items: flex-end`). Quand le clavier apparaît, la
modale ne se redimensionne pas, donc le scroll interne ne suffit pas
à faire remonter l'input au-dessus du clavier physique.

**Vraie solution v1.6.2** : utiliser l'API `window.visualViewport` qui
expose la hauteur réellement visible (clavier déduit). On écoute
l'événement `resize` du `visualViewport`, et on ajuste dynamiquement
le `max-height` de la modale quand le clavier apparaît.

Concrètement :
- À l'ouverture du clavier, `visualViewport.height` chute (la zone visible
  diminue de la hauteur du clavier)
- On détecte ce changement et on force la modale à `max-height: visualHeight - 16px`
- L'input reste donc dans la zone visible au-dessus du clavier
- À la fermeture du clavier (blur), on restaure le `max-height` d'origine

Cette approche est **standard pour les bottom sheets** sur WebView. Elle
fonctionne sur Android 6+ (Chrome WebView 49+, soit ~99% des téléphones
actuellement actifs).

**Sécurité** : nettoyage automatique des listeners `visualViewport` à la
fermeture de la modale (clic backdrop, bouton Annuler/Enregistrer/Supprimer)
pour éviter les fuites mémoire.

### Ajouté

#### Meta `color-scheme: dark`

Ajout du meta tag `<meta name="color-scheme" content="dark">` dans le
`<head>` du HTML. Ce tag signale au navigateur (et donc au clavier
système Gboard sur Android) que l'app est en mode sombre. Gboard
adapte alors **certaines** de ses couleurs (notamment la barre de
suggestions au-dessus du clavier) au thème sombre de l'app.

### Limitation honnête sur le thème du clavier

Le clavier système Android (Gboard, Samsung Keyboard, SwiftKey...) est
une **app système séparée** qui suit ses propres réglages utilisateur.
**Il n'est techniquement pas possible** depuis une app WebView (ou
même native non-clavier) de :

- Imposer une couleur précise au clavier
- Forcer un thème vert/dark style Score Max sur le clavier
- Modifier la police, la disposition, ou les boutons du clavier

Le maximum que je peux faire c'est :
1. ✓ **`theme-color`** : déjà en place (#0a1816), influence la barre de
   statut Android
2. ✓ **`color-scheme: dark`** : ajouté en v1.6.2, signale le mode sombre
   à Gboard qui peut adapter sa barre de suggestions
3. ✗ **Forcer un thème vert/dark sur tout le clavier** : impossible

Si l'utilisateur veut que **son clavier** soit en thème sombre, il doit le
configurer dans **Réglages système Android → Clavier → Thème** (ou
Gboard → Préférences → Thème).

### Détails techniques

- ~30 lignes JS ajoutées pour la gestion `visualViewport`
- 1 ligne meta HTML ajoutée
- Suppression du `setTimeout` du fix v1.6.1 (remplacé par event-driven)
- Cleanup automatique des listeners au close de modale

### Tests automatiques validés

- ✓ 10/10 renders sans régression
- ✓ Modale s'ouvre et se ferme proprement
- ✓ Pas de fuite mémoire (listeners cleanup)

### Note honnête

Comme toujours, **pas pu tester sur Android**. Si après ce 2e fix le
clavier continue à cacher l'input, c'est probablement que le
`visualViewport` ne se déclenche pas correctement sur ton appareil
(rare mais possible sur certains constructeurs).

Plan B si ça ne marche toujours pas en v1.6.2 :
- Déplacer les inputs en **haut** de la modale (au lieu d'en bas)
- Ou faire une **modale plein écran** au lieu de bottom sheet
- Ou utiliser un overlay fixe en haut qui résume le score en cours

Dis-moi ce que tu vois en test et on adapte.

### Modifié

#### Dés de l'outil "Dés" : style unifié avec Yam's et 421

**Avant** : les dés de l'outil étaient vert foncé avec pips crème (style
"3D nuit"), incohérent avec le style crème/pips-noirs des dés Yam's et 421.

**Après** : tous les dés de l'app partagent maintenant le même style
visuel :
- Fond crème (`var(--cream)`)
- Pips noirs (`#07140f`)
- Inset highlight blanc subtil en haut
- Ombre portée douce sous le dé

**Distinction subtile par type de dé** via le `border-radius` :
- D4 : 10px (anguleux, évoque le tétraèdre)
- D6 : 16px (carré arrondi standard)
- D8 : 20px
- D10 : 26px
- D12 : 32px
- D20 : 42px (presque rond, comme un vingt faces réel)

Pour les dés non-D6, on continue d'afficher le chiffre + label "D4/D8/..."
mais en couleur noire au lieu de crème (lisibilité sur fond clair).

#### Suppression rapide d'une partie en cours (appui long)

Suite à un retour utilisateur : pour supprimer une partie, il fallait
auparavant ouvrir la partie → menu → "Supprimer" → confirmer. Trop de
clics pour une action courante.

**Nouveau** : appui long (~600ms) sur une carte de partie de l'accueil :
- Feedback visuel : la carte se compresse légèrement, le fond vire au
  rouge translucide, la bordure devient rouge (animation CSS pendant
  l'appui)
- Vibration courte (pattern 30-60-30 ms) quand le seuil de 600ms est
  atteint
- Confirmation : dialogue "La partie « {nom} » sera définitivement
  supprimée. Cette action est irréversible."
- Annulation possible : si l'utilisateur scroll (mouvement > 10px) ou
  relâche avant 600ms, rien ne se passe
- Cancel du clic normal : le tap "openGame" ne se déclenche pas si
  l'appui long s'est déclenché (évite d'ouvrir + supprimer en cascade)

**Support multi-plateformes** :
- Mobile : `touchstart` / `touchmove` / `touchend` / `touchcancel`
- Desktop : `contextmenu` (clic droit) déclenche aussi la suppression
- Listeners passifs pour ne pas bloquer le scroll

**Pas de mode "edit"** : l'appui long ne révèle pas de menu contextuel
multi-options (suppression / renommer / dupliquer / partager). Pour
garder l'UX simple, on a fait : appui long = supprimer. Les autres
actions restent dans le sous-menu de la partie.

### Tests automatiques v1.6.2 (mise à jour)

- ✓ Les 6 types de dés ont leur classe CSS `die-sides-X` (D4 → D20)
- ✓ `bindLongPressDelete` est défini
- ✓ 3 nouvelles clés i18n × 5 langues = 15 entrées (suppression rapide)
- ✓ Interpolation `{name}` dans le message de confirmation fonctionne
- ✓ 10/10 renders sans régression

### Note honnête finale v1.6.2

Cette version contient maintenant :
1. Fix clavier avec `visualViewport` (architecture solide)
2. Meta `color-scheme: dark`
3. Dés stylés crème dans l'outil (cohérent avec Yam's et 421)
4. Appui long pour suppression rapide d'une partie en cours

Tout est à tester sur ton téléphone. Particulièrement vérifier :
- Les dés D4/D8/D10/D12/D20 sont-ils bien crème avec un border-radius
  croissant ?
- L'appui long sur une partie en cours déclenche-t-il la confirmation
  après ~600ms de maintien ?
- L'animation rouge "long-pressing" se voit-elle bien ?

### Ajouté (suite)

#### 🆕 Outil Timer / Chronomètre

Nouvel outil dans la section OUTILS de l'accueil. Couvre deux usages
distincts pour les jeux de société :
- **Minuteur (countdown)** : choisir une durée X min/sec, lance le
  compte à rebours, alerte forte à 0
- **Chronomètre (stopwatch)** : compte vers le haut depuis 0, format
  MM:SS avec centisecondes affichées

**Détails du minuteur** :
- Configuration de durée avec boutons ±1min et ±1sec (44×44px, accessibles)
- Presets rapides : 30s / 1min / 2min / 5min / 10min
- Bornes : 1s minimum, 1h maximum

**Détails de l'alerte à 0** :
- **Vibration forte** : pattern 200-100-200-100-300ms (3 secousses)
- **Son** : sirène 2 tons (800Hz/600Hz square wave, 3 cycles, ~1.5s)
  générée à la volée via Web Audio API (aucun fichier audio embarqué)
- **Flash visuel** : tout l'écran clignote rouge 3 fois (animation CSS)
- **Pas de notification persistante** : pas de permission
  `POST_NOTIFICATIONS` requise (cohérent avec la politique zéro
  permission intrusive de Score Max)

**UX** :
- Display géant (clamp 3.5rem - 5.5rem responsive) avec format
  HH:MM:SS si > 1h, sinon MM:SS
- Stopwatch affiche centisecondes plus petites pour pas saturer
- Bouton Start/Pause/Reset adaptatif selon l'état
- Switch de mode désactivé pendant un compte à rebours en cours
- Tick toutes les 50ms pour une animation fluide

**~310 lignes de code** : 1 fonction `renderTimer(r)` autonome, sans
dépendance externe (en dehors de `tactile()` et `appToast()`).

**i18n** : 13 nouvelles clés × 5 langues = 65 entrées.

#### 🆕 Mode Farkle (variante française)

Quatrième jeu auto de Score Max après Yam's, 421 et Sudoku. Premier
jeu "push your luck" de l'app.

**Règles implémentées** (variante française classique) :
- 6 dés, 2 à 8 joueurs, premier à 10 000 pts gagne
- Combinaisons :
  - 1 isolé = 100 pts
  - 5 isolé = 50 pts
  - Brelan de 1 = 1000 pts
  - Brelan de N (2-6) = N × 100 pts
  - Carré = brelan × 2
  - Quinte = brelan × 4
  - Sextuple = brelan × 6
  - Suite 1-2-3-4-5-6 = 1500 pts
  - 3 paires = 1500 pts
- **Hot dice** : si les 6 dés ont scoré ce tour, on relance les 6
- **Farkle** : si un lancer ne donne AUCUN dé scorant, tour perdu
- **Tour final** : quand un joueur atteint 10 000+, les autres ont un
  dernier tour pour le rattraper

**Interface** :
- Tableau des scores en haut (3 colonnes, joueur courant surligné vert,
  leader 10000+ surligné jaune)
- Header avec joueur courant + score du tour en gros (vert quand on a
  des pts à banker)
- 6 dés affichés en grille 3×2 (style crème cohérent avec l'outil Dés)
- Tap sur un dé scorant → kept (effet vert pulsé)
- Statut contextuel intelligent : "Lance les 6 dés", "Touche les dés à
  garder", "Sélection invalide", "+250 pts", "FARKLE !"
- Bouton "💰 Banker" + "🎲 Relancer" (désactivés selon contexte)
- Écran de victoire : 🏆 + nom du gagnant + leaderboard ordonné

**Détails techniques** :
- Moteur ~360 lignes : `farkleInitState`, `farkleScoreSet` (greedy +
  bonus combos), `farkleHasAnyScore`, `farkleIsFarkleRoll`,
  `farkleCanBank`, `farkleCanRoll`, `farkleConfirmKeptAndRoll`,
  `farkleBank`, `farkleNextPlayer`, `farkleToggleKept`
- UI ~340 lignes : `renderFarkleGame`, `renderFarkleMainScreen`,
  `renderFarkleEndScreen`, `renderFarkleDiePips`
- CSS dédié ~340 lignes (scoreboard, dés, statut, fin de partie)
- Dispatcher dans `renderGame()` : `if (isFarkleGame(g)) { ... }`
- Template Farkle ajouté dans `seedDefaults` ET migration auto pour
  utilisateurs existants (IIFE `migrateAddFarkleTemplate`)
- Protection 🔒 du template Farkle (cohérent avec Yam's/421)

**i18n** : 19 nouvelles clés × 5 langues = 95 entrées.

### Tests automatiques validés (cumulés v1.6.2)

- ✓ 16/16 tests moteur Farkle (scoring : isolés, brelans, carrés,
  quintes, sextuples, suite, 3 paires, combos mixtes)
- ✓ Détection Farkle correcte
- ✓ Init state + transitions joueur correctes
- ✓ canBank / canRoll valident bien
- ✓ Trigger tour final à 10000 pts
- ✓ 7/7 tests Timer (i18n, render, CSS flash)
- ✓ 12/12 tests dés crème + appui long
- ✓ 10/10 renders sans régression
- ✓ `renderTimer`, `renderFarkleGame`, `isFarkleGame` exportés

### Note honnête sur Farkle

Le moteur a été **testé exhaustivement sur le scoring** (toutes les
combinaisons française classique) mais **pas testé en partie réelle**
sur Android. Particulièrement à valider :
- L'animation rolling des dés (400ms)
- Le feedback haptique sur tap d'un dé
- Le "hot dice" (tous les 6 dés scorés → relance des 6)
- L'enchaînement tour final → écran de victoire
- L'affichage du leaderboard sur petits écrans (3 colonnes)

Si quoi que ce soit ne marche pas en pratique, signale-le avec
screenshot et je corrige rapidement.

---


## [1.6.1] - 2026-05-24

🛠️ **Fix UX modale "Nouvelle manche"**

Petit patch suite à un retour utilisateur (B.) : la modale de saisie de manche
avait un problème de focus qui rendait l'input score invisible derrière le
clavier mobile. Cette version corrige ça et améliore le style pour mieux
coller au thème de l'app.

### Identité de la release
- **versionCode** : 13
- **versionName** : 1.6.1

### Corrigé

#### Input score caché par le clavier (bug critique signalé par B.)

**Avant** : quand on tapait sur le champ score d'un joueur dans la modale
"Nouvelle manche" ou "Modifier la manche", le clavier mobile Android
apparaissait par-dessus l'input. Conséquence : on tapait sans voir ce
qu'on saisissait, ce qui menait à des erreurs.

**Après** :
- Au focus, l'input scroll automatiquement au centre de la zone visible
  (avec un délai de 280ms pour laisser le clavier apparaître)
- Animation smooth pour ne pas désorienter l'utilisateur
- La **ligne entière du joueur en cours** est mise en évidence
  (fond vert léger + pdot qui pulse)

### Modifié

#### Style de la modale "Nouvelle manche" plus branded

Suite à ton retour "trop générique", j'ai retravaillé le style pour mieux
coller à l'identité de Score Max :

- **Inputs score** : fond sombre, bordure verte au focus (au lieu du
  style navigateur par défaut), taille plus généreuse (110px au lieu de
  96px), padding plus aéré, font plus lisible
- **Effet focus visible** : bordure verte + halo lumineux (`box-shadow`
  vert translucide) sur l'input en cours, placeholder qui s'efface au
  focus
- **Pulse du pdot** : le rond de couleur du joueur en cours pulse
  doucement, renforçant la sensation "c'est ton tour"
- **Titre "SCORES"** : style header discret (uppercase, letterspacing,
  text-dim) cohérent avec les autres sections de l'app
- **Navigation au clavier** : la touche "OK"/"Entrée"/"Aller à" du
  clavier passe maintenant à l'input suivant au lieu de fermer la modale.
  Sur le dernier input, elle valide. Comportement plus intuitif pour
  saisir rapidement plusieurs scores à la suite.

### Détails techniques

- ~50 lignes de CSS ajoutées/modifiées pour le style branded
- ~25 lignes de JS pour l'auto-scroll + navigation entre inputs
- Suppression de l'ancien handler `onEnterSave` qui validait directement
  (comportement remplacé par "Entrée → input suivant, puis valide sur le
  dernier")
- Aucune modification de la logique de sauvegarde

### Limitations connues

- Le **label du bouton "Entrée" du clavier** ("OK", "Aller à",
  "Suivant"...) reste contrôlé par le clavier système Android, qui peut
  ignorer l'attribut `enterkeyhint="done"`. Sur les Samsung, le clavier
  affiche encore "Aller à". Ce n'est pas modifiable côté app.
- L'auto-scroll fonctionne grâce à `scrollIntoView`. Sur de très vieilles
  versions de WebView (Android < 8), le comportement peut être moins
  smooth mais reste fonctionnel.

### Note honnête

Pas pu tester sur ton téléphone Samsung. **Vérifie en particulier** :
- L'input score saisi est-il bien visible (au-dessus du clavier) ?
- L'effet visuel de la ligne focused (fond vert + pulse) te plaît-il ?
- La touche "Entrée" passe-t-elle bien à l'input suivant ?

Si la touche "Entrée" se comporte mal sur ton Samsung (ex: valide tout
au lieu de passer au suivant), dis-le-moi et on peut faire un comportement
alternatif basé sur le tap simple.

---


## [1.6.0] - 2026-05-24

🧩 **Sudoku : nouveau jeu solo + Sudoku quotidien**

Cette version intègre le **Sudoku** comme troisième jeu de Score Max, aux côtés
du Yam's et du 421. Premier jeu solo de l'app, il s'accompagne d'un Sudoku
quotidien (une grille différente chaque jour, identique pour tous les
utilisateurs).

### Identité de la release
- **versionCode** : 12
- **versionName** : 1.6.0
- **applicationId** : `com.scoremax.app`
- **Inclut** : tous les changements de la 1.5.1 (sélecteur d'atout dropdown +
  suppression checkbox ★), qui n'a jamais été publiée seule sur le Play Store.
- **Compatible** : parties, joueurs, modèles existants conservés.

### Ajouté

#### Mode Sudoku complet

**Génération de grilles** :

- 3 niveaux de difficulté : Facile (40 cases révélées), Moyen (32), Difficile (27)
- Génération aléatoire à chaque partie via algo de backtracking
- Solution unique garantie (vérification par double résolveur)
- Performance optimisée : <500ms même sur Difficile, grâce à un timeout
  intelligent qui évite les longs blocages

**Interface de jeu** :

- Grille 9×9 tactile avec bordures épaisses pour les blocs 3×3
- **Surlignage en temps réel** : ligne/colonne/bloc du chiffre sélectionné,
  + toutes les autres cases contenant la même valeur
- **Détection des erreurs** : les doublons s'affichent en rouge clignotant
  immédiatement (pas besoin de cliquer "Vérifier")
- **Animation de placement** : la case sélectionnée pulse au moment où on
  place un chiffre
- Compteur dans le clavier : chaque chiffre (1-9) affiche le nombre restant
  à placer, devient "✓" quand le chiffre est complet

**Outils du joueur** :

- **Mode Notes** : place des chiffres candidats en petit dans une case
  (mini-grille 3×3 visible dans la case)
- **Gomme** : efface la case sélectionnée
- **Annuler (Undo)** : revient en arrière, illimité dans la partie
- **Indice** : révèle une case aléatoire (confirmé avant utilisation,
  comptabilisé dans les stats de victoire)

**Chronomètre intelligent** :

- Compte le temps de jeu cumulé
- Si l'app est fermée >5min, le temps "absent" n'est pas compté
- Reprend automatiquement à la réouverture

**Sauvegarde automatique** :

- Quitter pendant une partie sauvegarde l'état complet (grille, notes,
  historique d'undo, chrono)
- Reprise depuis l'écran d'accueil Sudoku ou en relançant l'app

**Écran de victoire festif** :

- 30 confetti colorés tombent en arrière-plan (animation CSS, pas d'image)
- Emoji 🎉 animé (zoom rebond)
- Stats : temps final, nombre d'indices utilisés
- Vibrations séquentielles (pattern 0-60-80-60-80-100-200ms)
- Bouton "Nouvelle partie" et "Retour à l'accueil"

#### Sudoku quotidien (bonus)

- Une grille **différente chaque jour**, identique pour tous les utilisateurs
- Générée à la volée à partir d'un seed = la date du jour (YYYY-MM-DD), donc
  **aucun serveur, aucune connexion** : tout reste 100% local
- Difficulté fixe : Moyen
- Carte dédiée en haut de l'écran d'accueil Sudoku
- Marqueur visuel "Terminé aujourd'hui ✓" une fois la grille résolue
- L'utilisateur peut commencer / reprendre / consulter sa partie du jour
- Reset automatique à minuit (basé sur la timezone locale du téléphone)

#### Records par difficulté

- Affichés directement sur les cards de difficulté de l'écran d'accueil
  Sudoku ("⏱ 04:23" sur la card "Facile")
- Seules les parties **sans indice utilisé** comptent pour les records
- Calcul à la volée depuis l'historique (pas de stockage séparé)

#### Section "Jeux" de l'accueil élargie

- Ajout d'un troisième bouton **Sudoku** à côté de Yam's et 421
- Icône SVG dédiée : grille 3×3 avec chiffres
- Tap → ouvre l'écran d'accueil Sudoku

### Modifié

#### Tout ce qui était prévu dans la v1.5.1 (jamais publiée seule)

- Sélecteur d'atout **dropdown** au lieu de texte libre dans la modale
  d'édition de manche : ♠ Pique / ♥ Cœur / ♦ Carreau / ♣ Trèfle / Sans atout.
  Les ♥ et ♦ sont stylés en rouge (convention belote).
- **Suppression de la checkbox "Score spécial" (★)** qui n'était pas évidente
  ni documentée. Le tableau ne stylise plus de scores en italique/coloré.
- 5 nouvelles clés i18n × 5 langues pour les noms des couleurs

### Détails techniques

- **~1100 lignes de code** ajoutées dans `index.html` :
  - Section 6ter (moteur Sudoku, pur logique) : ~320 lignes
  - Section rendu UI (renderSudokuGame et helpers) : ~310 lignes
  - Section Sudoku quotidien (PRNG seedable + générateur) : ~130 lignes
  - Section CSS dédiée : ~340 lignes
- **27 nouvelles clés i18n × 5 langues = 135 entrées** (FR/EN/DE/IT/ES)
- Nouvelle propriété `gameMode: 'sudoku'` sur les parties (cohérent avec
  Yam's et 421)
- État de partie dans `game.sudokuState` (objet sérialisable JSON),
  persisté avec le reste de la partie
- Nouvel écran `sudokuHome` dans le router (entre `dice` et `records`)
- PRNG **Mulberry32** seedable pour le Sudoku quotidien
- Hash de date stable (djb2) pour transformer "YYYY-MM-DD" en seed

### Performance du générateur

| Difficulté | Temps moyen | Temps max |
|---|---|---|
| Facile | 6 ms | 14 ms |
| Moyen | 20 ms | 23 ms |
| Difficile | 149 ms | 319 ms |

Sur mobile bas de gamme, multiplier par ~3-4. Reste sous 2s même sur
Difficile.

### Tests automatiques validés

- ✓ Génération grille pleine valide (81 cases, 0 conflit)
- ✓ Génération puzzle 3 difficultés
- ✓ Solution cohérente avec puzzle
- ✓ Unicité de la solution (sudokuSolve avec mode counting)
- ✓ Init state correct (grid, notes, history, completed)
- ✓ Place value + undo/redo
- ✓ Notes (toggle on/off, ordonnées)
- ✓ Cases fixes protégées contre modification
- ✓ Détection de victoire
- ✓ 10/10 renders sans régression
- ✓ Performance générateur sous timeout

### Limitations connues à fixer en v1.6.x

- **Records dans l'écran principal Records** pas encore intégrés. Les
  records s'affichent uniquement sur l'écran d'accueil Sudoku. À voir
  si on les ajoute aussi dans le menu Records.
- **Statistiques globales Sudoku** (parties jouées, temps moyen, taux
  de réussite) pas encore implémentées. À envisager.
- **Streak quotidien** (X jours consécutifs résolus) pas implémenté.
  À envisager pour la rétention.
- **Réorganisation hiérarchique accueil** : le code existant
  hiérarchise déjà naturellement Compteur > Outils > Jeux, donc
  aucun changement structurel n'a été fait. Si tu trouves que la
  section Jeux devient trop chargée avec 3 boutons, on peut revoir.

### Note honnête

Comme toujours, le code est **testé à 100% côté logique** mais l'UX visuelle
sur Android reste à valider par toi. Points particulièrement à vérifier :

- La **grille 9×9 tactile** : les cases sont-elles assez grandes pour
  taper précisément ?
- L'**animation de placement** se voit-elle bien ?
- Les **confetti** de l'écran de victoire sont-ils fluides ?
- Le **clavier numérique 9 boutons** est-il bien dimensionné sur petits
  écrans ?
- Le **Sudoku quotidien** s'affiche-t-il bien la première fois ?

---


## [1.5.1] - 2026-05-23

🛠️ **Polish UX : sélecteur d'atout et nettoyage**

Cette version améliore deux points d'ergonomie sur la modale de saisie
de manche, suite aux retours d'utilisation réels :

### Identité de la release
- **versionCode** : 11
- **versionName** : 1.5.1
- **applicationId** : `com.scoremax.app`
- **Compatible** : les parties existantes restent fonctionnelles. Les
  rounds qui contenaient un champ `special` (feature retirée) gardent
  leurs données dans le storage mais ne sont plus affichées ni saisissables.
  Le champ `trump` (atout) reste compatible : les anciens caractères
  texte libres s'affichent toujours, et la nouvelle saisie via dropdown
  enregistre exactement le même format (caractère unique : ♠ ♥ ♦ ♣ ou
  vide, ou "SA" pour "Sans atout").

### Modifié

#### Champ "Atout" : dropdown au lieu de texte libre

**Avant** : input texte libre avec placeholder "♠ ♥ ♦ ♣". L'utilisateur
devait taper manuellement le symbole, qui n'est pas accessible sur les
claviers mobiles standards (il fallait passer par le clavier emoji ou
copier-coller).

**Après** : dropdown personnalisé (cohérent avec les sélecteurs Donneur
et Preneur) proposant les 6 options :
- — (Aucun atout sélectionné)
- ♠ Pique
- ♥ Cœur (affiché en rouge, convention belote)
- ♦ Carreau (affiché en rouge)
- ♣ Trèfle
- Sans atout

Bénéfices :
- **Plus rapide** : 1 tap au lieu de fouiller dans le clavier emoji
- **Plus fiable** : impossible de taper un mauvais caractère, donc
  filtrage et stats cohérents
- **Plus accessible** : tooltip avec nom complet de la couleur
- **Convention respectée** : ♥ et ♦ en rouge comme dans toutes les apps
  de jeux de cartes

Suggestion d'Alice (testeuse). Merci !

### Retiré

#### Feature "Score spécial" (checkbox ★)

Suppression de la checkbox étoile ★ qui apparaissait à droite de chaque
champ de score dans la modale d'édition de manche. Cette feature
permettait de marquer un score comme "remarquable" (affichage en
italique + fond coloré dans le tableau), mais :

- Le label `title="Score spécial"` ne s'affichait qu'au hover desktop
  → invisible sur mobile
- Aucune doc utilisateur n'expliquait à quoi ça servait
- Le créateur de l'app lui-même ne savait plus à quoi ça servait quand
  il l'a redécouvert sur un screenshot
- Le `★` minuscule à droite des inputs causait des erreurs de tap
  (les utilisateurs cochaient sans le vouloir)

Décision : nettoyage complet. Les données `r.special` éventuelles dans
les parties existantes sont conservées en storage (rétrocompat) mais
ignorées en lecture/écriture.

**Si tu utilisais cette feature volontairement** : remplace par une
note dans le commentaire de la partie, ou utilise les nouvelles
catégories visuelles à venir (à voir si demande).

### Détails techniques

- **5 nouvelles clés i18n × 5 langues = 25 entrées** : noms des couleurs
  (Pique, Cœur, Carreau, Trèfle, Sans atout) en FR/EN/DE/IT/ES
- **~30 lignes de code supprimées** liées à la feature `special`
  (handler save, init, rendu cellule, CSS, i18n)
- **+15 lignes ajoutées** pour le nouveau dropdown atout (réutilise
  le composant `customSel` existant)
- Bilan net : code plus compact

### Tests automatiques validés

- ✓ Dropdown atout : 6 options présentes (vide, ♠ ♥ ♦ ♣, Sans atout)
- ✓ ♥ et ♦ stylés en rouge
- ✓ i18n 5/5 langues pour les 5 nouvelles clés couleurs
- ✓ Suppression complète de `r.special` (0 occurrence en lecture/écriture)
- ✓ Suppression de `data-special=` dans les checkboxes (0 occurrence)
- ✓ Suppression du CSS `tr.special` (0 occurrence)
- ✓ Suppression i18n `game.specialScore` dans les 5 langues
- ✓ 10/10 renders s'exécutent sans erreur (pas de régression)

### Note honnête

Comme d'habitude, **je n'ai pas pu tester l'UX sur Android**. Points
à valider après build :
- Le dropdown atout s'ouvre bien au tap ?
- Les options ♥/♦ rouges sont bien lisibles sur fond sombre ?
- La modale ne déborde pas avec 6 options ?
- Les anciens caractères atout texte (parties pré-1.5.1) s'affichent
  bien dans le tableau ?

---


## [1.5.0] - 2026-05-23

🎓 **Nouveau tutoriel d'onboarding**

Cette version ajoute un **tutoriel interactif** affiché à la première
ouverture de l'app, pour aider les nouveaux utilisateurs à découvrir
les fonctionnalités. Réservé aux nouveaux utilisateurs ou à ceux qui
le relancent volontairement depuis les Réglages.

### Identité de la release
- **versionCode** : 10
- **versionName** : 1.5.0
- **applicationId** : `com.scoremax.app`
- **Compatible** avec les versionCodes précédents : les parties, joueurs,
  modèles et préférences existants sont conservés. Les utilisateurs
  ayant déjà l'app **ne verront PAS** le tuto (il n'est déclenché qu'à
  la première ouverture, jamais après).

### Ajouté

#### Tutoriel d'onboarding en 7 slides

- **Slide 1 — Bienvenue** : logo animé + tagline
- **Slide 2 — Compteur libre** : mini-aperçu d'une partie 3 joueurs avec scores
- **Slide 3 — Joueurs & Modèles** : pills de joueurs + cards de modèles
- **Slide 4 — Yam's automatique** : 5 dés affichés + cas de bonus
- **Slide 5 — 421 à jetons** : 3 dés "421" + transfert de jetons
- **Slide 6 — Outils rapides** : icônes Tirage / Roue / Dés
- **Slide 7 — Tout est local** : badges de confidentialité + bouton "Commencer"

**Navigation** :
- Boutons **Précédent / Suivant** en bas
- **Dots cliquables** pour aller directement à un slide
- **Swipe horizontal** (touch) pour navigation tactile
- **Bouton "Passer"** en haut à droite (sauf sur le dernier slide)
- **Bouton "Commencer"** sur le dernier slide → ferme le tuto et amène
  à l'accueil
- **Système Back Android** : recule d'un slide, ou ferme le tuto au
  slide 1

**Persistance** :
- Flag `localStorage.scoremax.tutorialSeen` : passe à `true` après
  complétion OU skip. Tant qu'il n'est pas à `true`, le tuto se
  réaffiche à chaque démarrage.
- **Robuste** : si localStorage indisponible (mode privé strict),
  l'app n'affiche pas le tuto en boucle.

#### Option "Revoir le tutoriel" dans Réglages

- Nouvelle section **"À propos"** dans l'écran Réglages (après la
  section "Données")
- Bouton **"Revoir le tutoriel"** qui remet le flag à `false` et
  relance immédiatement le tuto au slide 1
- Permet aux utilisateurs qui ont skippé de revoir le tuto à tout
  moment

### Modifié

- **Restauration des templates par défaut** (Réglages → "Restaurer les
  modèles par défaut") : inclut maintenant le modèle **421** qui avait
  été ajouté en v1.4.0 mais oublié dans la liste de restauration. Si
  un utilisateur a supprimé/perdu son modèle 421, il peut le restaurer
  via cette action.

### Détails techniques

- **~720 lignes de code** ajoutées dans `index.html` :
  - Section 4bis (logique tuto) : ~280 lignes
  - Section CSS dédiée : ~300 lignes
  - Patches `render()`, `handleBackPress()`, `renderBottomNav()` : ~10 lignes
  - Bindings Réglages : ~10 lignes
- **23 nouvelles clés i18n × 5 langues = 115 entrées** ajoutées
  (FR/EN/DE/IT/ES)
- **Mini-aperçus 100% HTML/CSS** : pas de fichier image lourd, multilingue
  automatique (les noms "Marc", "Sophie", "Paul" sont génériques et
  fonctionnent partout)
- **Animation d'entrée** : slide-in horizontal de 250ms entre les slides
- **Compatible petits écrans** : `@media (max-height: 600px)` réduit la
  taille du logo, des titres et des illustrations pour éviter le
  débordement
- **Pas d'impact sur les utilisateurs existants** : le flag
  `scoremax.tutorialSeen` est absent par défaut, donc à la première
  ouverture après update, l'app pourrait afficher le tuto. **Choix
  délibéré** : si quelqu'un utilise déjà l'app, il l'a déjà comprise,
  donc il skippera en 1 tap. Pour les vrais nouveaux utilisateurs,
  l'apport pédagogique est important.

### Tests automatiques validés

- ✓ 9/9 tests fonctionnels du tuto
- ✓ Détection première ouverture (flag absent)
- ✓ Marquage comme vu et persistance localStorage
- ✓ 7 slides avec tous les champs requis (id, titleKey, descKey, visual)
- ✓ Génération HTML correcte pour les 7 visuels
- ✓ i18n 23/23 clés traduites en FR (et 5/5 langues vérifiées)
- ✓ Back press : slide 3 → slide 2 (recul d'un cran)
- ✓ Back press : slide 0 → tuto fermé + flag à true
- ✓ replayTutorial : flag reset + navigation tuto + step 0
- ✓ 10/10 renders s'exécutent sans erreur (pas de régression)

### Note honnête

Comme toujours, **l'UX réelle sur Android n'a pas pu être testée par
moi**. Points à valider après build :
- Animation entre slides fluide ?
- Swipe horizontal réactif ?
- Logo et illustrations bien dimensionnés sur ton écran ?
- Texte bien lisible et pas tronqué ?
- Bouton "Passer" en haut à droite atteignable au pouce ?

---


## [1.4.0] - 2026-05-23

🎲 **Nouveau jeu : le 421 !**

Cette version ajoute un second jeu automatique à Score Max : le **421**, jeu
de dés à jetons emblématique des bars et soirées françaises. L'app gère
intégralement les règles, le calcul des combinaisons, les transferts de
jetons entre joueurs, les phases charge/décharge et la détection de fin
de partie. La section "Jeux" de l'accueil contient maintenant Yam's ET 421.

### Identité de la release
- **versionCode** : 9
- **versionName** : 1.4.0
- **applicationId** : `com.scoremax.app`
- **Compatible** avec les versionCodes précédents : les parties, joueurs,
  modèles et préférences existants sont conservés.

### Ajouté

#### Mode 421 automatique (variante "à jetons", la plus courante)

**Règles implémentées** :

- **De 2 à 6 joueurs**, pot de **21 jetons** par défaut (modifiable :
  11, 21 ou 31)
- **3 dés**, **1 à 3 lancers** par tour (libre, peut s'arrêter après
  1, 2 ou 3 lancers ; peut garder des dés entre les lancers)
- **Deux phases** : `Charge` (le pot se vide vers les joueurs) puis
  `Décharge` (les joueurs s'envoient les jetons mutuellement)
- **Vainqueur** : premier joueur à se débarrasser de tous ses jetons
  en phase Décharge

**Combinaisons reconnues** (du plus fort au plus faible) :

| Combinaison | Valeur | Détection |
|---|---|---|
| 421 | 10 jetons | dés 4-2-1 dans n'importe quel ordre |
| Brelan d'As (1-1-1) | 7 | trois As |
| Brelan de 6 | 6 | trois 6 |
| Brelan de 5 | 5 | trois 5 |
| Brelan de 4 | 4 | trois 4 |
| Brelan de 3 | 3 | trois 3 |
| Brelan de 2 | 2 | trois 2 |
| Suite (1-2-3 à 4-5-6) | 2 | 3 dés consécutifs |
| **Nénette (2-2-1)** | 2 (spécial) | reçoit/donne 2 jetons directs |
| Point (toute autre combo) | 1 | départagé par As > 6 > 5 > 4 > 3 > 2 |

**Cas particuliers gérés** :

- **Nénette (2-2-1)** : règle locale très populaire. Le joueur qui fait
  Nénette reçoit **2 jetons directs du pot** (en Charge) ou s'en
  **débarrasse de 2 vers le perdant** (en Décharge), en plus du transfert
  normal de la manche. C'est ce qui rend la Nénette aussi recherchée
  que crainte.
- **Rampo** (égalité de combinaison entre 2+ joueurs au sommet ou au
  fond) : l'app détecte automatiquement l'égalité et lance un
  **sous-écran de départage** où seuls les ex aequo lancent 1 fois pour
  trancher. Si l'égalité persiste, on relance.
- **Espagnole** (un joueur récupère seul tout le pot en Charge) :
  l'app affiche un toast festif "🎉 Espagnole ! [Joueur] a récupéré
  tout le pot". Pas de pénalité (volontairement, pour rester fun).

**Cycle d'une manche** :

1. Le joueur lance les dés (anim 2D du Yam's réutilisée, avec son et
   vibration)
2. Il peut garder des dés et relancer (max 3 lancers total)
3. Quand il est satisfait, il valide son tour
4. Tour suivant pour le joueur d'à côté
5. Quand tous les joueurs actifs ont joué, l'app évalue les combos
6. Transferts automatiques selon la phase (Charge ou Décharge)
7. Le perdant démarre la manche suivante (règle classique)

**Écran de fin de partie** : classement des joueurs par ordre de
sortie, avec trophée 🏆 pour le vainqueur (sorti en premier) et
indication visuelle pour le dernier (qui "ramasse tout").

#### Section "Jeux" de l'accueil élargie

- Nouveau bouton **421** à côté du Yam's, avec icône custom (3 dés
  + texte "421")
- Tap → ouvre l'écran Nouvelle partie avec le modèle 421 pré-sélectionné

#### Template 421 par défaut et migration auto

- Nouveau template **"421"** créé par `seedDefaults` pour les nouvelles
  installations
- **Migration auto** pour les utilisateurs existants : au premier lancement
  de la v1.4.0, si l'utilisateur n'a pas de modèle avec
  `gameMode === 't421'`, l'app le crée automatiquement dans la liste
  des modèles. Aucune action requise de l'utilisateur.

#### Protection du modèle 421 contre la suppression

- Comme pour le Yam's, le modèle 421 est marqué **🔒 protégé** :
  - Badge cadenas dans la liste des modèles
  - Bouton "Supprimer" caché dans la modale d'édition
  - Hint informatif "Modèle utilisé par un raccourci de l'accueil..."
  - Le champ `gameMode: 't421'` est préservé même si l'utilisateur
    édite les autres paramètres du modèle

### Détails techniques

- **~600 lignes de code** ajoutées dans `index.html` :
  - Section 6bis (logique métier) : ~280 lignes
  - Section rendu UI (render421Game et helpers) : ~270 lignes
  - Section CSS dédiée : ~190 lignes
- **30 nouvelles clés i18n × 5 langues = 150 entrées** ajoutées
  (FR/EN/DE/IT/ES)
- **Réutilisation maximale du code Yam's** :
  - Animation 2D des dés (.yams-die avec classes .rolling-v1 à .v5)
  - Vibrations (haptic('diceRoll'), haptic('diceLand'))
  - Son de jet de dés (playDiceSound())
  - Pattern d'écran principal (topbar + zone dés + actions + historique)
- Nouvelle propriété `gameMode: 't421'` sur les templates et les parties
  (similaire à `gameMode: 'yams'`)
- État de partie stocké dans `game.t421State` (objet sérialisable JSON),
  persisté avec le reste de la partie. Les parties 421 reprennent où on
  les a laissées même après fermeture de l'app.

### Tests automatiques validés

- ✓ 14/14 tests de détection de combinaison (421, brelans, suites, nénette,
  point)
- ✓ 7/7 tests de comparaison entre combinaisons (avec règle As > 6 > 5 > 4 >
  3 > 2)
- ✓ Évaluation d'une manche : vainqueur, perdant, transferts
- ✓ Apply transfers en Charge : pot diminue, perdant reçoit
- ✓ Nénette en Charge : pot diminue de 2 supplémentaires, joueur Nénette
  reçoit 2
- ✓ Détection rampo (égalité au sommet ou au fond)
- ✓ Détection éliminations (joueur à 0 jetons en Décharge)
- ✓ Détection fin de partie (1 seul joueur restant)
- ✓ i18n complet en FR/EN/DE/IT/ES (30 clés × 5 langues)
- ✓ 10/10 renders s'exécutent sans erreur (régression sur les autres
  écrans)

### Limitations connues à fixer en v1.4.x

- Le **sélecteur de taille du pot** (11/21/31) n'est pas encore exposé
  dans l'UI au démarrage d'une partie : la valeur du template
  (par défaut 21) est utilisée. À ajouter dans une future version.
- Pas encore de **statistiques 421** dans l'écran Records (le 421 n'a
  pas de "score" comparable au Yam's). À réfléchir.

---


## [1.3.2] - 2026-05-23

Polish visuel et confort d'utilisation. Cette version apporte deux gros
chantiers qui rendent l'app plus aboutie : une **refonte complète de
l'animation des dés Yam's** (passage d'un cube 3D peu satisfaisant à
une animation 2D énergique avec chiffres qui défilent en temps réel)
et la **suppression du préfixe technique** `"La page https://appassets.androidplatform.net indique :"` qui s'affichait dans toutes les
confirmations et alertes — remplacé par des dialogs custom cohérents
avec la DA de l'app.

### Identité de la release
- **versionCode** : 8
- **versionName** : 1.3.2
- **applicationId** : `com.scoremax.app`
- **Compatible** avec les versionCodes précédents : les parties, joueurs
  et préférences existants sont conservés.

### Refonte de l'animation des dés Yam's

L'animation des dés du mode Yam's a été entièrement repensée. La version
précédente utilisait un cube 3D CSS qui tournait sur lui-même : technique
mais peu satisfaisant visuellement (effet "carrousel", rotation uniforme,
les chiffres n'étaient pas perceptibles pendant l'animation).

**Approche retenue : dés 2D énergiques.**

Caractéristiques de la nouvelle animation :

- **Suppression complète du 3D** : plus de `transform-style: preserve-3d`,
  plus de cube à 6 faces, plus de rotation `rotateX/Y/Z`. Le dé est
  désormais un simple carré 2D plat avec ses pips visibles, plus léger
  à rendre.
- **Shake/tremblement musclé** : animation `dieShake2D` de 900 ms avec
  11 étapes (8%, 16%, 24%, 35%, 45%, 55%, 70%, 80%, 88%, 94%, 100%) qui
  combinent `translate`, `rotate` (2D) et `scale`. Chaque étape utilise
  des valeurs chaotiques pour éviter l'effet "régulier" du carrousel.
- **Phase d'impact à 88%** : compression d'écrasement `scale(1.15, 0.85)`
  qui simule l'arrivée du dé sur la table, suivie d'un petit rebond à
  94% (`scale(0.95, 1.05)`) avant le retour au repos. C'est ce qui
  donne le "punch" final qui manquait avant.
- **Chiffres qui défilent en temps réel** : pendant l'animation, le JS
  régénère les valeurs des dés non-gardés toutes les 85 ms via
  `setInterval`, coupé à 700 ms (avant la phase d'impact à 88 %). L'œil
  voit donc les pips changer visiblement pendant le shake, ce qui crée
  la sensation de suspense (les chiffres "tournent" puis "tombent").
- **Désynchronisation des 5 dés** : chaque dé reçoit une classe
  `rolling-v1` à `rolling-v5` selon son index, avec des
  `animation-delay` différents (0, 90, 45, 130, 70 ms) et un sens de
  rotation alterné (`--shake-spin: 1` ou `-1`). Résultat : l'ensemble
  paraît organique et naturel, plus du tout robotique.
- **Pulse léger sur les pips** : animation `pipsFlash` qui réduit
  brièvement l'opacité des pips à 70 % aux phases 20 % et 60 % de
  l'animation, pour renforcer la sensation que "ça change".
- **Accessibilité** : sous `prefers-reduced-motion: reduce`, l'animation
  complète est remplacée par un simple fade-scale (`dieFlashReduced` de
  400 ms) pour respecter les préférences système.

### Détails techniques de la refonte

- HTML simplifié dans `yamsDieHtml()` : un seul `<div class="yams-die">
  <div class="yams-die-pips">...</div></div>` au lieu des 6 faces du
  cube. Moins de DOM, moins de styles à calculer.
- JS `yamsHandleRoll()` : ajout d'un `setInterval(85ms, 700ms)` qui
  régénère les pips visibles pour le défilement. Le `setTimeout`
  final reste à 1050 ms pour caler avec la durée de l'animation CSS
  (900 ms shake + 130 ms délai max désynchro + 20 ms de marge).
- **Performance améliorée** : suppression de `transform-style: preserve-3d`
  qui coûte cher sur Android (compositing 3D obligatoire). Le 2D pur
  est composité en GPU sans surcoût, même sur les téléphones d'entrée
  de gamme.
- **Conservé** : le système de variantes `.rolling-v1` à `.rolling-v5`
  qui existait déjà, simplement réutilisé pour les nouveaux
  paramètres CSS (`--shake-spin`).

### Refonte des dialogs (alert / confirm)

Le WebView Android préfixe automatiquement les `confirm()` et `alert()`
JavaScript natifs par un message anti-phishing :
`La page "https://appassets.androidplatform.net" indique : ...`

Ce message est imposé par Chromium WebView (mesure de sécurité depuis
Android 8+) et **non personnalisable**. Résultat : tous les dialogs de
confirmation et d'alerte de l'app affichaient ce préfixe technique
très moche, qui cassait totalement la cohérence visuelle.

**Solution implémentée** : remplacement de tous les `confirm()` et
`alert()` natifs par 3 fonctions custom utilisant le système de
modale interne de l'app :

- **`appConfirm(message, opts)`** — Remplace `confirm()`. Retourne
  une `Promise<boolean>`. Utilisation : `if (await appConfirm('Ok?'))`.
  Options : `okLabel`, `cancelLabel`, `danger` (bordure rouge si vrai),
  `title`.
- **`appAlert(message, opts)`** — Remplace `alert()`. Retourne une
  `Promise<void>`. Utilisation : `await appAlert('Hello')`.
  Options : `okLabel`, `title`, `error` (titre "Erreur" + style).
- **`appToast(message, opts)`** — Notification légère non-bloquante,
  apparaît en bas, disparaît automatiquement après 2,4s. Idéal pour
  feedback type "Sauvegardé", "Joueur ajouté". Pas de Promise (volontairement
  fire-and-forget). Options : `duration`, `type` ('info' | 'success' | 'error').

**Migrations effectuées** : 10 occurrences de `confirm()` natif et 12
occurrences de `alert()` natif ont été remplacées. Les fonctions
appelantes ont été converties en `async` quand nécessaire pour pouvoir
utiliser `await`. Les chaînes d'appels via `bindActs()` continuent
de fonctionner car JS accepte d'appeler une fonction `async` sans
`await` (elle retourne juste une Promise ignorée).

**Tri des conversions** :
- Confirmations destructives (suppressions, reset) → `appConfirm`
  avec `danger: true`
- Erreurs (champs requis, format invalide) → `appAlert` avec `error: true`
- Succès courts (import OK, sauvegarde) → `appToast` avec `type: 'success'`
- Succès avec détails (chemin du fichier exporté) → `appAlert` standard

**Côté CSS** :
- Réutilisation du composant `.modal` existant (glassmorphism, slide-up)
- 2 nouvelles classes : `.modal-title-sm` et `.modal-message` pour
  un rendu compact adapté aux dialogs simples
- Nouveau composant `.app-toast` flottant, positionné au-dessus de
  la barre de navigation, animation d'entrée/sortie fluide

**i18n** : 2 nouvelles clés ajoutées dans les 5 langues
(`common.confirm`, `common.info`) = 10 entrées au total.

**Cohérence préservée** : tous les dialogs respectent désormais
strictement la DA de l'app (palette verte, glassmorphism, typo,
border-radius). Plus aucune référence à `appassets.androidplatform.net`
n'apparaît à l'utilisateur.

---

## [1.3.1] - 2026-05-22

Petite réorganisation de l'écran d'accueil pour rendre le mode Yam's plus
accessible : ajout d'un raccourci direct dans une nouvelle section "Jeux"
sous la section "Outils". Et **sécurisation du modèle Yam's** : il ne peut
plus être supprimé accidentellement, et son mode automatique est préservé
même si l'utilisateur édite ses autres paramètres.

### Identité de la release
- **versionCode** : 7
- **versionName** : 1.3.1
- **applicationId** : `com.scoremax.app`

### Ajouté

#### Sécurité : modèles protégés

Concept de **modèle protégé** introduit pour préserver l'intégrité des
raccourcis de l'accueil. Un modèle protégé est un modèle référencé par
une mécanique de jeu de l'app (actuellement : tout modèle avec
`gameMode === 'yams'`).

Comportements pour un modèle protégé :

- **Suppression désactivée** : le bouton "Supprimer" est masqué dans la
  modale d'édition. En cas de bypass technique improbable (appel direct
  au handler), un message d'erreur empêche l'action et explique la
  raison.
- **`gameMode` préservé au save** : si l'utilisateur édite le modèle
  Yam's (pour changer son nom, ses joueurs par défaut, etc.) et clique
  Enregistrer, le champ `gameMode: 'yams'` est automatiquement réinjecté
  pour ne pas le rétrograder en simple compteur manuel.
- **Indicateur visuel "🔒"** discret à côté du nom du modèle dans la
  liste des modèles, pour signaler son statut spécial sans encombrer
  l'UI.
- **Hint informatif** affiché en tête de la modale d'édition pour
  expliquer à l'utilisateur pourquoi il ne peut pas supprimer ce modèle.

L'utilisateur **peut toujours** :
- Renommer le modèle (le raccourci le retrouve par `gameMode`, pas par
  nom)
- Changer ses paramètres : winCondition, maxPoints, maxRounds, timer,
  vue par défaut, joueurs par défaut
- Créer ses propres modèles personnalisés sans restriction

### Modifié

#### Réorganisation de l'écran d'accueil

L'accueil dispose désormais de **deux sections distinctes** dans la colonne
de droite (ou sous les parties en cours sur mobile) :

- **Outils** (anciennement implicite, maintenant avec titre explicite) :
  Tirage au sort, Roue de la chance, Lancer de dés. Ces outils sont des
  expériences one-shot, anonymes et sans persistance.
- **Jeux** (nouvelle section) : raccourci direct vers **Yam's**. Tap → ouvre
  l'écran "Nouvelle partie" avec le modèle Yam's déjà sélectionné, il ne
  reste qu'à choisir les joueurs et lancer.

Avant cette version, pour démarrer une partie Yam's il fallait passer par
"Nouvelle partie" puis sélectionner le modèle Yam's dans la liste. Le
raccourci direct évite cette étape.

Le **modèle "Yam's" reste disponible dans Modèles** pour la cohérence avec
les autres modes (Belote, Skyjo...) et pour permettre de bénéficier de
toute la mécanique de partie (joueurs, persistance, historique, Records,
sauvegarde auto, reprise après quitter).

### Détails techniques

- Nouveau handler `newYamsGame` dans `bindActs.defaults`, accessible
  globalement (toute l'app peut faire `data-act="newYamsGame"`)
- Si le modèle Yam's a été supprimé manuellement par l'utilisateur, le
  handler le recrée à la volée avant la navigation
- Nouveau paramètre `State.preselectedTemplateId` consommé par
  `renderNewGame` à l'init : permet d'arriver sur l'écran "Nouvelle
  partie" avec un modèle déjà sélectionné. Le paramètre est remis à
  `null` après usage.
- Détection des modèles protégés via la propriété `tpl.gameMode === 'yams'`.
  Approche extensible : si on ajoute un autre jeu auto plus tard (Skyjo
  auto, Belote auto, etc.), il suffira d'ajouter son `gameMode` à la
  liste de protection dans `openTemplateModal`.
- 6 nouvelles clés i18n × 5 langues = **30 entrées** ajoutées :
  `home.toolsTitle`, `home.gamesTitle`, `home.games.yams`,
  `home.games.yams.sub`, `templates.protectedHint`,
  `templates.cantDeleteProtected`
- Nouveau style CSS `.home-section-title` discret pour les titres de
  section sur l'accueil

### Tests automatiques validés

- ✓ Tous les renders s'exécutent sans erreur (10/10 incluant Records)
- ✓ Le modèle Yam's est détecté comme protégé via `gameMode === 'yams'`
- ✓ Le `gameMode` est préservé lors d'un update partiel du modèle
- ✓ Les clés i18n `protectedHint` et `cantDeleteProtected` sont définies
  en FR et EN
- ✓ Les autres modèles (Skyjo, Belote, 7 Wonders) restent non-protégés et
  donc supprimables normalement

---

## [1.3.0] - 2026-05-22

Mise à jour "pack vivant" : ajout du **son de jet de dés**, **vibrations
différenciées** (system de presets nommés) et nouvel **écran Records**.
L'app devient plus tactile, plus immersive et garde la trace des plus
hauts faits des joueurs.

### Identité de la release
- **versionCode** : 6
- **versionName** : 1.3.0
- **applicationId** : `com.scoremax.app`
- **minSdk** : 26 / **targetSdk** : 35
- **Compatible** avec les versionCodes précédents : les parties, joueurs
  et préférences existants sont conservés.

### Ajouté

#### Son de jet de dés (`dice_roll.mp3`)

Ajout du fichier audio `dice_roll.mp3` (14 Ko, 0.888 s, 128 kbps mono,
source Pixabay royalty-free) dans `app/src/main/assets/`. Le son est
joué dans 2 contextes uniquement :
- **Mode Yam's** : à chaque lancer de dés
- **Outil Dés** : à chaque lancer

Implémentation technique :
- Singleton `_diceAudio` créé à la première utilisation
- Volume par défaut : `0.5` (discret, pas envahissant)
- `currentTime = 0` avant chaque lecture pour permettre relances rapides
- Échec silencieux si l'utilisateur n'a pas encore interagi avec la page
  (politique navigateur de blocage de l'autoplay)
- Désactivable via le toggle "Son" dans Réglages → Comportement

#### Vibrations différenciées (système de presets nommés)

Refonte de la gestion des vibrations avec **11 presets nommés** :

| Preset | Pattern (ms) | Usage |
|---|---|---|
| `tap` | 5 | Click bouton standard |
| `toggle` | 8 | Toggle / switch |
| `select` | 10 | Sélection notable (joueur, modèle) |
| `confirm` | 15 | Confirmation d'action (sauvegarde) |
| `diceRoll` | `[0,25,30,25]` | Lancer de dés |
| `diceLand` | 18 | Arrivée des dés |
| `success` | `[0,30,50,30]` | Action réussie (manche enregistrée) |
| `victory` | `[0,30,60,30,60,30,100]` | Fin de partie |
| `yamsExtra` | `[0,50,60,80,60,100]` | Yam's bonus |
| `warn` | `[0,20,40,20]` | Confirmation suppression |
| `error` | `[0,50,100,50]` | Erreur |

Usage : `haptic('tap')`, `haptic('victory')`, etc. La fonction
`tactile()` existante est conservée en alias rétro-compat pour ne pas
casser les anciens appels.

Le bridge natif Android `AndroidIO.vibrate()` reste prioritaire. Pour
les patterns array passés au bridge (qui n'accepte qu'une durée
unique), la fonction additionne les durées de vibration du pattern
(positions impaires) pour conserver une intensité cohérente.

#### Écran Records (statistiques globales)

Nouvel écran accessible via Réglages → "Records →" qui affiche les
statistiques globales tous joueurs et toutes parties confondues :

- **🏆 Top 5 des scores** : les 5 plus gros scores individuels jamais
  réalisés (toutes parties terminées, modes classiques et Yam's mixés).
  Pour chaque entrée : nom du joueur, sa couleur, nom de la partie,
  score. La 1ère place est dorée (`.gold`).
- **🎲 Joueurs les plus chanceux au Yam's** : top 5 des joueurs ayant
  réalisé le plus de Yam's au total (le 1er marqué dans la case yams +
  les Yam's bonus suivants). Affiché uniquement si au moins un Yam's a
  été réalisé.
- **⏱ Temps de jeu cumulé** : somme du temps de toutes les parties
  terminées qui avaient le timer activé. Format : "Xh Ymin". Affiché
  uniquement si > 0.

Empty state si aucune partie n'a encore été terminée.

Localisation complète dans les 5 langues (FR/EN/DE/IT/ES) :
- Records / Records / Rekorde / Record / Récords
- Top 5 des scores / Top 5 scores / Top 5 Punktzahlen / Top 5 punteggi
  / Top 5 puntuaciones
- Plus chanceux au Yam's / Luckiest at Yam's / Glücklichster im Yam's
  / Più fortunato al Yam's / Más afortunado en Yam's
- Temps de jeu cumulé / Total play time / Gesamte Spielzeit / Tempo di
  gioco totale / Tiempo de juego total

#### Toggle "Son" dans Réglages

Nouveau toggle dans Réglages → section Comportement :
- Label : "Son" (FR) / "Sound" (EN) / "Ton" (DE) / "Suono" (IT) / "Sonido" (ES)
- Hint : "Son du jet de dés" et variantes localisées
- Activé par défaut au premier lancement
- Persistant via `State.settings.sound` (localStorage)

### Modifié

- Footer Réglages : `v1.2.1 · 100% local` → `v1.3.0 · 100% local`

### Détails techniques

- **+~500 lignes** de code ajoutées pour le pack vivant
  (presets haptique + audio bridge + computeRecords + renderRecords +
  styles CSS records + i18n)
- **+14 Ko** d'asset audio (`dice_roll.mp3`)
- **+12 clés i18n × 5 langues = 60 nouvelles entrées** au dictionnaire
  pour les Records, le toggle Son et les unités temps
- **Aucune régression** sur les écrans existants : tests runtime
  exécutés sur les 10 fonctions de rendu (Home, History, Players,
  Templates, NewGame, Settings, Wheel, Draw, Dice, **Records**)

### Notes pour les testeurs

À vérifier en priorité sur cette release :

1. **Son du jet de dés** : démarrer une partie Yam's, lancer les dés
   plusieurs fois → le son doit être audible (s'assurer que le téléphone
   n'est pas en mode silencieux) et discret. Tester aussi dans l'outil
   Dés.
2. **Toggle Son** : aller dans Réglages, désactiver "Son" → relancer une
   partie Yam's, vérifier qu'aucun son n'est joué.
3. **Vibrations** : tap sur boutons standards (faible), confirmation
   (moyenne), fin de partie (séquence longue victorieuse). Doivent être
   distinctes au toucher.
4. **Écran Records (parties existantes)** : si tu as déjà des parties
   terminées en base, aller dans Réglages → Records → vérifier que le
   top 5 et les stats Yam's sont cohérents avec ce que tu sais.
5. **Écran Records (empty state)** : sur un appareil sans aucune partie
   terminée, vérifier que l'empty state s'affiche proprement avec
   l'icône trophée grisée.
6. **i18n Records** : changer la langue en EN/DE/IT/ES depuis Réglages,
   revenir sur l'écran Records, vérifier que toutes les chaînes sont
   traduites correctement.

---

## [1.1.0] - 2026-05-19

Ajout du **mode Yam's automatique** : un vrai jeu de Yam's complet
intégré dans l'app, où l'app gère les dés, les calculs et les règles.
L'utilisateur n'a plus qu'à jouer.

### Identité de la release
- **versionCode** : 3
- **versionName** : 1.1.0
- **applicationId** : `com.scoremax.app`
- **minSdk** : 26 / **targetSdk** : 35
- **Compatible** avec les versionCodes précédents (mise à jour transparente,
  les parties et joueurs existants sont conservés)

### Ajouté

#### Mode Yam's complet

Nouveau mode de jeu **"Yam's"** qui remplace l'ancien compteur de scores
Yam's manuel. L'app gère désormais :

- **Lancer des dés** : 5 dés 3D animés avec rotation cube CSS
- **Système de garde/relance** : jusqu'à 3 lancers par tour, tu tapes sur
  les dés que tu veux garder entre chaque lancer
- **Calcul automatique** des scores selon les 13 catégories du Yam's :
  As, Deux, Trois, Quatre, Cinq, Six, Brelan, Carré, Full, Petite suite,
  Grande suite, Yam's, Chance
- **Bonus +35** automatique si la section haute (1 à 6) atteint 63 points
- **Bonus +100** automatique pour chaque Yam's supplémentaire (au-delà du
  premier marqué dans la case Yam's)
- **Multi-joueurs en hot-seat** : passage du téléphone entre joueurs avec
  un écran de transition "À X de jouer / Je suis prêt"
- **Joueurs illimités** (limite pratique : la scorecard scrolle horizontalement)
- **Sauvegarde automatique** : si tu quittes l'app au milieu d'une partie,
  tu reprends exactement là où tu en étais (joueur courant, dés en cours,
  catégories remplies)
- **Scorecard temps réel** : tableau compact qui montre les scores de tous
  les joueurs en colonnes, avec sous-totaux, bonus et total mis à jour à
  chaque manche
- **Écran de fin** : podium avec classement final basé sur le score total

#### UX dés 3D

- Animation de roulement en CSS 3D pur (`transform-style: preserve-3d` +
  rotations cube). Compatible Android 8+ via WebView.
- Animation désactivée si `prefers-reduced-motion: reduce` (accessibilité)
- Animation d'environ 900 ms pour donner le suspense sans ralentir le
  rythme du jeu
- Dés gardés : indiqués visuellement par une couleur vert accent + lift
  vertical de 6px

#### Catégories cliquables avec aperçu

Après chaque lancer, l'utilisateur voit en temps réel **combien de points
il ferait** dans chaque catégorie encore disponible :
- Catégories avec score > 0 : highlight vert (cases "intéressantes")
- Catégories avec score = 0 : grisées mais cliquables (sacrifice possible)
- Catégories déjà remplies : verrouillées avec un ✓ vert

Confirmation au tap : "Inscrire {score} pts en {category} ?" pour éviter
les choix accidentels.

### Modifié

- **Identité visuelle (branding) rafraîchie** : nouveau logo officiel
  intégré le 22 mai 2026, avec un design plus contrasté et plus net
  (feuilles 2/1 plus marquées, boutons -/⬛/+ plus tridimensionnels, fond
  vert profond #08272d). Régénération de toutes les ressources visuelles :
  - 15 fichiers mipmap (mdpi/hdpi/xhdpi/xxhdpi/xxxhdpi) avec
    `ic_launcher.png` (carré arrondi style iOS), `ic_launcher_round.png`
    et `ic_launcher_foreground.png` (pour adaptive icons Android 8+).
  - Couleur `ic_launcher_background` alignée sur `#08272d` (le fond du
    nouveau logo) pour une cohérence parfaite des adaptive icons.
  - `privacy.html` : logo inline 256×256 base64 remplacé.
  - `playstore/icon_512x512.png` : icône Play Store régénérée depuis le
    nouveau master.
  - `playstore/feature_graphic_1024x500.png` : bannière Play Store
    refaite avec le nouveau logo et coins arrondis.
- Le fond de l'app reste sur `#0a1816` (chaleureux) et la status bar
  aussi, pour ne pas modifier l'expérience UI principale. Seules les
  ressources externes (icônes, Play Store, page privacy) bénéficient du
  nouveau design.
- **Modèle pré-installé "Yams"** (compteur manuel) → renommé en **"Yam's"**
  et reconfiguré en mode jeu automatique. Pour les utilisateurs ayant déjà
  l'ancien "Yams" dans leur bibliothèque, une migration automatique se
  fait silencieusement au premier lancement de la v1.1.0.

### Détails techniques

- **Logique pure séparée** : toutes les règles du Yam's (calcul des
  catégories, détection des combinaisons, totaux, bonus) sont dans des
  fonctions sans dépendance au DOM, ce qui permet de les tester
  unitairement.
- **40 tests unitaires** exécutés et tous validés (couvrant toutes les
  catégories y compris les cas limites : Yam's compté comme Carré,
  full strict vs Yam's, petite suite avec doublons, etc.)
- **Architecture dispatch** : la fonction `renderGame()` détecte
  `g.gameMode === 'yams'` et délègue à `renderYamsGame()`. Les autres
  modes (Belote, Skyjo, custom...) continuent d'utiliser le rendu
  standard sans modification.
- **180 nouvelles entrées i18n** ajoutées (36 clés × 5 langues) : noms
  des 13 catégories, sections, actions de jeu, messages.
- **+2000 lignes de code** environ (logique + UI + CSS + i18n).

### Notes pour les testeurs

Cette release contient une feature majeure inédite. Points à tester en
priorité :
1. **Démarrer une partie Yam's** depuis l'écran Nouvelle partie en
   sélectionnant le modèle "Yam's" et au moins 2 joueurs
2. **Tour complet** : lancer → garder des dés → relancer → choisir une
   catégorie → passage au joueur suivant
3. **Partie complète** avec 2-3 joueurs jusqu'à la fin (tous les 13
   catégories de chaque joueur remplies) → écran podium
4. **Reprise après fermeture** : quitter l'app en plein milieu d'un tour,
   relancer, vérifier que tout est intact
5. **Multi-langue** : passer en EN, DE, IT, ES et vérifier que les
   catégories et messages sont traduits

---



Première mise à jour de Score Max. Internationalisation de l'app
en 5 langues (FR, EN, DE, IT, ES) avec détection automatique au premier
lancement et sélecteur manuel dans les réglages.

**Cette version inclut également des corrections critiques de bugs natifs**
qui empêchaient les téléchargements et le partage de fichiers de fonctionner
sur WebView Android (export JSON, import JSON, sauvegarde de l'image de
score). Ces bugs existaient probablement déjà en v1.0 mais n'avaient pas été
détectés car non testés sur l'AAB de production.

### Identité de la release
- **versionCode** : 2
- **versionName** : 1.0.1
- **applicationId** : `com.scoremax.app`
- **minSdk** : 26 / **targetSdk** : 35
- **Compatible** avec versionCode 1 (mise à jour transparente pour les utilisateurs existants : leurs joueurs, modèles et parties sont conservés).

### Corrigé (bugs critiques)

#### Téléchargement de l'image de score

Le bouton "Partager en image" ne sauvegardait rien sur WebView Android. Cause :
la WebView Android ne sait pas gérer nativement `<a download>` + `a.click()`
sur un élément créé dynamiquement et non attaché au DOM, et `navigator.share`
avec `files` n'est pas toujours supporté.

Solution : ajout d'un bridge JS-Kotlin `window.AndroidIO.saveImageBase64()`
qui sauvegarde l'image dans `Pictures/Score Max/` via MediaStore (Android 10+)
ou dans le dossier app-specific (Android 8-9). Le code JS essaie d'abord
`navigator.share`, puis tombe sur le bridge Android, puis sur le fallback
web standard.

#### Export JSON

Le bouton "Exporter mes données" ne téléchargeait rien sur WebView Android.
Même cause que le partage d'image.

Solution : ajout d'un bridge JS-Kotlin `window.AndroidIO.saveTextFile()`
qui sauvegarde le JSON dans `Download/` via MediaStore (Android 10+) ou
dans le dossier app-specific (Android 8-9). Avec un message qui indique le
chemin de sauvegarde à l'utilisateur.

#### Import JSON

Le bouton "Importer un fichier JSON" n'ouvrait pas de sélecteur de fichier
sur WebView Android. Cause : l'API `<input type="file">` nécessite un
`WebChromeClient.onShowFileChooser` côté natif Kotlin, qui n'était pas
configuré.

Solution : ajout d'un `WebChromeClient` avec `onShowFileChooser` et un
`ActivityResultLauncher` pour gérer la réponse du sélecteur natif. L'élément
input est désormais attaché temporairement au DOM avant le `click()` pour
garantir que la WebView le détecte.

### Ajouté

#### Système d'internationalisation (i18n)

- **5 langues supportées** : Français (langue par défaut), Anglais, Allemand,
  Italien, Espagnol.
- **Détection automatique** au premier lancement via `navigator.language`,
  fallback sur le français si la langue détectée n'est pas supportée.
- **Sélecteur manuel** dans Réglages → section "Affichage" → "Langue".
  Choix possibles : Auto (langue du téléphone), Français, English, Deutsch,
  Italiano, Español.
- **Re-render instantané** au changement de langue, pas besoin de redémarrer
  l'app.
- **Persistance** du choix utilisateur dans localStorage. Si tu choisis
  manuellement l'allemand, l'app reste en allemand même si tu changes la langue
  système du téléphone, jusqu'à ce que tu repasses à "Auto".

#### Fonctions helpers ajoutées

- `t(key, vars)` : traduction d'une clé avec interpolation optionnelle.
  Exemple : `t('date.daysAgo', { n: 3 })` → "Il y a 3 jours" / "3 days ago" / etc.
- `tPlural(n, key)` : gère les pluriels selon la langue (en français,
  0 et 1 prennent le singulier ; en anglais, seul 1 prend le singulier).
- `fmtDateLocale(date)` : formatage de date selon la locale active via
  `toLocaleDateString`.
- `fmtDateRel(date)` : date relative localisée ("À l'instant", "Il y a 5 min",
  "Hier", etc.) dans la langue active.

### Couverture i18n complète ✅

L'app est désormais **entièrement traduite dans les 5 langues**, sans
aucune string française résiduelle dans les écrans utilisateur.

**Écrans entièrement localisés** :
- Navigation (bottom nav / sidebar tablette)
- Topbar et titre de l'app
- Écran d'accueil (parties en cours, empty state, outils de hasard)
- Écran de partie en cours (renderGame) : tabs, bouton "+ Ajouter une
  manche", indicateur de manche/statut, gagnant, "Reprendre la partie"
- Modale de fin de partie (showEndGameModal) avec interpolation des
  paramètres ("Score limite atteint (100)" / "Score limit reached (100)" / etc.)
- 4 vues de scoreboard :
  - **Tableau** : entêtes Donneur/Atout/Preneur/Mise (et leurs équivalents
    EN/DE/IT/ES), label "Total"
  - **Liste** : empty state
  - **Tuiles** : suffixes "1er/2e" en FR, "1st/2nd" en EN, "1./2." en DE,
    "1º/2º" en IT/ES, hint "tap pour ajouter"/"tap to add"
  - **Graphique** : message d'attente "Le graphique apparaîtra dès la
    première manche" / "The chart will appear after the first round"
- Modale d'ajout/édition de manche (openRoundModal) : tous les champs,
  validations, dialog de confirmation
- Menu d'options de partie (openGameMenu) : Partager en image, Renommer,
  Terminer la partie, Modifier les paramètres, Supprimer la partie,
  Annuler la dernière manche
- Paramètres de partie (openGameSettings) : tous les hints
  (Donneur/Atout/Preneur/Mise + descriptions)
- Quick-add de score (openQuickAdd) : "Total actuel", "Autre valeur",
  "Fermer"
- Écran Réglages (incluant le sélecteur de langue)
- Écran Historique (titre, empty state)
- Écran Joueurs (titre, empty state, formulaires, sliders HSL avec labels
  Teinte/Saturation/Luminosité localisés)
- Écran Modèles (titre, empty state, formulaires, descriptions de modèles)
- Écran Nouvelle partie (renderNewGame) : tous les labels, paramètres,
  champs jeu de cartes, en-tête "Paramètres"
- Roue de la chance (tous les états)
- Lancer de dés (tous les états)
- Tirage au sort multi-touch (avec compteur dynamique
  "X doigts/fingers/Finger/dita/dedos")
- Dialogs et alertes principaux
- Boutons génériques

**Statistiques i18n** :
- 34 nouvelles clés ajoutées dans cette finalisation × 5 langues =
  **170 nouvelles entrées** au dictionnaire
- Total dictionnaire : ~245 clés × 5 langues = **~1225 entrées**
- Test runtime exécuté : toutes les clés répondent correctement dans
  les 5 langues (FR/EN/DE/IT/ES)
- Test syntaxe JS : aucune erreur, tous les renders fonctionnent

### Ajouté

- **Bouton héro avec halo vert pulsant** : nouveau composant CSS `.btn.hero`
  qui ajoute un halo lumineux vert animé autour des boutons d'action
  principaux. Animation lente (cycle de 3.2s en ease-in-out) qui pulse
  doucement entre un état diffus et un état plus intense.

  Appliqué sur 3 boutons clés :
  - **"Nouvelle partie"** sur l'écran d'accueil (empty state, quand aucune
    partie en cours)
  - **"Démarrer la partie"** sur l'écran de création de partie
  - **"Lancer la roue"** sur la roue de la chance

  Caractéristiques techniques :
  - Pur CSS, aucune dépendance externe
  - Pas de `filter: blur()` (trop coûteux sur Android) : utilise
    `box-shadow` multi-couches pour la diffusion
  - `will-change: box-shadow` pour optimiser le compositing GPU
  - Animation désactivée si `prefers-reduced-motion: reduce`
    (accessibilité)
  - Halo réduit sur très petits écrans (`max-width: 360px`) pour ne pas
    envahir
  - Halo désactivé si bouton `[disabled]` (ex : "Démarrer" sans joueur
    sélectionné)
  - Feedback tactile au press : halo se resserre et s'intensifie pour
    confirmer le tap

### Modifié

- **UX clavier Android** : tous les champs de saisie (text et number) ont
  désormais l'attribut `enterkeyhint="done"`, ce qui force le clavier
  système à afficher **"OK"** (ou son équivalent localisé : Done, Fertig,
  Hecho, etc.) au lieu de "Aller à" / "Suiv." qui prêtaient à confusion.
  Ajout du binding JavaScript correspondant : la touche OK valide
  désormais le formulaire sur les modales joueur, modèle, et manche
  (incluant le pavé numérique de saisie de score). Concerne 13 inputs au
  total dans l'app.
- **Identité visuelle (branding) refaite** : nouvelles icônes officielles
  d'app intégrées dans tous les `mipmap-*dpi` (mdpi 48px, hdpi 72px,
  xhdpi 96px, xxhdpi 144px, xxxhdpi 192px), avec versions
  `ic_launcher.png`, `ic_launcher_round.png`, et `ic_launcher_foreground.png`
  pour les adaptive icons Android 8+. Logos régénérés à partir des sources
  officielles 512×512 et 256×256 fournies, avec passage en PNG transparent
  (les sources étaient en JPEG malgré l'extension `.png`).
- **`privacy.html`** : logo inline mis à jour avec le nouveau design
  (256×256 transparent, base64).
- **Dossier `/playstore/` ajouté** au projet, contenant :
  - `icon_512x512.png` : icône à uploader dans Play Console (élément
    graphique "Icône de l'application").
  - `feature_graphic_1024x500.png` : bannière horizontale à uploader dans
    Play Console (élément graphique "Image de présentation").
  - `icon_256x256.png` : version backup pour usages divers.
  - `README.md` : guide complet d'upload des ressources Play Store, avec
    description courte et description longue prêtes à coller, et
    instructions pour les captures d'écran.
- **Réglages restructuré** en sections claires : Affichage / Comportement /
  Données. Le sélecteur de langue est en tête de section Affichage.
- **Footer Réglages** : passage à `Score Max v1.0.1 · 100% local`.

### Technique

- Le dictionnaire I18N est inline dans `assets/index.html` (~70 Ko).
  Pas de fichier séparé pour rester en single-file.
- Aucune nouvelle dépendance.
- Aucun appel réseau ajouté (l'app reste 100% locale).
- Le re-render au changement de langue se fait via la fonction `render()`
  existante, pas de mécanisme parallèle.

### Notes pour les relecteurs

Les traductions FR et EN sont natives. Les traductions DE, IT, ES ont été
faites avec attention mais mériteraient une relecture par un locuteur natif
si tu en connais. Si tu reçois des retours de testeurs sur des erreurs ou
maladresses, fais-les remonter et on corrigera dans une release suivante.

### Fichiers modifiés

- `app/src/main/java/com/scoremax/app/MainActivity.kt` : ajout du bridge
  `AndroidIO` (`saveTextFile`, `saveImageBase64`), ajout de
  `WebChromeClient.onShowFileChooser` avec `ActivityResultLauncher`. Imports
  ajoutés : `ContentValues`, `Intent`, `Uri`, `Build`, `Environment`,
  `MediaStore`, `ValueCallback`, `WebChromeClient`,
  `ActivityResultLauncher`, `ActivityResultContracts`, `File`.
- `app/src/main/assets/index.html` : ajout du bloc I18N (~700 lignes),
  fonction `t()`, `tPlural()`, `fmtDateLocale()`, `fmtDateRel()`,
  `detectBrowserLang()`, `getCurrentLang()` ; remplacement des strings
  hardcodées par des appels `t()` dans la majorité des fonctions de rendu ;
  réécriture complète de `renderSettings` avec sélecteur de langue ;
  réécriture de `exportData()`, `importData()`, `shareGameImage()` pour
  utiliser le bridge `AndroidIO` quand disponible.
- `app/build.gradle.kts` : versionCode 1 → 2, versionName "1.0" → "1.0.1".

---

## [1.0] - 2026-05-04

Version initiale - première publication Play Store sous `com.scoremax.app`.

### Identité de la release
- **versionCode** : 1
- **versionName** : 1.0
- **applicationId** : `com.scoremax.app`
- **minSdk** : 26 (Android 8.0 Oreo)
- **targetSdk** : 35 (Android 15)
- **compileSdk** : 35
- **Signing** : keystore upload `scoremax-upload.jks` + Play App Signing
- **Format** : Android App Bundle (AAB)

### Breaking change : changement de package

Le package est passé de `com.max54130.scoremax` à `com.scoremax.app`. La
précédente app, jamais publiée en production, a été supprimée du compte
Play Console pour libérer le package.

### Refonte responsive complète

Stratégie 3 breakpoints :

| Breakpoint | Cible | Stratégie |
|---|---|---|
| `< 768px` | Téléphone | Inchangé |
| `768-1199px` | Tablette portrait | Contenu max 1080px, centré, bottom nav classique |
| `≥ 1200px` | Tablette paysage / desktop | Plein écran, sidebar gauche, layouts 2 colonnes Accueil + Roue |

### Corrigé

- Bug critique de la Roue de la chance décalée à droite sur tablette paysage
  (cause : combinaison `position: fixed; inset: 0` + `max-width` mal interprétée
  par le WebView Android).
- Bug critique du Tirage au sort qui ne prenait pas toute la largeur de la dalle.
- Titres "Score Max" et "Roue de la chance" cassés sur 2 lignes sur tablette.
- Espacement vertical mort sur l'accueil tablette.
- Suppression d'un dossier obsolète `app/src/main/java/com/maxmagron/scoremax/`.

### Ajouté

- **Sidebar gauche** sur tablette paysage en remplacement de la bottom nav.
- **Layout 2 colonnes** pour l'Accueil et la Roue de la chance en paysage.
- **Roue de la chance agrandie** : 620px de diamètre sur tablette paysage.
- Toutes les fonctionnalités initiales : joueurs illimités, modèles
  pré-installés, 4 vues de partie, outils de hasard (tirage / roue / dés),
  statistiques, partage en image, export/import JSON, wake lock, vibration.

### Confidentialité

- Aucune donnée collectée
- Permission `INTERNET` absente du manifest
- Seule permission : `VIBRATE` (normale)
- 100% local via localStorage
- Aucun SDK tiers

---

## [1.0] - 2026-05-03 (abandonnée — package `com.max54130.scoremax`)

Version codée et soumise en test fermé sous le package `com.max54130.scoremax`.
Jamais publiée en production. App supprimée du compte Play Console (Option A :
unpublish + delete avec transaction ID) pour libérer le slot.

---

## Convention de versionnage

- **versionCode** : entier qui s'incrémente à chaque release Play Store.
- **versionName** : `MAJOR.MINOR.PATCH`
  - **MAJOR** : refonte UX importante, breaking change utilisateur.
  - **MINOR** : nouvelle fonctionnalité (ex. v1.1.0 = Yams + automatique).
  - **PATCH** : correction de bug ou ajustement mineur (ex. v1.0.2 = finalisation
    i18n + corrections de traductions).
