package com.hb.watchlist.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.hb.watchlist.data.db.dao.FilmDao
import com.hb.watchlist.data.db.dao.ListeDao
import com.hb.watchlist.data.db.dao.ListeFilmDao
import com.hb.watchlist.data.db.entities.FilmEntity
import com.hb.watchlist.data.db.entities.ListeEntity
import com.hb.watchlist.data.db.entities.ListeFilmEntity
import com.hb.watchlist.data.remote.FilmFirestore
import com.hb.watchlist.data.remote.ListeFilmFirestore
import com.hb.watchlist.data.remote.ListeFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await

private const val TAG = "SyncRepository"

/** Résultat de la synchronisation. */
sealed class SyncResult {
    data object Success : SyncResult()
    data object NoNetwork : SyncResult()
    data class Error(val message: String) : SyncResult()
}

/**
 * Repository de synchronisation bidirectionnelle SQLite ↔ Firestore.
 * Toute la logique Firestore est isolée ici ; pas d'appel Firestore dans les ViewModels.
 */
class SyncRepository(
    private val filmDao: FilmDao,
    private val listeDao: ListeDao,
    private val listeFilmDao: ListeFilmDao,
    private val firestore: FirebaseFirestore,
    private val userId: String
) {

    private fun filmsRef() = firestore.collection("users").document(userId).collection("films")
    private fun listesRef() = firestore.collection("users").document(userId).collection("listes")
    private fun listesFilmsRef() = firestore.collection("users").document(userId).collection("listesFilms")

    /** Récupère depuis Firestore et applique en local si plus récent (le plus récent gagne). */
    suspend fun pull(): Boolean {
        return try {
            pullFilms()
            pullListes()
            pullListesFilms()
            true
        } catch (e: Exception) {
            Log.e(TAG, "pull failed", e)
            throw e
        }
    }

    private suspend fun pullFilms() {
        try {
            val snapshot = filmsRef().get().await()
            val remoteFilms = snapshot.documents.mapNotNull { doc ->
                val remoteId = doc.id.toIntOrNull() ?: return@mapNotNull null
                val obj = doc.toObject(FilmFirestore::class.java) ?: return@mapNotNull null
                if (obj.dateModification > 0) Pair(remoteId, obj) else null
            }
            val localByRemote = filmDao.getFilmsByUser(userId).first()
                .associateBy { it.remoteId }
            for ((remoteId, remote) in remoteFilms) {
                val local = localByRemote[remoteId]
                when {
                    local == null -> {
                        val entity = FilmEntity(
                            id = 0,
                            remoteId = remoteId,
                            userId = userId,
                            titre = remote.titre,
                            posterUrl = remote.posterUrl,
                            synopsis = remote.synopsis,
                            genres = remote.genres,
                            dateSortie = remote.dateSortie,
                            duree = remote.duree,
                            statut = remote.statut,
                            dateAjout = remote.dateAjout,
                            dateModification = remote.dateModification,
                            syncStatus = "SYNCED"
                        )
                        filmDao.insertFilm(entity)
                    }
                    remote.dateModification > local.dateModification -> {
                        val updated = local.copy(
                            titre = remote.titre,
                            posterUrl = remote.posterUrl,
                            synopsis = remote.synopsis,
                            genres = remote.genres,
                            dateSortie = remote.dateSortie,
                            duree = remote.duree,
                            statut = remote.statut,
                            dateModification = remote.dateModification,
                            syncStatus = "SYNCED"
                        )
                        filmDao.updateFilm(updated)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "pullFilms failed", e)
            throw e
        }
    }

    private suspend fun pullListes() {
        try {
            val snapshot = listesRef().get().await()
            for (doc in snapshot.documents) {
                val id = doc.id.toIntOrNull() ?: continue
                val remote = doc.toObject(ListeFirestore::class.java) ?: continue
                if (remote.dateModification == 0L) continue
                val local = listeDao.getListeById(id)
                when {
                    local == null || local.syncStatus == "PENDING_DELETE" -> {
                        listeDao.insertOrReplaceListe(
                            id, remote.userId, remote.nom, remote.description,
                            remote.dateCreation, remote.dateModification, "SYNCED"
                        )
                    }
                    remote.dateModification > local.dateModification -> {
                        listeDao.insertOrReplaceListe(
                            id, remote.userId, remote.nom, remote.description,
                            remote.dateCreation, remote.dateModification, "SYNCED"
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "pullListes failed", e)
            throw e
        }
    }

    private suspend fun pullListesFilms() {
        try {
            val snapshot = listesFilmsRef().get().await()
            for (doc in snapshot.documents) {
                val parts = doc.id.split("_")
                if (parts.size != 2) continue
                val listeId = parts[0].toIntOrNull() ?: continue
                val filmId = parts[1].toIntOrNull() ?: continue
                val remote = doc.toObject(ListeFilmFirestore::class.java) ?: continue
                val local = listeFilmDao.getListeFilm(listeId, filmId)
                when {
                    local == null -> listeFilmDao.addFilmToListe(
                        ListeFilmEntity(listeId, filmId, remote.dateAjout)
                    )
                    remote.dateAjout > local.dateAjout -> {
                        listeFilmDao.removeFilmFromListe(listeId, filmId)
                        listeFilmDao.addFilmToListe(
                            ListeFilmEntity(listeId, filmId, remote.dateAjout)
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "pullListesFilms failed", e)
            throw e
        }
    }

    /** Envoie vers Firestore tout ce qui est PENDING puis met à jour le statut local. */
    suspend fun push(): Boolean {
        return try {
            pushFilmsUpload()
            pushFilmsDelete()
            pushListesUpload()
            pushListesDelete()
            pushListesFilms()
            true
        } catch (e: Exception) {
            Log.e(TAG, "push failed", e)
            throw e
        }
    }

    private suspend fun pushFilmsUpload() {
        val pending = filmDao.getPendingUpload()
        for (film in pending) {
            try {
                val data = FilmFirestore(
                    remoteId = film.remoteId,
                    userId = film.userId,
                    titre = film.titre,
                    posterUrl = film.posterUrl,
                    synopsis = film.synopsis,
                    genres = film.genres,
                    dateSortie = film.dateSortie,
                    duree = film.duree,
                    statut = film.statut,
                    dateAjout = film.dateAjout,
                    dateModification = film.dateModification
                )
                filmsRef().document(film.remoteId.toString()).set(data, SetOptions.merge()).await()
                filmDao.updateSyncStatus(film.id, "SYNCED", System.currentTimeMillis())
            } catch (e: Exception) {
                Log.e(TAG, "push film ${film.id} failed", e)
                throw e
            }
        }
    }

    private suspend fun pushFilmsDelete() {
        val pending = filmDao.getPendingDelete()
        for (film in pending) {
            try {
                filmsRef().document(film.remoteId.toString()).delete().await()
                filmDao.deleteFilm(film)
            } catch (e: Exception) {
                Log.e(TAG, "delete film ${film.id} on Firestore failed", e)
                throw e
            }
        }
    }

    private suspend fun pushListesUpload() {
        val pending = listeDao.getPendingUpload()
        for (liste in pending) {
            try {
                val data = ListeFirestore(
                    id = liste.id,
                    userId = liste.userId,
                    nom = liste.nom,
                    description = liste.description,
                    dateCreation = liste.dateCreation,
                    dateModification = liste.dateModification
                )
                listesRef().document(liste.id.toString()).set(data, SetOptions.merge()).await()
                listeDao.updateSyncStatus(liste.id, "SYNCED", System.currentTimeMillis())
            } catch (e: Exception) {
                Log.e(TAG, "push liste ${liste.id} failed", e)
                throw e
            }
        }
    }

    private suspend fun pushListesDelete() {
        val pending = listeDao.getPendingDelete()
        for (liste in pending) {
            try {
                listesRef().document(liste.id.toString()).delete().await()
                listesFilmsRef().get().await().documents
                    .filter { it.id.startsWith("${liste.id}_") }
                    .forEach { it.reference.delete().await() }
                listeDao.deleteListe(liste)
            } catch (e: Exception) {
                Log.e(TAG, "delete liste ${liste.id} on Firestore failed", e)
                throw e
            }
        }
    }

    private suspend fun pushListesFilms() {
        val listes = listeDao.getListesByUser(userId).first()
        val listeIds = listes.map { it.id }
        if (listeIds.isEmpty()) return
        val localAssociations = listeFilmDao.getListesFilmsByListeIds(listeIds)
        val localKeys = localAssociations.map { "${it.listeId}_${it.filmId}" }.toSet()
        for (lf in localAssociations) {
            try {
                val data = ListeFilmFirestore(
                    listeId = lf.listeId,
                    filmId = lf.filmId,
                    dateAjout = lf.dateAjout
                )
                listesFilmsRef().document("${lf.listeId}_${lf.filmId}").set(data, SetOptions.merge()).await()
            } catch (e: Exception) {
                Log.e(TAG, "push listesFilms ${lf.listeId}_${lf.filmId} failed", e)
                throw e
            }
        }
        try {
            val remoteSnapshot = listesFilmsRef().get().await()
            for (doc in remoteSnapshot.documents) {
                if (doc.id !in localKeys) doc.reference.delete().await()
            }
        } catch (e: Exception) {
            Log.e(TAG, "prune remote listesFilms failed", e)
            throw e
        }
    }

    /** pull() puis push() ; en cas d'erreur réseau, log et retourne un SyncResult sans crasher. */
    suspend fun sync(): SyncResult {
        return try {
            pull()
            push()
            SyncResult.Success
        } catch (e: Exception) {
            val msg = e.message ?: "Unknown error"
            if (isNoNetwork(e)) {
                Log.w(TAG, "sync: no network", e)
                SyncResult.NoNetwork
            } else {
                Log.e(TAG, "sync error", e)
                SyncResult.Error(msg)
            }
        }
    }

    private fun isNoNetwork(e: Exception): Boolean {
        return e.toString().contains("UNAVAILABLE", ignoreCase = true) ||
            e.toString().contains("network", ignoreCase = true) ||
            e.toString().contains("Unable to resolve host", ignoreCase = true)
    }
}
