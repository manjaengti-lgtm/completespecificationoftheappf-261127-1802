package com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.components.VideoFeed
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.HomeViewModel
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.LibraryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    library: LibraryViewModel,
    onOpen: (Video) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val favouriteUrls by library.favouriteUrls.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "PornPlayer",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            "Newest from Pornhub, XVideos and XNXX",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        VideoFeed(
            state = state,
            favouriteUrls = favouriteUrls,
            emptyMessage = "Could not load videos. Check your connection.",
            onRetry = { viewModel.refresh() },
            onLoadMore = { viewModel.loadMore() },
            onOpen = onOpen,
            onToggleFavourite = { library.toggleFavourite(it) },
            modifier = Modifier.padding(padding)
        )
    }
}
