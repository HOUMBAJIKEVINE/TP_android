# LaBible – Application Android de lecture biblique

LaBible est une application mobile Android développée en Kotlin avec Jetpack Compose. Elle a pour objectif de proposer une interface simple, moderne et agréable permettant aux utilisateurs de consulter et de méditer des passages bibliques.

## Fonctionnalités actuelles

- Affichage d'une liste de passages bibliques.
- Présentation de chaque verset dans une carte dédiée.
- Affichage de la référence biblique et de la traduction.
- Interface claire avec un thème visuel premium.
- Organisation des composants selon une approche modulaire.

## Technologies utilisées

- **Kotlin** : langage de programmation.
- **Jetpack Compose** : création de l'interface utilisateur.
- **Material 3** : composants et système de design.
- **Android Studio** : environnement de développement.
- **Git et GitHub** : gestion de versions et collaboration.

## Identité visuelle

L'application utilise un thème clair composé notamment de :

- Vert profond : couleur principale.
- Ivoire : couleur de fond.
- Blanc cassé : surface des cartes.
- Or doux : couleur d'accentuation.

La typographie associe des polices élégantes pour les textes bibliques et des styles classiques pour les informations secondaires.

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
                └── strings.xml
```

## Installation et exécution

1. Cloner le dépôt :

```bash
git clone https://github.com/HOUMBAJIKEVINE/TP_android.git
```

2. Ouvrir le projet `TP_android` dans Android Studio.
3. Attendre la synchronisation Gradle.
4. Connecter un appareil Android ou démarrer un émulateur.
5. Exécuter l'application avec le bouton **Run**.

## Compilation

Pour compiler l'application en ligne de commande :

```bash
./gradlew assembleDebug
```

Sous Windows, utiliser :

```bash
gradlew.bat assembleDebug
```

## Collaboration et gestion des versions

Le projet est développé en équipe avec Git et GitHub.

Les fonctionnalités sont développées sur des branches dédiées avant leur intégration dans la branche principale.

Branche de développement de l'écran de lecture :

```text
feat/reading-screen
```

## État du projet

**Version actuelle :** développement initial.

Les fonctionnalités présentées correspondent à l'interface et aux composants actuellement développés. D'autres fonctionnalités pourront être ajoutées au fil des travaux pratiques.

---

Projet réalisé dans le cadre des travaux pratiques de développement Android.