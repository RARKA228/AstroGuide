package com.example.astroguide.opengl

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.astroguide.R
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class MyGLRenderer(private val context: Context) : GLSurfaceView.Renderer {
    private lateinit var mSquare: Square
    private lateinit var mCube: Cube
    private var textureId: Int = 0

    private val vPMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val backgroundMatrix = FloatArray(16)

    override fun onSurfaceCreated(unused: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0f, 0f, 0f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        mSquare = Square()
        mCube = Cube()
        textureId = TextureUtils.loadTexture(context, R.drawable.galaxy)
    }
    private var angle = 0f // Добавь переменную в начало класса

    override fun onDrawFrame(unused: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        Matrix.setLookAtM(viewMatrix, 0, 0f, 0f, 3f, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vPMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        // 1. Отрисовка ФОНА (Квадрат)
        val bgMatrix = vPMatrix.clone()
        Matrix.translateM(bgMatrix, 0, 0f, 0f, -5f)
        Matrix.scaleM(bgMatrix, 0, 10f, 10f, 1f)
        mSquare.draw(bgMatrix, textureId)

        // 2. Отрисовка КУБА (с вращением и уменьшением)
        val cubeMatrix = vPMatrix.clone()
        angle += 1f // Увеличиваем угол каждый кадр
        Matrix.rotateM(cubeMatrix, 0, angle, 1f, 1f, 0f) // Вращаем вокруг осей X и Y
        Matrix.scaleM(cubeMatrix, 0, 0.5f, 0.5f, 0.5f) // Уменьшаем в 2 раза
        mCube.draw(cubeMatrix)
    }

    override fun onSurfaceChanged(unused: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio: Float = width.toFloat() / height
        Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1f, 1f, 3f, 10f)
    }
}