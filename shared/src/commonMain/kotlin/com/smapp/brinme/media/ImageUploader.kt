package com.smapp.brinme.media

interface ImageUploader {
    fun compressImage(bytes: ByteArray, maxSizePx: Int, quality: Int): ByteArray
    suspend fun uploadProfileImage(userId: String, data: ByteArray): String
    fun compressDocument(bytes: ByteArray, quality: Int): ByteArray
    suspend fun uploadDocumentImage(userId: String, data: ByteArray, documentName: String): String
}