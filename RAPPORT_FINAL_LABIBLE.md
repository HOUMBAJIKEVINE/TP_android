# LaBible — Rapport final Mission 04

Branche : `mission04/full-bible` (créée depuis `origin/main`, commit `afd45d1`).  
Projet : `C:\Users\HP\AndroidStudioProjects\TP_android_mission04`.

## 1. Architecture réalisée

- Module Android unique, Kotlin + Jetpack Compose + Material 3.
- Persistance Room avec tables : `translations`, `canonical_books`, `chapters`, `verses`, `supplements`, `favorites`, `reading_history`, `app_metadata`.
- Import initial en arrière-plan à partir d’un asset TSV généré par `tools/build_bible_assets.py` depuis les archives originales, sans réseau et sans modifier les sources.
- `BibleRepository` + `BibleViewModel` : flux StateFlow/Flow, coroutines pour l’import, les favoris et l’historique.
- Navigation Compose : accueil, livres, chapitres, lecteur, recherche, favoris, paramètres.
- Paramètres conservés dans `SharedPreferences` : taille du texte, thème sombre, affichage de la traduction.

## 2. Sources et traductions intégrées

| Traduction | Identifiant | Contenu importé | Provenance / licence |
|---|---|---|---|
| Louis Segond 1910 | `FRA_LSG_1910` | 66 livres communs (AT + NT) | eBible.org, domaine public déclaré |
| Jean-Baptiste Glaire 1905 | `FRA_GLAIRE_1905` | 7 livres deutérocanoniques + suppléments Esther/Daniel | Wikisource, transcription CC BY-SA 4.0 déclarée |

Les deux traductions ne sont jamais fusionnées : chaque verset porte `translation_id` et une référence originale.

## 3. Données réellement importées

- Livres canoniques : **73** (46 AT, 27 NT).
- Livres deutérocanoniques : **7** (Tobie, Judith, Sagesse, Ecclésiastique, Baruch, 1 et 2 Machabées).
- Chapitres : **1 334** (1 189 LS1910 + 145 Glaire).
- Versets : **35 750** (31 170 LS1910 + 4 580 Glaire).
- Suppléments : **8** chapitres (Esther 11–16, Daniel 13–14), conservés séparément avec leurs références Vulgate.

Le texte des Psaumes affiché provient de LS1910 ; les anomalies des Psaumes Glaire documentées en Mission03 ne concernent donc pas les versets importés. Les références originales sont conservées pour tous les versets.

## 4. Fonctionnalités développées

- Accueil avec accès AT, NT, recherche, favoris, paramètres et reprise de lecture.
- Navigation par testament, livre, chapitre, avec badge « deutérocanonique » et « suppléments ».
- Lecteur avec versets numérotés, traduction, favori, partage, chapitres précédent/suivant.
- Recherche hors ligne insensible aux accents.
- Favoris persistants.
- Historique de lecture persistant.
- Paramètres : taille du texte, thème clair/sombre, affichage de la traduction.

## 5. Tests et compilation

Tests exécutés réellement :

```text
gradlew.bat testDebugUnitTest --no-configuration-cache
BUILD SUCCESSFUL in 4m 8s
```

Résultats :

- `BibleDataIntegrityTest` : **9 tests, 0 échec, 0 erreur**.
- `ExampleUnitTest` : 1 test, 0 échec.
- Contrastés : 73 livres, 46 AT / 27 NT, 7 deutérocanoniques, séparation des traductions, 31 170 versets LS1910, 4 580 versets Glaire, suppléments Esther/Daniel, passages Genèse 1 / Psaumes 23 / Jean 3, livres deutérocanoniques, unicité des références, absence de doublons, repli de recherche sans accents.

Compilation Kotlin :

```text
gradlew.bat compileDebugKotlin --no-configuration-cache
BUILD SUCCESSFUL in 10m 13s
```

Notes de build :

- KSP 2.2.10-2.0.2 + Room 2.8.5.
- `android.disallowKotlinSourceSets=false` nécessaire avec le Kotlin intégré d’AGP 9.
- Configuration cache désactivée pour les builds locaux à cause d’une incompatibilité de sérialisation KSP/Gradle.

## 6. Anomalies restantes

- Les déclarations de licence sont celles des sources ; aucune vérification juridique indépendante n’a été effectuée.
- Le décompte exact de 35 816 versets annoncé par la page Glaire dépend du traitement des notes et numérotations alternatives ; Mission03 documente les réserves. Les données importées conservent le texte et les références d’origine sans ajout artificiel.
- Les libellés précis des suppléments d’Esther sont conservés sous forme d’identifiants stables ; leur description littéraire reste à affiner.

## 7. État Git

À compléter après validation.

## 8. APK

À compléter après compilation.

## 9. Installation

1. Copier l’APK sur un appareil Android 7.0 (API 24) ou supérieur.
2. Autoriser l’installation depuis des sources inconnues.
3. Installer l’APK. Aucune connexion Internet n’est nécessaire après installation ; la base est créée au premier lancement.
