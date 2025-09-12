package com.example.whatsappstatussaver.data

data class StatusItem(
    val id: String,
    val imageUrl: String,
    val isVideo: Boolean = false,
    val isSaved: Boolean = false,
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

// Dummy data for the app
object DummyData {
    val statusItems = listOf(
        StatusItem(
            id = "1",
            imageUrl = "https://source.unsplash.com/random/400x600/?nature",
            isVideo = false
        ),
        StatusItem(
            id = "2",
            imageUrl = "https://source.unsplash.com/random/400x600/?city",
            isVideo = false
        ),
        StatusItem(
            id = "3",
            imageUrl = "https://source.unsplash.com/random/400x600/?travel",
            isVideo = true
        ),
        StatusItem(
            id = "4",
            imageUrl = "https://source.unsplash.com/random/400x600/?tech",
            isVideo = false
        ),
        StatusItem(
            id = "5",
            imageUrl = "https://source.unsplash.com/random/400x600/?abstract",
            isVideo = false
        ),
        StatusItem(
            id = "6",
            imageUrl = "https://source.unsplash.com/random/400x600/?mountain",
            isVideo = true
        ),
        StatusItem(
            id = "7",
            imageUrl = "https://source.unsplash.com/random/400x600/?beach",
            isVideo = false
        ),
        StatusItem(
            id = "8",
            imageUrl = "https://source.unsplash.com/random/400x600/?art",
            isVideo = false
        ),
        StatusItem(
            id = "9",
            imageUrl = "https://source.unsplash.com/random/400x600/?night",
            isVideo = true
        ),
        StatusItem(
            id = "10",
            imageUrl = "https://source.unsplash.com/random/400x600/?landscape",
            isVideo = false
        )
    )
    
    val savedStatusItems = listOf(
        StatusItem(
            id = "saved_1",
            imageUrl = "https://source.unsplash.com/random/400x600/?nature",
            isVideo = false,
            isSaved = true,
            isFavorite = true
        ),
        StatusItem(
            id = "saved_2",
            imageUrl = "https://source.unsplash.com/random/400x600/?city",
            isVideo = false,
            isSaved = true
        ),
        StatusItem(
            id = "saved_3",
            imageUrl = "https://source.unsplash.com/random/400x600/?travel",
            isVideo = true,
            isSaved = true
        )
    )
}


