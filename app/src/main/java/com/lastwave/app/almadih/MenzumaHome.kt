package com.lastwave.app.almadih

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.lastwave.app.ui.player.LocalMiniPlayerScrollClearance

/** The whole of Al-Madih for now: the approved audio, its categories and a search over them. */
@Composable
fun MenzumaHome(viewModel: MenzumaViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var categories by rememberSaveable { mutableStateOf(false) }
    var sourceId by rememberSaveable { mutableStateOf<Int?>(null) }
    var about by rememberSaveable { mutableStateOf(false) }
    val catalog = state.catalog
    val source = catalog.sources.firstOrNull { it.id == sourceId }
    val showCategories = categories && source == null && query.isBlank()
    val shown = remember(catalog, query, sourceId) { catalog.search(query, sourceId) }
    val clearance = LocalMiniPlayerScrollClearance.current

    BackHandler(enabled = source != null) { sourceId = null }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.statusBarsPadding()) {
            Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                if (source != null) {
                    IconButton(onClick = { sourceId = null }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "ተመለስ") }
                }
                Text(
                    source?.name ?: "አል-ማዲህ",
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = viewModel::refresh) { Icon(Icons.Rounded.Refresh, "አድስ") }
                IconButton(onClick = { about = true }) { Icon(Icons.Rounded.Info, "ስለ app ው") }
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("ፈልግ") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            )
            if (source == null) {
                Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !categories, onClick = { categories = false }, label = { Text("ሁሉም") })
                    FilterChip(selected = categories, onClick = { categories = true; query = "" }, label = { Text("ምድቦች") })
                }
            }
            if (catalog.tracks.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    if (state.loading) {
                        CircularProgressIndicator()
                    } else {
                        Text(
                            if (state.failed) "መገናኘት አልተቻለም። ኢንተርኔትዎን አይተው ከላይ ያለውን ማደሻ ይንኩ።"
                            else "ዝርዝሩ እየተዘጋጀ ነው። ትንሽ ቆይተው ያድሱ።",
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else if (showCategories) {
                val counts = remember(catalog) { catalog.tracks.flatMap { it.sourceIds }.groupingBy { it }.eachCount() }
                LazyColumn(contentPadding = PaddingValues(bottom = clearance + 16.dp)) {
                    items(catalog.sources.filter { it.id in counts }, key = { it.id }) { item ->
                        ListItem(
                            headlineContent = { Text(item.name) },
                            supportingContent = { Text("${counts[item.id]} ድምጾች") },
                            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background),
                            modifier = Modifier.clickable { sourceId = item.id },
                        )
                    }
                }
            } else {
                val listState = rememberLazyListState()
                LazyColumn(state = listState, contentPadding = PaddingValues(bottom = clearance + 16.dp)) {
                    itemsIndexed(shown, key = { _, track -> track.videoId }) { index, track ->
                        ListItem(
                            headlineContent = { Text(track.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text("${catalog.artistOf(track)} · ${clock(track.durationSeconds)}", maxLines = 1) },
                            leadingContent = {
                                AsyncImage(
                                    model = "https://i.ytimg.com/vi/${track.videoId}/mqdefault.jpg",
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)),
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background),
                            modifier = Modifier.clickable { viewModel.play(shown, index, source?.name ?: "Al-Madih") },
                        )
                    }
                }
            }
        }
    }

    if (about) {
        AlertDialog(
            onDismissRequest = { about = false },
            confirmButton = { TextButton(onClick = { about = false }) { Text("እሺ") } },
            title = { Text("Al-Madih") },
            text = {
                Text(
                    "This app is a modified version of LastWave-Native by the LastWave authors. " +
                        "It is free software under the GNU General Public License v3, without any warranty. " +
                        "The source code is given to anyone who receives the app.",
                )
            },
        )
    }
}

private fun clock(seconds: Int): String =
    if (seconds >= 3600) "%d:%02d:%02d".format(seconds / 3600, seconds % 3600 / 60, seconds % 60)
    else "%d:%02d".format(seconds / 60, seconds % 60)
