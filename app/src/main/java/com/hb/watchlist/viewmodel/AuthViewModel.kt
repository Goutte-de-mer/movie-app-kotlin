package com.hb.watchlist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * ViewModel pour l'écran d'authentification.
 * Gère formulaire, validation et appels Firebase Auth (connexion / inscription).
 */
class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    // --- État du formulaire ---
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _passwordConfirm = MutableStateFlow("")
    val passwordConfirm: StateFlow<String> = _passwordConfirm.asStateFlow()

    private val _isLoginMode = MutableStateFlow(true)
    val isLoginMode: StateFlow<Boolean> = _isLoginMode.asStateFlow()

    private val _passwordVisible = MutableStateFlow(false)
    val passwordVisible: StateFlow<Boolean> = _passwordVisible.asStateFlow()

    // --- Erreurs de validation (affichées sous les champs) ---
    private val _emailError = MutableStateFlow<String?>(null)
    val emailError: StateFlow<String?> = _emailError.asStateFlow()

    private val _passwordError = MutableStateFlow<String?>(null)
    val passwordError: StateFlow<String?> = _passwordError.asStateFlow()

    private val _passwordConfirmError = MutableStateFlow<String?>(null)
    val passwordConfirmError: StateFlow<String?> = _passwordConfirmError.asStateFlow()

    // Un seul "événement" de navigation : une fois consommé, on remet à false
    private val _navigateToHome = MutableStateFlow(false)
    val navigateToHome: StateFlow<Boolean> = _navigateToHome.asStateFlow()

    // Erreur Firebase (ex. identifiants incorrects) et état de chargement
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun updateEmail(value: String) {
        _email.value = value
        _emailError.value = null
        _authError.value = null
    }

    fun updatePassword(value: String) {
        _password.value = value
        _passwordError.value = null
        _authError.value = null
    }

    fun updatePasswordConfirm(value: String) {
        _passwordConfirm.value = value
        _passwordConfirmError.value = null
        _authError.value = null
    }

    fun toggleLoginMode() {
        _isLoginMode.value = !_isLoginMode.value
        clearErrors()
    }

    fun togglePasswordVisible() {
        _passwordVisible.value = !_passwordVisible.value
    }

    /** Appelé après avoir effectué la navigation vers Home pour éviter de renaviguer. */
    fun resetNavigateToHome() {
        _navigateToHome.value = false
    }

    private fun clearErrors() {
        _emailError.value = null
        _passwordError.value = null
        _passwordConfirmError.value = null
    }

    /** Validation email par regex (évite android.util.Patterns pour compatibilité). */
    private fun isValidEmail(email: String): Boolean {
        return EMAIL_REGEX.matches(email)
    }

    companion object {
        private val EMAIL_REGEX = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
    }

    /** Validation basique : champs non vides, format email, mots de passe identiques en inscription. */
    private fun validate(): Boolean {
        var valid = true
        val e = _email.value.trim()
        val p = _password.value
        val pc = _passwordConfirm.value

        if (e.isBlank()) {
            _emailError.value = "Email requis"
            valid = false
        } else if (!isValidEmail(e)) {
            _emailError.value = "Format email invalide"
            valid = false
        }

        if (p.isBlank()) {
            _passwordError.value = "Mot de passe requis"
            valid = false
        }

        if (!_isLoginMode.value) {
            if (pc != p) {
                _passwordConfirmError.value = "Les mots de passe ne correspondent pas"
                valid = false
            } else if (pc.isBlank()) {
                _passwordConfirmError.value = "Confirmez le mot de passe"
                valid = false
            }
        }

        return valid
    }

    /** Message d'erreur utilisateur à partir des exceptions Firebase Auth. */
    private fun authErrorMessage(e: Exception): String = when (e) {
        is FirebaseAuthInvalidCredentialsException ->
            "Email ou mot de passe incorrect."
        is FirebaseAuthUserCollisionException ->
            "Un compte existe déjà avec cet email."
        is FirebaseAuthWeakPasswordException ->
            "Mot de passe trop faible (6 caractères minimum)."
        else -> e.message ?: "Une erreur est survenue."
    }

    fun onLogin() {
        if (!validate()) return
        val e = _email.value.trim()
        val p = _password.value
        _authError.value = null
        _isLoading.value = true
        viewModelScope.launch {
            try {
                auth.signInWithEmailAndPassword(e, p).await()
                _navigateToHome.value = true
            } catch (ex: Exception) {
                _authError.value = authErrorMessage(ex)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onRegister() {
        if (!validate()) return
        val e = _email.value.trim()
        val p = _password.value
        _authError.value = null
        _isLoading.value = true
        viewModelScope.launch {
            try {
                auth.createUserWithEmailAndPassword(e, p).await()
                _navigateToHome.value = true
            } catch (ex: Exception) {
                _authError.value = authErrorMessage(ex)
            } finally {
                _isLoading.value = false
            }
        }
    }
}
