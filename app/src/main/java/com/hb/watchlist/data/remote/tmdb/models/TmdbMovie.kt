package com.hb.watchlist.data.remote.tmdb.models

import com.google.gson.annotations.SerializedName

/**
 * Film tel que retourné par les endpoints list (now_playing, search).
 */
data class TmdbMovie(
    val id: Int,
    val title: String?,
    val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("genre_ids") val genreIds: List<Int>? = null
)
