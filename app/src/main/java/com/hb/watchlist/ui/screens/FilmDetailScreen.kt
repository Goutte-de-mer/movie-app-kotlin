package com.hb.watchlist.ui.screens

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.hb.watchlist.data.db.entities.ListeEntity
import com.hb.watchlist.ui.components.AddToListeBottomSheet
import com.hb.watchlist.viewmodel.FilmDetailViewModel

private val primaryColor = Color(0xFFA057FB)
private val chipGray = Color(0xFFE0E0E0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilmDetailScreen(
    remoteId: Int,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val viewModel: FilmDetailViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FilmDetailViewModel(context.applicationContext as Application, remoteId) as T
        }
    )
    val uiState by viewModel.uiState.collectAsState()
    val listesContenant by viewModel.listesContenant.collectAsState()
    val localFilmId by viewModel.localFilmId.collectAsState()
    val addToListSheetOpen by viewModel.addToListSheetOpen.collectAsState()
    val listes by viewModel.listes.collectAsState(initial = emptyList<ListeEntity>())

    if (addToListSheetOpen && localFilmId != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.onAddToListSheetDismissed() }
        ) {
            AddToListeBottomSheet(
                filmId = localFilmId!!,
                listes = listes,
                listesContenant = listesContenant,
                onToggleListe = { listeId -> viewModel.toggleListeFilm(listeId, localFilmId!!) },
                onCreateListe = { nom, desc -> viewModel.creerListeEtAjouter(nom, desc, localFilmId!!) },
                onDismiss = { viewModel.onAddToListSheetDismissed() }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retour"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        val currentFilm = uiState
        if (currentFilm == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Film non trouvé", color = Color.Gray)
            }
            return@Scaffold
        }
        val film = currentFilm
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp)
                    .background(Color(0xFF4A6FA5))
            ) {
                if (film.posterUrl.isNotBlank()) {
                    AsyncImage(
                        model = film.posterUrl,
                        contentDescription = film.titre,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = film.titre,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 18.sp
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = film.titre,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = film.dateSortie,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = formatDuree(film.duree),
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    film.genres.take(4).forEach { genre: String ->
                        FilterChip(
                            selected = true,
                            onClick = { },
                            label = { Text(text = genre, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = primaryColor),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Synopsis",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = film.synopsis,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Dans ${film.nbListes} liste(s)",
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = { viewModel.requestAddToListSheet() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Ajouter à une liste", color = primaryColor)
                }

                Spacer(modifier = Modifier.height(12.dp))
                val statuts = listOf("A_VOIR" to "À voir", "EN_COURS" to "En cours", "VU" to "Vu")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    statuts.forEach { (value, label) ->
                        FilterChip(
                            selected = film.statut == value,
                            onClick = { viewModel.updateStatut(value) },
                            label = { Text(text = label, fontSize = 13.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = primaryColor,
                                containerColor = chipGray
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private fun formatDuree(minutes: Int): String {
    val h = minutes / 60
    val min = minutes % 60
    return if (h > 0) "${h}h ${min}min" else "${min}min"
}
