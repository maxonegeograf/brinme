package com.smapp.brinme.model

import com.smapp.brinme.data.Request

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class RequestModel {
    actual suspend fun postRequest(request: Request): Result<String> {
        TODO("Not yet implemented")
    }

    actual suspend fun getRequest(id: String): Result<Request> {
        TODO("Not yet implemented")
    }

    actual suspend fun deleteRequest(request: Request): Result<Request> {
        TODO("Not yet implemented")
    }
}