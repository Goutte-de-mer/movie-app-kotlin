package com.hb.watchlist.data.remote.tmdb

import com.hb.watchlist.BuildConfig
import com.hb.watchlist.data.remote.tmdb.models.MovieDetailResponse
import com.hb.watchlist.data.remote.tmdb.models.NowPlayingResponse
import com.hb.watchlist.data.remote.tmdb.models.SearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Interface Retrofit pour l'API TMDB.
 * api_key passée par défaut via BuildConfig.TMDB_API_KEY.
 */
interface TmdbApi {

    @GET("movie/now_playing")
    suspend fun getNowPlaying(
        @Query("api_key") apiKey: String = BuildConfig.TMDB_API_KEY,
        @Query("language") language: String = "fr-FR",
        @Query("page") page: Int = 1
    ): NowPlayingResponse

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String = BuildConfig.TMDB_API_KEY,
        @Query("language") language: String = "fr-FR",
        @Query("query") query: String,
        @Query("page") page: Int = 1
    ): SearchResponse

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String = BuildConfig.TMDB_API_KEY,
        @Query("language") language: String = "fr-FR"
    ): MovieDetailResponse
}
