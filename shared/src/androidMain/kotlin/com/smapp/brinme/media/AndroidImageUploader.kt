package com.smapp.brinme.media

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import com.google.firebase.Firebase
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import java.lang.Math.min

class AndroidImageUploader : ImageUploader {
    override fun compressImage(bytes: ByteArray, maxSizePx: Int, quality: Int): ByteArray {
        val source = ImageDecoder.createSource(bytes)
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.setTargetSampleSize(1)
            decoder.isMutableRequired = true
        }

        val size = min(bitmap.width, bitmap.height)
        val xOffset = (bitmap.width - size) / 2
        val yOffset = (bitmap.height - size) / 2
        val squared = Bitmap.createBitmap(bitmap, xOffset, yOffset, size, size)
        val scaled = if (size != maxSizePx) {
            Bitmap.createScaledBitmap(squared, maxSizePx, maxSizePx, true)
        } else {
            squared
        }

        val stream = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        return stream.toByteArray()
    }

    override suspend fun uploadProfileImage(userId: String, data: ByteArray): String {
        val ref = Firebase.storage.reference.child("$userId/image.jpg")
        val meta = storageMetadata {
            this.contentType = "image/jpeg"
            cacheControl = "public,max-age=604800"
        }
        ref.putBytes(data, meta).await()
        return ref.downloadUrl.await().toString()
    }

    override fun compressDocument(bytes: ByteArray, quality: Int): ByteArray {
        val source = ImageDecoder.createSource(bytes)
        val bitmap = ImageDecoder.decodeBitmap(source)
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        return stream.toByteArray()
    }

    override suspend fun uploadDocumentImage(userId: String, data: ByteArray, documentName: String): String {
        val ref = Firebase.storage.reference.child("$userId/$documentName.jpg")
        val meta = storageMetadata {
            this.contentType = "image/jpeg"
            cacheControl = "no-cache, no-store, must-revalidate"
        }
        ref.putBytes(data, meta).await()
        return ref.downloadUrl.await().toString()
    }
}