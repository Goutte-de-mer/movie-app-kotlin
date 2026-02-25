package com.hb.watchlist.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hb.watchlist.data.db.AppDatabase
import com.hb.watchlist.data.repository.SyncRepository
import com.hb.watchlist.data.repository.SyncResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel pour la synchronisation au démarrage.
 * Expose syncState et sync() déclenchée depuis MainActivity.
 */
class SyncViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = FirebaseAuth.getInstance()
    private val db = AppDatabase.getInstance(application)
    private val firestore = FirebaseFirestore.getInstance()

    private val _syncState = MutableStateFlow<SyncResult?>(null)
    val syncState: StateFlow<SyncResult?> = _syncState.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    fun sync() {
        val userId = auth.currentUser?.uid ?: run {
            _syncState.value = SyncResult.Error("Non connecté")
            return
        }
        viewModelScope.launch {
            _isSyncing.value = true
            _syncState.value = null
            val repo = SyncRepository(
                filmDao = db.filmDao(),
                listeDao = db.listeDao(),
                listeFilmDao = db.listeFilmDao(),
                firestore = firestore,
                userId = userId
            )
            _syncState.value = repo.sync()
            _isSyncing.value = false
        }
    }
}
