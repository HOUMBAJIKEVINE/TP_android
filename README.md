# LaBible – Application Android de lecture biblique

LaBible est une application mobile Android développée en **Kotlin** avec **Jetpack Compose**. Elle propose une interface moderne, élégante et agréable permettant aux utilisateurs de consulter, lire et partager des passages bibliques.

## Fonctionnalités actuelles

- Affichage dynamique d'une liste de passages bibliques.
- Présentation de chaque verset dans une carte dédiée.
- Affichage du livre, de la référence biblique et de la traduction.
- Recherche de versets par livre, référence, texte ou traduction.
- Partage des versets à l'aide des fonctionnalités natives d'Android.
- Interface claire avec un thème visuel premium.
- Architecture modulaire basée sur la réutilisation de composants.

## Technologies utilisées

- **Kotlin** : langage de programmation.
- **Jetpack Compose** : création de l'interface utilisateur.
- **Material 3** : composants et système de design.
- **Android Studio** : environnement de développement.
- **Gradle** : gestion de la compilation et des dépendances.
- **Git et GitHub** : gestion de versions et collaboration.

## Architecture et organisation

Le projet adopte une organisation modulaire inspirée de l'approche Atomic Design :

- **Model** : définition et gestion des données bibliques.
- **Atoms** : composants graphiques élémentaires.
- **Molecules** : association de plusieurs composants élémentaires.
- **Components** : composants réutilisables plus complets.
- **Screens** : écrans principaux de l'application.

## Identité visuelle

L'application utilise un thème clair composé notamment de :

- **Vert profond** : couleur principale.
- **Ivoire** : couleur de fond.
- **Blanc cassé** : surface des cartes.
- **Or doux** : couleur d'accentuation.

La typographie associe des styles élégants pour les textes bibliques et des styles classiques pour les informations secondaires.

## Structure du projet

```text
app/
└── src/
    └── main/
        ├── java/com/example/labible/
        │   ├── model/
        │   │   ├── Verse.kt
        │   │   └── VerseData.kt
        │   ├── ui/
        │   │   ├── atoms/
        │   │   │   ├── VerseBodyText.kt
        │   │   │   └── VerseReferenceBadge.kt
        │   │   ├── molecules/
        │   │   │   └── VerseReference.kt
        │   │   ├── components/
        │   │   │   └── VerseCard.kt
        │   │   └── theme/
        │   │       ├── Color.kt
        │   │       ├── Theme.kt
        │   │       └── Type.kt
        │   ├── BibleReadingScreen.kt
        │   └── MainActivity.kt
        └── res/
            └── values/
                ├── strings.xml
                └── themes.xml
```

## Installation et exécution

1. Cloner le dépôt :

```bash
git clone https://github.com/HOUMBAJIKEVINE/TP_android.git
```

2. Ouvrir le dossier `TP_android` dans Android Studio.
3. Attendre la synchronisation Gradle.
4. Connecter un appareil Android ou démarrer un émulateur.
5. Exécuter l'application avec le bouton **Run**.

## Compilation

Pour compiler l'application en ligne de commande :

Sous Linux ou macOS :

```bash
./gradlew assembleDebug
```

Sous Windows :

```bash
gradlew.bat assembleDebug
```

## Collaboration et gestion des versions

Le projet est développé en équipe avec Git et GitHub.

Les membres travaillent sur des branches dédiées à leurs fonctionnalités. Les modifications sont ensuite intégrées à la branche principale `main` après vérification et validation.

Branche de développement de l'écran de lecture :

```text
feat/reading-screen
```

Branche d'intégration de l'application :

```text
integration/bible-app
```

Branche principale :

```text
main
```

## État du projet

**Version actuelle :** première version fonctionnelle intégrée dans la branche `main`.

Les fonctionnalités principales de consultation, de recherche et de partage des versets sont implémentées. Le projet pourra évoluer avec de nouvelles fonctionnalités au fil des travaux pratiques.

---

Projet réalisé en équipe dans le cadre des travaux pratiques de développement Android.
