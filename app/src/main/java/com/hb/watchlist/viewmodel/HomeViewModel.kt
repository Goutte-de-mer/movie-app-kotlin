package com.hb.watchlist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hb.watchlist.BuildConfig
import com.hb.watchlist.data.FilmSearchResult
import com.hb.watchlist.data.repository.TmdbRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * État UI pour l'écran d'accueil (carousel "En ce moment").
 */
sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(val films: List<FilmSearchResult>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

/**
 * ViewModel pour HomeScreen : données TMDB (now playing + recherche).
 */
class HomeViewModel : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _nowPlayingState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val nowPlayingState: StateFlow<HomeUiState> = _nowPlayingState.asStateFlow()

    private val _searchResults = MutableStateFlow<List<FilmSearchResult>>(emptyList())
    val searchResults: StateFlow<List<FilmSearchResult>> = _searchResults.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadNowPlaying()
    }

    private fun errorMessage(e: Throwable): String {
        val msg = e.message.orEmpty()
        return when {
            msg.contains("401", ignoreCase = true) || msg.contains("Invalid API key", ignoreCase = true) ->
                "Clé API TMDB manquante ou invalide. Ajoutez votre clé dans gradle.properties (TMDB_API_KEY=...)."
            msg.isNotBlank() -> msg
            else -> "Erreur réseau. Vérifiez votre connexion."
        }
    }

    fun loadNowPlaying() {
        viewModelScope.launch {
            _nowPlayingState.value = HomeUiState.Loading
            if (BuildConfig.TMDB_API_KEY.isBlank()) {
                _nowPlayingState.value = HomeUiState.Error(
                    "Clé API non configurée. Ajoutez TMDB_API_KEY dans gradle.properties ou local.properties puis : Build → Rebuild Project."
                )
                return@launch
            }
            TmdbRepository.getNowPlaying().fold(
                onSuccess = { list -> _nowPlayingState.value = HomeUiState.Success(list) },
                onFailure = { e -> _nowPlayingState.value = HomeUiState.Error(errorMessage(e)) }
            )
        }
    }

    fun onQueryChange(text: String) {
        _query.value = text
        if (text.isBlank()) {
            _searchResults.value = emptyList()
            searchJob?.cancel()
            return
        }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            if (_query.value.isBlank()) return@launch
            TmdbRepository.searchMovies(_query.value.trim()).fold(
                onSuccess = { list -> _searchResults.value = list },
                onFailure = { _searchResults.value = emptyList() }
            )
        }
    }

    fun onClearQuery() {
        searchJob?.cancel()
        _query.value = ""
        _searchResults.value = emptyList()
    }
}
