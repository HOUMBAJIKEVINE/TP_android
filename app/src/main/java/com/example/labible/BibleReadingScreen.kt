package com.example.labible

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.labible.model.provideVerses
import com.example.labible.ui.components.VerseCard
import com.example.labible.ui.theme.DeepGreen
import com.example.labible.ui.theme.SoftGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BibleReadingScreen() {

    val verses = provideVerses()

    var searchQuery by remember {
        mutableStateOf("")
    }

    val filteredVerses = verses.filter { verse ->
        verse.book.contains(searchQuery.trim(), ignoreCase = true) ||
                verse.reference.contains(searchQuery.trim(), ignoreCase = true) ||
                verse.text.contains(searchQuery.trim(), ignoreCase = true) ||
                verse.translation.contains(searchQuery.trim(), ignoreCase = true)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "LaBible",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Votre espace de lecture",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Carte de bienvenue
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = DeepGreen
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 3.dp
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "VOTRE MOMENT DE PAIX",
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "La Parole qui éclaire votre chemin.",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Prenez un instant pour nourrir votre foi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFE5E8E3)
                        )
                    }
                }
            }

            // Barre de recherche
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Rechercher un livre, un verset...")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepGreen,
                        unfocusedBorderColor = SoftGold,
                        focusedLabelColor = DeepGreen,
                        cursorColor = DeepGreen
                    )
                )
            }

            // Titre de la section
            item {
                Column(
                    modifier = Modifier.padding(
                        top = 8.dp,
                        bottom = 4.dp
                    )
                ) {
                    Text(
                        text = "POUR VOTRE MÉDITATION",
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftGold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (searchQuery.isBlank()) {
                            "Quelques passages bibliques"
                        } else {
                            "Résultats de recherche"
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (searchQuery.isBlank()) {
                            "Des paroles à lire et à méditer."
                        } else {
                            "${filteredVerses.size} verset(s) trouvé(s)"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Liste des versets filtrés
            if (filteredVerses.isNotEmpty()) {

                items(filteredVerses) { verse ->
                    VerseCard(verse = verse)
                }

            } else {

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Aucun verset trouvé",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Essayez un autre mot ou une autre référence.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}
