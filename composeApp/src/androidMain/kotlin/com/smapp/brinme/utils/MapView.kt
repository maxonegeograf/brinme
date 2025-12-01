package com.smapp.brinme.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.smapp.brinme.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

suspend fun getStaticMap(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Bitmap? = withContext(Dispatchers.IO) {
    try {
        val geoBox = calculateBoundingBox(lat1, lon1, lat2, lon2)
        val zoom = calculateZoom(geoBox.minLat, geoBox.minLon, geoBox.maxLat, geoBox.maxLon)

        val url = "https://api.tomtom.com/map/1/staticimage" +
                "?key=${BuildConfig.TOMTOM_API_KEY}" +
                "&bbox=${geoBox.minLon},${geoBox.minLat},${geoBox.maxLon},${geoBox.maxLat}" +
                "&zoom=$zoom" +
                "&format=png" +
                "&layer=basic&style=night&view=Unified"

        val connection = URL(url).openConnection() as HttpsURLConnection
        connection.requestMethod = "GET"

        val bitmap = BitmapFactory.decodeStream(connection.inputStream)
        connection.disconnect()

        return@withContext bitmap?.let { drawLineOnBitmap(it, lat1, lon1, lat2, lon2, geoBox) }
    } catch (e: Exception) {
        return@withContext null
    }
}

fun drawLineOnBitmap(
    bitmap: Bitmap,
    lat1: Double, lon1: Double,
    lat2: Double, lon2: Double,
    geoBox: GeoBox
): Bitmap {
    val mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(mutableBitmap)
    val paint = Paint().apply {
        color = Color.parseColor("#2196F3")
        strokeWidth = 7f
        style = Paint.Style.STROKE
        isAntiAlias = true
    }

    fun geoToPixel(lat: Double, lon: Double): Pair<Float, Float> {
        val x = ((lon - geoBox.minLon) / (geoBox.maxLon - geoBox.minLon) * bitmap.width).toFloat()
        val y = ((geoBox.maxLat - lat) / (geoBox.maxLat - geoBox.minLat) * bitmap.height).toFloat()
        return x to y
    }

    val (x1, y1) = geoToPixel(lat1, lon1)
    val (x2, y2) = geoToPixel(lat2, lon2)

    val midX = (x1 + x2) / 2
    val midY = (y1 + y2) / 2
    val dx = x2 - x1
    val dy = y2 - y1
    val controlX = midX - dy * 0.2f
    val controlY = midY + dx * 0.2f

    val path = android.graphics.Path().apply {
        moveTo(x1, y1)
        quadTo(controlX, controlY, x2, y2)
    }
    canvas.drawPath(path, paint)

    return mutableBitmap
}

fun calculateBoundingBox(lat1: Double, lon1: Double, lat2: Double, lon2: Double): GeoBox {
    val targetAspect = 1.0 / 0.6
    val padding = 0.15

    var minLat = min(lat1, lat2)
    var maxLat = max(lat1, lat2)
    var minLon = min(lon1, lon2)
    var maxLon = max(lon1, lon2)

    minLat -= (maxLat - minLat) * 2 * padding
    maxLat += (maxLat - minLat) * padding
    minLon -= (maxLon - minLon) * padding
    maxLon += (maxLon - minLon) * padding

    val avgLat = (minLat + maxLat) / 2.0
    val latDistance = maxLat - minLat
    val lonDistance = (maxLon - minLon) * cos(Math.toRadians(avgLat))
    val currentAspect = lonDistance / latDistance

    if (currentAspect < targetAspect) {
        val desiredLonDistance = latDistance * targetAspect
        val deltaLon = (desiredLonDistance - lonDistance) / 2
        val deltaLonDegrees = deltaLon / cos(Math.toRadians(avgLat))
        minLon -= deltaLonDegrees
        maxLon += deltaLonDegrees
    } else {
        val desiredLatDistance = lonDistance / targetAspect
        val deltaLat = (desiredLatDistance - latDistance) / 2
        minLat -= deltaLat
        maxLat += deltaLat
    }

    return GeoBox(minLat, minLon, maxLat, maxLon)
}

fun calculateZoom(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
    val R = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    val distance = R * c

    return when {
        distance < 50 -> 10
        distance < 150 -> 9
        distance < 300 -> 8
        distance < 600 -> 7
        distance < 1200 -> 6
        else -> 5
    }
}

data class GeoBox(
    val minLat: Double,
    val minLon: Double,
    val maxLat: Double,
    val maxLon: Double
)