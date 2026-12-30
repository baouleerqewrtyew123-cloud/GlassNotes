package com.glassnotes.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Круглая аватарка: картинка из файла, либо буква имени, либо значок. */
@Composable
fun Avatar(path: String?, name: String, size: Dp, modifier: Modifier = Modifier) {
    val f = remember(path) { path?.let { File(it) }?.takeIf { it.exists() } }
    Box(
        modifier.size(size).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        contentAlignment = Alignment.Center
    ) {
        if (f != null) {
            AsyncImage(f, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else if (name.isNotBlank()) {
            Text(name.trim().first().uppercase(), fontSize = (size.value * 0.42f).sp, color = Color.White)
        } else {
            Icon(Icons.Outlined.Person, null, tint = Color.White, modifier = Modifier.size(size * 0.55f))
        }
    }
}

private fun decodeSampled(ctx: Context, uri: Uri, maxSide: Int): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / sample > maxSide || bounds.outHeight / sample > maxSide) sample *= 2
    val bmp = ctx.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
    }
    // учёт поворота из EXIF
    val deg = try {
        ctx.contentResolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
    } catch (e: Exception) {
        0f
    }
    if (bmp != null && deg != 0f) {
        Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(deg) }, true)
    } else bmp
} catch (e: Exception) {
    null
}

/**
 * Полноэкранное кадрирование аватарки: двигайте и масштабируйте фото щипком,
 * внутри круга — то, что попадёт в аватарку.
 */
@Composable
fun AvatarCropper(uri: Uri, outFile: () -> File, onDone: (String) -> Unit, onCancel: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    var box by remember { mutableStateOf(IntSize.Zero) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var saving by remember { mutableStateOf(false) }
    BackHandler { onCancel() }
    LaunchedEffect(uri) {
        val b = withContext(Dispatchers.IO) { decodeSampled(ctx, uri, 2048) }
        if (b == null) onCancel() else bmp = b
    }

    Box(Modifier.fillMaxSize().background(Color.Black).onSizeChanged { box = it }) {
        val b = bmp
        if (b == null || box == IntSize.Zero) {
            CircularProgressIndicator(Modifier.align(Alignment.Center), color = Color.White)
        } else {
            val d = min(box.width, box.height) * 0.82f
            val base = d / min(b.width, b.height)
            fun clamp(o: Offset, z: Float): Offset {
                val s = base * z
                val mx = max(0f, (b.width * s - d) / 2f)
                val my = max(0f, (b.height * s - d) / 2f)
                return Offset(o.x.coerceIn(-mx, mx), o.y.coerceIn(-my, my))
            }
            Canvas(
                Modifier.fillMaxSize().pointerInput(b, box) {
                    detectTransformGestures { _, pan, g, _ ->
                        val nz = (zoom * g).coerceIn(1f, 6f)
                        zoom = nz
                        offset = clamp(offset + pan, nz)
                    }
                }
            ) {
                val s = base * zoom
                val w = b.width * s
                val h = b.height * s
                drawImage(
                    b.asImageBitmap(),
                    dstOffset = IntOffset((size.width / 2f + offset.x - w / 2f).roundToInt(), (size.height / 2f + offset.y - h / 2f).roundToInt()),
                    dstSize = IntSize(w.roundToInt(), h.roundToInt())
                )
                val hole = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(0f, 0f, size.width, size.height))
                    addOval(Rect(center, d / 2f))
                }
                drawPath(hole, Color.Black.copy(alpha = 0.65f))
                drawCircle(Color.White.copy(alpha = 0.9f), radius = d / 2f, style = Stroke(2.dp.toPx()))
            }
            Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp).align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onCancel) { Text("Отмена", color = Color.White) }
                TextButton({
                    if (saving) return@TextButton
                    saving = true
                    val s = base * zoom
                    val off = offset
                    scope.launch {
                        val path = withContext(Dispatchers.Default) {
                            val out = 512
                            val k = out / d
                            val bm = Bitmap.createBitmap(out, out, Bitmap.Config.ARGB_8888)
                            val m = Matrix()
                            m.postTranslate(-b.width / 2f, -b.height / 2f)
                            m.postScale(s * k, s * k)
                            m.postTranslate(out / 2f + off.x * k, out / 2f + off.y * k)
                            android.graphics.Canvas(bm).drawBitmap(b, m, Paint(Paint.FILTER_BITMAP_FLAG))
                            val f = outFile()
                            f.outputStream().use { bm.compress(Bitmap.CompressFormat.JPEG, 92, it) }
                            f.absolutePath
                        }
                        onDone(path)
                    }
                }) { Text("Готово", color = Color.White) }
            }
            Text(
                "Двигайте и масштабируйте фото",
                Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(24.dp),
                color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp
            )
        }
    }
}
