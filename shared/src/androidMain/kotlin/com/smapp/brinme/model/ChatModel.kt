package com.smapp.brinme.model

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.smapp.brinme.data.Message
import com.smapp.brinme.utils.DatabaseNaming
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

actual class ChatModel {
    private val database = FirebaseFirestore.getInstance()
    private val chatCollection = database.collection(DatabaseNaming.CHATS)

    actual fun getMessages(chatId: String): Flow<Result<List<Message>>> {
        return callbackFlow {
            val messagesCollection = chatCollection
                .document(chatId)
                .collection(DatabaseNaming.MESSAGES)
                .orderBy("timestamp", Query.Direction.ASCENDING)

            val listenerRegistration = messagesCollection.addSnapshotListener { querySnapshot, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    close(error)
                    return@addSnapshotListener
                }

                if (querySnapshot == null) {
                    trySend(Result.failure(IllegalStateException("Snapshot is null")))
                    return@addSnapshotListener
                }

                val messages = runCatching {
                    querySnapshot.documents.map { doc ->
                        doc.toObject(Message::class.java)
                            ?: throw IllegalStateException("Message document is invalid.")
                    }
                }

                trySend(messages)
            }

            awaitClose {
                listenerRegistration.remove()
            }
        }
    }

    actual suspend fun sendMessage(chatId: String, message: Message): Result<Unit> {
        return runCatching {
            chatCollection
                .document(chatId)
                .collection(DatabaseNaming.MESSAGES)
                .add(message)
                .await()
        }
    }
}