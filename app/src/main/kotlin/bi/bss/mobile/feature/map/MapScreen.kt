package bi.bss.mobile.feature.map

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import bi.bss.mobile.R
import bi.bss.mobile.core.designsystem.BssPicker
import bi.bss.mobile.core.designsystem.BssSecondaryButton
import bi.bss.mobile.core.designsystem.BssUiState
import bi.bss.mobile.core.common.UiState
import bi.bss.mobile.feature.map.tile.MapProjection
import bi.bss.mobile.feature.map.tile.MapTileProvider
import bi.bss.mobile.feature.map.tile.OpenStreetMapTileProvider
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private const val DEFAULT_LON = 29.9
private const val DEFAULT_LAT = -3.4

private fun lonToNorm(lon: Double): Double = (lon + 180.0) / 360.0
private fun latToNorm(lat: Double): Double {
    val clamped = max(-85.0511, min(85.0511, lat))
    val rad = Math.toRadians(clamped)
    return 0.5 - Math.log((1.0 + Math.sin(rad)) / (1.0 - Math.sin(rad))) / (4.0 * Math.PI)
}

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = hiltViewModel(),
    tileProvider: MapTileProvider = remember { OpenStreetMapTileProvider() }
) {
    val state by viewModel.state.collectAsState()
    var zoom by remember { mutableIntStateOf(10) }
    var center by remember { mutableStateOf(Offset(lonToNorm(DEFAULT_LON).toFloat(), latToNorm(DEFAULT_LAT).toFloat())) }
    var viewport by remember { mutableStateOf(IntSize.Zero) }
    val tiles = remember { mutableStateMapOf<String, android.graphics.Bitmap>() }
    val density = LocalDensity.current
    val labelTextSize = with(density) { 11.dp.toPx() }

    LaunchedEffect(zoom, center, viewport) {
        if (viewport.width == 0 || viewport.height == 0) return@LaunchedEffect
        val worldPx = tileProvider.tileSize * (1 shl zoom).toDouble()
        val originX = viewport.width / 2.0 - center.x * worldPx
        val originY = viewport.height / 2.0 - center.y * worldPx
        val count = 1 shl zoom
        val x0 = max(0, floor(-originX / tileProvider.tileSize).toInt())
        val x1 = min(count - 1, ceil((viewport.width - originX) / tileProvider.tileSize).toInt())
        val y0 = max(0, floor(-originY / tileProvider.tileSize).toInt())
        val y1 = min(count - 1, ceil((viewport.height - originY) / tileProvider.tileSize).toInt())
        val jobs = (x0..x1).flatMap { x -> (y0..y1).map { y -> zoom to Pair(x, y) } }
            .filter { (z, xy) -> !tiles.containsKey("$z/${xy.first}/${xy.second}") }
            .map { (z, xy) ->
                async {
                    val bitmap = tileProvider.loadTile(z, xy.first, xy.second)
                    if (bitmap != null) tiles["$z/${xy.first}/${xy.second}"] = bitmap
                }
            }
        jobs.awaitAll()
    }

    Column(modifier.fillMaxSize()) {
        Text(stringResource(R.string.landing_map), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(16.dp))
        Text(
            stringResource(R.string.map_tile_notice),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val provinces = state.provinces.map { it.id to it.name }
            BssPicker(stringResource(R.string.field_province), provinces, state.selectedProvinceId) { viewModel.selectProvince(it) }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val communes = state.communes.map { it.id to it.name }
            BssPicker(stringResource(R.string.field_commune), communes, state.selectedCommuneId) { viewModel.selectCommune(it) }
        }
        Box(
            Modifier.fillMaxWidth().weight(1f).padding(16.dp)
                .background(Color(0xFFE8EEF2))
                .onSizeChanged { viewport = it }
                .pointerInput(zoom) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val worldPx = tileProvider.tileSize * (1 shl zoom).toDouble()
                        center = Offset(
                            (center.x - dragAmount.x / worldPx).toFloat().coerceIn(0f, 1f),
                            (center.y - dragAmount.y / worldPx).toFloat().coerceIn(0f, 1f)
                        )
                    }
                }
        ) {
            val places = (state.places as? UiState.Success)?.data.orEmpty()
            val markers = places.filter { it.latitude != null && it.longitude != null }
            Canvas(Modifier.fillMaxSize()) {
                val worldPx = tileProvider.tileSize * (1 shl zoom).toDouble()
                val originX = size.width / 2.0 - center.x * worldPx
                val originY = size.height / 2.0 - center.y * worldPx
                val count = 1 shl zoom
                val x0 = max(0, floor(-originX / tileProvider.tileSize).toInt())
                val x1 = min(count - 1, ceil((size.width - originX) / tileProvider.tileSize).toInt())
                val y0 = max(0, floor(-originY / tileProvider.tileSize).toInt())
                val y1 = min(count - 1, ceil((size.height - originY) / tileProvider.tileSize).toInt())
                for (x in x0..x1) {
                    for (y in y0..y1) {
                        val bitmap = tiles["$zoom/$x/$y"] ?: continue
                        drawIntoCanvas { canvas ->
                            canvas.nativeCanvas.drawBitmap(
                                bitmap,
                                (originX + x * tileProvider.tileSize).toFloat(),
                                (originY + y * tileProvider.tileSize).toFloat(),
                                null
                            )
                        }
                    }
                }
                val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.DKGRAY
                    textSize = labelTextSize
                }
                markers.forEach { place ->
                    val px = (originX + lonToNorm(place.longitude!!) * worldPx).toFloat()
                    val py = (originY + latToNorm(place.latitude!!) * worldPx).toFloat()
                    drawCircle(
                        color = if (state.selectedPlace?.id == place.id) Color(0xFFD32F2F) else Color(0xFF1976D2),
                        radius = 10.dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(color = Color.White, radius = 4.dp.toPx(), center = Offset(px, py))
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText(place.name, px + 12.dp.toPx(), py + 4.dp.toPx(), labelPaint)
                    }
                }
            }
            Row(Modifier.align(Alignment.TopEnd).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { zoom = min(tileProvider.maxZoom, zoom + 1) }) { Text("+") }
                TextButton(onClick = { zoom = max(2, zoom - 1) }) { Text("−") }
            }
        }
        state.selectedPlace?.let { place ->
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(place.name, style = MaterialTheme.typography.titleSmall)
                    place.address?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                    TextButton(onClick = { viewModel.selectPlace(null) }) { Text(stringResource(R.string.action_close)) }
                }
            }
        }
        BssUiState(state = state.places, onRetry = { viewModel.loadPlaces() }, modifier = Modifier.padding(16.dp)) { places ->
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(places, key = { it.id }) { place ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            TextButton(onClick = {
                                viewModel.selectPlace(place)
                                place.latitude?.let { lat -> place.longitude?.let { lon ->
                                    center = Offset(lonToNorm(lon).toFloat(), latToNorm(lat).toFloat())
                                } }
                            }) {
                                Text(place.name)
                            }
                            place.address?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                }
            }
        }
        BssSecondaryButton(
            text = stringResource(R.string.action_retry),
            onClick = { viewModel.loadPlaces() },
            modifier = Modifier.padding(16.dp)
        )
    }
}
