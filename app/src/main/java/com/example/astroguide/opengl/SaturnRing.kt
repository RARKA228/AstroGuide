package com.example.astroguide.opengl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.cos
import kotlin.math.sin

class SaturnRing {
    private val vertexBuffer: FloatBuffer
    private val texBuffer: FloatBuffer
    private val numVertices: Int

    // Шейдеры
    private val vertexShaderCode = """
        uniform mat4 uMVPMatrix;
        attribute vec4 vPosition;
        attribute vec2 aTexCoord;
        varying vec2 vTexCoord;
        void main() {
            gl_Position = uMVPMatrix * vPosition;
            vTexCoord = aTexCoord;
        }
    """.trimIndent()

    private val fragmentShaderCode = """
        precision mediump float;
        varying vec2 vTexCoord;
        uniform sampler2D uTexture;
        void main() {
            vec4 texColor = texture2D(uTexture, vTexCoord);
            // Если текстура черная или прозрачная — убираем пиксель
            if (texColor.a < 0.1 || (texColor.r < 0.05 && texColor.g < 0.05 && texColor.b < 0.05)) {
                discard;
            }
            gl_FragColor = texColor;
        }
    """.trimIndent()

    private var mProgram: Int

    init {
        val segments = 60 // Плавность круга
        numVertices = (segments + 1) * 2

        val vertices = FloatArray(numVertices * 3)
        val texCoords = FloatArray(numVertices * 2)

        val innerRadius = 0.7f // Дырка внутри
        val outerRadius = 1.3f // Внешний край

        var vIdx = 0
        var tIdx = 0

        for (i in 0..segments) {
            val angle = 2.0 * Math.PI * i / segments
            val x = cos(angle).toFloat()
            val z = sin(angle).toFloat()

            // Внутренняя точка (ближе к планете)
            vertices[vIdx++] = x * innerRadius
            vertices[vIdx++] = 0f
            vertices[vIdx++] = z * innerRadius
            texCoords[tIdx++] = 0f // Левый край текстуры
            texCoords[tIdx++] = i.toFloat() / segments

            // Внешняя точка
            vertices[vIdx++] = x * outerRadius
            vertices[vIdx++] = 0f
            vertices[vIdx++] = z * outerRadius
            texCoords[tIdx++] = 1f // Правый край текстуры
            texCoords[tIdx++] = i.toFloat() / segments
        }

        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4).run {
            order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(vertices); position(0) }
        }
        texBuffer = ByteBuffer.allocateDirect(texCoords.size * 4).run {
            order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(texCoords); position(0) }
        }

        // Компиляция шейдеров
        val vertexShader = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also {
            GLES20.glShaderSource(it, vertexShaderCode)
            GLES20.glCompileShader(it)
        }
        val fragmentShader = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also {
            GLES20.glShaderSource(it, fragmentShaderCode)
            GLES20.glCompileShader(it)
        }
        mProgram = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vertexShader)
            GLES20.glAttachShader(it, fragmentShader)
            GLES20.glLinkProgram(it)
        }
    }

    fun draw(mvpMatrix: FloatArray, textureId: Int) {
        GLES20.glUseProgram(mProgram)

        // ВКЛЮЧАЕМ ПРОЗРАЧНОСТЬ
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        // Маска глубины false позволяет планете просвечивать сквозь щели колец правильно
        GLES20.glDepthMask(false)

        val posHandle = GLES20.glGetAttribLocation(mProgram, "vPosition")
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer)

        val texHandle = GLES20.glGetAttribLocation(mProgram, "aTexCoord")
        GLES20.glEnableVertexAttribArray(texHandle)
        GLES20.glVertexAttribPointer(texHandle, 2, GLES20.GL_FLOAT, false, 0, texBuffer)

        val matrixHandle = GLES20.glGetUniformLocation(mProgram, "uMVPMatrix")
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, mvpMatrix, 0)

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)

        // Рисуем кольцевой стрип
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, numVertices)

        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisableVertexAttribArray(texHandle)
        GLES20.glDepthMask(true)
        GLES20.glDisable(GLES20.GL_BLEND)
    }
}