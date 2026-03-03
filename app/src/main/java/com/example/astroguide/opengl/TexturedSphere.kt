package com.example.astroguide.opengl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

class TexturedSphere(rings: Int, sectors: Int) {
    private val vertexBuffer: FloatBuffer
    private val texBuffer: FloatBuffer
    private val drawListBuffer: ShortBuffer
    private val numIndices: Int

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
            gl_FragColor = texture2D(uTexture, vTexCoord);
        }
    """.trimIndent()

    private var program: Int

    init {
        val radius = 1.0f
        val vertices = ArrayList<Float>()
        val texCoords = ArrayList<Float>()
        val indices = ArrayList<Short>()

        // 1. ГЕНЕРАЦИЯ ТОЧЕК ШАРА (Математика)
        for (r in 0..rings) {
            val v = r.toFloat() / rings // Координата картинки V
            val phi = v * PI            // Угол по вертикали

            for (s in 0..sectors) {
                val u = s.toFloat() / sectors // Координата картинки U
                val theta = u * PI * 2f       // Угол по горизонтали (360 градусов)

                // Высчитываем X, Y, Z для каждой точки на поверхности шара
                val x = (cos(theta) * sin(phi)) * radius
                val y = cos(phi) * radius
                val z = (sin(theta) * sin(phi)) * radius

                vertices.add(x.toFloat())
                vertices.add(y.toFloat())
                vertices.add(z.toFloat())

                texCoords.add(u)
                texCoords.add(v)
            }
        }

        // 2. СОЕДИНЯЕМ ТОЧКИ В ТРЕУГОЛЬНИКИ
        for (r in 0 until rings) {
            for (s in 0 until sectors) {
                val first = (r * (sectors + 1) + s).toShort()
                val second = (first + sectors + 1).toShort()

                // Первый треугольник квадратика
                indices.add(first)
                indices.add(second)
                indices.add((first + 1).toShort())

                // Второй треугольник квадратика
                indices.add(second)
                indices.add((second + 1).toShort())
                indices.add((first + 1).toShort())
            }
        }
        numIndices = indices.size

        // 3. ПЕРЕДАЕМ ДАННЫЕ В ВИДЕОКАРТУ
        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4).run {
            order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(vertices.toFloatArray()); position(0) }
        }
        texBuffer = ByteBuffer.allocateDirect(texCoords.size * 4).run {
            order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(texCoords.toFloatArray()); position(0) }
        }
        drawListBuffer = ByteBuffer.allocateDirect(indices.size * 2).run {
            order(ByteOrder.nativeOrder()); asShortBuffer().apply { put(indices.toShortArray()); position(0) }
        }

        // 4. СОБИРАЕМ ШЕЙДЕРНУЮ ПРОГРАММУ
        program = GLES20.glCreateProgram().also {
            val vShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
            val fShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)
            GLES20.glAttachShader(it, vShader)
            GLES20.glAttachShader(it, fShader)
            GLES20.glLinkProgram(it)
        }
    }

    private fun loadShader(type: Int, code: String): Int {
        return GLES20.glCreateShader(type).also {
            GLES20.glShaderSource(it, code)
            GLES20.glCompileShader(it)
        }
    }

    // 5. ФУНКЦИЯ ОТРИСОВКИ
    fun draw(mvpMatrix: FloatArray, textureId: Int) {
        GLES20.glUseProgram(program)

        val posHandle = GLES20.glGetAttribLocation(program, "vPosition")
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 12, vertexBuffer)

        val texHandle = GLES20.glGetAttribLocation(program, "aTexCoord")
        GLES20.glEnableVertexAttribArray(texHandle)
        GLES20.glVertexAttribPointer(texHandle, 2, GLES20.GL_FLOAT, false, 8, texBuffer)

        val matrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, mvpMatrix, 0)

        // Подключаем картинку (текстуру)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        val uniformTexHandle = GLES20.glGetUniformLocation(program, "uTexture")
        GLES20.glUniform1i(uniformTexHandle, 0)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, numIndices, GLES20.GL_UNSIGNED_SHORT, drawListBuffer)

        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisableVertexAttribArray(texHandle)
    }
}