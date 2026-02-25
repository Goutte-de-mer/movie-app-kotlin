package com.hb.watchlist.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.hb.watchlist.data.db.AppDatabase
import com.hb.watchlist.data.db.entities.FilmEntity
import com.hb.watchlist.data.db.entities.ListeEntity
import com.hb.watchlist.data.db.entities.ListeFilmEntity
import com.hb.watchlist.data.FilmSearchResult
import com.hb.watchlist.data.repository.TmdbRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Modèle intermédiaire pour l'écran listes : une liste avec ses films et le compte.
 */
data class ListeAvecFilms(
    val liste: ListeEntity,
    val films: List<FilmEntity>,
    val nbFilms: Int
)

/**
 * ViewModel pour ListesScreen et ListeDetailScreen.
 * Toute la logique base de données dans viewModelScope / Flow.
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class ListeViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val listeDao = db.listeDao()
    private val listeFilmDao = db.listeFilmDao()
    private val filmDao = db.filmDao()
    private val auth = FirebaseAuth.getInstance()

    private val userId: String?
        get() = auth.currentUser?.uid

    /** Toutes les listes de l'utilisateur avec films et nombre (pour miniatures + compte). */
    val listes: Flow<List<ListeAvecFilms>> = userId?.let { uid ->
        listeDao.getListesByUser(uid).flatMapLatest { listes ->
            if (listes.isEmpty()) flowOf(emptyList())
            else combine(
                listes.map { liste ->
                    listeDao.getFilmsInListe(liste.id).map { films ->
                        ListeAvecFilms(liste, films, films.size)
                    }
                }
            ) { it.toList() }
        }
    } ?: flowOf(emptyList())

    /** Films d'une liste donnée (pour ListeDetailScreen). */
    fun filmsInListe(listeId: Int): Flow<List<FilmEntity>> =
        listeDao.getFilmsInListe(listeId)

    /** RemoteIds des films déjà dans la liste (pour AddFilmToListeBottomSheet). Mis à jour en temps réel. */
    fun filmsDejaInListe(listeId: Int): Flow<List<Int>> =
        filmsInListe(listeId).map { films -> films.map { it.remoteId } }

    fun creerListe(nom: String, description: String) {
        val uid = userId ?: return
        val trimmedNom = nom.trim()
        if (trimmedNom.isBlank()) return
        viewModelScope.launch {
            listeDao.insertListe(
                ListeEntity(
                    userId = uid,
                    nom = trimmedNom,
                    description = description.trim(),
                    dateCreation = System.currentTimeMillis(),
                    dateModification = System.currentTimeMillis(),
                    syncStatus = "PENDING_UPLOAD"
                )
            )
        }
    }

    /** Supprime la liste ; marquée PENDING_DELETE puis supprimée côté serveur lors de la sync. */
    fun supprimerListe(liste: ListeEntity) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            listeDao.updateSyncStatus(liste.id, "PENDING_DELETE", now)
        }
    }

    fun renommerListe(liste: ListeEntity, nouveauNom: String, nouvelleDescription: String) {
        val nom = nouveauNom.trim()
        if (nom.isBlank()) return
        viewModelScope.launch {
            listeDao.updateListe(
                liste.copy(nom = nom, description = nouvelleDescription.trim(), dateModification = System.currentTimeMillis(), syncStatus = "PENDING_UPLOAD")
            )
        }
    }

    fun retirerFilmDeListe(listeId: Int, filmId: Int) {
        viewModelScope.launch {
            listeFilmDao.removeFilmFromListe(listeId, filmId)
        }
    }

    /**
     * Ajoute un film à une liste. Insère dans FilmEntity si pas encore en base (remoteId),
     * puis dans ListeFilmEntity. Idempotent si le film est déjà dans la liste.
     * TODO: remplacer par appel TMDB API pour les données film.
     */
    fun ajouterFilmAListe(listeId: Int, film: FilmSearchResult) {
        val uid = userId ?: return
        viewModelScope.launch {
            val userFilms = filmDao.getFilmsByUser(uid).first()
            val existing = userFilms.find { it.remoteId == film.remoteId }
            val filmId = if (existing != null) {
                existing.id
            } else {
                val newFilm = FilmEntity(
                    remoteId = film.remoteId,
                    userId = uid,
                    titre = film.titre,
                    posterUrl = film.posterUrl,
                    synopsis = "",
                    genres = "",
                    dateSortie = if (film.annee.isNotBlank()) "${film.annee}-01-01" else "",
                    duree = 0,
                    statut = "A_VOIR",
                    dateAjout = System.currentTimeMillis(),
                    dateModification = System.currentTimeMillis(),
                    syncStatus = "PENDING_UPLOAD"
                )
                filmDao.insertFilm(newFilm).toInt()
            }
            if (listeFilmDao.isFilmInListe(listeId, filmId)) return@launch
            listeFilmDao.addFilmToListe(ListeFilmEntity(listeId, filmId, System.currentTimeMillis()))
        }
    }

    // --- État recherche du BottomSheet "Ajouter des films" (TMDB) ---
    private val _addSheetQuery = MutableStateFlow("")
    val addSheetQuery: StateFlow<String> = _addSheetQuery.asStateFlow()

    private val _addSheetResults = MutableStateFlow<List<FilmSearchResult>>(emptyList())
    val addSheetResults: StateFlow<List<FilmSearchResult>> = _addSheetResults.asStateFlow()

    private val _addSheetLoading = MutableStateFlow(false)
    val addSheetLoading: StateFlow<Boolean> = _addSheetLoading.asStateFlow()

    private var addSheetSearchJob: Job? = null

    fun onAddSheetQueryChange(text: String) {
        _addSheetQuery.value = text
        if (text.isBlank()) {
            _addSheetResults.value = emptyList()
            _addSheetLoading.value = false
            addSheetSearchJob?.cancel()
            return
        }
        addSheetSearchJob?.cancel()
        _addSheetLoading.value = true
        addSheetSearchJob = viewModelScope.launch {
            delay(300)
            if (_addSheetQuery.value.isBlank()) {
                _addSheetLoading.value = false
                return@launch
            }
            TmdbRepository.searchMovies(_addSheetQuery.value.trim()).fold(
                onSuccess = { list -> _addSheetResults.value = list },
                onFailure = { _addSheetResults.value = emptyList() }
            )
            _addSheetLoading.value = false
        }
    }

    fun onAddSheetClearQuery() {
        addSheetSearchJob?.cancel()
        _addSheetQuery.value = ""
        _addSheetResults.value = emptyList()
        _addSheetLoading.value = false
    }

    /** À appeler à l'ouverture du sheet (optionnel : pas de liste par défaut, l'utilisateur tape pour chercher). */
    fun initAddSheet() {
        _addSheetResults.value = emptyList()
    }
}
