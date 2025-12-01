@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.middle.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.middle.ImageViewModel
import com.example.middle.UiState
import com.example.middle.data.ImageItem

@Composable
fun ImageScreen() {
    val viewModel: ImageViewModel = viewModel()
    val uiState = viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scrollState = rememberLazyStaggeredGridState()  // ← ИЗМЕНЕНО

    // Отслеживаем скролл для пагинации
    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.layoutInfo.visibleItemsInfo }
            .collect { visibleItems ->
                if (visibleItems.isNotEmpty()) {
                    val lastVisibleIndex = visibleItems.last().index
                    val totalItems = scrollState.layoutInfo.totalItemsCount

                    // Загружаем новые данные, когда дошли до 5-го элемента с конца
                    if (lastVisibleIndex >= totalItems - 5) {
                        viewModel.loadMoreImages()
                    }
                }
            }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState.value) {
            is UiState.InitialLoading -> {
                LoadingScreen()
            }

            is UiState.Success -> {
                val state = uiState.value as UiState.Success
                ImageGridScreen(
                    images = state.images,
                    isLoadingMore = state.isLoadingMore,
                    hasMoreData = state.hasMoreData,
                    scrollState = scrollState,
                    onImageClick = { image, position ->
                        showToastNotification(context, image, position + 1)
                    },
                    onRefresh = { viewModel.loadInitialImages() }
                )
            }

            is UiState.Error -> {
                val state = uiState.value as UiState.Error
                ErrorScreen(
                    message = state.message,
                    onRetry = { viewModel.retry() }
                )
            }
        }
    }
}

@Composable
fun ImageGridScreen(
    images: List<ImageItem>,
    isLoadingMore: Boolean,
    hasMoreData: Boolean,
    scrollState: LazyStaggeredGridState,  // ← ИЗМЕНЕНО
    onImageClick: (ImageItem, Int) -> Unit,
    onRefresh: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Кнопка обновления вверху
        Button(
            onClick = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Обновить данные")
        }

        // Pinterest раскладка с пагинацией
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Adaptive(minSize = 150.dp),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            state = scrollState  // ← ТЕПЕРЬ ПРАВИЛЬНЫЙ ТИП
        ) {
            itemsIndexed(images) { index, imageItem ->
                PinterestImageCard(
                    imageItem = imageItem,
                    index = index,
                    onClick = { onImageClick(imageItem, index) }
                )
            }

            // Индикатор загрузки внизу при пагинации
            if (isLoadingMore && hasMoreData) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "Загрузка еще изображений...",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            // Сообщение, что все загружено
            if (!hasMoreData && images.isNotEmpty()) {
                item(span = StaggeredGridItemSpan.FullLine) {
                    Text(
                        text = "✓ Все изображения загружены",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun PinterestImageCard(
    imageItem: ImageItem,
    index: Int,
    onClick: () -> Unit
) {
    // Случайная высота для Pinterest эффекта (от 180 до 280)
    val cardHeight = remember(index) {
        (180 + (index % 5) * 25).dp
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = onClick
    ) {
        Box(modifier = Modifier.height(cardHeight)) {
            AsyncImage(
                model = imageItem.imageUrl,
                contentDescription = "Изображение: ${imageItem.title}",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Градиентный фон для текста
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(60.dp)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.7f)
                            )
                        )
                    )
            )

            Text(
                text = imageItem.title,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 12.dp, bottom = 12.dp, end = 12.dp),
                color = Color.White,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = "Загрузка изображений...",
                modifier = Modifier.padding(top = 16.dp),
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun ErrorScreen(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Ошибка загрузки",
            fontSize = 20.sp
        )
        Text(
            text = message,
            modifier = Modifier.padding(vertical = 16.dp),
            textAlign = TextAlign.Center
        )
        Button(onClick = onRetry) {
            Text("Повторить попытку")
        }
    }
}

private fun showToastNotification(context: Context, image: ImageItem, position: Int) {
    Toast.makeText(
        context,
        "Изображение #$position: ${image.title}",
        Toast.LENGTH_SHORT
    ).show()
}