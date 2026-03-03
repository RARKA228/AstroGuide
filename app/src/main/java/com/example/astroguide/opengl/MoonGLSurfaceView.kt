
package com.example.astroguide.opengl

import android.content.Context
import android.opengl.GLSurfaceView

class MoonGLSurfaceView(context: Context) : GLSurfaceView(context) {
    init {
        setEGLContextClientVersion(2)
        setRenderer(MoonGLRenderer(context))
        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
    }
}
