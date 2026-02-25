package com.hb.watchlist.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.hb.watchlist.data.db.entities.ListeFilmEntity

/**
 * DAO pour la relation many-to-many liste ↔ film.
 * Pas de Flow : ajout/suppression et vérification ponctuels.
 */
@Dao
interface ListeFilmDao {

    @Insert
    suspend fun addFilmToListe(listeFilm: ListeFilmEntity)

    @Query("DELETE FROM liste_film WHERE listeId = :listeId AND filmId = :filmId")
    suspend fun removeFilmFromListe(listeId: Int, filmId: Int)

    @Query("SELECT COUNT(*) > 0 FROM liste_film WHERE listeId = :listeId AND filmId = :filmId")
    suspend fun isFilmInListe(listeId: Int, filmId: Int): Boolean

    @Query("SELECT * FROM liste_film WHERE listeId IN (:listeIds)")
    suspend fun getListesFilmsByListeIds(listeIds: List<Int>): List<ListeFilmEntity>

    @Query("SELECT * FROM liste_film WHERE listeId = :listeId AND filmId = :filmId LIMIT 1")
    suspend fun getListeFilm(listeId: Int, filmId: Int): ListeFilmEntity?
}
