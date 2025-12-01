package com.example.middle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.middle.data.ImageRepository
import com.example.middle.data.ImageItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState {
    object InitialLoading : UiState()
    data class Success(
        val images: List<ImageItem>,
        val isLoadingMore: Boolean = false,
        val hasMoreData: Boolean = true
    ) : UiState()
    data class Error(val message: String) : UiState()
}

class ImageViewModel : ViewModel() {
    private val repository = ImageRepository()
    private var currentPage = 1
    private val itemsPerPage = 3

    private val _uiState = MutableStateFlow<UiState>(UiState.InitialLoading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _allImages = mutableListOf<ImageItem>()
    private val allImages: List<ImageItem> get() = _allImages.toList()

    init {
        loadInitialImages()
    }

    fun loadInitialImages() {
        viewModelScope.launch {
            _uiState.value = UiState.InitialLoading
            try {
                val images = repository.getImages(page = 1, limit = itemsPerPage)
                _allImages.clear()
                _allImages.addAll(images)

                val hasMore = repository.hasMoreData(page = 2, limit = itemsPerPage)
                _uiState.value = UiState.Success(
                    images = allImages,
                    hasMoreData = hasMore
                )
                currentPage = 1
            } catch (e: Exception) {
                _uiState.value = UiState.Error("Не удалось загрузить изображения")
            }
        }
    }

    fun loadMoreImages() {
        if (_uiState.value is UiState.Success) {
            val currentState = _uiState.value as UiState.Success
            if (currentState.isLoadingMore || !currentState.hasMoreData) return

            viewModelScope.launch {
                // Показываем индикатор загрузки внизу
                _uiState.value = currentState.copy(isLoadingMore = true)

                try {
                    delay(1000) // Имитация задержки сети для наглядности
                    val nextPage = currentPage + 1
                    val newImages = repository.getImages(page = nextPage, limit = itemsPerPage)

                    if (newImages.isNotEmpty()) {
                        _allImages.addAll(newImages)
                        val hasMore = repository.hasMoreData(page = nextPage + 1, limit = itemsPerPage)
                        _uiState.value = UiState.Success(
                            images = allImages,
                            hasMoreData = hasMore
                        )
                        currentPage = nextPage
                    } else {
                        // Нет больше данных
                        _uiState.value = currentState.copy(
                            hasMoreData = false,
                            isLoadingMore = false
                        )
                    }
                } catch (e: Exception) {
                    // При ошибке убираем индикатор
                    _uiState.value = currentState.copy(isLoadingMore = false)
                }
            }
        }
    }

    fun retry() {
        loadInitialImages()
    }
}

// Вспомогательная функция для имитации задержки
private suspend fun delay(ms: Long) {
    kotlinx.coroutines.delay(ms)
}