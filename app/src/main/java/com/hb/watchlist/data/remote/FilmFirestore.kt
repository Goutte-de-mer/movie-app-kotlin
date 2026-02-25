package com.hb.watchlist.data.remote

import com.google.firebase.firestore.PropertyName

/**
 * Représentation d'un film dans Firestore.
 * Chemin : users/{userId}/films/{remoteId}
 */
data class FilmFirestore(
    @PropertyName("remoteId") val remoteId: Int = 0,
    @PropertyName("userId") val userId: String = "",
    @PropertyName("titre") val titre: String = "",
    @PropertyName("posterUrl") val posterUrl: String = "",
    @PropertyName("synopsis") val synopsis: String = "",
    @PropertyName("genres") val genres: String = "",
    @PropertyName("dateSortie") val dateSortie: String = "",
    @PropertyName("duree") val duree: Int = 0,
    @PropertyName("statut") val statut: String = "",
    @PropertyName("dateAjout") val dateAjout: Long = 0L,
    @PropertyName("dateModification") val dateModification: Long = 0L
)
