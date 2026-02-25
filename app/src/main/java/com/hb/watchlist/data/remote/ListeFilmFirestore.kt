package com.hb.watchlist.data.remote

import com.google.firebase.firestore.PropertyName

/**
 * Représentation d'une association liste-film dans Firestore.
 * Chemin : users/{userId}/listesFilms/{listeId_filmId}
 */
data class ListeFilmFirestore(
    @PropertyName("listeId") val listeId: Int = 0,
    @PropertyName("filmId") val filmId: Int = 0,
    @PropertyName("dateAjout") val dateAjout: Long = 0L
)
