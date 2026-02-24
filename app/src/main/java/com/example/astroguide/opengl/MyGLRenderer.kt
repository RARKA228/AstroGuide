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

    private var orbitAngle = 0f
    private var selfRotationAngle = 0f
    private var moonAngle = 0f

    // Цвета (RGBA)
    private val cSun     = floatArrayOf(1.0f, 0.8f, 0.0f, 1.0f)
    private val cMercury = floatArrayOf(0.7f, 0.7f, 0.7f, 1.0f)
    private val cVenus   = floatArrayOf(0.9f, 0.7f, 0.3f, 1.0f)
    private val cEarth   = floatArrayOf(0.1f, 0.5f, 1.0f, 1.0f)
    private val cMoon    = floatArrayOf(0.8f, 0.8f, 0.8f, 1.0f)
    private val cMars    = floatArrayOf(1.0f, 0.3f, 0.1f, 1.0f)
    private val cJupiter = floatArrayOf(0.8f, 0.6f, 0.4f, 1.0f)
    private val cSaturn  = floatArrayOf(0.9f, 0.8f, 0.5f, 1.0f)
    private val cUranus  = floatArrayOf(0.5f, 0.9f, 0.9f, 1.0f)
    private val cNeptune = floatArrayOf(0.2f, 0.3f, 0.9f, 1.0f)

    override fun onSurfaceCreated(unused: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0f, 0f, 0f, 1f)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        mSquare = Square()
        mCube = Cube()
        textureId = TextureUtils.loadTexture(context, R.drawable.galaxy)
    }

    override fun onDrawFrame(unused: GL10?) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        Matrix.setLookAtM(viewMatrix, 0, 0f, 12f, 22f, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vPMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        val bgMat = vPMatrix.clone()
        Matrix.translateM(bgMat, 0, 0f, 0f, -20f)
        Matrix.scaleM(bgMat, 0, 80f, 80f, 1f)
        mSquare.draw(bgMat, textureId)

        val sunMat = vPMatrix.clone()
        Matrix.rotateM(sunMat, 0, selfRotationAngle * 0.5f, 0f, 1f, 0f)
        Matrix.scaleM(sunMat, 0, 1.2f, 1.2f, 1.2f)
        mCube.draw(sunMat, cSun)

        drawPlanet(vPMatrix, orbitAngle * 2.0f, 2.0f, 0.15f, cMercury)
        drawPlanet(vPMatrix, orbitAngle * 1.5f, 3.0f, 0.22f, cVenus)

        val earthPos = drawPlanet(vPMatrix, orbitAngle * 1.0f, 4.2f, 0.3f, cEarth)

        val moonMat = earthPos.clone()
        Matrix.rotateM(moonMat, 0, moonAngle, 1f, 0f, 0f) // Вертикально
        Matrix.translateM(moonMat, 0, 1.2f, 0f, 0f)
        Matrix.rotateM(moonMat, 0, selfRotationAngle * 2f, 0f, 1f, 0f)
        Matrix.scaleM(moonMat, 0, 0.25f, 0.25f, 0.25f)
        mCube.draw(moonMat, cMoon)

        drawPlanet(vPMatrix, orbitAngle * 0.8f, 5.5f, 0.25f, cMars)
        drawPlanet(vPMatrix, orbitAngle * 0.5f, 7.2f, 0.65f, cJupiter)
        drawPlanet(vPMatrix, orbitAngle * 0.3f, 9.0f, 0.55f, cSaturn)
        drawPlanet(vPMatrix, orbitAngle * 0.2f, 10.5f, 0.45f, cUranus)
        drawPlanet(vPMatrix, orbitAngle * 0.15f, 12.0f, 0.45f, cNeptune)

        orbitAngle += 0.3f
        selfRotationAngle += 1.0f
        moonAngle += 2.0f
    }

    private fun drawPlanet(mvp: FloatArray, oAngle: Float, dist: Float, size: Float, color: FloatArray): FloatArray {
        val mat = mvp.clone()
        Matrix.rotateM(mat, 0, oAngle, 0f, 1f, 0f)
        Matrix.translateM(mat, 0, dist, 0f, 0f)
        val posMatrix = mat.clone()
        Matrix.rotateM(mat, 0, selfRotationAngle, 0f, 1f, 0f)
        Matrix.scaleM(mat, 0, size, size, size)
        mCube.draw(mat, color)
        return posMatrix
    }

    override fun onSurfaceChanged(unused: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height
        Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1f, 1f, 2f, 100f)
    }
}