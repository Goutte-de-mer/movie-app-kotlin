package com.hb.watchlist.data.remote

import com.google.firebase.firestore.PropertyName

/**
 * Représentation d'une liste dans Firestore.
 * Chemin : users/{userId}/listes/{listeId}
 */
data class ListeFirestore(
    @PropertyName("id") val id: Int = 0,
    @PropertyName("userId") val userId: String = "",
    @PropertyName("nom") val nom: String = "",
    @PropertyName("description") val description: String = "",
    @PropertyName("dateCreation") val dateCreation: Long = 0L,
    @PropertyName("dateModification") val dateModification: Long = 0L
)
