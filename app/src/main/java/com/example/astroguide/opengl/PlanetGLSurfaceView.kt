package com.example.astroguide.opengl

import android.content.Context
import android.opengl.GLSurfaceView

class PlanetGLSurfaceView(context: Context, textureResId: Int) : GLSurfaceView(context) {
    init {
        setEGLContextClientVersion(2)
        // Передаем текстуру нужной планеты в рендерер
        setRenderer(PlanetGLRenderer(context, textureResId))
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
    }
}
