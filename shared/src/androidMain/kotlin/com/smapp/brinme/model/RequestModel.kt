package com.smapp.brinme.model

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.smapp.brinme.data.Request
import com.smapp.brinme.utils.DatabaseNaming
import kotlinx.coroutines.tasks.await
import java.util.Collections.emptyList

actual class RequestModel {
    private val database = FirebaseFirestore.getInstance()
    private val requestCollection = database.collection(DatabaseNaming.REQUESTS)

    actual suspend fun postRequest(request: Request): Result<String> {
        return runCatching {
            val requestRef = requestCollection.document()
            val requestId = requestRef.id
            val requestWithId = request.copy(requestId = requestId)

            requestRef.set(requestWithId).await()
            requestId
        }
    }

    actual suspend fun getRequest(id: String): Result<Request> {
        return runCatching {
            val snapshot = requestCollection.document(id).get().await()
            snapshot.toObject(Request::class.java) ?: throw Exception("Request not found")
        }
    }

    actual suspend fun getRequestsByIds(ids: List<String>): Result<List<Request>> {
        return runCatching {
            if (ids.isEmpty()) return@runCatching emptyList()

            val snapshot = requestCollection.whereIn("__name__", ids).get().await()

            snapshot.documents
                .map { it.toObject(Request::class.java) }
                .filterNotNull()
        }
    }

    actual suspend fun deleteRequest(id: String): Result<String> {
        return runCatching {
            Log.i("RequestModel", "Request deleted successfully")
            requestCollection.document(id).delete().await()
            id
        }
    }

    actual suspend fun updateStatus(id: String, status: String): Result<Unit> {
        return runCatching {
            requestCollection.document(id).update(DatabaseNaming.REQUEST_STATUS, status).await()
        }
    }
}