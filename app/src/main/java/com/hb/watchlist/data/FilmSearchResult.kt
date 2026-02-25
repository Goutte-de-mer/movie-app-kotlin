package com.hb.watchlist.data

/**
 * Un film tel qu'affiché dans les résultats de recherche.
 * annee est extrait de dateSortie (ex: "2008-07-16" -> "2008").
 */
data class FilmSearchResult(
    val remoteId: Int,
    val titre: String,
    val posterUrl: String,
    val annee: String
)
