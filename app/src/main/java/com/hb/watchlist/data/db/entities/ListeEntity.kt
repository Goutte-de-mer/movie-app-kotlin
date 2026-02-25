package com.hb.watchlist.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Room pour une liste (collection) créée par l'utilisateur.
 * Une liste appartient à un userId (Firebase) et contient des films via ListeFilmEntity.
 * dateModification et syncStatus pour la synchronisation bidirectionnelle avec Firestore.
 */
@Entity(tableName = "listes")
data class ListeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: String,
    val nom: String,
    val description: String,
    val dateCreation: Long,
    val dateModification: Long = System.currentTimeMillis(),
    val syncStatus: String = "SYNCED" // SYNCED | PENDING_UPLOAD | PENDING_DELETE
)
