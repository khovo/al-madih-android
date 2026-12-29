package com.lastwave.app.almadih

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.lastwave.app.ui.player.LocalMiniPlayerScrollClearance

/** The whole of Al-Madih: the approved audio, the user's own lists and the books. */
@Composable
fun MenzumaHome(viewModel: MenzumaViewModel = hiltViewModel(), books: BooksViewModel = hiltViewModel()) {
    val context = LocalContext.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var account by rememberSaveable { mutableStateOf(false) }
    val update by viewModel.update.collectAsStateWithLifecycle()
    val opened by books.opened.collectAsStateWithLifecycle()
    val reading = opened as? BookResult.Read

    LaunchedEffect(opened) {
        when (val result = opened) {
            is BookResult.Telegram -> {
                Toast.makeText(context, "መጽሐፉ ትልቅ ስለሆነ በ Telegram ይከፈታል።", Toast.LENGTH_LONG).show()
                openLink(context, result.link)
                books.closed()
            }
            BookResult.Failed -> {
                Toast.makeText(context, "መጽሐፉን ማውረድ አልተቻለም።", Toast.LENGTH_SHORT).show()
                books.closed()
            }
            else -> Unit
        }
    }

    if (reading != null) {
        BookReader(
            title = reading.book.title,
            file = reading.file,
            startPage = remember(reading.book.id) { books.lastPage(reading.book.id) },
            onPage = { books.keepPage(reading.book.id, it) },
            onClose = books::closed,
        )
        return
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.statusBarsPadding()) {
            Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("አል-ማዲህ", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                IconButton(onClick = { viewModel.refresh(); books.refresh() }) { Icon(Icons.Rounded.Refresh, "አድስ") }
                IconButton(onClick = { account = true }) { Icon(Icons.Rounded.AccountCircle, "መለያ") }
            }
            PrimaryTabRow(selectedTabIndex = tab) {
                listOf("መንዙማ", "ተወዳጅ", "መጽሐፍት").forEachIndexed { index, title ->
                    Tab(selected = tab == index, onClick = { tab = index }, text = { Text(title) })
                }
            }
            when (tab) {
                0 -> AudioTab(viewModel)
                1 -> LibraryTab(viewModel)
                else -> BooksTab(books)
            }
        }
    }

    if (account) AccountDialog(viewModel, onClose = { account = false })

    update?.let { link ->
        AlertDialog(
            onDismissRequest = viewModel::dismissUpdate,
            title = { Text("አዲስ ስሪት አለ") },
            text = { Text("አዲሱን አል-ማዲህ ያውርዱ።") },
            confirmButton = { TextButton(onClick = { openLink(context, link); viewModel.dismissUpdate() }) { Text("አውርድ") } },
            dismissButton = { TextButton(onClick = viewModel::dismissUpdate) { Text("በኋላ") } },
        )
    }
}

private fun openLink(context: Context, link: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { Toast.makeText(context, "መክፈት አልተቻለም።", Toast.LENGTH_SHORT).show() }
}

@Composable
private fun AccountDialog(viewModel: MenzumaViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    val session by viewModel.session.collectAsStateWithLifecycle()
    val signingIn by viewModel.signingIn.collectAsStateWithLifecycle()
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(session?.name?.ifBlank { null } ?: "መለያ") },
        text = {
            Text(
                when {
                    session != null -> "ተወዳጆችዎ ይቀመጣሉ።"
                    signingIn -> "Telegram ላይ Start ይንኩና ወደዚህ ይመለሱ…"
                    else -> "ተወዳጆችዎ እንዳይጠፉ በ Telegram ይግቡ።"
                } + "\n\nThis app is a modified version of LastWave-Native by the LastWave authors. " +
                    "It is free software under the GNU General Public License v3, without any warranty. " +
                    "The source code is given to anyone who receives the app.",
            )
        },
        confirmButton = {
            if (session != null) {
                TextButton(onClick = viewModel::signOut) { Text("ውጣ") }
            } else {
                TextButton(onClick = { viewModel.signIn { openLink(context, it) } }) { Text("በ Telegram ግባ") }
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("ዝጋ") } },
    )
}

@Composable
private fun AudioTab(viewModel: MenzumaViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val catalog = state.catalog
    val shown = remember(catalog, query) { catalog.search(query) }

    Column {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ፈልግ") },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (catalog.tracks.isEmpty()) {
            Waiting(state.loading, state.failed, "ዝርዝሩ እየተዘጋጀ ነው። ትንሽ ቆይተው ያድሱ።")
        } else {
            TrackList(shown) { viewModel.play(shown, it) }
        }
    }
}

@Composable
private fun LibraryTab(viewModel: MenzumaViewModel) {
    val library by viewModel.library.collectAsStateWithLifecycle()
    var openId by rememberSaveable { mutableStateOf<Long?>(null) }
    val open = library.playlists.firstOrNull { it.id == openId }
    BackHandler(enabled = open != null) { openId = null }

    if (open != null) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { openId = null }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "ተመለስ") }
                Text(open.title, style = MaterialTheme.typography.titleMedium)
            }
            TrackList(open.tracks) { viewModel.play(open.tracks, it) }
        }
        return
    }
    if (library.favorites.isEmpty() && library.playlists.isEmpty()) {
        Waiting(false, false, "ገና ተወዳጅ የለም። ሲያዳምጡ የልብ ምልክቱን ይንኩ።")
        return
    }
    LazyColumn(contentPadding = bottomPadding()) {
        items(library.playlists, key = { "list-${it.id}" }) { list ->
            ListItem(
                headlineContent = { Text(list.title) },
                supportingContent = { Text("playlist · ${list.tracks.size}") },
                colors = plain(),
                modifier = Modifier.clickable { openId = list.id },
            )
        }
        itemsIndexed(library.favorites, key = { _, t -> t.videoId }) { index, track ->
            TrackRow(track) { viewModel.play(library.favorites, index) }
        }
    }
}

@Composable
private fun BooksTab(books: BooksViewModel) {
    val state by books.state.collectAsStateWithLifecycle()
    var removing by remember { mutableStateOf<Book?>(null) }
    if (state.books.isEmpty()) {
        Waiting(state.loading, state.failed, "መጽሐፍት የሉም።")
        return
    }
    LazyColumn(contentPadding = bottomPadding()) {
        items(state.books, key = { it.id }) { book ->
            val percent = state.downloading[book.id]
            ListItem(
                headlineContent = { Text(book.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                supportingContent = {
                    Text(
                        when {
                            percent != null -> "እየወረደ… $percent%"
                            book.id in state.saved -> "ስልኩ ላይ አለ"
                            else -> "PDF"
                        },
                    )
                },
                trailingContent = if (book.id in state.saved) {
                    { IconButton(onClick = { removing = book }) { Icon(Icons.Rounded.Delete, "ከስልኩ ሰርዝ") } }
                } else null,
                colors = plain(),
                modifier = Modifier.clickable { books.open(book) },
            )
        }
    }
    removing?.let { book ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text("ከስልኩ ይሰረዝ?") },
            text = { Text(book.title) },
            confirmButton = { TextButton(onClick = { books.delete(book); removing = null }) { Text("ሰርዝ") } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text("ተው") } },
        )
    }
}

@Composable
private fun TrackList(tracks: List<MenzumaTrack>, onPlay: (Int) -> Unit) {
    LazyColumn(contentPadding = bottomPadding()) {
        itemsIndexed(tracks, key = { _, track -> track.videoId }) { index, track ->
            TrackRow(track) { onPlay(index) }
        }
    }
}

@Composable
private fun TrackRow(track: MenzumaTrack, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(track.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        supportingContent = { Text(clock(track.durationSeconds)) },
        leadingContent = {
            AsyncImage(
                model = "https://i.ytimg.com/vi/${track.videoId}/mqdefault.jpg",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)),
            )
        },
        colors = plain(),
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun Waiting(loading: Boolean, failed: Boolean, empty: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        if (loading) {
            CircularProgressIndicator()
        } else {
            Text(
                if (failed) "መገናኘት አልተቻለም። ኢንተርኔትዎን አይተው ከላይ ያለውን ማደሻ ይንኩ።" else empty,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun bottomPadding() = PaddingValues(bottom = LocalMiniPlayerScrollClearance.current + 16.dp)

@Composable
private fun plain() = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background)

private fun clock(seconds: Int): String =
    if (seconds >= 3600) "%d:%02d:%02d".format(seconds / 3600, seconds % 3600 / 60, seconds % 60)
    else "%d:%02d".format(seconds / 60, seconds % 60)
