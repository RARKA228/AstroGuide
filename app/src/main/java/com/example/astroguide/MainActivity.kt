package com.example.astroguide

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.astroguide.opengl.MyGLSurfaceView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            // remember {} гарантирует, что View не будет пересоздаваться при рекомпозиции
            val glSurfaceView = remember { MyGLSurfaceView(context) }

            Box(modifier = Modifier.fillMaxSize()) {
                // Наш OpenGL View
                AndroidView(
                    factory = { glSurfaceView },
                    modifier = Modifier.fillMaxSize()
                )

                // Ряд с кнопками, выровненный по нижнему краю
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Button(onClick = { glSurfaceView.getRenderer().selectPrevious() }) {
                        Text("Влево")
                    }
                    Button(onClick = { /* TODO: Логика для пункта 5 */ }) {
                        Text("Информация")
                    }
                    Button(onClick = { glSurfaceView.getRenderer().selectNext() }) {
                        Text("Вправо")
                    }
                }
            }
        }
    }
}
