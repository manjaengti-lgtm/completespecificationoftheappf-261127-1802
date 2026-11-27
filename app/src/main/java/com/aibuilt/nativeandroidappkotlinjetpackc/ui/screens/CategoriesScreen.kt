package com.aibuilt.nativeandroidappkotlinjetpackc.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import com.aibuilt.nativeandroidappkotlinjetpackc.ui.components.VideoFeed
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.CategoriesViewModel
import com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel.LibraryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    viewModel: CategoriesViewModel,
    library: LibraryViewModel,
    onOpen: (Video) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val siteIndex by viewModel.siteIndex.collectAsStateWithLifecycle()
    val selected by viewModel.category.collectAsStateWithLifecycle()
    val favouriteUrls by library.favouriteUrls.collectAsStateWithLifecycle()
    val site = viewModel.sites[siteIndex]

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = MaterialTheme.colorScheme.primary,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
    )

    Scaffold(topBar = { TopAppBar(title = { Text("Categories") }) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Text(
                "Site",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, bottom = 4.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(viewModel.sites) { index, s ->
                    FilterChip(
                        selected = index == siteIndex,
                        onClick = { viewModel.selectSite(index) },
                        label = { Text(s.name) },
                        colors = chipColors
                    )
                }
            }
            Text(
                "Category",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(site.categories, key = { "${site.name}-${it.name}" }) { category ->
                    FilterChip(
                        selected = selected?.name == category.name,
                        onClick = { viewModel.selectCategory(category) },
                        label = { Text(category.name) },
                        colors = chipColors
                    )
                }
            }
            HorizontalDivider(Modifier.padding(top = 8.dp))
            VideoFeed(
                state = state,
                favouriteUrls = favouriteUrls,
                emptyMessage = "Could not load videos. Check your connection.",
                onRetry = { viewModel.retry() },
                onLoadMore = { viewModel.loadMore() },
                onOpen = onOpen,
                onToggleFavourite = { library.toggleFavourite(it) },
                modifier = Modifier.weight(1f),
                idleContent = {
                    MessageState(
                        message = "Pick a category above to see its videos from ${site.name}.",
                        icon = Icons.Filled.Category
                    )
                }
            )
        }
    }
}
