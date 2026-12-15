package com.example.labible.data.repository

import android.content.Context
import com.example.labible.data.db.BibleDao
import com.example.labible.data.db.BibleDatabase
import com.example.labible.data.db.FavoriteEntity
import com.example.labible.data.db.HistoryEntity
import com.example.labible.data.db.VerseWithFavorite
import com.example.labible.data.seed.BibleSeeder
import com.example.labible.data.settings.AppSettings
import com.example.labible.data.settings.SettingsRepository
import com.example.labible.util.foldForSearch
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

sealed interface ImportUiState {
    data class Loading(val message: String) : ImportUiState
    data class Ready(val books: Int, val verses: Int) : ImportUiState
    data class Error(val message: String) : ImportUiState
}

class BibleRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dao: BibleDao = BibleDatabase.get(appContext).bibleDao()
    private val seeder = BibleSeeder(appContext, dao)
    private val settingsRepo = SettingsRepository(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _importState = MutableStateFlow<ImportUiState>(ImportUiState.Loading("Initialisation…"))
    val importState: StateFlow<ImportUiState> = _importState.asStateFlow()

    val searchQuery = MutableStateFlow("")
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val searchResults: Flow<List<VerseWithFavorite>> = searchQuery.flatMapLatest { raw ->
        val query = foldForSearch(raw.trim())
        if (query.length < 2) flowOf(emptyList()) else dao.search(query)
    }

    val settings: StateFlow<AppSettings> = settingsRepo.settings
    val booksOldTestament = dao.books("OT")
    val booksNewTestament = dao.books("NT")
    val translations = dao.translations()
    val supplements = dao.supplements()
    val favorites = dao.favorites()
    val history = dao.history()

    init {
        startImport()
    }

    fun startImport() {
        if (_importState.value is ImportUiState.Ready) return
        scope.launch {
            try {
                _importState.value = ImportUiState.Loading("Import de la base biblique…")
                val result = seeder.seedIfNeeded { message ->
                    _importState.value = ImportUiState.Loading(message)
                }
                _importState.value = ImportUiState.Ready(result.books, result.verses)
            } catch (e: Exception) {
                _importState.value = ImportUiState.Error(e.message ?: "Erreur d'import inconnue")
            }
        }
    }

    fun chapters(bookCode: String): Flow<List<com.example.labible.data.db.ChapterEntity>> = dao.chapters(bookCode)
    fun verses(bookCode: String, chapter: Int): Flow<List<VerseWithFavorite>> = dao.verses(bookCode, chapter)

    fun toggleFavorite(verse: VerseWithFavorite) {
        scope.launch {
            if (verse.isFavorite) dao.removeFavorite(verse.verse.id)
            else dao.addFavorite(FavoriteEntity(verse.verse.id, System.currentTimeMillis()))
        }
    }

    fun saveHistory(bookCode: String, chapter: Int, translationId: String, lastVerse: Int) {
        scope.launch {
            dao.saveHistory(
                HistoryEntity(
                    id = 0,
                    bookCode = bookCode,
                    chapterNumber = chapter,
                    translationId = translationId,
                    lastVerseNumber = lastVerse,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun setFontScale(value: Float) = settingsRepo.setFontScale(value)
    fun setDarkTheme(value: Boolean) = settingsRepo.setDarkTheme(value)
    fun setShowTranslation(value: Boolean) = settingsRepo.setShowTranslation(value)
}
