package com.hb.watchlist.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Table de jointure many-to-many entre Liste et Film.
 * Clé primaire composite (listeId, filmId) pour éviter un même film plusieurs fois dans une liste.
 */
@Entity(
    tableName = "liste_film",
    primaryKeys = ["listeId", "filmId"],
    foreignKeys = [
        ForeignKey(
            entity = ListeEntity::class,
            parentColumns = ["id"],
            childColumns = ["listeId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FilmEntity::class,
            parentColumns = ["id"],
            childColumns = ["filmId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("filmId")] // pour les requêtes "films dans cette liste"
)
data class ListeFilmEntity(
    val listeId: Int,
    val filmId: Int,
    val dateAjout: Long
)
