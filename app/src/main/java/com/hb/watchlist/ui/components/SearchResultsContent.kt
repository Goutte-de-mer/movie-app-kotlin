package com.hb.watchlist.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hb.watchlist.data.FilmSearchResult

private val searchBarHint = Color.Gray

@Composable
fun SearchResultsContent(
    query: String,
    results: List<FilmSearchResult>,
    onFilmClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        results.isEmpty() -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Aucun film trouvé pour '$query'",
                fontSize = 16.sp,
                color = searchBarHint
            )
        }
        else -> LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(results, key = { it.remoteId }) { film ->
                FilmSearchResultCard(
                    film = film,
                    onClick = { onFilmClick(film.remoteId) }
                )
            }
        }
    }
}
