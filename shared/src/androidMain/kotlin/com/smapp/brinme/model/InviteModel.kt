package com.smapp.brinme.model

import com.google.firebase.firestore.FirebaseFirestore
import com.smapp.brinme.data.Invitation
import com.smapp.brinme.utils.DatabaseNaming
import kotlinx.coroutines.tasks.await

actual class InviteModel {
    private val database = FirebaseFirestore.getInstance()
    private val invitationCollection = database.collection(DatabaseNaming.INVITATIONS)

    actual suspend fun getInvitation(email: String): Result<Invitation?> {
        return runCatching {
            val snapshot = invitationCollection.whereEqualTo("toUser", email).get().await()
            snapshot.documents.firstOrNull()?.toObject(Invitation::class.java)
        }
    }

    actual suspend fun saveInvitation(invitation: Invitation): Result<Unit> {
        return runCatching {
            invitationCollection.add(invitation).await()
        }
    }

    actual suspend fun deleteInvitation(email: String): Result<Unit> {
        return runCatching {
            val snapshot = invitationCollection.whereEqualTo("toUser", email).get().await()
            snapshot.documents.firstOrNull()?.reference?.delete()?.await()
        }
    }
}
