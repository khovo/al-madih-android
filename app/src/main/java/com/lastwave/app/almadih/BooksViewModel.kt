package com.lastwave.app.almadih

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject

private const val API = "$FUNCTIONS_URL/app-api/api/webapp"

data class Book(val id: String, val title: String, val url: String?)

data class BooksState(
    val books: List<Book> = emptyList(),
    val saved: Set<String> = emptySet(),
    val downloading: Map<String, Int> = emptyMap(),
    val loading: Boolean = true,
    val failed: Boolean = false,
)

/** What tapping a book leads to. */
sealed interface BookResult {
    data class Read(val book: Book, val file: File) : BookResult
    data class Telegram(val link: String) : BookResult
    data object Failed : BookResult
}

@HiltViewModel
class BooksViewModel @Inject constructor(
    @ApplicationContext context: Context,
    private val http: OkHttpClient,
) : ViewModel() {
    private val folder = File(context.filesDir, "books").apply { mkdirs() }
    private val cache = File(context.filesDir, "books.json")
    private val pages = context.getSharedPreferences("almadih_books", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(BooksState())
    val state = _state.asStateFlow()
    private val _opened = MutableStateFlow<BookResult?>(null)
    val opened = _opened.asStateFlow()

    init {
        refresh()
    }

    private fun file(id: String) = File(folder, id.filter { it.isLetterOrDigit() || it == '-' || it == '_' } + ".pdf")

    private fun get(url: String): JsonObject = http.newCall(Request.Builder().url(url).build()).execute().use {
        Json.parseToJsonElement(it.body.string()).jsonObject
    }

    private fun JsonObject.text(key: String) = get(key)?.jsonPrimitive?.contentOrNull

    private fun savedIds(books: List<Book>) = books.filter { file(it.id).exists() }.map { it.id }.toSet()

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, failed = false) }
            if (_state.value.books.isEmpty()) {
                val saved = withContext(Dispatchers.IO) {
                    runCatching { Json.parseToJsonElement(cache.readText()).jsonArray.map { bookOf(it.jsonObject) } }.getOrNull()
                }
                if (saved != null) _state.update { it.copy(books = saved, saved = savedIds(saved)) }
            }
            val fresh = withContext(Dispatchers.IO) {
                runCatching {
                    val all = mutableListOf<Book>()
                    var cursor: String? = null
                    for (page in 0 until 20) {
                        val reply = get("$API/pdfs?limit=50" + (cursor?.let { "&cursor=$it" } ?: ""))
                        all += reply.getValue("pdfs").jsonArray.map { bookOf(it.jsonObject) }
                        cursor = reply.text("next_cursor") ?: break
                    }
                    cache.writeText(buildJsonArray {
                        all.forEach { book ->
                            add(buildJsonObject { put("id", book.id); put("title", book.title); book.url?.let { put("r2_url", it) } })
                        }
                    }.toString())
                    all.toList()
                }.getOrNull()
            }
            _state.update {
                val books = fresh ?: it.books
                it.copy(books = books, saved = savedIds(books), loading = false, failed = fresh == null)
            }
        }
    }

    private fun bookOf(o: JsonObject) = Book(o.text("id")!!, o.text("title") ?: "PDF", o.text("r2_url"))

    /** Opens the saved copy, or downloads it first. */
    fun open(book: Book) {
        if (book.id in _state.value.downloading) return
        val target = file(book.id)
        if (target.exists()) {
            _opened.value = BookResult.Read(book, target)
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(downloading = it.downloading + (book.id to 0)) }
            val result = withContext(Dispatchers.IO) { runCatching { download(book, target) }.getOrDefault(BookResult.Failed) }
            _state.update {
                it.copy(downloading = it.downloading - book.id, saved = savedIds(it.books))
            }
            _opened.value = result
        }
    }

    private suspend fun download(book: Book, target: File): BookResult {
        var url = book.url
        if (url == null) {
            val reply = get("$API/pdf-view?action=url&id=${book.id}")
            if (reply["ok"]?.jsonPrimitive?.booleanOrNull != true) {
                return reply.text("telegram_link")?.let { BookResult.Telegram(it) } ?: BookResult.Failed
            }
            url = reply.text("url") ?: return BookResult.Failed
        }
        val part = File(folder, target.name + ".part")
        http.newCall(Request.Builder().url(url).build()).execute().use { response ->
            check(response.isSuccessful) { "HTTP ${response.code}" }
            val total = response.body.contentLength()
            response.body.byteStream().use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var done = 0L
                    var shown = 0
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val n = input.read(buffer)
                        if (n < 0) break
                        output.write(buffer, 0, n)
                        done += n
                        val percent = if (total > 0) (done * 100 / total).toInt() else 0
                        if (percent > shown) {
                            shown = percent
                            _state.update { it.copy(downloading = it.downloading + (book.id to percent)) }
                        }
                    }
                }
            }
        }
        val magic = part.inputStream().use { stream -> ByteArray(4).also { stream.read(it) } }
        check(String(magic) == "%PDF" && part.renameTo(target)) { "not a PDF" }
        return BookResult.Read(book, target)
    }

    fun delete(book: Book) {
        file(book.id).delete()
        _state.update { it.copy(saved = savedIds(it.books)) }
    }

    fun closed() {
        _opened.value = null
    }

    fun lastPage(id: String) = pages.getInt(id, 0)

    fun keepPage(id: String, page: Int) = pages.edit().putInt(id, page).apply()
}
