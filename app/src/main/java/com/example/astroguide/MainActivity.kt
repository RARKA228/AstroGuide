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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var currentScreen by remember { mutableStateOf("MAIN") }
            var selectedPlanetName by remember { mutableStateOf("") }
            val context = LocalContext.current

            when (currentScreen) {
                "MAIN" -> {
                    val glSurfaceView = remember { MyGLSurfaceView(context) }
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
                    // Заглушка, реализуем в Шаге 6
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Button(onClick = { currentScreen = "MAIN" }) { Text("Назад") }
                        Text("Информация о $selectedPlanetName")
                    }
                }
            }
        }
    }
}
