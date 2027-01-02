package com.lastwave.app.almadih

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.mediarouter.app.MediaRouteButton
import coil.compose.AsyncImage
import com.google.android.gms.cast.framework.CastButtonFactory
import com.lastwave.app.data.feed.FeedQuickTile
import com.lastwave.app.ui.common.ExpressiveGroupTrackRow
import com.lastwave.app.ui.common.ExpressiveHeader
import com.lastwave.app.ui.common.GroupPosition
import com.lastwave.app.ui.common.HeaderActionIcon
import com.lastwave.app.ui.common.TrackContextMenuSheet
import com.lastwave.app.ui.common.TrackMenuCapabilities
import com.lastwave.app.ui.common.TrackMenuTarget
import com.lastwave.app.ui.common.groupPositionFor
import com.lastwave.app.ui.common.groupShape
import com.lastwave.app.ui.feed.ExpressiveGreetingHeader
import com.lastwave.app.ui.feed.FeedSectionHeader
import com.lastwave.app.ui.feed.QuickTilesGrid
import com.lastwave.app.ui.feed.cards.ShelfSquareCard
import com.lastwave.app.ui.player.LocalBottomNavSlot
import com.lastwave.app.ui.player.LocalMiniPlayerScrollClearance
import com.lastwave.app.ui.player.LocalMusicPlayer
import com.lastwave.app.ui.settings.DownloadsScreen
import com.lastwave.app.ui.settings.SettingsScreen
import com.lastwave.app.ui.settings.StorageScreen
import com.lastwave.app.ui.shell.FloatingNavBar
import com.lastwave.app.ui.shell.LiquidBottomTabsBar
import com.lastwave.app.ui.theme.LayerBackdrop
import com.lastwave.app.ui.theme.LocalLiquidTabsNavBar
import com.lastwave.app.ui.theme.isDeviceGlassCapable
import com.lastwave.app.ui.theme.layerBackdropCompat
import com.lastwave.app.ui.theme.rememberLayerBackdrop
import com.lastwave.app.ui.shell.FloatingNavDefaults
import com.lastwave.app.ui.shell.MainTab
import com.lastwave.app.ui.stats.ListeningStatsScreen
import java.time.LocalDate
import java.time.LocalTime
import kotlin.random.Random

private val LocalSongMenu = compositionLocalOf<(MenzumaTrack) -> Unit> { {} }

/** The whole of Al-Madih, in LastWave's design: Feed, Stats and Library over a floating dock. */
@Composable
fun MenzumaHome(viewModel: MenzumaViewModel = hiltViewModel(), books: BooksViewModel = hiltViewModel()) {
    val context = LocalContext.current
    var tab by rememberSaveable { mutableStateOf(MainTab.FEED) }
    var section by rememberSaveable { mutableIntStateOf(0) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var actions by rememberSaveable { mutableStateOf(false) }
    var account by rememberSaveable { mutableStateOf(false) }
    var page by rememberSaveable { mutableStateOf<String?>(null) }
    var menu by remember { mutableStateOf<MenzumaTrack?>(null) }
    val opened by books.opened.collectAsStateWithLifecycle()
    val reading = opened as? BookResult.Read

    LaunchedEffect(opened) {
        when (val result = opened) {
            is BookResult.Telegram -> {
                Toast.makeText(context, tr("PDF ው ትልቅ ስለሆነ በ Telegram ይከፈታል።", "This book is large, so it opens in Telegram."), Toast.LENGTH_LONG).show()
                openLink(context, result.link)
                books.closed()
            }
            BookResult.Failed -> {
                Toast.makeText(context, tr("PDF ውን ማውረድ አልተቻለም።", "Could not download the book."), Toast.LENGTH_SHORT).show()
                books.closed()
            }
            else -> Unit
        }
    }

    var welcomed by remember { mutableStateOf(WelcomeSeen.get(context)) }

    // The liquid tabs refract what is drawn behind them.
    val background = MaterialTheme.colorScheme.background
    val backdrop = rememberLayerBackdrop {
        drawRect(background)
        drawContent()
    }
    val glass = isDeviceGlassCapable()

    Dock(tab = tab, hidden = !welcomed || reading != null || searching || page != null, backdrop = backdrop, onSelect = { tab = it })

    if (!welcomed) {
        val enter = { WelcomeSeen.set(context); welcomed = true }
        Welcome(APP_NAME, onBot = { enter(); openLink(context, "https://t.me/AlmadihBot") }, onGuest = enter)
        return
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

    // LastWave's own pages, cut down to what works here.
    if (page != null) {
        BackHandler { page = if (page == "settings") null else "settings" }
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (page) {
                "storage" -> StorageScreen(onBack = { page = "settings" }, onOpenDownloads = { page = "downloads" })
                "downloads" -> DownloadsScreen(onBack = { page = "settings" })
                else -> SettingsScreen(
                    onBack = { page = null },
                    onOpenStorage = { page = "storage" },
                    onOpenDownloads = { page = "downloads" },
                )
            }
        }
        return
    }

    BackHandler(enabled = searching || tab != MainTab.FEED) {
        if (searching) searching = false else tab = MainTab.FEED
    }

    CompositionLocalProvider(LocalSongMenu provides { menu = it }) {
    Surface(
        Modifier.fillMaxSize().then(if (glass && backdrop != null) Modifier.layerBackdropCompat(backdrop) else Modifier),
        color = MaterialTheme.colorScheme.background,
    ) {
        val refresh = { viewModel.refresh(); books.refresh() }
        when {
            searching -> Column {
                ExpressiveHeader(title = tr("ፈልግ", "Search"), onBack = { searching = false })
                Search(viewModel)
            }
            // LastWave's own statistics screen; it counts what was played on this phone.
            tab == MainTab.STATS -> CompositionLocalProvider(
                LocalMiniPlayerScrollClearance provides
                    LocalMiniPlayerScrollClearance.current + FloatingNavDefaults.contentBottomPadding(),
            ) {
                Profile(viewModel, onSettings = { page = "settings" }, onAccount = { account = true }) {
                    ListeningStatsScreen(onBack = { tab = MainTab.FEED })
                }
            }
            tab == MainTab.PLAYLISTS -> Column {
                ExpressiveHeader(title = tr("ቤተ-መጽሐፍት", "Library"), actions = {
                    HeaderActionIcon(Icons.Rounded.Refresh, tr("አድስ", "Refresh"), onClick = refresh)
                })
                PrimaryTabRow(selectedTabIndex = section) {
                    listOf(tr("ተወዳጅ", "Favorites"), tr("ማዲሆች", "Artists"), tr("ማውረዶች", "Downloads"), tr("ግጥም PDF", "Poetry PDF")).forEachIndexed { index, title ->
                        Tab(selected = section == index, onClick = { section = index }, text = { Text(title) })
                    }
                }
                when (section) {
                    0 -> LibraryTab(viewModel)
                    1 -> ArtistsTab(viewModel)
                    2 -> DownloadsScreen()
                    else -> BooksTab(books)
                }
            }
            else -> Column {
                ExpressiveHeader(title = APP_NAME, actions = {
                    HeaderActionIcon(Icons.Rounded.Search, tr("ፈልግ", "Search"), onClick = { searching = true })
                    HeaderActionIcon(Icons.Rounded.AccountCircle, tr("ምናሌ", "Menu"), onClick = { actions = true })
                })
                Feed(
                    viewModel = viewModel,
                    books = books,
                    onFavorites = { section = 0; tab = MainTab.PLAYLISTS },
                    onBooks = { section = 3; tab = MainTab.PLAYLISTS },
                )
            }
        }
    }
    }

    menu?.let { track ->
        TrackContextMenuSheet(
            target = TrackMenuTarget.Track(track.title, APP_NAME, ""),
            capabilities = TrackMenuCapabilities(showDeleteScrobble = false, showRecommendationExclusion = false),
            playableTrack = track.toPlayable(),
            playbackSourceLabel = APP_NAME,
            onDismiss = { menu = null },
            onPlayInLastWave = { viewModel.play(listOf(track), 0) },
            canWatchVideo = false,
        )
    }

    if (actions) {
        QuickActions(
            onDismiss = { actions = false },
            onAccount = { account = true },
            onRefresh = { viewModel.refresh(); books.refresh() },
            onProfile = { tab = MainTab.STATS },
            onSettings = { page = "settings" },
        )
    }
    if (account) AccountDialog(viewModel, onClose = { account = false })
}

/** Publishes LastWave's floating dock into the slot the player draws above its content. */
@Composable
private fun Dock(tab: MainTab, hidden: Boolean, backdrop: LayerBackdrop?, onSelect: (MainTab) -> Unit) {
    val slot = LocalBottomNavSlot.current
    val tabs = MainTab.entries
    val liquid = LocalLiquidTabsNavBar.current
    DisposableEffect(slot, tab, hidden, backdrop, liquid) {
        slot.value = if (hidden) {
            { _ -> }
        } else {
            { _ ->
                Box(Modifier.fillMaxSize()) {
                    if (liquid && backdrop != null) {
                        LiquidBottomTabsBar(
                            backdrop = backdrop,
                            tabs = tabs,
                            selectedIndex = tabs.indexOf(tab),
                            onSelect = { onSelect(tabs[it]) },
                            onScrubSelect = { onSelect(tabs[it]) },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    } else {
                        FloatingNavBar(
                            backdrop = null,
                            tabs = tabs,
                            selectedIndex = tabs.indexOf(tab),
                            onSelect = { onSelect(tabs[it]) },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
        onDispose { slot.value = { _ -> } }
    }
}

@Composable
private fun Feed(viewModel: MenzumaViewModel, books: BooksViewModel, onFavorites: () -> Unit, onBooks: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val library by viewModel.library.collectAsStateWithLifecycle()
    val bookState by books.state.collectAsStateWithLifecycle()
    val tracks = state.catalog.tracks
    if (tracks.isEmpty()) {
        Waiting(state.loading, state.failed, tr("ዝርዝሩ እየተዘጋጀ ነው። ትንሽ ቆይተው ያድሱ።", "The list is being prepared. Refresh in a moment."))
        return
    }
    val today = LocalDate.now()
    val hour = LocalTime.now().hour
    val greeting = when (hour) {
        in 5..11 -> tr("እንደምን አደሩ", "Good morning")
        in 12..16 -> tr("እንደምን ዋሉ", "Good afternoon")
        in 17..21 -> tr("እንደምን አመሹ", "Good evening")
        else -> tr("እንደምን አመሹ", "Good evening")
    }
    // The same picks all day, different ones tomorrow.
    val daily = remember(tracks, today) { tracks.shuffled(Random(today.toEpochDay())).take(20) }
    val newest = remember(tracks) { tracks.take(20) }
    val long = remember(tracks, today) {
        tracks.filter { it.durationSeconds >= 15 * 60 }.shuffled(Random(today.toEpochDay() + 1)).take(20)
    }
    val tiles = listOf(
        FeedQuickTile(title = tr("ተወዳጅ", "Favorites"), subtitle = tr("የወደዱት", "You liked"), isLiked = true),
        FeedQuickTile(title = tr("ቅልቅል", "Shuffle"), subtitle = tr("በዘፈቀደ", "Random"), collection = "radio"),
        FeedQuickTile(title = tr("አዲስ", "New"), subtitle = tr("የቅርብ", "Recent"), collection = "new_releases"),
        FeedQuickTile(title = tr("ግጥም PDF", "Poetry PDF"), subtitle = "PDF", collection = "books"),
    )
    LazyColumn(
        contentPadding = bottomPadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { ExpressiveGreetingHeader(greeting, "") }
        item {
            QuickTilesGrid(tiles) { tile ->
                when {
                    tile.isLiked -> onFavorites()
                    tile.collection == "radio" -> viewModel.play(tracks.shuffled(), 0)
                    tile.collection == "new_releases" -> viewModel.play(newest, 0)
                    else -> onBooks()
                }
            }
        }
        shelf(tr("የዛሬ ምርጫ", "Today's picks"), daily, viewModel)
        shelf(tr("አዲስ የተጨመሩ", "Recently added"), newest, viewModel)
        if (library.favorites.isNotEmpty()) shelf(tr("የእርስዎ ተወዳጆች", "Your favorites"), library.favorites.take(20), viewModel)
        if (long.isNotEmpty()) shelf(tr("ረዘም ያሉ", "Longer ones"), long, viewModel)
        if (bookState.books.isNotEmpty()) {
            item { FeedSectionHeader(title = tr("ግጥም PDF", "Poetry PDF"), onActionClick = onBooks) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(bookState.books, key = { it.id }) { book ->
                        ShelfSquareCard(
                            title = book.title,
                            infoLine = "PDF",
                            artworkUrl = null,
                            fallbackIcon = Icons.AutoMirrored.Rounded.MenuBook,
                            onClick = { books.open(book) },
                        )
                    }
                }
            }
        }
    }
}

private fun LazyListScope.shelf(title: String, tracks: List<MenzumaTrack>, viewModel: MenzumaViewModel) {
    item(key = "header-$title") {
        FeedSectionHeader(title = title, onShuffleClick = { viewModel.play(tracks.shuffled(), 0) })
    }
    item(key = "shelf-$title") {
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            itemsIndexed(tracks, key = { _, t -> t.videoId }) { index, track ->
                val openMenu = LocalSongMenu.current
                ShelfSquareCard(
                    onLongClick = { openMenu(track) },
                    title = track.title,
                    infoLine = clock(track.durationSeconds),
                    artworkUrl = "https://i.ytimg.com/vi/${track.videoId}/hqdefault.jpg",
                    onClick = { viewModel.play(tracks, index) },
                )
            }
        }
    }
}

/** LastWave's account sheet, with the actions this app has. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickActions(onDismiss: () -> Unit, onAccount: () -> Unit, onRefresh: () -> Unit, onProfile: () -> Unit, onSettings: () -> Unit) {
    val context = LocalContext.current
    val player = LocalMusicPlayer.current
    var castAvailable by remember(player) { mutableStateOf(player.isCastInitialized) }
    LaunchedEffect(player) { if (!castAvailable) castAvailable = player.initializeCastAsync() }
    var routeButton by remember { mutableStateOf<MediaRouteButton?>(null) }
    ModalBottomSheet(onDismissRequest = onDismiss, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(Modifier.padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Action(GroupPosition.TOP, Icons.Rounded.AccountCircle, tr("መለያ", "Account"), tr("በ Telegram ተወዳጆችዎን ያስቀምጡ", "Keep your favorites with Telegram")) {
                onDismiss(); onAccount()
            }
            Action(GroupPosition.MIDDLE, Icons.Rounded.Settings, tr("ቅንብሮች", "Settings"), tr("ገጽታ፣ ድምፅ፣ ማከማቻ", "Appearance, audio, storage")) { onDismiss(); onSettings() }
            Action(GroupPosition.MIDDLE, Icons.Rounded.Leaderboard, tr("መገለጫ", "Profile"), tr("ያዳመጡት ማጠቃለያ", "What you listened to")) { onDismiss(); onProfile() }
            Action(GroupPosition.MIDDLE, Icons.Rounded.Refresh, tr("አድስ", "Refresh"), tr("አዲስ መንዙማና ግጥም PDF ፈልግ", "Look for new menzuma and books")) { onDismiss(); onRefresh() }
            Action(GroupPosition.BOTTOM, Icons.Rounded.Cast, "Cast", tr("ወደ TV ወይም ድምፅ ማጉያ ላክ", "Send to a TV or speaker")) {
                if (castAvailable) routeButton?.performClick()
                else Toast.makeText(context, tr("Cast እዚህ ስልክ ላይ የለም።", "Cast is not available on this phone."), Toast.LENGTH_SHORT).show()
            }
            if (castAvailable) {
                // The system's route chooser is opened through its own button.
                AndroidView(
                    modifier = Modifier.size(1.dp),
                    factory = { view ->
                        MediaRouteButton(view).also {
                            CastButtonFactory.setUpMediaRouteButton(view, it)
                            routeButton = it
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun Action(position: GroupPosition, icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = groupShape(position),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun openLink(context: Context, link: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { Toast.makeText(context, tr("መክፈት አልተቻለም።", "Could not open it."), Toast.LENGTH_SHORT).show() }
}

@Composable
private fun AccountDialog(viewModel: MenzumaViewModel, onClose: () -> Unit) {
    val context = LocalContext.current
    val session by viewModel.session.collectAsStateWithLifecycle()
    val signingIn by viewModel.signingIn.collectAsStateWithLifecycle()
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(session?.name?.ifBlank { null } ?: tr("መለያ", "Account")) },
        text = {
            Text(
                when {
                    session != null -> tr("ተወዳጆችዎ ይቀመጣሉ።", "Your favorites are kept.")
                    signingIn -> tr("Telegram ላይ Start ይንኩና ወደዚህ ይመለሱ…", "Tap Start in Telegram and come back…")
                    else -> tr("ተወዳጆችዎ እንዳይጠፉ በ Telegram ይግቡ።", "Sign in with Telegram so your favorites are not lost.")
                },
            )
        },
        confirmButton = {
            if (session != null) {
                TextButton(onClick = viewModel::signOut) { Text(tr("ውጣ", "Sign out")) }
            } else {
                TextButton(onClick = { viewModel.signIn { openLink(context, it) } }) { Text(tr("በ Telegram ግባ", "Sign in with Telegram")) }
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text(tr("ዝጋ", "Close")) } },
    )
}

@Composable
private fun Search(viewModel: MenzumaViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val catalog = state.catalog
    val shown = remember(catalog, query) { catalog.search(query) }

    Column {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(tr("ፈልግ", "Search")) },
            leadingIcon = { Icon(Icons.Rounded.Search, null) },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (catalog.tracks.isEmpty()) {
            Waiting(state.loading, state.failed, tr("ዝርዝሩ እየተዘጋጀ ነው። ትንሽ ቆይተው ያድሱ።", "The list is being prepared. Refresh in a moment."))
        } else {
            TrackList(shown) { viewModel.play(shown, it) }
        }
    }
}

@Composable
private fun Profile(
    viewModel: MenzumaViewModel,
    onSettings: () -> Unit,
    onAccount: () -> Unit,
    statistics: @Composable () -> Unit,
) {
    val session by viewModel.session.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        ListItem(
            modifier = Modifier.statusBarsPadding().clickable(onClick = onAccount),
            leadingContent = { Icon(Icons.Rounded.AccountCircle, null, Modifier.size(48.dp)) },
            headlineContent = { Text(session?.name?.ifBlank { null } ?: tr("መገለጫ", "Profile")) },
            supportingContent = {
                Text(
                    if (session != null) tr("በ Telegram ገብተዋል", "Signed in with Telegram")
                    else tr("በ Telegram ለመግባት ይንኩ", "Tap to sign in with Telegram"),
                )
            },
            trailingContent = { IconButton(onClick = onSettings) { Icon(Icons.Rounded.Settings, tr("ቅንብሮች", "Settings")) } },
            colors = plain(),
        )
        Box(Modifier.weight(1f).consumeWindowInsets(WindowInsets.statusBars)) { statistics() }
    }
}

/** The approved audio, divided by who is named in the title. */
@Composable
private fun ArtistsTab(viewModel: MenzumaViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var open by rememberSaveable { mutableStateOf<Artist?>(null) }
    val artists = remember(state.catalog) {
        Artist.entries.map { artist -> artist to state.catalog.tracks.filter(artist::sings) }
            .filter { it.second.isNotEmpty() }
            .sortedByDescending { it.second.size }
    }
    val chosen = artists.firstOrNull { it.first == open }
    BackHandler(enabled = chosen != null) { open = null }
    if (chosen != null) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { open = null }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("ተመለስ", "Back")) }
                Text(chosen.first.label, style = MaterialTheme.typography.titleMedium)
            }
            TrackList(chosen.second) { viewModel.play(chosen.second, it) }
        }
    } else {
        LazyColumn(contentPadding = bottomPadding()) {
            items(artists, key = { it.first.name }) { (artist, tracks) ->
                ListItem(
                    modifier = Modifier.clickable { open = artist },
                    leadingContent = {
                        AsyncImage(
                            model = "https://i.ytimg.com/vi/${tracks.first().videoId}/hqdefault.jpg",
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(52.dp).clip(CircleShape),
                        )
                    },
                    headlineContent = { Text(artist.label) },
                    supportingContent = { Text("${tracks.size} " + tr("ድምፆች", "recordings")) },
                    colors = plain(),
                )
            }
        }
    }
}

@Composable
private fun LibraryTab(viewModel: MenzumaViewModel) {
    val library by viewModel.library.collectAsStateWithLifecycle()
    var openId by rememberSaveable { mutableStateOf<Long?>(null) }
    var order by rememberSaveable { mutableIntStateOf(0) }
    var naming by remember { mutableStateOf<String?>(null) }
    var deleting by remember { mutableStateOf<SavedList?>(null) }
    val open = library.playlists.firstOrNull { it.id == openId }
    BackHandler(enabled = open != null) { openId = null }

    if (open != null) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { openId = null }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr("ተመለስ", "Back")) }
                Text(open.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = { deleting = open }) { Icon(Icons.Rounded.Delete, tr("playlist ሰርዝ", "Delete playlist")) }
            }
            TrackList(open.tracks) { viewModel.play(open.tracks, it) }
        }
    } else {
        val favorites = remember(library.favorites, order) {
            when (order) {
                1 -> library.favorites.sortedBy { it.title }
                2 -> library.favorites.sortedByDescending { it.durationSeconds }
                else -> library.favorites
            }
        }
        LazyColumn(contentPadding = bottomPadding()) {
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf(tr("የቅርብ", "Recent"), tr("በስም", "By name"), tr("በርዝመት", "By length")).withIndex().toList()) { (index, label) ->
                        FilterChip(selected = order == index, onClick = { order = index }, label = { Text(label) })
                    }
                    item { AssistChip(onClick = { naming = "" }, label = { Text(tr("አዲስ playlist", "New playlist")) }, leadingIcon = { Icon(Icons.Rounded.Add, null) }) }
                }
            }
            items(library.playlists, key = { "list-${it.id}" }) { list ->
                ListItem(
                    headlineContent = { Text(list.title) },
                    supportingContent = { Text("playlist · ${list.tracks.size}") },
                    colors = plain(),
                    modifier = Modifier.clickable { openId = list.id },
                )
            }
            if (favorites.isEmpty()) {
                item {
                    Text(
                        tr("ገና ተወዳጅ የለም። ሲያዳምጡ የልብ ምልክቱን ይንኩ።", "No favorites yet. Tap the heart while listening."),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                    )
                }
            }
            itemsIndexed(favorites, key = { _, t -> t.videoId }) { index, track ->
                TrackRow(track, groupPositionFor(index, favorites.size)) { viewModel.play(favorites, index) }
            }
        }
    }

    naming?.let { name ->
        AlertDialog(
            onDismissRequest = { naming = null },
            title = { Text(tr("አዲስ playlist", "New playlist")) },
            text = { OutlinedTextField(value = name, onValueChange = { naming = it }, singleLine = true, placeholder = { Text(tr("ስም", "Name")) }) },
            confirmButton = {
                TextButton(enabled = name.isNotBlank(), onClick = { viewModel.createPlaylist(name); naming = null }) { Text(tr("ፍጠር", "Create")) }
            },
            dismissButton = { TextButton(onClick = { naming = null }) { Text(tr("ተው", "Cancel")) } },
        )
    }
    deleting?.let { list ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text(tr("playlist ይሰረዝ?", "Delete the playlist?")) },
            text = { Text(list.title) },
            confirmButton = {
                TextButton(onClick = { viewModel.deletePlaylist(list.id); openId = null; deleting = null }) { Text(tr("ሰርዝ", "Delete")) }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(tr("ተው", "Cancel")) } },
        )
    }
}

@Composable
private fun BooksTab(books: BooksViewModel) {
    val state by books.state.collectAsStateWithLifecycle()
    var removing by remember { mutableStateOf<Book?>(null) }
    if (state.books.isEmpty()) {
        Waiting(state.loading, state.failed, tr("PDF የለም።", "No books yet."))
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
                            percent != null -> tr("እየወረደ…", "Downloading…") + " $percent%"
                            book.id in state.saved -> tr("ስልኩ ላይ አለ", "On this phone")
                            else -> "PDF"
                        },
                    )
                },
                trailingContent = if (book.id in state.saved) {
                    { IconButton(onClick = { removing = book }) { Icon(Icons.Rounded.Delete, tr("ከስልኩ ሰርዝ", "Delete from phone")) } }
                } else null,
                colors = plain(),
                modifier = Modifier.clickable { books.open(book) },
            )
        }
    }
    removing?.let { book ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text(tr("ከስልኩ ይሰረዝ?", "Delete from this phone?")) },
            text = { Text(book.title) },
            confirmButton = { TextButton(onClick = { books.delete(book); removing = null }) { Text(tr("ሰርዝ", "Delete")) } },
            dismissButton = { TextButton(onClick = { removing = null }) { Text(tr("ተው", "Cancel")) } },
        )
    }
}

@Composable
private fun TrackList(tracks: List<MenzumaTrack>, onPlay: (Int) -> Unit) {
    LazyColumn(contentPadding = bottomPadding()) {
        itemsIndexed(tracks, key = { _, track -> track.videoId }) { index, track ->
            TrackRow(track, groupPositionFor(index, tracks.size)) { onPlay(index) }
        }
    }
}

@Composable
private fun TrackRow(track: MenzumaTrack, position: GroupPosition, onClick: () -> Unit) {
    val openMenu = LocalSongMenu.current
    ExpressiveGroupTrackRow(
        onLongClick = { openMenu(track) },
        title = track.title,
        subtitle = clock(track.durationSeconds),
        position = position,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 1.dp),
        queueTrack = { track.toPlayable() },
        leading = {
            AsyncImage(
                model = "https://i.ytimg.com/vi/${track.videoId}/mqdefault.jpg",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)),
            )
        },
    )
}

@Composable
private fun Waiting(loading: Boolean, failed: Boolean, empty: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        if (loading) {
            CircularProgressIndicator()
        } else {
            Text(
                if (failed) tr("መገናኘት አልተቻለም። ኢንተርኔትዎን አይተው ከላይ ያለውን ማደሻ ይንኩ።", "Could not connect. Check your internet and tap refresh above.") else empty,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun bottomPadding() = PaddingValues(
    bottom = LocalMiniPlayerScrollClearance.current + FloatingNavDefaults.contentBottomPadding(),
)

@Composable
private fun plain() = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.background)

private fun clock(seconds: Int): String =
    if (seconds >= 3600) "%d:%02d:%02d".format(seconds / 3600, seconds % 3600 / 60, seconds % 60)
    else "%d:%02d".format(seconds / 60, seconds % 60)
