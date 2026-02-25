package com.hb.watchlist.data.repository

import com.hb.watchlist.data.FilmDetail
import com.hb.watchlist.data.FilmSearchResult
import com.hb.watchlist.data.remote.tmdb.TmdbClient
import com.hb.watchlist.data.remote.tmdb.models.TmdbMovie
import com.hb.watchlist.data.remote.tmdb.models.MovieDetailResponse

/**
 * Repository pour l'API TMDB. Tous les appels réseau passent ici.
 * Mappe les réponses TMDB vers les modèles métier et retourne Result<T>.
 */
object TmdbRepository {

    private const val POSTER_BASE = "https://image.tmdb.org/t/p/w500"
    private const val POSTER_PLACEHOLDER = "https://via.placeholder.com/500x750?text=No+Image"

    private fun posterUrl(posterPath: String?): String =
        if (posterPath.isNullOrBlank()) POSTER_PLACEHOLDER
        else POSTER_BASE + posterPath

    private fun TmdbMovie.toFilmSearchResult(): FilmSearchResult =
        FilmSearchResult(
            remoteId = id,
            titre = title.orEmpty(),
            posterUrl = posterUrl(posterPath),
            annee = releaseDate?.take(4).orEmpty()
        )

    /**
     * Films en ce moment au cinéma.
     */
    suspend fun getNowPlaying(): Result<List<FilmSearchResult>> {
        return try {
            val response = TmdbClient.api.getNowPlaying()
            Result.success((response.results.orEmpty()).map { it.toFilmSearchResult() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Recherche de films par requête.
     */
    suspend fun searchMovies(query: String): Result<List<FilmSearchResult>> {
        return try {
            val response = TmdbClient.api.searchMovies(query = query)
            Result.success((response.results.orEmpty()).map { it.toFilmSearchResult() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Détail d'un film par son id TMDB.
     * Les champs statut et nbListes doivent être fusionnés côté ViewModel avec Room.
     */
    suspend fun getMovieDetail(remoteId: Int): Result<FilmDetail> {
        return try {
            val response: MovieDetailResponse = TmdbClient.api.getMovieDetail(remoteId)
            Result.success(response.toFilmDetail())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun MovieDetailResponse.toFilmDetail(): FilmDetail =
        FilmDetail(
            remoteId = id,
            titre = title.orEmpty(),
            posterUrl = posterUrl(posterPath),
            synopsis = overview.orEmpty(),
            genres = genres?.map { it.name }.orEmpty(),
            dateSortie = releaseDate.orEmpty(),
            duree = runtime ?: 0,
            statut = "A_VOIR",
            nbListes = 0
        )
}
