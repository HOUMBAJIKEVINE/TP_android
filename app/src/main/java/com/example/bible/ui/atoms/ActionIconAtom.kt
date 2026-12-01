package com.example.bible.ui.atoms

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun ActionIconAtom(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.Default.Favorite,
            contentDescription = contentDescription
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ActionIconAtomPreview() {
    ActionIconAtom(
        contentDescription = "Ajouter aux favoris",
        onClick = {}
    )
}