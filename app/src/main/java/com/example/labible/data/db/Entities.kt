package com.example.labible.data.db

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "translations")
data class TranslationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val language: String,
    val license: String,
    val sourceUrl: String,
    val sourceSha256: String
)

@Entity(
    tableName = "canonical_books",
    indices = [Index("code"), Index("orderIndex")]
)
data class BookEntity(
    @PrimaryKey val code: String,
    val orderIndex: Int,
    val name: String,
    val originalName: String,
    val testament: String,
    val translationId: String,
    val isDeuterocanonical: Boolean,
    val hasSupplements: Boolean
)

@Entity(
    tableName = "chapters",
    indices = [Index("bookCode", "chapterNumber")]
)
data class ChapterEntity(
    @PrimaryKey val id: Int,
    val bookCode: String,
    val chapterNumber: Int,
    val translationId: String,
    val isSupplement: Boolean,
    val supplementId: String?,
    val verseCount: Int,
    val originalReference: String
)

@Entity(
    tableName = "verses",
    indices = [Index("chapterId"), Index("bookCode", "chapterNumber"), Index("searchText")]
)
data class VerseEntity(
    @PrimaryKey val id: Int,
    val chapterId: Int,
    val bookCode: String,
    val chapterNumber: Int,
    val verseNumber: Int,
    val verseSuffix: String,
    val text: String,
    val searchText: String,
    val originalReference: String,
    val translationId: String,
    val supplementId: String?,
    val alternateReference: String?
)

@Entity(tableName = "supplements")
data class SupplementEntity(
    @PrimaryKey val id: String,
    val bookCode: String,
    val chapterNumber: Int,
    val label: String
)

@Entity(
    tableName = "favorites",
    foreignKeys = [ForeignKey(
        entity = VerseEntity::class,
        parentColumns = ["id"],
        childColumns = ["verseId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("verseId")]
)
data class FavoriteEntity(
    @PrimaryKey val verseId: Int,
    val createdAt: Long
)

@Entity(tableName = "reading_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookCode: String,
    val chapterNumber: Int,
    val translationId: String,
    val lastVerseNumber: Int,
    val timestamp: Long
)

@Entity(tableName = "app_metadata")
data class MetadataEntity(
    @PrimaryKey val key: String,
    val value: String
)

data class VerseWithFavorite(
    @Embedded val verse: VerseEntity,
    val isFavorite: Boolean
)

data class BookWithChapters(
    val book: BookEntity,
    val chapters: List<ChapterEntity>
)
