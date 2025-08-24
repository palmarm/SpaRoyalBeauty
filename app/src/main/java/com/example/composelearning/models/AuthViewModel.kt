package com.example.composelearning.models

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await


open class AuthViewModel (
    private val auth: FirebaseAuth,
    private val database: DatabaseReference,
    private val databaseRepository: DatabaseRepository
) : ViewModel()  {

    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    open val authState: LiveData<AuthState> = _authState


//    init {
//        _authState.value = AuthState.Idle
//
//        checkAuthState()
//    }
    fun checkCurrentUser() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            _authState.value = AuthState.Authenticated(currentUser)
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }

    /* Authentication Functions */
    open fun checkAuthState() {
        _authState.value = if (auth.currentUser != null) {
            AuthState.Authenticated(auth.currentUser)
        } else {
            AuthState.Unauthenticated
        }
    }
    open fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    fun handleAuthError(exception: Exception) {
        _authState.value = AuthState.Error(exception.message ?: "Authentication failed")
    }

    open fun signup(email: String, password: String) = viewModelScope.launch {
        try {
            _authState.value = AuthState.Loading
            auth.createUserWithEmailAndPassword(email, password).await()
            // ✅ Instead of logging them in directly:
            auth.signOut()
            _authState.value = AuthState.Unauthenticated
        } catch (e: Exception) {
            _authState.value = AuthState.Error(e.message ?: "Signup failed")
        }
    }

    open fun login(email: String, password: String): Job = viewModelScope.launch {
        try {
            _authState.value = AuthState.Loading
            val result = auth.signInWithEmailAndPassword(email, password).await()
            _authState.value = AuthState.Authenticated(result.user)
        } catch (e: Exception) {
            _authState.value = AuthState.Error(e.message ?: "Login failed")
        }
    }

    open fun signInWithGoogle(idToken: String) = viewModelScope.launch {
        try {
            _authState.value = AuthState.Loading
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            _authState.value = AuthState.Authenticated(result.user)
        } catch (e: Exception) {
            _authState.value = AuthState.Error(e.message ?: "Google sign-in failed")
        }
    }

    open fun signOut() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }


    /* State Classes */
    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Authenticated(val user: FirebaseUser?) : AuthState()
        object Unauthenticated : AuthState()
        data class Error(val message: String) : AuthState()

    }
}
