package bi.bss.mobile.feature.map.tile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min

/**
 * Fournisseur de tuiles isolé du client API BSS : aucun jeton JWT ni en-tête
 * d'authentification n'est envoyé au fournisseur de tuiles tiers.
 * Remplaçable par un SDK (MapLibre/osmdroid) sans toucher au reste de l'application.
 */
interface MapTileProvider {
    val tileSize: Int
    val maxZoom: Int
    suspend fun loadTile(zoom: Int, x: Int, y: Int): Bitmap?
}

class OpenStreetMapTileProvider : MapTileProvider {
    override val tileSize = 256
    override val maxZoom = 19

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val cache = object : android.util.LruCache<String, Bitmap>(96) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    override suspend fun loadTile(zoom: Int, x: Int, y: Int): Bitmap? {
        val z = zoom.coerceIn(0, maxZoom)
        val count = 1 shl z
        if (x < 0 || y < 0 || x >= count || y >= count) return null
        val key = "$z/$x/$y"
        cache.get(key)?.let { return it }
        return withContext(Dispatchers.IO) {
            runCatching {
                val url = "https://tile.openstreetmap.org/$z/$x/$y.png"
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "BSS-Mobile/1.0 (Burundi Smart Service)")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@withContext null
                    val bytes = response.body?.bytes() ?: return@withContext null
                    val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return@withContext null
                    cache.put(key, bitmap)
                    bitmap
                }
            }.getOrNull()
        }
    }
}

object MapProjection {
    fun lonToX(lon: Double, zoom: Int, tileSize: Int): Double {
        val scale = tileSize * (1 shl zoom).toDouble()
        return ((lon + 180.0) / 360.0) * scale
    }

    fun latToY(lat: Double, zoom: Int, tileSize: Int): Double {
        val scale = tileSize * (1 shl zoom).toDouble()
        val clamped = max(-85.0511, min(85.0511, lat))
        val rad = Math.toRadians(clamped)
        return (0.5 - Math.log((1.0 + Math.sin(rad)) / (1.0 - Math.sin(rad))) / (4.0 * Math.PI)) * scale
    }
}
