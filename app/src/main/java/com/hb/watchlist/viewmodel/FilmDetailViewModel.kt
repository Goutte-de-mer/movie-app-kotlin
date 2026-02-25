package com.hb.watchlist.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.hb.watchlist.data.FilmDetail
import com.hb.watchlist.data.db.AppDatabase
import com.hb.watchlist.data.db.entities.FilmEntity
import com.hb.watchlist.data.db.entities.ListeFilmEntity
import com.hb.watchlist.data.repository.TmdbRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * ViewModel de l'écran détail film.
 * Données TMDB via TmdbRepository ; statut et listes depuis Room.
 */
class FilmDetailViewModel(
    application: Application,
    private val remoteId: Int
) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val filmDao = db.filmDao()
    private val listeDao = db.listeDao()
    private val listeFilmDao = db.listeFilmDao()
    private val auth = FirebaseAuth.getInstance()

    private val userId: String?
        get() = auth.currentUser?.uid

    private val _uiState = MutableStateFlow<FilmDetail?>(null)
    val uiState: StateFlow<FilmDetail?> = _uiState.asStateFlow()

    private val _localFilmId = MutableStateFlow<Int?>(null)
    val localFilmId: StateFlow<Int?> = _localFilmId.asStateFlow()

    val listes = userId?.let { listeDao.getListesByUser(it) }
        ?: kotlinx.coroutines.flow.flowOf(emptyList<com.hb.watchlist.data.db.entities.ListeEntity>())

    private val _listesContenant = MutableStateFlow<List<Int>>(emptyList())
    val listesContenant: StateFlow<List<Int>> = _listesContenant.asStateFlow()
    private val _addToListSheetOpen = MutableStateFlow(false)
    val addToListSheetOpen: StateFlow<Boolean> = _addToListSheetOpen.asStateFlow()

    init {
        loadDetail()
        observeLocalFilmAndListes()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            TmdbRepository.getMovieDetail(remoteId).fold(
                onSuccess = { detail -> _uiState.value = detail },
                onFailure = { _uiState.value = null }
            )
        }
    }

    private fun observeLocalFilmAndListes() {
        val uid = userId ?: return
        viewModelScope.launch {
            combine(
                filmDao.getFilmsByUser(uid).map { list -> list.find { it.remoteId == remoteId } },
                listeDao.getListesByUser(uid)
            ) { filmEntity, listes ->
                Pair(filmEntity, listes)
            }.collect { (filmEntity, listes) ->
                val localId = filmEntity?.id
                _localFilmId.value = localId
                val detail = _uiState.value
                if (detail != null) {
                    _uiState.value = detail.copy(
                        statut = filmEntity?.statut ?: detail.statut,
                        nbListes = if (localId != null) countListesContenant(localId, listes) else 0
                    )
                }
                if (localId != null) {
                    refreshListesContenant(localId, listes)
                } else {
                    _listesContenant.value = emptyList()
                }
            }
        }
    }

    private suspend fun countListesContenant(
        filmId: Int,
        listes: List<com.hb.watchlist.data.db.entities.ListeEntity>
    ): Int {
        var count = 0
        for (liste in listes) {
            if (listeFilmDao.isFilmInListe(liste.id, filmId)) count++
        }
        return count
    }

    private suspend fun refreshListesContenant(
        filmId: Int,
        listes: List<com.hb.watchlist.data.db.entities.ListeEntity>
    ) {
        val ids = listes.filter { liste -> listeFilmDao.isFilmInListe(liste.id, filmId) }.map { it.id }
        _listesContenant.value = ids
    }

    fun updateStatut(statut: String) {
        val uid = userId ?: return
        viewModelScope.launch {
            var filmId = _localFilmId.value
            if (filmId == null) {
                filmId = ensureFilmInDb(uid, statut)
                _localFilmId.value = filmId
            } else {
                val now = System.currentTimeMillis()
                filmDao.updateStatutAndSync(filmId, statut, now, "PENDING_UPLOAD")
            }
            _uiState.value = _uiState.value?.copy(statut = statut)
        }
    }

    fun toggleListeFilm(listeId: Int, filmId: Int) {
        viewModelScope.launch {
            val isIn = listeFilmDao.isFilmInListe(listeId, filmId)
            if (isIn) {
                listeFilmDao.removeFilmFromListe(listeId, filmId)
                _listesContenant.value -= listeId
            } else {
                listeFilmDao.addFilmToListe(ListeFilmEntity(listeId, filmId, System.currentTimeMillis()))
                _listesContenant.value += listeId
            }
            _uiState.value = _uiState.value?.copy(nbListes = _listesContenant.value.size)
        }
    }

    fun creerListeEtAjouter(nom: String, description: String, filmId: Int) {
        val uid = userId ?: return
        val trimmedNom = nom.trim()
        if (trimmedNom.isBlank()) return
        viewModelScope.launch {
            val liste = com.hb.watchlist.data.db.entities.ListeEntity(
                userId = uid,
                nom = trimmedNom,
                description = description.trim(),
                dateCreation = System.currentTimeMillis(),
                dateModification = System.currentTimeMillis(),
                syncStatus = "PENDING_UPLOAD"
            )
            val newListeId = listeDao.insertListe(liste).toInt()
            listeFilmDao.addFilmToListe(ListeFilmEntity(newListeId, filmId, System.currentTimeMillis()))
            _listesContenant.value += newListeId
            _uiState.value = _uiState.value?.copy(nbListes = _listesContenant.value.size)
        }
    }

    fun requestAddToListSheet() {
        val uid = userId ?: return
        viewModelScope.launch {
            val id = ensureFilmInDb(uid, _uiState.value?.statut ?: "A_VOIR")
            _localFilmId.value = id
            _addToListSheetOpen.value = true
        }
    }

    fun onAddToListSheetDismissed() {
        _addToListSheetOpen.value = false
    }

    private suspend fun ensureFilmInDb(uid: String, statut: String): Int {
        val list = filmDao.getFilmsByUser(uid).first()
        val existing = list.find { it.remoteId == remoteId }
        if (existing != null) return existing.id
        var detail = _uiState.value
        if (detail == null) {
            TmdbRepository.getMovieDetail(remoteId).fold(
                onSuccess = { d ->
                    detail = d
                    _uiState.value = d
                },
                onFailure = { error("Aucun détail pour remoteId $remoteId") }
            )
        }
        detail = _uiState.value ?: error("Aucun détail pour remoteId $remoteId")
        val entity = FilmEntity(
            remoteId = remoteId,
            userId = uid,
            titre = detail.titre,
            posterUrl = detail.posterUrl,
            synopsis = detail.synopsis,
            genres = detail.genres.joinToString(","),
            dateSortie = detail.dateSortie,
            duree = detail.duree,
            statut = statut,
            dateAjout = System.currentTimeMillis(),
            dateModification = System.currentTimeMillis(),
            syncStatus = "PENDING_UPLOAD"
        )
        return filmDao.insertFilm(entity).toInt()
    }
}
