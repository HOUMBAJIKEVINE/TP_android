package com.example.labible

import com.example.labible.data.seed.BibleTsvParser
import com.example.labible.util.foldForSearch
import com.example.labible.util.splitTsv
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.BeforeClass
import org.junit.Test
import java.io.File

class BibleDataIntegrityTest {
    data class Book(val order: Int, val code: String, val name: String, val testament: String, val translation: String, val deutero: Boolean, val hasSupp: Boolean)
    data class Verse(val book: String, val chapter: Int, val number: Int, val text: String, val reference: String, val translation: String, val supplement: String)

    companion object {
        lateinit var books: MutableList<Book>
        lateinit var verses: MutableList<Verse>
        lateinit var translations: MutableList<List<String>>
        lateinit var supplements: MutableList<List<String>>
        lateinit var chapters: MutableList<List<String>>

        @BeforeClass
        @JvmStatic
        fun load() {
            val file = File("src/main/assets/bible/bible.tsv")
            assertTrue("Asset missing: ${file.absolutePath}", file.exists())
            books = mutableListOf()
            verses = mutableListOf()
            translations = mutableListOf()
            supplements = mutableListOf()
            chapters = mutableListOf()
            file.forEachLine { line ->
                if (line.isEmpty()) return@forEachLine
                val f = splitTsv(line)
                when (f[0]) {
                    "book" -> books.add(Book(f[1].toInt(), f[2], f[3], f[5], f[6], f[7] == "1", f[8] == "1"))
                    "verse" -> verses.add(Verse(f[3], f[4].toInt(), f[5].toInt(), f[7], f[8], f[9], f[10]))
                    "translation" -> translations.add(f)
                    "supplement" -> supplements.add(f)
                    "chapter" -> chapters.add(f)
                }
            }
        }
    }

    @Test fun `asset contains 73 canonical books`() {
        assertEquals(73, books.size)
        assertEquals(46, books.count { it.testament == "OT" })
        assertEquals(27, books.count { it.testament == "NT" })
        assertEquals(7, books.count { it.deutero })
        assertEquals(books.size, books.map { it.code }.toSet().size)
        assertEquals((1..73).toList(), books.map { it.order }.sorted())
    }

    @Test fun `translations are kept separate`() {
        assertEquals(2, translations.size)
        assertTrue(translations.any { it[1] == "FRA_LSG_1910" && it[2] == "Louis Segond 1910" })
        assertTrue(translations.any { it[1] == "FRA_GLAIRE_1905" && it[2] == "Jean-Baptiste Glaire 1905" })
        assertTrue(verses.any { it.translation == "FRA_LSG_1910" })
        assertTrue(verses.any { it.translation == "FRA_GLAIRE_1905" })
        assertEquals(31_170, verses.count { it.translation == "FRA_LSG_1910" })
        assertEquals(4_580, verses.count { it.translation == "FRA_GLAIRE_1905" })
    }

    @Test fun `deuterocanonical books use Glaire`() {
        val expected = setOf("TOB", "JDT", "WIS", "SIR", "BAR", "1MA", "2MA")
        expected.forEach { code ->
            val book = books.first { it.code == code }
            assertTrue(book.deutero)
            assertEquals("FRA_GLAIRE_1905", book.translation)
            assertTrue(verses.any { it.book == code && it.translation == "FRA_GLAIRE_1905" && it.text.isNotBlank() })
        }
    }

    @Test fun `protocanonical books use Segond`() {
        books.filter { !it.deutero }.forEach { book ->
            assertTrue("${book.code} should use LS1910", verses.any { it.book == book.code && it.translation == "FRA_LSG_1910" })
        }
    }

    @Test fun `Esther and Daniel supplements are present and separate`() {
        assertEquals(8, supplements.size)
        assertTrue(supplements.any { it[1] == "EST_ADD_11" && it[2] == "EST" && it[3] == "11" })
        assertTrue(supplements.any { it[1] == "EST_ADD_16" && it[2] == "EST" && it[3] == "16" })
        assertTrue(supplements.any { it[1] == "DAN_SUSANNE" && it[2] == "DAN" && it[3] == "13" })
        assertTrue(supplements.any { it[1] == "DAN_BEL_ET_DRAGON" && it[2] == "DAN" && it[3] == "14" })
        (11..16).forEach { c ->
            assertTrue("Esther supplement chapter $c", verses.any { it.book == "EST" && it.chapter == c && it.supplement.isNotBlank() && it.translation == "FRA_GLAIRE_1905" })
        }
        listOf(13, 14).forEach { c ->
            assertTrue("Daniel supplement chapter $c", verses.any { it.book == "DAN" && it.chapter == c && it.supplement.isNotBlank() && it.translation == "FRA_GLAIRE_1905" })
        }
        assertFalse(verses.any { it.book == "EST" && it.chapter <= 10 && it.translation == "FRA_GLAIRE_1905" })
        assertFalse(verses.any { it.book == "DAN" && it.chapter <= 12 && it.translation == "FRA_GLAIRE_1905" })
    }

    @Test fun `key passages exist with original references`() {
        fun has(book: String, chapter: Int, number: Int): Verse =
            verses.first { it.book == book && it.chapter == chapter && it.number == number }
        assertTrue(has("GEN", 1, 1).text.contains("commencement", true))
        assertTrue(has("PSA", 23, 1).text.isNotBlank())
        assertTrue(has("JHN", 3, 16).text.isNotBlank())
        listOf("TOB", "JDT", "WIS", "SIR", "BAR", "1MA", "2MA").forEach { code ->
            assertTrue(code, verses.any { it.book == code && it.chapter == 1 && it.number == 1 })
        }
        assertTrue(verses.any { it.reference.startsWith("Jérémie") })
    }

    @Test fun `references are unique and well formed`() {
        val keys = verses.map { listOf(it.translation, it.book, it.chapter, it.number, it.supplement) }
        assertEquals("Duplicate verse references", keys.size, keys.toSet().size)
        verses.forEach { v ->
            assertTrue(v.reference, v.reference.contains("${v.chapter}:${v.number}"))
            assertTrue(v.text.isNotBlank())
        }
    }

    @Test fun `chapter counts match sources`() {
        assertEquals(1_189, chapters.count { it[4] == "FRA_LSG_1910" })
        assertEquals(145, chapters.count { it[4] == "FRA_GLAIRE_1905" })
        assertEquals(1_334, chapters.size)
    }

    @Test fun `search folding removes accents and ligatures`() {
        assertEquals("jeremie", foldForSearch("Jérémie"))
        assertEquals("coeur", foldForSearch("cœur"))
        assertNotNull(verses.first { foldForSearch(it.text).contains("eternelle") })
    }

    @Test fun `GEN book row is mapped with code and numeric order`() {
        val line = File("src/main/assets/bible/bible.tsv").useLines { lines ->
            lines.first { it.startsWith("book\t") && it.split('\t')[2] == "GEN" }
        }
        val book = BibleTsvParser.book(splitTsv(line))
        assertEquals("GEN", book.code)
        assertEquals(1, book.orderIndex)
        assertEquals("Genèse", book.name)
        assertEquals("FRA_LSG_1910", book.translationId)
        assertFalse(book.isDeuterocanonical)
    }

    @Test fun `all book rows parse without numeric conversion errors`() {
        val parsed = File("src/main/assets/bible/bible.tsv").useLines { lines ->
            lines.filter { it.startsWith("book\t") }.map { BibleTsvParser.book(splitTsv(it)) }.toList()
        }
        assertEquals(73, parsed.size)
        assertEquals((1..73).toList(), parsed.map { it.orderIndex }.sorted())
        assertEquals("GEN", parsed.first().code)
        assertEquals("REV", parsed.last().code)
        assertEquals(7, parsed.count { it.isDeuterocanonical })
    }
}
