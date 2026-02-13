package com.yourname.movieflix.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _ui = MutableStateFlow(AuthUiState(isLoggedIn = auth.currentUser != null))
    val ui: StateFlow<AuthUiState> = _ui

    fun onEmailChange(v: String) = _ui.update { it.copy(email = v, error = null) }
    fun onPasswordChange(v: String) = _ui.update { it.copy(password = v, error = null) }

    fun register() {
        val email = _ui.value.email.trim()
        val pass = _ui.value.password

        if (!email.contains("@")) {
            _ui.update { it.copy(error = "Invalid email") }
            return
        }
        if (pass.length < 6) {
            _ui.update { it.copy(error = "Password must be at least 6 characters") }
            return
        }

        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, error = null) }
            runCatching {
                auth.createUserWithEmailAndPassword(email, pass).await()
            }.onSuccess {
                _ui.update { it.copy(isLoading = false, isLoggedIn = true) }
            }.onFailure { e ->
                _ui.update { it.copy(isLoading = false, error = e.message ?: "Register failed") }
            }
        }
    }

    fun login() {
        val email = _ui.value.email.trim()
        val pass = _ui.value.password

        if (!email.contains("@")) {
            _ui.update { it.copy(error = "Invalid email") }
            return
        }
        if (pass.isBlank()) {
            _ui.update { it.copy(error = "Password is required") }
            return
        }

        viewModelScope.launch {
            _ui.update { it.copy(isLoading = true, error = null) }
            runCatching {
                auth.signInWithEmailAndPassword(email, pass).await()
            }.onSuccess {
                _ui.update { it.copy(isLoading = false, isLoggedIn = true) }
            }.onFailure { e ->
                _ui.update { it.copy(isLoading = false, error = e.message ?: "Login failed") }
            }
        }
    }

    fun logout() {
        auth.signOut()
        _ui.update { it.copy(isLoggedIn = false) }
    }
}
