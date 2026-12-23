package com.example.musiv

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.musiv.data.Song
import com.example.musiv.data.loadSongs
import com.example.musiv.ui.theme.MusivTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MusivTheme {
                Surface(Modifier.fillMaxSize()) { LibraryScreen() }
            }
        }
    }
}

@Composable
fun LibraryScreen() {
    val context = LocalContext.current
    val permission =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE

    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted = it }

    // null means still loading
    var songs by remember { mutableStateOf<List<Song>?>(null) }

    LaunchedEffect(granted) {
        if (granted) {
            songs = withContext(Dispatchers.IO) { loadSongs(context) }
        } else {
            launcher.launch(permission)
        }
    }

    val list = songs
    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Text(
            "Musiv",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )
        when {
            !granted -> Message("Musiv needs access to your audio to list your songs.") {
                Button(onClick = { launcher.launch(permission) }) { Text("Allow access") }
            }
            list == null -> Message("Looking for songs…")
            list.isEmpty() -> Message("No songs found. Copy some MP3 files to your phone, then reopen Musiv.")
            else -> LazyColumn {
                items(list, key = { it.id }) { song ->
                    ListItem(
                        headlineContent = { Text(song.title) },
                        supportingContent = { Text(song.artist) }
                    )
                }
            }
        }
    }
}

@Composable
fun Message(text: String, action: @Composable () -> Unit = {}) {
    Column(
        Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text)
        action()
    }
}
