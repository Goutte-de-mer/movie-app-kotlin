package com.hb.watchlist.data.remote.tmdb.models

import com.google.gson.annotations.SerializedName

data class NowPlayingResponse(
    val page: Int = 1,
    @SerializedName("total_pages") val totalPages: Int = 0,
    val results: List<TmdbMovie>? = null
)
