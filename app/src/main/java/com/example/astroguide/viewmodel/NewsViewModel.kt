package com.example.astroguide.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.astroguide.data.NewsItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class NewsViewModel : ViewModel() {
    private val allNews = List(10) { i ->
        NewsItem(id = i, content = "Космическая новость №${i + 1}: Исследования продолжаются!")
    }

    val displayedNews = mutableStateListOf<NewsItem>()

    init {
        displayedNews.addAll(allNews.take(4))
        startRotation()
    }
    private fun startRotation() {
        viewModelScope.launch {
            while (true) {
                delay(5000)
                val indexToReplace = Random.Default.nextInt(4)
                var nextNews: NewsItem
                do {
                    nextNews = allNews[Random.Default.nextInt(10)]
                } while (displayedNews.contains(nextNews))

                displayedNews[indexToReplace] = nextNews
            }
        }
    }

    fun onLikeClick(index: Int) {
        val item = displayedNews[index]
        displayedNews[index] = item.copy(likes = item.likes + 1)
    }
}