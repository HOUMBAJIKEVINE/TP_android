package com.example.labible.data.seed

import android.content.Context
import com.example.labible.data.db.BibleDao
import com.example.labible.data.db.BookEntity
import com.example.labible.data.db.ChapterEntity
import com.example.labible.data.db.MetadataEntity
import com.example.labible.data.db.SupplementEntity
import com.example.labible.data.db.TranslationEntity
import com.example.labible.data.db.VerseEntity
import com.example.labible.util.splitTsv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

class BibleSeeder(private val context: Context, private val dao: BibleDao) {

    suspend fun seedIfNeeded(onProgress: (String) -> Unit): SeedResult = withContext(Dispatchers.IO) {
        if (dao.metadata(KEY_IMPORTED) == "true") {
            return@withContext SeedResult(dao.bookCount(), dao.verseCount(), alreadyImported = true)
        }

        val translations = mutableListOf<TranslationEntity>()
        val books = mutableListOf<BookEntity>()
        val chapters = mutableListOf<ChapterEntity>()
        val verses = mutableListOf<VerseEntity>()
        val supplements = mutableListOf<SupplementEntity>()
        var metaBooks = 0
        var metaVerses = 0

        context.assets.open("bible/bible.tsv").use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).useLines { lines ->
                lines.forEach { line ->
                    if (line.isEmpty()) return@forEach
                    val f = splitTsv(line)
                    when (f.firstOrNull()) {
                        "translation" -> translations.add(BibleTsvParser.translation(f))
                        "book" -> books.add(BibleTsvParser.book(f))
                        "chapter" -> chapters.add(BibleTsvParser.chapter(f))
                        "verse" -> verses.add(BibleTsvParser.verse(f))
                        "supplement" -> supplements.add(BibleTsvParser.supplement(f))
                        "meta" -> {
                            val (key, value) = BibleTsvParser.meta(f)
                            when (key) {
                                "canon_books" -> metaBooks = value.toInt()
                                "verses" -> metaVerses = value.toInt()
                            }
                        }
                    }
                }
            }
        }

        onProgress("Préparation de $metaBooks livres et $metaVerses versets…")
        if (translations.isEmpty() || books.isEmpty() || verses.isEmpty()) {
            throw IllegalStateException("Bible asset is empty or invalid")
        }

        dao.insertTranslations(translations)
        dao.insertBooks(books)
        chapters.chunked(BATCH).forEach { dao.insertChapters(it) }
        verses.chunked(BATCH).forEach { dao.insertVerses(it) }
        dao.insertSupplements(supplements)

        dao.setMetadata(MetadataEntity(KEY_IMPORTED, "true"))
        dao.setMetadata(MetadataEntity(KEY_BOOK_COUNT, metaBooks.toString()))
        dao.setMetadata(MetadataEntity(KEY_VERSE_COUNT, metaVerses.toString()))
        dao.setMetadata(
            MetadataEntity(
                KEY_LIMITS,
                "Anomalies Psaumes Glaire documentées en Mission03 : non importées car les Psaumes utilisent LS1910. Références originales conservées."
            )
        )
        onProgress("Base locale prête.")
        SeedResult(dao.bookCount(), dao.verseCount(), alreadyImported = false)
    }

    data class SeedResult(val books: Int, val verses: Int, val alreadyImported: Boolean)

    companion object {
        private const val KEY_IMPORTED = "import_complete_v1"
        private const val KEY_BOOK_COUNT = "book_count"
        private const val KEY_VERSE_COUNT = "verse_count"
        private const val KEY_LIMITS = "documented_limits"
        private const val BATCH = 1000
    }
}
