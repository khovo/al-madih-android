package com.lastwave.app.almadih

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lastwave.app.ui.player.LocalMiniPlayerScrollClearance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** A PdfRenderer serves one page at a time, and must not be closed while it does. */
private class Pages(file: File) {
    private val renderer = PdfRenderer(ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY))
    private var closed = false
    val count = renderer.pageCount

    @Synchronized
    fun render(index: Int, width: Int): Bitmap? {
        if (closed) return null
        return renderer.openPage(index).use { page ->
            val height = (width.toLong() * page.height / page.width).toInt().coerceIn(1, 6000)
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
                it.eraseColor(android.graphics.Color.WHITE)
                page.render(it, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            }
        }
    }

    @Synchronized
    fun close() {
        if (!closed) renderer.close()
        closed = true
    }
}

@Composable
fun BookReader(title: String, file: File, startPage: Int, onPage: (Int) -> Unit, onClose: () -> Unit) {
    val pages = remember(file) { runCatching { Pages(file) }.getOrNull() }
    DisposableEffect(pages) { onDispose { pages?.close() } }
    var zoom by rememberSaveable { mutableIntStateOf(1) }
    val list = rememberLazyListState(startPage.coerceIn(0, ((pages?.count ?: 1) - 1).coerceAtLeast(0)))
    LaunchedEffect(list) { snapshotFlow { list.firstVisibleItemIndex }.collect(onPage) }
    BackHandler(onBack = onClose)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.statusBarsPadding()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onClose) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("ተመለስ", "Back")) }
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                if (pages != null) {
                    Text("${list.firstVisibleItemIndex + 1}/${pages.count}")
                    IconButton(onClick = { zoom = if (zoom == 1) 2 else 1 }) {
                        Icon(if (zoom == 1) Icons.Rounded.ZoomIn else Icons.Rounded.ZoomOut, tr("አጉላ", "Zoom"))
                    }
                }
            }
            if (pages == null) {
                Text(tr("PDF ውን መክፈት አልተቻለም። ሰርዘው እንደገና ያውርዱት።", "Could not open the book. Delete it and download it again."), Modifier.padding(24.dp))
                return@Column
            }
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val screen = maxWidth
                val pixels = with(LocalDensity.current) { (screen * zoom).roundToPx() }.coerceAtMost(2400)
                LazyColumn(
                    state = list,
                    modifier = Modifier.horizontalScroll(rememberScrollState()).width(screen * zoom),
                    contentPadding = PaddingValues(bottom = LocalMiniPlayerScrollClearance.current + 16.dp),
                ) {
                    items(pages.count) { index ->
                        val bitmap by produceState<Bitmap?>(null, pages, index, pixels) {
                            value = withContext(Dispatchers.IO) { runCatching { pages.render(index, pixels) }.getOrNull() }
                        }
                        val image = bitmap
                        val shape = Modifier
                            .width(screen * zoom)
                            .padding(bottom = 4.dp)
                            .aspectRatio(if (image != null) image.width.toFloat() / image.height else 0.7f)
                            .background(Color.White)
                        if (image != null) {
                            Image(image.asImageBitmap(), tr("ገጽ", "Page") + " ${index + 1}", shape, contentScale = ContentScale.FillWidth)
                        } else {
                            androidx.compose.foundation.layout.Box(shape)
                        }
                    }
                }
            }
        }
    }
}
