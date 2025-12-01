package com.example.middle.data

import kotlinx.coroutines.delay

data class ImageItem(
    val id: Int,
    val title: String,
    val imageUrl: String
)

class ImageRepository {
    // Полный список тестовых изображений (для имитации API)
    private val allImages = listOf(
        ImageItem(
            id = 1,
            title = "Красивый пейзаж",
            imageUrl = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        ),
        ImageItem(
            id = 2,
            title = "Горный вид",
            imageUrl = "https://images.unsplash.com/photo-1464278533981-50106e6176b1?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        ),
        ImageItem(
            id = 3,
            title = "Озеро в горах",
            imageUrl = "https://images.unsplash.com/photo-1464822759849-deb9df5e1e46?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        ),
        ImageItem(
            id = 4,
            title = "Лесная тропа",
            imageUrl = "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        ),
        ImageItem(
            id = 5,
            title = "Пляж на закате",
            imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        ),
        ImageItem(
            id = 6,
            title = "Зимний лес",
            imageUrl = "https://images.unsplash.com/photo-1455218873509-8097305ee378?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        ),
        ImageItem(
            id = 7,
            title = "Пустынный пейзаж",
            imageUrl = "https://images.unsplash.com/photo-1509316785289-025f5b846b35?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        ),
        ImageItem(
            id = 8,
            title = "Водопад",
            imageUrl = "https://images.unsplash.com/photo-1512273222628-4daea6e55abb?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        ),
        ImageItem(
            id = 9,
            title = "Осенний парк",
            imageUrl = "https://images.unsplash.com/photo-1506905925346-21bda4d32df4?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        ),
        ImageItem(
            id = 10,
            title = "Скалистый берег",
            imageUrl = "https://images.unsplash.com/photo-1501854140801-50d01698950b?ixlib=rb-4.0.3&auto=format&fit=crop&w=1000&q=80"
        )
    )

    suspend fun getImages(page: Int, limit: Int = 3): List<ImageItem> {
        delay(1500) // Имитация задержки сети

        val startIndex = (page - 1) * limit
        val endIndex = startIndex + limit

        return if (startIndex < allImages.size) {
            allImages.subList(startIndex, minOf(endIndex, allImages.size))
        } else {
            emptyList()
        }
    }

    // Метод для проверки, есть ли еще данные
    suspend fun hasMoreData(page: Int, limit: Int = 3): Boolean {
        val startIndex = (page - 1) * limit
        return startIndex < allImages.size
    }
}