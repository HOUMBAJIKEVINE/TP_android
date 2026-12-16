package com.example.labible.data.seed

import com.example.labible.data.db.BookEntity
import com.example.labible.data.db.ChapterEntity
import com.example.labible.data.db.SupplementEntity
import com.example.labible.data.db.TranslationEntity
import com.example.labible.data.db.VerseEntity
import com.example.labible.util.foldForSearch

/**
 * Maps one TSV row to a Room entity using the exact column order produced by
 * tools/build_bible_assets.py. Kept free of Android APIs so it can be tested on the JVM.
 */
object BibleTsvParser {

    fun translation(f: List<String>): TranslationEntity {
        checkColumns(f, 7, "translation")
        return TranslationEntity(f[1], f[2], f[3], f[4], f[5], f[6])
    }

    fun book(f: List<String>): BookEntity {
        checkColumns(f, 9, "book")
        return BookEntity(
            code = f[2],
            orderIndex = f[1].toInt(),
            name = f[3],
            originalName = f[4],
            testament = f[5],
            translationId = f[6],
            isDeuterocanonical = f[7] == "1",
            hasSupplements = f[8] == "1"
        )
    }

    fun chapter(f: List<String>): ChapterEntity {
        checkColumns(f, 9, "chapter")
        return ChapterEntity(
            id = f[1].toInt(),
            bookCode = f[2],
            chapterNumber = f[3].toInt(),
            translationId = f[4],
            isSupplement = f[5] == "1",
            supplementId = f[6].ifEmpty { null },
            verseCount = f[7].toInt(),
            originalReference = f[8]
        )
    }

    fun verse(f: List<String>): VerseEntity {
        checkColumns(f, 12, "verse")
        val text = f[7]
        return VerseEntity(
            id = f[1].toInt(),
            chapterId = f[2].toInt(),
            bookCode = f[3],
            chapterNumber = f[4].toInt(),
            verseNumber = f[5].toInt(),
            verseSuffix = f[6],
            text = text,
            searchText = foldForSearch(text),
            originalReference = f[8],
            translationId = f[9],
            supplementId = f[10].ifEmpty { null },
            alternateReference = f[11].ifEmpty { null }
        )
    }

    fun supplement(f: List<String>): SupplementEntity {
        checkColumns(f, 5, "supplement")
        return SupplementEntity(f[1], f[2], f[3].toInt(), f[4])
    }

    fun meta(f: List<String>): Pair<String, String> {
        checkColumns(f, 3, "meta")
        return f[1] to f[2]
    }

    private fun checkColumns(f: List<String>, expected: Int, type: String) {
        require(f.size == expected) {
            "Invalid $type row: expected $expected columns, got ${f.size} (${f.take(4)})"
        }
    }
}
