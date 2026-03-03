package com.example.astroguide.opengl

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class PlanetGLRenderer(private val context: Context, private val textureResId: Int) : GLSurfaceView.Renderer {
    // ИСПОЛЬЗУЕМ PhongSphere ВМЕСТО TexturedSphere
    private lateinit var mPhongSphere: PhongSphere
    private var textureId = 0
    private val vPMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private var angle = 0f

    override fun onSurfaceCreated(unused: GL10, config: EGLConfig) {
        // Делаем фон темным, как у Луны, чтобы тени смотрелись контрастно и реалистично
        GLES20.glClearColor(0.05f, 0.05f, 0.05f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        // Инициализируем сферу с освещением
        mPhongSphere = PhongSphere(50, 50)
        textureId = TextureUtils.loadTexture(context, textureResId)
    }

    override fun onSurfaceChanged(unused: GL10, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio: Float = width.toFloat() / height.toFloat()
        Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1f, 1f, 2f, 10f)
    }

    override fun onDrawFrame(unused: GL10) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Позиция камеры (наблюдателя)
        val viewX = 0f
        val viewY = 0f
        val viewZ = 3.2f
        Matrix.setLookAtM(viewMatrix, 0, viewX, viewY, viewZ, 0f, 0f, 0f, 0f, 1f, 0f)

        // Вращаем планету
        angle += 0.4f
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.rotateM(modelMatrix, 0, 23.5f, 1f, 0f, 0f) // Наклон оси
        Matrix.rotateM(modelMatrix, 0, angle, 0f, 1f, 0f) // Вращение

        Matrix.multiplyMM(vPMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        val mvpMatrix = FloatArray(16)
        Matrix.multiplyMM(mvpMatrix, 0, vPMatrix, 0, modelMatrix, 0)

        // Настраиваем свет (как у Луны - источник света справа сверху)
        val lightPos = floatArrayOf(3f, 3f, 3f)
        val viewPos = floatArrayOf(viewX, viewY, viewZ)

        // Рисуем сферу с применением модели Фонга
        mPhongSphere.draw(mvpMatrix, modelMatrix, textureId, lightPos, viewPos)
    }
}
