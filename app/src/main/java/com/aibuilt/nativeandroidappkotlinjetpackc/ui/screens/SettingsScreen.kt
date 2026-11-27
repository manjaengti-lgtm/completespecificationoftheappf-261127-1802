package com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.HeartBroken
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.theme.AccentOptions
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.LibraryViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(library: LibraryViewModel) {
    val settings by library.settings.collectAsStateWithLifecycle()
    val history by library.history.collectAsStateWithLifecycle()
    val favourites by library.favourites.collectAsStateWithLifecycle()
    var dialog by rememberSaveable { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val itemColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Accent colour",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp)
            )
            Text(
                AccentOptions[settings.accentIndex.coerceIn(0, AccentOptions.lastIndex)].name,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 2.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                AccentOptions.forEachIndexed { index, option ->
                    val selected = index == settings.accentIndex
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .background(option.color, CircleShape)
                            .border(
                                width = if (selected) 3.dp else 0.dp,
                                color = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { library.setAccent(index) }
                    ) {
                        if (selected) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "${option.name} selected",
                                tint = if (option.color.luminance() > 0.4f) Color.Black else Color.White
                            )
                        }
                    }
                }
            }
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("Dark theme") },
                supportingContent = { Text("Near-black background (default)") },
                leadingContent = { Icon(Icons.Filled.DarkMode, contentDescription = null) },
                trailingContent = {
                    Switch(checked = settings.darkTheme, onCheckedChange = { library.setDarkTheme(it) })
                },
                colors = itemColors
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("Clear history") },
                supportingContent = { Text("${history.size} videos in history") },
                leadingContent = { Icon(Icons.Filled.DeleteSweep, contentDescription = null) },
                colors = itemColors,
                modifier = Modifier.clickable { dialog = "history" }
            )
            ListItem(
                headlineContent = { Text("Clear favourites") },
                supportingContent = { Text("${favourites.size} saved videos") },
                leadingContent = { Icon(Icons.Filled.HeartBroken, contentDescription = null) },
                colors = itemColors,
                modifier = Modifier.clickable { dialog = "favourites" }
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("About") },
                supportingContent = {
                    Text("PornPlayer 1.0 — videos from Pornhub, XVideos and XNXX. No login, no account, no ads. Adults 18+ only.")
                },
                leadingContent = { Icon(Icons.Filled.Info, contentDescription = null) },
                colors = itemColors
            )
            Spacer(Modifier.height(24.dp))
        }
    }

    when (dialog) {
        "history" -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Clear history?") },
            text = { Text("This removes every video from your watch history.") },
            confirmButton = {
                TextButton(onClick = {
                    library.clearHistory()
                    dialog = null
                    scope.launch { snackbar.showSnackbar("History cleared") }
                }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancel") } }
        )
        "favourites" -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Clear favourites?") },
            text = { Text("This removes all your saved videos.") },
            confirmButton = {
                TextButton(onClick = {
                    library.clearFavourites()
                    dialog = null
                    scope.launch { snackbar.showSnackbar("Favourites cleared") }
                }) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancel") } }
        )
    }
}
