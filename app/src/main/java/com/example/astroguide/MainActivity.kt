package com.example.astroguide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.astroguide.opengl.MyGLSurfaceView
import com.example.astroguide.opengl.MoonGLSurfaceView
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.astroguide.opengl.PlanetGLSurfaceView
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var currentScreen by remember { mutableStateOf("MAIN") }
            var selectedPlanetName by remember { mutableStateOf("") }
            val context = LocalContext.current

            val glSurfaceView = remember { MyGLSurfaceView(context) }

            when (currentScreen) {
                "MAIN" -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AndroidView(factory = { glSurfaceView }, modifier = Modifier.fillMaxSize())
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Button(onClick = { glSurfaceView.getRenderer().selectPrevious() }) { Text("Влево") }
                            Button(onClick = {
                                val selected = glSurfaceView.getRenderer().getSelectedBodyName()
                                if (selected == "MOON") {
                                    currentScreen = "MOON_INFO"
                                } else {
                                    selectedPlanetName = selected
                                    currentScreen = "INFO"
                                }
                            }) { Text("Информация") }
                            Button(onClick = { glSurfaceView.getRenderer().selectNext() }) { Text("Вправо") }
                        }
                    }
                }
                "MOON_INFO" -> {
                    val moonSurfaceView = remember { MoonGLSurfaceView(context) }
                    Box(modifier = Modifier.fillMaxSize()) {
                        AndroidView(factory = { moonSurfaceView }, modifier = Modifier.fillMaxSize())
                        Button(
                            onClick = { currentScreen = "MAIN" },
                            modifier = Modifier.padding(16.dp).align(Alignment.TopStart)
                        ) { Text("Назад") }
                    }
                }
                "INFO" -> {
                    val descriptions = mapOf(
                        "MERCURY" to Pair("Меркурий", "Ближайшая к Солнцу планета. Самая маленькая планета земной группы."),
                        "VENUS" to Pair("Венера", "Вторая планета от Солнца. Имеет очень плотную атмосферу."),
                        "EARTH" to Pair("Земля", "Третья планета от Солнца. Наш дом."),
                        "MARS" to Pair("Марс", "Четвертая планета от Солнца. Известна как 'Красная планета'."),
                        "JUPITER" to Pair("Юпитер", "Крупнейшая планета Солнечной системы. Газовый гигант."),
                        "SATURN" to Pair("Сатурн", "Шестая планета. Известна своей потрясающей системой колец."),
                        "URANUS" to Pair("Уран", "Седьмая планета. Ледяной гигант, вращающийся 'на боку'."),
                        "NEPTUNE" to Pair("Нептун", "Восьмая планета от Солнца. Самая дальняя планета системы.")
                    )
                    val images = mapOf(
                        "MERCURY" to R.drawable.mercury,
                        "VENUS" to R.drawable.venus,
                        "EARTH" to R.drawable.earth,
                        "MARS" to R.drawable.mars,
                        "JUPITER" to R.drawable.jupiter,
                        "SATURN" to R.drawable.saturn,
                        "URANUS" to R.drawable.uranus,
                        "NEPTUNE" to R.drawable.neptune
                    )

                    val planetData = descriptions[selectedPlanetName] ?: Pair("Неизвестно", "Нет данных")
                    val imageRes = images[selectedPlanetName] ?: R.drawable.sun

                    // Основной контейнер, занимающий весь экран
                    Box(modifier = Modifier.fillMaxSize()) {

                        // 1. Слой: 3D Модель на весь экран
                        val planetSurfaceView = remember(imageRes) { PlanetGLSurfaceView(context, imageRes) }
                        AndroidView(
                            factory = { planetSurfaceView },
                            modifier = Modifier.fillMaxSize()
                        )

                        // 2. Слой: Кнопка "Назад" в левом верхнем углу
                        Button(
                            onClick = { currentScreen = "MAIN" },
                            modifier = Modifier
                                .padding(16.dp)
                                .align(Alignment.TopStart)
                        ) {
                            Text("Назад")
                        }

                        // 3. Слой: Информационная карточка внизу экрана
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                                .fillMaxWidth()
                                // Фиолетовый полупрозрачный фон (цвет, альфа 70%) с закругленными углами
                                .background(Color(0x996200EE), shape = RoundedCornerShape(16.dp))
                                .padding(24.dp), // Внутренний отступ текста от краев карточки
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = planetData.first,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White // Белый текст для контраста
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = planetData.second,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
