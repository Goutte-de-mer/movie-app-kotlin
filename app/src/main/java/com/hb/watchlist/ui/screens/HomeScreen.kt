package com.hb.watchlist.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hb.watchlist.ui.components.Carousel
import com.hb.watchlist.ui.components.PurpleBackground
import com.hb.watchlist.ui.components.RowIcons
import com.hb.watchlist.ui.components.SearchBar
import com.hb.watchlist.ui.components.SearchResultsContent
import com.hb.watchlist.viewmodel.HomeUiState
import com.hb.watchlist.viewmodel.HomeViewModel

private val primaryColor = Color(0xFFA057FB)

@Composable
fun HomeScreen(
    onFilmClick: (Int) -> Unit = { },
    viewModel: HomeViewModel = viewModel()
) {
    val query by viewModel.query.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val nowPlayingState by viewModel.nowPlayingState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {
        PurpleBackground(modifier = Modifier.align(Alignment.TopCenter))
        Column(modifier = Modifier.fillMaxSize()) {
            SearchBar(
                query = query,
                onQueryChange = viewModel::onQueryChange,
                onClearQuery = viewModel::onClearQuery,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )

            if (query.isBlank()) {
                Text(
                    text = "En ce moment",
                    modifier = Modifier.padding(start = 20.dp, top = 8.dp),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(20.dp))
                when (val state = nowPlayingState) {
                    is HomeUiState.Loading -> Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = primaryColor)
                    }
                    is HomeUiState.Success -> Carousel(
                        films = state.films,
                        onFilmClick = onFilmClick
                    )
                    is HomeUiState.Error -> Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.message,
                                color = Color.White,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "Clé : gradle.properties ou local.properties → TMDB_API_KEY",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            androidx.compose.material3.TextButton(
                                onClick = { viewModel.loadNowPlaying() }
                            ) {
                                Text("Réessayer", color = Color.White)
                            }
                        }
                    }
                }
                Text(
                    text = "Catégories",
                    modifier = Modifier.padding(start = 20.dp, top = 60.dp, bottom = 20.dp),
                    color = primaryColor,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                RowIcons()
            } else {
                SearchResultsContent(
                    query = query,
                    results = searchResults,
                    onFilmClick = onFilmClick,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
