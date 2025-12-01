package com.smapp.brinme.model

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.smapp.brinme.data.User
import com.smapp.brinme.utils.DatabaseNaming
import com.smapp.brinme.utils.ErrorMessage
import kotlinx.coroutines.tasks.await

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class AuthModel {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database = FirebaseFirestore.getInstance()
    private val userCollection = database.collection(DatabaseNaming.USERS)

    actual suspend fun login(email: String, password: String): Result<User> {
        return runCatching {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: throw Exception(ErrorMessage.INVALID_CREDENTIALS)

            if (!firebaseUser.isEmailVerified) {
                auth.signOut()
                throw Exception(ErrorMessage.EMAIL_NOT_VERIFIED)
            }

            val userSnapshot = userCollection.document(firebaseUser.uid).get().await()
            userSnapshot.toObject(User::class.java) ?: throw Exception(ErrorMessage.USER_DATA_NOT_FOUND)
        }
    }

    actual suspend fun register(email: String, password: String, user: User): Result<Unit> {
        return runCatching {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: throw Exception(ErrorMessage.REGISTRATION_FAILED)
            val userId = firebaseUser.uid
            val userWithId = user.copy(userId = userId)

            userCollection.document(userId).set(userWithId).await()
            firebaseUser.sendEmailVerification().await()
        }
    }

    actual suspend fun resetPassword(email: String): Result<Unit> {
        return runCatching {
            auth.sendPasswordResetEmail(email).await()
        }
    }

    actual fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    actual fun getUserId(): String {
        return auth.currentUser?.uid ?: ""
    }

    actual fun logout() {
        auth.signOut()
    }
}