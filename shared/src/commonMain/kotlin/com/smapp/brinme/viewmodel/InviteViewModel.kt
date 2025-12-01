package com.smapp.brinme.viewmodel

import com.smapp.brinme.data.Invitation
import com.smapp.brinme.model.InviteModel
import com.smapp.brinme.utils.ToastMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class InviteViewModel(
    private val inviteModel: InviteModel,
    private val coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) {
    private val _inviteState = MutableStateFlow<InviteState>(InviteState.Idle)
    val inviteState: StateFlow<InviteState> = _inviteState

    fun saveInvitation(email: String, rating: Int, index: Int) {
        if (!validateInvitation(email, rating, index)) return

        coroutineScope.launch {
            _inviteState.value = InviteState.Loading
            val inviteResult = inviteModel.getInvitation(email.trim().lowercase())

            inviteResult.fold(
                onSuccess = { existingInvitation ->
                    if (existingInvitation != null) {
                        _inviteState.value = InviteState.Error(ToastMessage.INVITE_ALREADY_EXISTS)
                        return@launch
                    }

                    val statisticsList = MutableList(3) { 0 }
                    statisticsList[index] = 1

                    val newInvitation = Invitation(
                        toUser = email.trim().lowercase(),
                        statistics = statisticsList,
                        score = rating
                    )

                    val saveResult = inviteModel.saveInvitation(newInvitation)
                    _inviteState.value = saveResult.fold(
                        onSuccess = { InviteState.Saved(ToastMessage.INFO_SAVED) },
                        onFailure = { InviteState.Error(it.message ?: ToastMessage.INVITE_FAILED) }
                    )
                },
                onFailure = {
                    _inviteState.value = InviteState.Error(ToastMessage.INVITE_FAILED)
                }
            )
        }
    }

    private fun validateInvitation(
        email: String,
        rating: Int,
        selectedIndex: Int
    ): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$".toRegex()
        if (email.isBlank() || !emailRegex.matches(email)) {
            _inviteState.value = InviteState.Error(ToastMessage.INVALID_EMAIL)
            return false
        }

        if (rating == 0) {
            _inviteState.value = InviteState.Error(ToastMessage.INVALID_RATING)
            return false
        }

        if (selectedIndex !in 0..2) {
            _inviteState.value = InviteState.Error(ToastMessage.INVALID_SELECTION)
            return false
        }

        return true
    }

    fun resetInviteState() {
        _inviteState.value = InviteState.Idle
    }
}

sealed class InviteState {
    object Idle : InviteState()
    object Loading : InviteState()
    data class Saved(val message: String) : InviteState()
    data class Error(val message: String) : InviteState()
}