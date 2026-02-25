package com.hb.watchlist.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.hb.watchlist.data.db.entities.FilmEntity
import com.hb.watchlist.data.db.entities.ListeEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO pour les listes (collections) utilisateur.
 * getFilmsInListe utilise un JOIN avec la table de jointure pour retourner les FilmEntity d'une liste.
 */
@Dao
interface ListeDao {

    @Insert
    suspend fun insertListe(liste: ListeEntity): Long

    @Query("INSERT OR REPLACE INTO listes (id, userId, nom, description, dateCreation, dateModification, syncStatus) VALUES (:id, :userId, :nom, :description, :dateCreation, :dateModification, :syncStatus)")
    suspend fun insertOrReplaceListe(id: Int, userId: String, nom: String, description: String, dateCreation: Long, dateModification: Long, syncStatus: String)

    @Delete
    suspend fun deleteListe(liste: ListeEntity)

    @Update
    suspend fun updateListe(liste: ListeEntity)

    @Query("SELECT * FROM listes WHERE userId = :userId AND syncStatus != 'PENDING_DELETE' ORDER BY dateCreation DESC")
    fun getListesByUser(userId: String): Flow<List<ListeEntity>>

    @Query("SELECT * FROM listes WHERE id = :id")
    suspend fun getListeById(id: Int): ListeEntity?

    @Query("SELECT * FROM listes WHERE syncStatus = 'PENDING_UPLOAD'")
    suspend fun getPendingUpload(): List<ListeEntity>

    @Query("SELECT * FROM listes WHERE syncStatus = 'PENDING_DELETE'")
    suspend fun getPendingDelete(): List<ListeEntity>

    @Query("UPDATE listes SET syncStatus = :status, dateModification = :dateModification WHERE id = :id")
    suspend fun updateSyncStatus(id: Int, status: String, dateModification: Long)

    @Query(
        """
        SELECT f.* FROM films f
        INNER JOIN liste_film lf ON f.id = lf.filmId
        WHERE lf.listeId = :listeId
        ORDER BY lf.dateAjout DESC
        """
    )
    fun getFilmsInListe(listeId: Int): Flow<List<FilmEntity>>
}
