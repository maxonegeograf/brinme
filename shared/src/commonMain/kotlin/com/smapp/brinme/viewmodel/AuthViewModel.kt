package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Invitation
import com.smapp.brinme.data.Profile
import com.smapp.brinme.data.User
import com.smapp.brinme.model.AuthModel
import com.smapp.brinme.model.InviteModel
import com.smapp.brinme.model.UserModel
import com.smapp.brinme.utils.ToastMessage
import com.smapp.brinme.utils.handleException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authModel: AuthModel,
    private val userModel: UserModel,
    private val inviteModel: InviteModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun login(email: String, password: String) {
        if (!validateLogin(email, password)) return

        coroutineScope.launch {
            _authState.value = AuthState.Loading
            val result = authModel.login(email, password)
            _authState.value = result.fold(
                onSuccess = { user ->
                    userModel.saveUser(user)
                    AuthState.LoggedIn(user) },
                onFailure = { AuthState.Error(handleException(it)) }
            )
        }
    }

    private fun validateLogin(
        email: String,
        password: String
    ): Boolean {
        if (email.isEmpty() || password.isEmpty()) {
            _authState.value = AuthState.Error(ToastMessage.FILL_ALL_FIELDS)
            return false
        }

        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        if (!emailRegex.matches(email)) {
            _authState.value = AuthState.Error(ToastMessage.INVALID_EMAIL)
            return false
        }

        return true
    }

    fun register(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        confirmPassword: String,
        termsAccepted: Boolean,
        scores: List<Int> = emptyList(),
        statistics: List<Int> = listOf(0, 0, 0)
    ) {
        if (!validateRegistration(firstName, lastName, email, password, confirmPassword, termsAccepted)) return

        coroutineScope.launch {
            _authState.value = AuthState.Loading

            val user = User(
                firstName = firstName,
                lastName = lastName,
                email = email,
                scores = scores,
                statistics = statistics,
                profile = Profile()
            )

            val result = authModel.register(email, password, user)
            _authState.value = result.fold(
                onSuccess = { AuthState.Registered },
                onFailure = { AuthState.Error(handleException(it)) }
            )
        }
    }

    private fun validateRegistration(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        confirmPassword: String,
        termsAccepted: Boolean
    ) : Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        if (!emailRegex.matches(email)) {
            _authState.value = AuthState.Error(ToastMessage.INVALID_EMAIL)
            return false
        } else if (password != confirmPassword) {
            _authState.value = AuthState.Error(ToastMessage.PASSWORDS_DONT_MATCH)
            return false
        } else if (arrayOf(firstName, lastName, email, password, confirmPassword).any(String::isBlank)) {
            _authState.value = AuthState.Error(ToastMessage.FILL_ALL_FIELDS)
            return false
        } else if (password.length < 8) {
            _authState.value = AuthState.Error(ToastMessage.PASSWORD_TOO_SHORT)
            return false
        } else if (!password.contains(Regex("[A-Za-z]"))) {
            _authState.value = AuthState.Error(ToastMessage.PASSWORD_NEEDS_LETTER)
            return false
        } else if (!password.contains(Regex("[0-9]"))) {
            _authState.value = AuthState.Error(ToastMessage.PASSWORD_NEEDS_DIGIT)
            return false
        } else if (!termsAccepted) {
            _authState.value = AuthState.Error(ToastMessage.ACCEPT_TERMS)
            return false
        }

        return true
    }

    fun checkInvite(email: String) {
        coroutineScope.launch {
            val inviteResult = inviteModel.getInvitation(email.trim().lowercase())

            _authState.value = inviteResult.fold(
                onSuccess = { existingInvitation ->
                    if (existingInvitation != null) {
                        AuthState.Invited(existingInvitation)
                    } else {
                        AuthState.NotInvited
                    }
                },
                onFailure = { AuthState.Error(handleException(it)) }
            )
        }
    }

    fun deleteInvite(email: String) {
        coroutineScope.launch {
            inviteModel.deleteInvitation(email.trim().lowercase())
        }
    }

    fun sendPasswordReset(email: String) {
        if (!validateReset(email)) return

        coroutineScope.launch {
            _authState.value = AuthState.Loading
            val result = authModel.resetPassword(email)
            _authState.value = result.fold(
                onSuccess = { AuthState.PasswordResetSent },
                onFailure = { AuthState.Error(handleException(it)) }
            )
        }
    }

    private fun validateReset(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        if (email.isBlank() || !emailRegex.matches(email)) {
            _authState.value = AuthState.Error(ToastMessage.INVALID_EMAIL)
            return false
        } else return true
    }

    fun setAuthStateNotInvited() {
        _authState.value = AuthState.NotInvited
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }

    fun isLoggedIn(): Boolean {
        return authModel.isLoggedIn()
    }

    fun logout() {
        authModel.logout()
        userModel.clearUser()
        resetAuthState()
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class LoggedIn(val user: User) : AuthState()
    data class Invited(val invitation: Invitation) : AuthState()
    object NotInvited : AuthState()
    object Registered : AuthState()
    object PasswordResetSent : AuthState()
    data class Error(val message: String) : AuthState()
}
