package com.example.labible.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.labible.data.db.BookEntity
import com.example.labible.data.repository.BibleRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class BibleViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BibleRepository(application)

    val importState = repository.importState
    val settings = repository.settings
    val oldTestament = repository.booksOldTestament
    val newTestament = repository.booksNewTestament
    val allBooks: kotlinx.coroutines.flow.StateFlow<List<BookEntity>> = combine(
        oldTestament, newTestament
    ) { a, b -> (a + b).sortedBy { it.orderIndex } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val translations = repository.translations
    val supplements = repository.supplements
    val searchQuery = repository.searchQuery
    val searchResults = repository.searchResults
    val favorites = repository.favorites
    val history = repository.history

    fun retryImport() = repository.startImport()

    fun chapters(bookCode: String) = repository.chapters(bookCode)
    fun verses(bookCode: String, chapter: Int) = repository.verses(bookCode, chapter)

    fun onSearchQueryChange(value: String) {
        searchQuery.value = value
    }

    fun toggleFavorite(verse: com.example.labible.data.db.VerseWithFavorite) = repository.toggleFavorite(verse)

    fun saveHistory(bookCode: String, chapter: Int, translationId: String, lastVerse: Int) =
        repository.saveHistory(bookCode, chapter, translationId, lastVerse)

    fun setFontScale(value: Float) = repository.setFontScale(value)
    fun setDarkTheme(value: Boolean) = repository.setDarkTheme(value)
    fun setShowTranslation(value: Boolean) = repository.setShowTranslation(value)
}
