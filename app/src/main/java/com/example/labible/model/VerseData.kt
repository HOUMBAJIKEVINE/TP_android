package com.example.labible.model

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.labible.R

@Composable
fun provideVerses(): List<Verse> {
    val translation = stringResource(R.string.translation_name)

    return listOf(
        Verse(
            book = stringResource(R.string.verse_1_book),
            reference = stringResource(R.string.verse_1_reference),
            text = stringResource(R.string.verse_1_text),
            translation = translation
        ),
        Verse(
            book = stringResource(R.string.verse_2_book),
            reference = stringResource(R.string.verse_2_reference),
            text = stringResource(R.string.verse_2_text),
            translation = translation
        ),
        Verse(
            book = stringResource(R.string.verse_3_book),
            reference = stringResource(R.string.verse_3_reference),
            text = stringResource(R.string.verse_3_text),
            translation = translation
        ),
        Verse(
            book = stringResource(R.string.verse_4_book),
            reference = stringResource(R.string.verse_4_reference),
            text = stringResource(R.string.verse_4_text),
            translation = translation
        ),
        Verse(
            book = stringResource(R.string.verse_5_book),
            reference = stringResource(R.string.verse_5_reference),
            text = stringResource(R.string.verse_5_text),
            translation = translation
        )
    )
}
