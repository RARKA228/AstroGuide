package com.example.astroguide.data

data class NewsItem(
    val id: Int,
    val content: String,
    var likes: Int = 0
)