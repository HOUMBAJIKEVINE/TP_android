
package com.example.bible.ui.atoms

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun VerseBodyText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurface
    )
}
@Preview(showBackground = true)
@Composable
private fun VerseBodyTextPreview() {
    VerseBodyText(
        text = "Je vous ferai habiter dans ce lieu, dans le pays que j'ai donné à vos pères."
    )
}
