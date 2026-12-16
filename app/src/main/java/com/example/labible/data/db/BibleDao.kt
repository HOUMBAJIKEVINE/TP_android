package com.example.labible.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BibleDao {

    @Query("SELECT * FROM translations ORDER BY id")
    fun translations(): Flow<List<TranslationEntity>>

    @Query("SELECT * FROM canonical_books WHERE testament = :testament ORDER BY orderIndex")
    fun books(testament: String): Flow<List<BookEntity>>

    @Query("SELECT * FROM canonical_books WHERE code = :code LIMIT 1")
    suspend fun book(code: String): BookEntity?

    @Query("SELECT * FROM chapters WHERE bookCode = :bookCode ORDER BY chapterNumber")
    fun chapters(bookCode: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM supplements ORDER BY bookCode, chapterNumber")
    fun supplements(): Flow<List<SupplementEntity>>

    @Query(
        """
        SELECT v.*, CASE WHEN f.verseId IS NULL THEN 0 ELSE 1 END AS isFavorite
        FROM verses v LEFT JOIN favorites f ON f.verseId = v.id
        WHERE v.bookCode = :bookCode AND v.chapterNumber = :chapter
        ORDER BY v.verseNumber, v.verseSuffix
        """
    )
    fun verses(bookCode: String, chapter: Int): Flow<List<VerseWithFavorite>>

    @Query(
        """
        SELECT v.*, CASE WHEN f.verseId IS NULL THEN 0 ELSE 1 END AS isFavorite
        FROM verses v LEFT JOIN favorites f ON f.verseId = v.id
        WHERE v.id = :id LIMIT 1
        """
    )
    suspend fun verse(id: Int): VerseWithFavorite?

    @Query(
        """
        SELECT v.*, 0 AS isFavorite FROM verses v
        WHERE v.searchText LIKE '%' || :query || '%'
        ORDER BY v.bookCode, v.chapterNumber, v.verseNumber LIMIT 300
        """
    )
    fun search(query: String): Flow<List<VerseWithFavorite>>

    @Query(
        """
        SELECT v.*, CASE WHEN f.verseId IS NULL THEN 0 ELSE 1 END AS isFavorite
        FROM favorites f JOIN verses v ON v.id = f.verseId
        ORDER BY f.createdAt DESC
        """
    )
    fun favorites(): Flow<List<VerseWithFavorite>>

    @Query("SELECT * FROM reading_history ORDER BY timestamp DESC LIMIT 20")
    fun history(): Flow<List<HistoryEntity>>

    @Query("SELECT value FROM app_metadata WHERE key = :key LIMIT 1")
    suspend fun metadata(key: String): String?

    @Upsert
    suspend fun setMetadata(value: MetadataEntity)

    @Upsert
    suspend fun saveHistory(value: HistoryEntity)

    @Query("DELETE FROM favorites WHERE verseId = :verseId")
    suspend fun removeFavorite(verseId: Int)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(value: FavoriteEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTranslations(values: List<TranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBooks(values: List<BookEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertChapters(values: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVerses(values: List<VerseEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSupplements(values: List<SupplementEntity>)

    @Transaction
    suspend fun insertDataset(
        translations: List<TranslationEntity>,
        books: List<BookEntity>,
        chapters: List<ChapterEntity>,
        verses: List<VerseEntity>,
        supplements: List<SupplementEntity>
    ) {
        insertTranslations(translations)
        insertBooks(books)
        insertChapters(chapters)
        insertVerses(verses)
        insertSupplements(supplements)
    }

    @Query("SELECT COUNT(*) FROM canonical_books")
    suspend fun bookCount(): Int

    @Query("SELECT COUNT(*) FROM verses")
    suspend fun verseCount(): Int
}
