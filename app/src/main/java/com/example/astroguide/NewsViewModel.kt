package com.example.astroguide

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class NewsViewModel : ViewModel() {
    private val allNews = List(10) { i ->
        NewsItem(id = i, content = "Космическая новость №${i + 1}: Исследования продолжаются!")
    }

    // Список из 4 новостей, которые сейчас на экране [cite: 4]
    val displayedNews = mutableStateListOf<NewsItem>()

    init {
        // Изначально берем первые 4
        displayedNews.addAll(allNews.take(4))
        startRotation()
    }

    // Логика обновления: каждые 5 секунд меняем одну случайную новость [cite: 6]
    private fun startRotation() {
        viewModelScope.launch {
            while (true) {
                delay(5000)
                val indexToReplace = Random.nextInt(4) // Какую четверть меняем
                var nextNews: NewsItem

                // Ищем новость, которой еще нет на экране
                do {
                    nextNews = allNews[Random.nextInt(10)]
                } while (displayedNews.contains(nextNews))

                displayedNews[indexToReplace] = nextNews
            }
        }
    }

    fun onLikeClick(index: Int) {
        val item = displayedNews[index]
        // Создаем копию с обновленным лайком, чтобы Compose увидел изменения
        displayedNews[index] = item.copy(likes = item.likes + 1)
    }
}