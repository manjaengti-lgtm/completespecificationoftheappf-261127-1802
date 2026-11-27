package com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Row
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.components.MessageState
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.components.VideoFeed
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.LibraryViewModel
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.SearchViewModel
import androidx.compose.foundation.layout.Row

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    library: LibraryViewModel,
    onOpen: (Video) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val validation by viewModel.validation.collectAsStateWithLifecycle()
    val submitted by viewModel.submitted.collectAsStateWithLifecycle()
    val favouriteUrls by library.favouriteUrls.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    val doSearch = {
        if (viewModel.submit()) focusManager.clearFocus()
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Search") }) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.onQueryChange(it) },
                singleLine = true,
                placeholder = { Text("Search Pornhub, XVideos and XNXX") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    androidx.compose.foundation.layout.Row {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clear() }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear")
                            }
                        }
                        IconButton(onClick = { doSearch() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                isError = validation != null,
                supportingText = {
                    val v = validation
                    if (v != null) Text(v)
                    else if (submitted.isNotEmpty()) Text("Results for \"$submitted\" from all three sites")
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { doSearch() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
            VideoFeed(
                state = state,
                favouriteUrls = favouriteUrls,
                emptyMessage = "No results found.",
                onRetry = { viewModel.retry() },
                onLoadMore = { viewModel.loadMore() },
                onOpen = onOpen,
                onToggleFavourite = { library.toggleFavourite(it) },
                modifier = Modifier.weight(1f),
                idleContent = {
                    MessageState(
                        message = "Type something above to search all three sites at once.",
                        icon = Icons.Filled.SearchOff
                    )
                }
            )
        }
    }
}
=== END FILE ====== ABOUT: Fixed the Search tab: removed a wrong line that would have stopped the app from building (this version replaces the one just above) ===
=== FILE: app/src/main/java/com/aibuilt/nativeandroidappkotlinjetpackc/ui/screens/SearchScreen.kt ===


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    library: LibraryViewModel,
    onOpen: (Video) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val validation by viewModel.validation.collectAsStateWithLifecycle()
    val submitted by viewModel.submitted.collectAsStateWithLifecycle()
    val favouriteUrls by library.favouriteUrls.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    val doSearch: () -> Unit = {
        if (viewModel.submit()) focusManager.clearFocus()
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Search") }) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.onQueryChange(it) },
                singleLine = true,
                placeholder = { Text("Search Pornhub, XVideos and XNXX") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    Row {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.clear() }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear")
                            }
                        }
                        IconButton(onClick = doSearch) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                isError = validation != null,
                supportingText = {
                    val v = validation
                    if (v != null) {
                        Text(v)
                    } else if (submitted.isNotEmpty()) {
                        Text("Results for \"$submitted\" from all three sites")
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { doSearch() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            )
            VideoFeed(
                state = state,
                favouriteUrls = favouriteUrls,
                emptyMessage = "No results found.",
                onRetry = { viewModel.retry() },
                onLoadMore = { viewModel.loadMore() },
                onOpen = onOpen,
                onToggleFavourite = { library.toggleFavourite(it) },
                modifier = Modifier.weight(1f),
                idleContent = {
                    MessageState(
                        message = "Type something above to search all three sites at once.",
                        icon = Icons.Filled.SearchOff
                    )
                }
            )
        }
    }
}
