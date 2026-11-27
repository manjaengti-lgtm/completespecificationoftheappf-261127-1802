package com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.components.MessageState
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.components.VideoCard
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.LibraryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouritesScreen(
    library: LibraryViewModel,
    onOpen: (Video) -> Unit
) {
    val favourites by library.favourites.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (favourites.isEmpty()) "Favourites" else "Favourites (${favourites.size})") })
        }
    ) { padding ->
        if (favourites.isEmpty()) {
            MessageState(
                message = "No favourites yet. Tap the heart on any video to save it here.",
                icon = Icons.Filled.FavoriteBorder,
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            ) {
                items(favourites, key = { it.url }) { video ->
                    VideoCard(
                        video = video,
                        isFavourite = true,
                        onClick = { onOpen(video) },
                        onToggleFavourite = { library.removeFavourite(video) }
                    )
                }
            }
        }
    }
}
