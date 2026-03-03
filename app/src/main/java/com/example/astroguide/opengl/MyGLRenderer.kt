package com.example.astroguide.opengl

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import com.example.astroguide.R

class MyGLRenderer(private val context: Context) : GLSurfaceView.Renderer {

    private lateinit var mSphere: TexturedSphere
    private lateinit var mSquare: Square

    private lateinit var mRing: SaturnRing
    private var tSaturnRings = 0
    private var tSun = 0
    private var tMercury = 0
    private var tVenus = 0
    private var tEarth = 0
    private var tMoon = 0
    private var tMars = 0
    private var tJupiter = 0
    private var tSaturn = 0
    private var tUranus = 0
    private var tNeptune = 0
    private var tGalaxy = 0

    private val vPMatrix = FloatArray(16)
    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private var orbitAngle = 0f

    override fun onSurfaceCreated(unused: GL10, config: EGLConfig) {
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        mSphere = TexturedSphere(40, 40)
        mSquare = Square()
        mRing = SaturnRing()
        tSaturnRings = TextureUtils.loadTexture(context, R.drawable.saturn_rings) // Нужен PNG с прозрачностью!

        // Загрузка текстур (убедись, что файлы в res/drawable есть)
        tSun     = TextureUtils.loadTexture(context, R.drawable.sun)
        tMercury = TextureUtils.loadTexture(context, R.drawable.mercury)
        tVenus   = TextureUtils.loadTexture(context, R.drawable.venus)
        tEarth   = TextureUtils.loadTexture(context, R.drawable.earth)
        tMoon    = TextureUtils.loadTexture(context, R.drawable.moon)
        tMars    = TextureUtils.loadTexture(context, R.drawable.mars)
        tJupiter = TextureUtils.loadTexture(context, R.drawable.jupiter)
        tSaturn  = TextureUtils.loadTexture(context, R.drawable.saturn)
        tUranus  = TextureUtils.loadTexture(context, R.drawable.uranus)
        tNeptune = TextureUtils.loadTexture(context, R.drawable.neptune)
        tGalaxy  = TextureUtils.loadTexture(context, R.drawable.galaxy)
    }

    override fun onSurfaceChanged(unused: GL10, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio: Float = width.toFloat() / height.toFloat()
        // Frustum определяет "пирамиду" видимости.
        Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1f, 1f, 2f, 300f)
    }

    override fun onDrawFrame(unused: GL10) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // --- КАМЕРА: СМОТРИМ СТРОГО В ЦЕНТР ---
        // Мы стоим в (0, 15, 40) и смотрим в (0, 0, 0)
        Matrix.setLookAtM(viewMatrix, 0, 0f, 15f, 40f, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vPMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        // 1. ФОН ГАЛАКТИКИ (всегда сзади)
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        val backgroundMatrix = vPMatrix.clone()
        Matrix.translateM(backgroundMatrix, 0, 0f, 0f, -50f)
        Matrix.scaleM(backgroundMatrix, 0, 100f, 100f, 1f)
        mSquare.draw(backgroundMatrix, tGalaxy)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        // 2. СОЛНЕЧНАЯ СИСТЕМА
        orbitAngle += 0.4f

        // СОЛНЦЕ В ЦЕНТРЕ (дистанция 0)
        drawBody(vPMatrix, orbitAngle * 0.1f, 0f, 3.5f, tSun)

        // ПЛАНЕТЫ ВОКРУГ
        drawBody(vPMatrix, orbitAngle * 4.0f, 6.0f, 0.4f, tMercury)
        drawBody(vPMatrix, orbitAngle * 1.5f, 9.0f, 0.7f, tVenus)

        // ЗЕМЛЯ И ЛУНА
        val earthPos = drawBody(vPMatrix, orbitAngle * 1.0f, 13.0f, 0.8f, tEarth)
        drawMoon(earthPos, orbitAngle * 5.0f)

        drawBody(vPMatrix, orbitAngle * 0.5f, 17.0f, 0.6f, tMars)
        drawBody(vPMatrix, orbitAngle * 0.2f, 24.0f, 2.2f, tJupiter)
        // Сатурн
        val saturnPos = drawBody(vPMatrix, orbitAngle * 0.15f, 30.0f, 1.8f, tSaturn)
        drawSaturnRings(saturnPos, orbitAngle * 0.15f)
        drawBody(vPMatrix, orbitAngle * 0.1f, 35.0f, 1.3f, tUranus)
        drawBody(vPMatrix, orbitAngle * 0.08f, 40.0f, 1.3f, tNeptune)
    }

    private fun drawBody(mvp: FloatArray, angle: Float, dist: Float, size: Float, textureId: Int): FloatArray {
        val mat = mvp.clone()
        // Орбитальное вращение
        Matrix.rotateM(mat, 0, angle, 0f, 1f, 0f)
        // Смещение от центра Солнца
        Matrix.translateM(mat, 0, dist, 0f, 0f)

        val planetPos = mat.clone() // Позиция для спутников (Луны)

        // Вращение вокруг своей оси
        Matrix.rotateM(mat, 0, angle * 2f, 0f, 1f, 0f)
        Matrix.scaleM(mat, 0, size, size, size)

        mSphere.draw(mat, textureId)
        return planetPos
    }

    private fun drawMoon(earthMatrix: FloatArray, angle: Float) {
        val mat = earthMatrix.clone()
        // ВРАЩЕНИЕ ПЕРПЕНДИКУЛЯРНО ЭКЛИПТИКЕ (вокруг оси X или Z)
        // Плоскость эклиптики у нас X-Z, значит перпендикулярно — это вращение в плоскости Y
        Matrix.rotateM(mat, 0, angle, 1f, 0f, 0f) // Вращаем по оси X
        Matrix.translateM(mat, 0, 0f, 2.0f, 0f)   // Луна летает "вверх-вниз" относительно Земли
        Matrix.scaleM(mat, 0, 0.25f, 0.25f, 0.25f)
        mSphere.draw(mat, tMoon)
    }

    private fun drawSaturnRings(saturnMatrix: FloatArray, angle: Float) {
        val mat = saturnMatrix.clone()
        // Теперь кольцо уже лежит горизонтально в своих координатах
        Matrix.rotateM(mat, 0, 25f, 0f, 0f, 1f) // Наклон оси
        Matrix.scaleM(mat, 0, 3.5f, 3.5f, 3.5f)
        mRing.draw(mat, tSaturnRings)
    }
}