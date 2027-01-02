package com.lastwave.app.almadih

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Whether the first screen has been passed. Any storage error counts as passed: it never blocks. */
internal object WelcomeSeen {
    private fun prefs(context: Context) = context.getSharedPreferences("almadih_welcome", Context.MODE_PRIVATE)
    fun get(context: Context): Boolean = runCatching { prefs(context).getBoolean("seen", false) }.getOrDefault(true)
    fun set(context: Context) {
        runCatching { prefs(context).edit().putBoolean("seen", true).apply() }
    }
}

/** Shown on the first open: both buttons lead into the app and need no internet. */
@Composable
internal fun Welcome(name: String, onBot: () -> Unit, onGuest: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.safeDrawingPadding().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(name, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(48.dp))
            Button(onClick = onBot, modifier = Modifier.fillMaxWidth().height(56.dp)) { Text("Telegram Bot") }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onGuest, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text(tr("እንግዳ ሆነው ይግቡ", "Continue as guest"))
            }
        }
    }
}
