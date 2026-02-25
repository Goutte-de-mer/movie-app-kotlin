package com.hb.watchlist.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hb.watchlist.data.FilmSearchResult

@Composable
fun Carousel(
    films: List<FilmSearchResult>,
    onFilmClick: (Int) -> Unit = { }
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(films) { film ->
            Box(
                modifier = Modifier
                    .width(180.dp)
                    .height(250.dp)
                    .clickable { onFilmClick(film.remoteId) }
            ) {
                MovieBox(
                    titre = film.titre,
                    duree = film.annee.ifEmpty { "—" },
                    posterUrl = film.posterUrl.ifBlank { null }
                )
            }
        }
    }
}
