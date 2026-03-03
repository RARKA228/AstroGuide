package com.example.astroguide.opengl

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.astroguide.R
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class MyGLRenderer(private val context: Context) : GLSurfaceView.Renderer {

    // --- НОВЫЕ СВОЙСТВА ---
    private lateinit var mCube: Cube
    private val selectionColor = floatArrayOf(0.0f, 0.5f, 1.0f, 0.4f) // Желтый, 40% непрозрачности

    // Список объектов, которые можно выбрать
    private enum class SelectableBody {
        MERCURY, VENUS, EARTH, MOON, MARS, JUPITER, SATURN, URANUS, NEPTUNE
    }
    private val selectableBodies = SelectableBody.values()
    var selectedBodyIndex = 0
        private set

    // Класс для хранения информации об отрисованном объекте
    private data class BodyRenderInfo(val matrix: FloatArray, val size: Float)
    // --- КОНЕЦ НОВЫХ СВОЙСТВ ---

    private lateinit var mSphere: TexturedSphere
    private lateinit var mSquare: Square
    private lateinit var mRing: SaturnRing

    private lateinit var mWaveSphere: WaveSphere

    private lateinit var mBlackHole: BlackHole
    private var blackHoleX = -30f
    private var systemTime = 0f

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
        mCube = Cube() // Инициализируем куб
        mWaveSphere = WaveSphere(50, 50) // 50x50 для плавности волн
        mBlackHole = BlackHole()

        tSaturnRings = TextureUtils.loadTexture(context, R.drawable.saturn_rings)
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
        Matrix.frustumM(projectionMatrix, 0, -ratio, ratio, -1f, 1f, 2f, 300f)
    }

    override fun onDrawFrame(unused: GL10) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        Matrix.setLookAtM(viewMatrix, 0, 0f, 15f, 40f, 0f, 0f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vPMatrix, 0, projectionMatrix, 0, viewMatrix, 0)

        // 1. ФОН ГАЛАКТИКИ
        GLES20.glDisable(GLES20.GL_DEPTH_TEST)
        val backgroundMatrix = vPMatrix.clone()
        Matrix.translateM(backgroundMatrix, 0, 0f, 0f, -50f)
        Matrix.scaleM(backgroundMatrix, 0, 100f, 100f, 1f)
        mSquare.draw(backgroundMatrix, tGalaxy)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)

        blackHoleX += 0.05f // Скорость полета
        if (blackHoleX > 30f) blackHoleX = -30f

        val bhMatrix = vPMatrix.clone()
        android.opengl.Matrix.translateM(bhMatrix, 0, blackHoleX, 5f, -10f) // Летит чуть выше центра
        android.opengl.Matrix.scaleM(bhMatrix, 0, 4f, 4f, 1f)
        mBlackHole.draw(bhMatrix)
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        // 2. СОЛНЕЧНАЯ СИСТЕМА
        orbitAngle += 0.4f
        systemTime += 0.03f
        val bodyInfos = mutableMapOf<SelectableBody, BodyRenderInfo>()

        // СОЛНЦЕ В ЦЕНТРЕ
        drawBody(vPMatrix, orbitAngle * 0.1f, 0f, 3.5f, tSun)

        // ПЛАНЕТЫ ВОКРУГ (и сохранение их позиций)
        val mercurySize = 0.4f
        bodyInfos[SelectableBody.MERCURY] = BodyRenderInfo(drawBody(vPMatrix, orbitAngle * 4.0f, 6.0f, mercurySize, tMercury), mercurySize)

        val venusSize = 0.7f
        bodyInfos[SelectableBody.VENUS] = BodyRenderInfo(drawBody(vPMatrix, orbitAngle * 1.5f, 9.0f, venusSize, tVenus), venusSize)

        val earthSize = 0.8f
        val earthPos = drawBody(vPMatrix, orbitAngle * 1.0f, 13.0f, earthSize, tEarth)
        bodyInfos[SelectableBody.EARTH] = BodyRenderInfo(earthPos, earthSize)

        val moonSize = 0.25f
        bodyInfos[SelectableBody.MOON] = BodyRenderInfo(drawMoon(earthPos, orbitAngle * 5.0f), moonSize)

        val marsSize = 0.6f
        bodyInfos[SelectableBody.MARS] = BodyRenderInfo(drawBody(vPMatrix, orbitAngle * 0.5f, 17.0f, marsSize, tMars), marsSize)

        val jupiterSize = 2.2f
        bodyInfos[SelectableBody.JUPITER] = BodyRenderInfo(drawBody(vPMatrix, orbitAngle * 0.2f, 24.0f, jupiterSize, tJupiter), jupiterSize)

        val saturnSize = 1.8f
        val saturnPos = drawBody(vPMatrix, orbitAngle * 0.15f, 30.0f, saturnSize, tSaturn)
        bodyInfos[SelectableBody.SATURN] = BodyRenderInfo(saturnPos, saturnSize)
        drawSaturnRings(saturnPos, orbitAngle * 0.15f)

        val uranusSize = 1.3f
        bodyInfos[SelectableBody.URANUS] = BodyRenderInfo(drawBody(vPMatrix, orbitAngle * 0.1f, 35.0f, uranusSize, tUranus), uranusSize)

        //val neptuneSize = 1.3f
        //bodyInfos[SelectableBody.NEPTUNE] = BodyRenderInfo(drawBody(vPMatrix, orbitAngle * 0.08f, 40.0f, neptuneSize, tNeptune), neptuneSize)

        val neptuneSize = 1.3f
        bodyInfos[SelectableBody.NEPTUNE] = BodyRenderInfo(drawWaveBody(vPMatrix, orbitAngle * 0.08f, 40.0f, neptuneSize, tNeptune, systemTime), neptuneSize)

        drawSelectionCube(bodyInfos)
    }

    private fun drawBody(mvp: FloatArray, angle: Float, dist: Float, size: Float, textureId: Int): FloatArray {
        val mat = mvp.clone()
        Matrix.rotateM(mat, 0, angle, 0f, 1f, 0f)
        Matrix.translateM(mat, 0, dist, 0f, 0f)
        val planetPos = mat.clone()
        Matrix.rotateM(mat, 0, angle * 2f, 0f, 1f, 0f)
        Matrix.scaleM(mat, 0, size, size, size)
        mSphere.draw(mat, textureId)
        return planetPos
    }

    // ИЗМЕНЕНО: теперь функция возвращает матрицу позиции Луны
    private fun drawMoon(earthMatrix: FloatArray, angle: Float): FloatArray {
        val mat = earthMatrix.clone()
        Matrix.rotateM(mat, 0, angle, 1f, 0f, 0f)
        Matrix.translateM(mat, 0, 0f, 2.0f, 0f)
        val moonPos = mat.clone() // Сохраняем позицию до масштабирования
        Matrix.scaleM(mat, 0, 0.25f, 0.25f, 0.25f)
        mSphere.draw(mat, tMoon)
        return moonPos // Возвращаем позицию
    }

    private fun drawSaturnRings(saturnMatrix: FloatArray, angle: Float) {
        val mat = saturnMatrix.clone()
        Matrix.rotateM(mat, 0, 25f, 0f, 0f, 1f)
        Matrix.scaleM(mat, 0, 3.5f, 3.5f, 3.5f)
        mRing.draw(mat, tSaturnRings)
    }

    // --- НОВАЯ ФУНКЦИЯ: Отрисовка куба выбора ---
    private fun drawSelectionCube(bodyInfos: Map<SelectableBody, BodyRenderInfo>) {
        val selectedKey = selectableBodies[selectedBodyIndex]
        val info = bodyInfos[selectedKey] ?: return

        val cubeMatrix = info.matrix.clone()
        val scaleFactor = info.size * 2.2f
        Matrix.scaleM(cubeMatrix, 0, scaleFactor, scaleFactor, scaleFactor)

        // Расчет пульсации (оставляем старый, он плавный)
        val pulse = (Math.sin(System.currentTimeMillis() * 0.005).toFloat() + 1f) / 4f + 0.2f

        // --- МЕНЯЕМ ЗДЕСЬ: Футуристичный Циан (полный Green + полный Blue) ---
        // [R: 0.0f, G: 1.0f, B: 1.0f, A: pulse]
        val dynamicColor = floatArrayOf(0.0f, 1.0f, 1.0f, pulse)

        mCube.draw(cubeMatrix, dynamicColor)
    }

    // --- НОВЫЕ ПУБЛИЧНЫЕ МЕТОДЫ для кнопок ---
    fun selectNext() {
        selectedBodyIndex = (selectedBodyIndex + 1) % selectableBodies.size
    }

    fun selectPrevious() {
        selectedBodyIndex = if (selectedBodyIndex > 0) {
            selectedBodyIndex - 1
        } else {
            selectableBodies.size - 1
        }
    }

    fun getSelectedBodyName(): String {
        return selectableBodies[selectedBodyIndex].name
    }
    private fun drawWaveBody(mvp: FloatArray, angle: Float, dist: Float, size: Float, textureId: Int, time: Float): FloatArray {
        val mat = mvp.clone()
        Matrix.rotateM(mat, 0, angle, 0f, 1f, 0f)
        Matrix.translateM(mat, 0, dist, 0f, 0f)
        val planetPos = mat.clone()
        Matrix.rotateM(mat, 0, angle * 2f, 0f, 1f, 0f)
        Matrix.scaleM(mat, 0, size, size, size)
        mWaveSphere.draw(mat, textureId, time)
        return planetPos
    }


}
