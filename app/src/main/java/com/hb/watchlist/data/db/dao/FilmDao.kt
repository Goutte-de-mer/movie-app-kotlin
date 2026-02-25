package com.hb.watchlist.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.hb.watchlist.data.db.entities.FilmEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO pour les films sauvegardés localement.
 * Les Flow permettent d'observer les changements en temps réel (recomposition Compose).
 */
@Dao
interface FilmDao {

    @Insert
    suspend fun insertFilm(film: FilmEntity): Long

    @Delete
    suspend fun deleteFilm(film: FilmEntity)

    @Update
    suspend fun updateFilm(film: FilmEntity)

    @Query("SELECT * FROM films WHERE userId = :userId AND syncStatus != 'PENDING_DELETE' ORDER BY dateAjout DESC")
    fun getFilmsByUser(userId: String): Flow<List<FilmEntity>>

    @Query("SELECT * FROM films WHERE id = :id")
    suspend fun getFilmById(id: Int): FilmEntity?

    @Query("SELECT * FROM films WHERE userId = :userId AND remoteId = :remoteId LIMIT 1")
    suspend fun getFilmByUserAndRemoteId(userId: String, remoteId: Int): FilmEntity?

    @Query("UPDATE films SET statut = :statut, dateModification = :dateModification, syncStatus = :syncStatus WHERE id = :id")
    suspend fun updateStatutAndSync(id: Int, statut: String, dateModification: Long, syncStatus: String)

    @Query("UPDATE films SET statut = :statut WHERE id = :id")
    suspend fun updateStatut(id: Int, statut: String)

    @Query("SELECT * FROM films WHERE syncStatus = 'PENDING_UPLOAD'")
    suspend fun getPendingUpload(): List<FilmEntity>

    @Query("SELECT * FROM films WHERE syncStatus = 'PENDING_DELETE'")
    suspend fun getPendingDelete(): List<FilmEntity>

    @Query("UPDATE films SET syncStatus = :status, dateModification = :dateModification WHERE id = :id")
    suspend fun updateSyncStatus(id: Int, status: String, dateModification: Long)
}
