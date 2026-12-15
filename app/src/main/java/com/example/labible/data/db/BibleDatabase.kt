package com.example.labible.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TranslationEntity::class,
        BookEntity::class,
        ChapterEntity::class,
        VerseEntity::class,
        SupplementEntity::class,
        FavoriteEntity::class,
        HistoryEntity::class,
        MetadataEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BibleDatabase : RoomDatabase() {
    abstract fun bibleDao(): BibleDao

    companion object {
        @Volatile
        private var instance: BibleDatabase? = null

        fun get(context: Context): BibleDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BibleDatabase::class.java,
                    "labible.db"
                ).build().also { instance = it }
            }
    }
}
