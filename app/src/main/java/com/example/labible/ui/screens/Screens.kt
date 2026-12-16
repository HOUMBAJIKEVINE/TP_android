package com.example.labible.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.labible.data.repository.ImportUiState
import com.example.labible.data.settings.AppSettings
import com.example.labible.ui.components.SectionCard
import com.example.labible.ui.components.StateMessage
import com.example.labible.ui.components.VerseRow
import com.example.labible.viewmodel.BibleViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleTopBar(title: String, onBack: () -> Unit) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            IconButton(onClick = onBack) {
                androidx.compose.material3.Icon(
                    painter = painterResource(android.R.drawable.ic_media_previous),
                    contentDescription = "Retour"
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: BibleViewModel, nav: NavController) {
    val importState by vm.importState.collectAsStateWithLifecycle(ImportUiState.Loading("Chargement…"))
    val history by vm.history.collectAsStateWithLifecycle(initialValue = emptyList())
    Scaffold(topBar = { TopAppBar(title = { Text("LaBible", fontWeight = FontWeight.Bold) }) }) { pad ->
        LazyColumn(modifier = Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Card(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = com.example.labible.ui.theme.DeepGreen),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(24.dp)) {
                        Text("VOTRE MOMENT DE PAIX", color = com.example.labible.ui.theme.SoftGold, style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(12.dp))
                        Text("La Parole qui éclaire votre chemin.", color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.height(8.dp))
                        Text("73 livres · lecture hors ligne", color = androidx.compose.ui.graphics.Color(0xFFE5E8E3), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            when (val state = importState) {
                is ImportUiState.Loading -> item { StateMessage(state.message) }
                is ImportUiState.Error -> item { StateMessage("Erreur : ${state.message}", onRetry = { vm.retryImport() }) }
                is ImportUiState.Ready -> {
                    item { Text("${state.books} livres · ${state.verses} versets disponibles", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    item { SectionCard("Ancien Testament", "Livres et chapitres", onClick = { nav.navigate("books/OT") }) }
                    item { SectionCard("Nouveau Testament", "Livres et chapitres", onClick = { nav.navigate("books/NT") }) }
                    item { SectionCard("Recherche", "Chercher dans tous les textes", onClick = { nav.navigate("search") }) }
                    item { SectionCard("Favoris", "Versets enregistrés", onClick = { nav.navigate("favorites") }) }
                    item { SectionCard("Paramètres", "Texte, thème, traduction", onClick = { nav.navigate("settings") }) }
                    val last = history.firstOrNull()
                    if (last != null) {
                        item { SectionCard("Reprendre la lecture", "Dernier chapitre consulté", onClick = { nav.navigate("reader/${last.bookCode}/${last.chapterNumber}") }) }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(vm: BibleViewModel, nav: NavController, testament: String) {
    val books by (if (testament == "NT") vm.newTestament else vm.oldTestament).collectAsStateWithLifecycle(initialValue = emptyList())
    val supplements by vm.supplements.collectAsStateWithLifecycle(initialValue = emptyList())
    Scaffold(topBar = { SimpleTopBar(if (testament == "NT") "Nouveau Testament" else "Ancien Testament") { nav.popBackStack() } }) { pad ->
        LazyColumn(modifier = Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(books) { book ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(book.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        val tags = mutableListOf<String>()
                        if (book.isDeuterocanonical) tags.add("Deutérocanonique")
                        if (book.hasSupplements) tags.add("Suppléments")
                        if (tags.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(tags.joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = com.example.labible.ui.theme.SoftGold)
                            val supp = supplements.filter { it.bookCode == book.code }
                            supp.forEach {
                                Text("• ${it.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { nav.navigate("chapters/${book.code}") }) { Text("Choisir un chapitre") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChaptersScreen(vm: BibleViewModel, nav: NavController, bookCode: String) {
    val chapters by vm.chapters(bookCode).collectAsStateWithLifecycle(initialValue = emptyList())
    val books by vm.allBooks.collectAsStateWithLifecycle(initialValue = emptyList())
    val name = books.firstOrNull { it.code == bookCode }?.name ?: bookCode
    Scaffold(topBar = { SimpleTopBar(name) { nav.popBackStack() } }) { pad ->
        LazyColumn(modifier = Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(chapters) { chapter ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Chapitre ${chapter.chapterNumber}", fontWeight = FontWeight.Bold)
                            if (chapter.isSupplement) {
                                Text("Supplément · référence Vulgate", style = MaterialTheme.typography.labelSmall, color = com.example.labible.ui.theme.SoftGold)
                            }
                        }
                        Button(onClick = { nav.navigate("reader/$bookCode/${chapter.chapterNumber}") }) { Text("Lire") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(vm: BibleViewModel, nav: NavController, bookCode: String, chapter: Int) {
    val verses by vm.verses(bookCode, chapter).collectAsStateWithLifecycle(initialValue = emptyList())
    val books by vm.allBooks.collectAsStateWithLifecycle(initialValue = emptyList())
    val translations by vm.translations.collectAsStateWithLifecycle(initialValue = emptyList())
    val settings by vm.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val name = books.firstOrNull { it.code == bookCode }?.name ?: bookCode
    val translationName = { id: String -> translations.firstOrNull { it.id == id }?.name ?: id }

    val firstTranslationId = verses.firstOrNull()?.verse?.translationId
    val firstVerseNumber = verses.firstOrNull()?.verse?.verseNumber ?: 1
    androidx.compose.runtime.LaunchedEffect(firstTranslationId) {
        if (firstTranslationId != null) {
            vm.saveHistory(bookCode, chapter, firstTranslationId, firstVerseNumber)
        }
    }

    Scaffold(topBar = { SimpleTopBar("$name · $chapter") { nav.popBackStack() } }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (verses.isEmpty()) {
                    item { StateMessage("Chargement du chapitre…") }
                } else {
                    items(verses) { item ->
                        VerseRow(
                            item = item,
                            fontScale = settings.fontScale,
                            showTranslation = settings.showTranslation,
                            translationName = translationName(item.verse.translationId),
                            onToggleFavorite = { vm.toggleFavorite(item) }
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Button(onClick = { if (chapter > 1) nav.navigate("reader/$bookCode/${chapter - 1}") }, enabled = chapter > 1) { Text("Précédent") }
                Button(onClick = { nav.navigate("reader/$bookCode/${chapter + 1}") }) { Text("Suivant") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(vm: BibleViewModel, nav: NavController) {
    val query by vm.searchQuery.collectAsStateWithLifecycle(initialValue = "")
    val results by vm.searchResults.collectAsStateWithLifecycle(initialValue = emptyList())
    val translations by vm.translations.collectAsStateWithLifecycle(initialValue = emptyList())
    val books by vm.allBooks.collectAsStateWithLifecycle(initialValue = emptyList())
    Scaffold(topBar = { SimpleTopBar("Recherche") { nav.popBackStack() } }) { pad ->
        Column(Modifier.padding(pad).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.onSearchQueryChange(it) },
                label = { Text("Mot ou expression") },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                singleLine = true
            )
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (query.trim().length >= 2 && results.isEmpty()) {
                    item { StateMessage("Aucun résultat hors ligne.") }
                }
                items(results) { item ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(item.verse.originalReference, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(item.verse.text, maxLines = 3)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                translations.firstOrNull { it.id == item.verse.translationId }?.name ?: item.verse.translationId,
                                style = MaterialTheme.typography.labelSmall,
                                color = com.example.labible.ui.theme.SoftGold
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { nav.navigate("reader/${item.verse.bookCode}/${item.verse.chapterNumber}") }) { Text("Ouvrir") }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(vm: BibleViewModel, nav: NavController) {
    val favorites by vm.favorites.collectAsStateWithLifecycle(initialValue = emptyList())
    val translations by vm.translations.collectAsStateWithLifecycle(initialValue = emptyList())
    val settings by vm.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    Scaffold(topBar = { SimpleTopBar("Favoris") { nav.popBackStack() } }) { pad ->
        LazyColumn(modifier = Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (favorites.isEmpty()) item { StateMessage("Aucun favori pour le moment.") }
            items(favorites) { item ->
                VerseRow(
                    item = item,
                    fontScale = settings.fontScale,
                    showTranslation = settings.showTranslation,
                    translationName = translations.firstOrNull { it.id == item.verse.translationId }?.name,
                    onToggleFavorite = { vm.toggleFavorite(item) }
                )
                Button(onClick = { nav.navigate("reader/${item.verse.bookCode}/${item.verse.chapterNumber}") }) { Text("Ouvrir le chapitre") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: BibleViewModel, nav: NavController) {
    val settings by vm.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val translations by vm.translations.collectAsStateWithLifecycle(initialValue = emptyList())
    Scaffold(topBar = { SimpleTopBar("Paramètres") { nav.popBackStack() } }) { pad ->
        LazyColumn(modifier = Modifier.padding(pad).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                Text("Taille du texte", style = MaterialTheme.typography.titleMedium)
                Slider(value = settings.fontScale, onValueChange = { vm.setFontScale(it) }, valueRange = 0.8f..1.6f)
                Text("${(settings.fontScale * 100).toInt()} %")
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Thème sombre")
                    Switch(checked = settings.darkTheme, onCheckedChange = { vm.setDarkTheme(it) })
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("Afficher la traduction")
                    Switch(checked = settings.showTranslation, onCheckedChange = { vm.setShowTranslation(it) })
                }
            }
            item {
                Text("Sources et licences", style = MaterialTheme.typography.titleMedium)
                translations.forEach {
                    Spacer(Modifier.height(8.dp))
                    Text(it.name, fontWeight = FontWeight.Bold)
                    Text(it.license, style = MaterialTheme.typography.bodySmall)
                }
            }
            item {
                Text(
                    "Limites documentées : anomalies des Psaumes Glaire décrites en Mission03. Les Psaumes affichés utilisent LS1910.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
