package com.example.bible.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bible.model.Verse

/**
 * Carte réutilisable qui affiche un verset de la Bible.
 *
 * Structure visuelle :
 *   ┌──────────────────────────┐
 *   │ Jérémie 7:7              │  <- référence (en couleur)
 *   │                          │
 *   │ Texte du verset ...      │  <- contenu du verset
 *   └──────────────────────────┘
 *
 * Utilisation (exemple, dans une LazyColumn) :
 *   items(verses) { verse -> VerseCard(verse = verse) }
 *
 * @param verse    Le verset à afficher (modèle défini dans model/Verse.kt).
 * @param modifier Permet à l'appelant d'ajuster la carte (taille, marges...).
 *                 Valeur par défaut : Modifier vide, donc facultatif.
 */
@Composable
fun VerseCard(verse: Verse, modifier: Modifier = Modifier) {
    // Card : conteneur Material 3 avec coins arrondis et ombre
    Card(
        modifier = modifier
            .fillMaxWidth() // la carte prend toute la largeur de l'écran
            // marges EXTÉRIEURES : espace entre la carte et les bords / les autres cartes
            .padding(horizontal = 16.dp, vertical = 8.dp),
        // ombre portée de 4dp pour donner un effet de relief
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        // Column : empile les éléments verticalement (référence, espace, texte)
        // padding(16.dp) : marges INTÉRIEURES entre le bord de la carte et son contenu
        Column(modifier = Modifier.padding(16.dp)) {

            // Référence du verset, par exemple "Jérémie 7:7"
            // TODO : remplacer par la Molecule de référence du Membre 2
            Text(
                text = "${verse.book} ${verse.chapter}:${verse.number}",
                // petit style de libellé, défini par le thème de l'application
                style = MaterialTheme.typography.labelLarge,
                // couleur principale du thème, pour distinguer la référence du texte
                color = MaterialTheme.colorScheme.primary
            )

            // Espace vide de 8dp entre la référence et le texte
            Spacer(modifier = Modifier.height(8.dp))

            // Texte du verset
            // TODO : remplacer par l'Atom du texte du verset du Membre 1
            Text(
                text = verse.text,
                // style de texte courant, adapté à la lecture
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

/**
 * Aperçu visible dans Android Studio (onglet Split / Design).
 * N'est utilisé que pendant le développement, pas dans l'app finale.
 */
@Preview(showBackground = true)
@Composable
fun VerseCardPreview() {
    // MaterialTheme fournit les couleurs et styles utilisés par la carte
    MaterialTheme {
        VerseCard(Verse("Jérémie", 7, 7, "Alors je resterai avec vous dans ce lieu."))
    }
}