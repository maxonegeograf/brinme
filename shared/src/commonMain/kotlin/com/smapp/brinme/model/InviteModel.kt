package com.smapp.brinme.model

import com.smapp.brinme.data.Invitation

expect class InviteModel {
    suspend fun getInvitation(email: String): Result<Invitation?>
    suspend fun saveInvitation(invitation: Invitation): Result<Unit>
    suspend fun deleteInvitation(email: String): Result<Unit>
}