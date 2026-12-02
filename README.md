# Bible — Application Android de lecture biblique

## 1. Présentation du projet

**Bible** est une application mobile Android développée dans le cadre des travaux pratiques de Licence 3 en Génie Informatique à l'ISGG.

Le projet consiste à concevoir une interface de lecture biblique permettant d'afficher plusieurs versets de manière claire, structurée et réutilisable.

L'application met en pratique les principes de développement Android moderne avec **Kotlin**, **Jetpack Compose** et **Material 3**.

## 2. Objectifs du projet

Les principaux objectifs sont de :

- Concevoir une interface de lecture biblique simple et ergonomique.
- Afficher une liste de plusieurs versets bibliques.
- Organiser le code en composants réutilisables.
- Appliquer le principe de conception atomique (*Atomic Design*).
- Mettre en pratique la programmation déclarative avec Jetpack Compose.
- Comprendre le principe de flux de données unidirectionnel (*Unidirectional Data Flow — UDF*).
- Développer une application en équipe avec Git et GitHub.

## 3. Fonctionnalités et éléments réalisés

Le projet est organisé autour de plusieurs éléments complémentaires :

- **Modèle de données :** représentation d'un verset à travers ses informations principales : livre, référence, texte et traduction.
- **Ressources :** centralisation des textes et des informations bibliques dans les ressources Android.
- **Composants atomiques (Atoms) :** création de petits composants d'interface réutilisables, comme l'affichage d'une référence, le texte d'un verset et une icône d'action.
- **Composants moléculaires (Molecules) :** regroupement de plusieurs composants atomiques pour former des éléments d'interface plus complets.
- **Carte de verset (VerseCard) :** assemblage des molécules pour présenter un verset dans un bloc cohérent.
- **Écran de lecture (BibleReadingScreen) :** composition de l'interface principale et affichage de la liste des versets.

Le contenu de démonstration comprend notamment Jérémie 7:7 et plusieurs autres versets bibliques.

## 4. Technologies utilisées

| Technologie | Utilisation |
|---|---|
| Kotlin | Langage de programmation |
| Android Studio | Environnement de développement |
| Jetpack Compose | Création de l'interface utilisateur |
| Material 3 | Composants et système de design |
| Git | Gestion des versions |
| GitHub | Hébergement du dépôt et collaboration |

## 5. Architecture et organisation du projet

Le projet adopte une organisation modulaire inspirée de l'Atomic Design.

### Organisation conceptuelle

```text
Bible
│
├── Model
│   ├── Verse.kt
│   └── VerseData.kt
│
├── Resources
│   └── strings.xml
│
└── UI
    ├── Atoms
    │   ├── VerseReferenceBadge
    │   ├── VerseBodyText
    │   └── ActionIconAtom
    │
    ├── Molecules
    │   ├── VerseHeaderMolecule
    │   ├── VerseTextMolecule
    │   └── VerseActionsRow
    │
    ├── Components
    │   └── VerseCard
    │
    └── Screens
        └── Bible
