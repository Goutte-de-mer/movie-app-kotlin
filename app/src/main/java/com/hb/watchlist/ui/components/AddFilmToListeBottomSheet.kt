package com.hb.watchlist.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.hb.watchlist.data.FilmSearchResult
import com.hb.watchlist.viewmodel.ListeViewModel

private val primaryColor = Color(0xFFA057FB)
private val searchBarHint = Color.Gray

@Composable
fun AddFilmToListeBottomSheet(
    listeId: Int,
    listeNom: String,
    viewModel: ListeViewModel,
    onDismiss: () -> Unit
) {
    val query by viewModel.addSheetQuery.collectAsState()
    val results by viewModel.addSheetResults.collectAsState()
    val loading by viewModel.addSheetLoading.collectAsState()
    val filmsDejaInListe by viewModel.filmsDejaInListe(listeId).collectAsState(initial = emptyList())

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Ajouter à $listeNom",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onDismiss) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Fermer",
                tint = Color.Gray
            )
        }
    }

    SearchBar(
        query = query,
        onQueryChange = viewModel::onAddSheetQueryChange,
        onClearQuery = viewModel::onAddSheetClearQuery,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 0.dp)
    )

    when {
        loading -> Box(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = primaryColor)
        }
        query.isNotBlank() && results.isEmpty() -> Box(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Aucun film trouvé pour '$query'",
                fontSize = 16.sp,
                color = searchBarHint
            )
        }
        else -> LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = {
                items(results, key = { it.remoteId }) { film ->
                    AddFilmListItem(
                        film = film,
                        isInListe = filmsDejaInListe.contains(film.remoteId),
                        onAddClick = { viewModel.ajouterFilmAListe(listeId, film) }
                    )
                }
            }
        )
    }
}

@Composable
private fun AddFilmListItem(
    film: FilmSearchResult,
    isInListe: Boolean,
    onAddClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp, 84.dp)
                .background(Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
        ) {
            if (film.posterUrl.isNotBlank()) {
                AsyncImage(
                    model = film.posterUrl,
                    contentDescription = film.titre,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(film.titre.take(8), fontSize = 10.sp, color = Color.Gray)
                }
            }
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = film.titre,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = film.annee,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            if (isInListe) {
                Text(
                    text = "Déjà ajouté",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp).padding(start = 4.dp)
                )
            } else {
                IconButton(
                    onClick = onAddClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Ajouter",
                        tint = primaryColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}
