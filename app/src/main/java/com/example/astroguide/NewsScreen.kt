package com.example.astroguide

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun NewsScreen(viewModel: NewsViewModel) {
    // Сетка 2x2 [cite: 4]
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.weight(1f)) {
            NewsQuarter(viewModel, 0, Modifier.weight(1f))
            NewsQuarter(viewModel, 1, Modifier.weight(1f))
        }
        Row(modifier = Modifier.weight(1f)) {
            NewsQuarter(viewModel, 2, Modifier.weight(1f))
            NewsQuarter(viewModel, 3, Modifier.weight(1f))
        }
    }
}

@Composable
fun NewsQuarter(viewModel: NewsViewModel, index: Int, modifier: Modifier) {
    val news = viewModel.displayedNews.getOrNull(index) ?: return

    Column(
        modifier = modifier
            .fillMaxHeight()
            .border(0.5.dp, Color.Gray)
            .padding(8.dp)
    ) {
        // Контент новости (90%) [cite: 5]
        Box(modifier = Modifier.weight(0.9f).fillMaxWidth()) {
            Text(text = news.content, fontSize = 16.sp)
        }

        // Лайки (10%) [cite: 5]
        Box(
            modifier = Modifier
                .weight(0.1f)
                .fillMaxWidth()
                .clickable { viewModel.onLikeClick(index) },
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(text = "❤️ ${news.likes}", color = Color.Red)
        }
    }
}