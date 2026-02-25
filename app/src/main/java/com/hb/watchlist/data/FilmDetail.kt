package com.hb.watchlist.data

/**
 * Modèle intermédiaire pour l'écran détail film.
 * Alimenté par l'API TMDB via TmdbRepository ; statut et nbListes fusionnés avec Room.
 */
data class FilmDetail(
    val remoteId: Int,
    val titre: String,
    val posterUrl: String,
    val synopsis: String,
    val genres: List<String>,
    val dateSortie: String,
    val duree: Int, // durée en minutes
    val statut: String, // "A_VOIR" | "EN_COURS" | "VU"
    val nbListes: Int
)
