package com.hb.watchlist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.hb.watchlist.data.db.entities.FilmEntity
import com.hb.watchlist.ui.components.AddFilmToListeBottomSheet
import com.hb.watchlist.ui.components.ListeFormBottomSheet
import com.hb.watchlist.viewmodel.ListeAvecFilms
import com.hb.watchlist.viewmodel.ListeViewModel

private val primaryColor = Color(0xFFA057FB)
private const val POSTER_PLACEHOLDER = "https://via.placeholder.com/300x450/4A6FA5/FFFFFF?text=+"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeDetailScreen(
    listeId: Int,
    listes: List<ListeAvecFilms>,
    onBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: ListeViewModel = viewModel()
) {
    val currentListe = listes.find { it.liste.id == listeId }
    if (currentListe == null) return

    val films by viewModel.filmsInListe(listeId).collectAsState(initial = emptyList())
    var selectedStatutFilter by remember { mutableStateOf<String?>(null) }
    val filteredFilms = remember(films, selectedStatutFilter) {
        if (selectedStatutFilter == null) films
        else films.filter { it.statut == selectedStatutFilter }
    }
    var showFormSheet by remember { mutableStateOf(false) }
    var formNomError by remember { mutableStateOf<String?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var filmToRemove by remember { mutableStateOf<FilmEntity?>(null) }
    var showAddFilmSheet by remember { mutableStateOf(false) }

    if (showAddFilmSheet) {
        ModalBottomSheet(onDismissRequest = { showAddFilmSheet = false }) {
            AddFilmToListeBottomSheet(
                listeId = listeId,
                listeNom = currentListe.liste.nom,
                viewModel = viewModel,
                onDismiss = { showAddFilmSheet = false }
            )
        }
    }

    if (showFormSheet) {
        ModalBottomSheet(onDismissRequest = { showFormSheet = false; formNomError = null }) {
            ListeFormBottomSheet(
                isEditMode = true,
                initialNom = currentListe.liste.nom,
                initialDescription = currentListe.liste.description,
                nomError = formNomError,
                onSubmit = { nom, description ->
                    if (nom.isBlank()) {
                        formNomError = "Le nom est obligatoire"
                        return@ListeFormBottomSheet
                    }
                    formNomError = null
                    viewModel.renommerListe(currentListe.liste, nom, description)
                    showFormSheet = false
                }
            )
        }
    }

    showDeleteDialog.let { show ->
        if (show) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Supprimer la liste") },
                text = { Text("Supprimer ${currentListe.liste.nom} ? Les films ne seront pas supprimés.") },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.supprimerListe(currentListe.liste)
                        showDeleteDialog = false
                        onBack()
                    }) { Text("Supprimer", color = Color.Red) }
                },
                dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Annuler") } }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(text = currentListe.liste.nom, fontWeight = FontWeight.Bold)
                        if (currentListe.liste.description.isNotBlank())
                            Text(text = currentListe.liste.description, fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = if (selectedStatutFilter == null) "${films.size} film(s)"
                            else "${filteredFilms.size} / ${films.size} film(s)",
                            fontSize = 12.sp,
                            color = primaryColor
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    IconButton(onClick = { showFormSheet = true }) { Icon(Icons.Default.Edit, contentDescription = "Renommer") }
                    IconButton(onClick = { showDeleteDialog = true }) { Icon(Icons.Default.Delete, contentDescription = "Supprimer") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    viewModel.initAddSheet()
                    showAddFilmSheet = true
                },
                containerColor = primaryColor,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Ajouter des films", fontSize = 14.sp) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    null to "Tous",
                    "A_VOIR" to "À voir",
                    "EN_COURS" to "En cours",
                    "VU" to "Vu"
                ).forEach { (value, label) ->
                    FilterChip(
                        selected = selectedStatutFilter == value,
                        onClick = { selectedStatutFilter = value },
                        label = { Text(text = label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = primaryColor,
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFFE0E0E0),
                            labelColor = Color.DarkGray
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
        if (filteredFilms.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (films.isEmpty()) "Aucun film dans cette liste"
                        else "Aucun film avec ce statut",
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    if (films.isEmpty()) {
                        OutlinedButton(onClick = onNavigateToHome) { Text("Parcourir des films") }
                    } else {
                        TextButton(onClick = { selectedStatutFilter = null }) {
                            Text("Réinitialiser le filtre", color = primaryColor)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize().weight(1f),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredFilms) { film ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        FilmCard(
                            film = film,
                            onClick = { },
                            onRemoveClick = { filmToRemove = film }
                        )
                    }
                }
            }
        }
        }
    }

    filmToRemove?.let { film ->
        AlertDialog(
            onDismissRequest = { filmToRemove = null },
            title = { Text("Retirer le film") },
            text = { Text("Retirer \"${film.titre}\" de cette liste ?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.retirerFilmDeListe(listeId, film.id)
                    filmToRemove = null
                }) { Text("Retirer", color = Color.Red) }
            },
            dismissButton = { TextButton(onClick = { filmToRemove = null }) { Text("Annuler") } }
        )
    }
}

@Composable
private fun FilmCard(
    film: FilmEntity,
    onClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box {
            Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE0E0E0))
                ) {
                    AsyncImage(
                        model = film.posterUrl.ifBlank { POSTER_PLACEHOLDER },
                        contentDescription = film.titre,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = film.titre, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Black, maxLines = 2)
                Text(text = statutLabel(film.statut), fontSize = 12.sp, color = primaryColor)
            }
            IconButton(
                onClick = onRemoveClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Retirer de la liste",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

private fun statutLabel(statut: String): String = when (statut) {
    "A_VOIR" -> "À voir"
    "EN_COURS" -> "En cours"
    "VU" -> "Vu"
    else -> statut
}
