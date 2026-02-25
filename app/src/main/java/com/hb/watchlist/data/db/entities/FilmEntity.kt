package com.hb.watchlist.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Room pour un film sauvegardé localement (provenant d'une API type TMDB).
 * Clé primaire auto-incrémentée locale ; remoteId = id côté API pour éviter les doublons.
 * dateModification et syncStatus pour la synchronisation bidirectionnelle avec Firestore.
 */
@Entity(tableName = "films")
data class FilmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val remoteId: Int,
    val userId: String,
    val titre: String,
    val posterUrl: String,
    val synopsis: String,
    /** Liste de genres sérialisée en JSON, ex: ["Action","Thriller"] */
    val genres: String,
    val dateSortie: String, // format "YYYY-MM-DD"
    val duree: Int, // durée en minutes
    val statut: String, // "A_VOIR" | "EN_COURS" | "VU"
    val dateAjout: Long,
    val dateModification: Long = System.currentTimeMillis(),
    val syncStatus: String = "SYNCED" // SYNCED | PENDING_UPLOAD | PENDING_DELETE
)
