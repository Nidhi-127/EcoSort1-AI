package com.example.ecosortai.model

data class WasteItem(
    val item: String,
    val category: String, // Recycle|Compost|Landfill|Special
    val binType: String,
    val instructions: String,
    val impact: String,
    val description: String
)

data class CommunityPost(
    val id: String = "",
    val userName: String = "",
    val userPhoto: String? = null,
    val itemSorted: String = "",
    val category: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likes: Int = 0,
    val commentsCount: Int = 0
)

data class UserProfile(
    val uid: String,
    val name: String,
    val email: String,
    val photoUrl: String?,
    val totalItemsSorted: Int = 0,
    val co2SavedKg: Float = 0f,
    val dailyStreak: Int = 0
)

data class BinLocation(
    val id: String = "",
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val type: String = "Recycle", // Compost | Hazardous | Glass | E-Waste | Recycle
    val address: String = "",
    val distanceKm: Double = 0.0
)

data class PostComment(
    val id: String = "",
    val authorName: String = "",
    val authorPhoto: String? = null,
    val content: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

