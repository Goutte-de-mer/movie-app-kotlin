package com.hb.watchlist.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.hb.watchlist.ui.components.ListeFormBottomSheet
import com.hb.watchlist.viewmodel.ListeAvecFilms
import com.hb.watchlist.viewmodel.ListeViewModel

private val primaryColor = Color(0xFFA057FB)
private const val POSTER_PLACEHOLDER = "https://via.placeholder.com/300x450/4A6FA5/FFFFFF?text=+"

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ListesScreen(
    onListeClick: (Int) -> Unit,
    viewModel: ListeViewModel = viewModel()
) {
    val listes by viewModel.listes.collectAsState(initial = emptyList())
    var showFormSheet by remember { mutableStateOf(false) }
    var formEditListe by remember { mutableStateOf<ListeAvecFilms?>(null) }
    var formNomError by remember { mutableStateOf<String?>(null) }
    var listeToDelete by remember { mutableStateOf<ListeAvecFilms?>(null) }
    var showContextMenu by remember { mutableStateOf<ListeAvecFilms?>(null) }

    if (showFormSheet) {
        ModalBottomSheet(onDismissRequest = { showFormSheet = false; formEditListe = null; formNomError = null }) {
            ListeFormBottomSheet(
                isEditMode = formEditListe != null,
                initialNom = formEditListe?.liste?.nom ?: "",
                initialDescription = formEditListe?.liste?.description ?: "",
                nomError = formNomError,
                onSubmit = { nom, description ->
                    if (nom.isBlank()) {
                        formNomError = "Le nom est obligatoire"
                        return@ListeFormBottomSheet
                    }
                    formNomError = null
                    if (formEditListe != null) {
                        viewModel.renommerListe(formEditListe!!.liste, nom, description)
                    } else {
                        viewModel.creerListe(nom, description)
                    }
                    showFormSheet = false
                    formEditListe = null
                }
            )
        }
    }

    listeToDelete?.let { toDelete ->
        AlertDialog(
            onDismissRequest = { listeToDelete = null },
            title = { Text("Supprimer la liste") },
            text = { Text("Supprimer ${toDelete.liste.nom} ? Les films ne seront pas supprimés.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.supprimerListe(toDelete.liste)
                    listeToDelete = null
                }) { Text("Supprimer", color = Color.Red) }
            },
            dismissButton = { TextButton(onClick = { listeToDelete = null }) { Text("Annuler") } }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Text(
                text = "Mes collections",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (listes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Aucune liste pour l'instant",
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(
                            onClick = { showFormSheet = true; formEditListe = null },
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor)
                        ) {
                            Text("Créer ma première liste")
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(listes) { item ->
                        val showMenu = showContextMenu == item
                        Box {
                            ListeCard(
                                item = item,
                                onClick = { onListeClick(item.liste.id) },
                                onLongClick = { showContextMenu = item }
                            )
                            androidx.compose.material3.DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showContextMenu = null }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Renommer") },
                                    onClick = {
                                        formEditListe = item
                                        showFormSheet = true
                                        showContextMenu = null
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Supprimer", color = Color.Red) },
                                    onClick = {
                                        listeToDelete = item
                                        showContextMenu = null
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showFormSheet = true; formEditListe = null },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            containerColor = primaryColor,
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Créer une liste")
        }
    }
}

@Composable
private fun ListeCard(
    item: ListeAvecFilms,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val films = item.films.take(3)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.width(120.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                films.forEach { film ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFE0E0E0))
                    ) {
                        AsyncImage(
                            model = film.posterUrl.ifBlank { POSTER_PLACEHOLDER },
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(4.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
                repeat(3 - films.size) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFE0E0E0), RoundedCornerShape(4.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.liste.nom,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                if (item.liste.description.isNotBlank()) {
                    Text(
                        text = item.liste.description,
                        fontSize = 12.sp,
                        color = Color.Gray,
                        maxLines = 2
                    )
                }
                Text(
                    text = "${item.nbFilms} film(s)",
                    fontSize = 12.sp,
                    color = primaryColor
                )
            }
        }
    }
}
