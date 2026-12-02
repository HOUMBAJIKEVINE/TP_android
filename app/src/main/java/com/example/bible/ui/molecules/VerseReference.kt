package com.example.bible.ui.molecules

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * Molecule : référence d'un verset, ex. "Jérémie 7:7".
 * Assemble le nom du livre et le chapitre:verset sur une ligne.
 *
 * @param book    Nom du livre (ex. "Jérémie")
 * @param chapter Numéro du chapitre
 * @param number  Numéro du verset
 * @param modifier Permet à l'appelant d'ajuster la mise en page
 */
@Composable
fun VerseReference(
    book: String,
    chapter: Int,
    number: Int,
    modifier: Modifier = Modifier
) {
    // Row : place les éléments côte à côte, alignés verticalement au centre
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        // TODO : remplacer par l'Atom du nom de livre (Membre 1)
        Text(
            text = book,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        // Petit espace entre le livre et les numéros
        Spacer(modifier = Modifier.width(4.dp))
        // TODO : remplacer par l'Atom du numéro (Membre 1)
        Text(
            text = "$chapter:$number",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/** Aperçu visible dans Android Studio (onglet Split / Design). */
@Preview(showBackground = true)
@Composable
fun VerseReferencePreview() {
    MaterialTheme { VerseReference("Jérémie", 7, 7) }
}