package com.example.astroguide.opengl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class WaveSphere(rings: Int, sectors: Int) {
    private val vertexBuffer: FloatBuffer
    private val texBuffer: FloatBuffer
    private val drawListBuffer: ShortBuffer
    private val numIndices: Int

    // Вершинный шейдер: искажаем координаты точек (vPosition) для создания эффекта волн
    private val vertexShaderCode = """
        uniform mat4 uMVPMatrix;
        uniform float uTime;
        attribute vec4 vPosition;
        attribute vec2 aTexCoord;
        varying vec2 vTexCoord;
        void main() {
            vec4 pos = vPosition;
            
            // Расчет волны на основе Y-координаты и времени
            // 15.0 - частота волн, 4.0 - скорость волн, 0.05 - высота волн
            float wave = sin(pos.y * 15.0 + uTime * 4.0) * 0.05;
            
            // Так как сфера в центре (0,0,0), вектор pos.xyz одновременно является нормалью.
            // Прибавляя wave к pos.xyz, мы "выдавливаем" точку наружу или "вдавливаем" внутрь.
            pos.xyz += pos.xyz * wave;
            
            gl_Position = uMVPMatrix * pos;
            vTexCoord = aTexCoord;
        }
    """.trimIndent()

    // Фрагментный шейдер: просто накладывает текстуру
    // Внутри класса WaveSphere меняем fragmentShaderCode для эффекта воды
    private val fragmentShaderCode = """
    precision mediump float;
    varying vec2 vTexCoord;
    uniform sampler2D uTexture;
    void main() {
        vec4 texColor = texture2D(uTexture, vTexCoord);
        // Смешиваем текстуру с синим цветом океана для эффекта "водной глади"
        vec4 waterColor = vec4(0.0, 0.3, 0.6, 1.0);
        gl_FragColor = mix(texColor, waterColor, 0.4); 
    }
""".trimIndent()

    private var program: Int

    init {
        val radius = 1.0f
        val vertices = ArrayList<Float>()
        val texCoords = ArrayList<Float>()
        val indices = ArrayList<Short>()

        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val phi = v * PI
            for (s in 0..sectors) {
                val u = s.toFloat() / sectors
                val theta = u * PI * 2f

                vertices.add((cos(theta) * sin(phi) * radius).toFloat())
                vertices.add((cos(phi) * radius).toFloat())
                vertices.add((sin(theta) * sin(phi) * radius).toFloat())

                texCoords.add(u)
                texCoords.add(v)
            }
        }

        for (r in 0 until rings) {
            for (s in 0 until sectors) {
                val first = (r * (sectors + 1) + s).toShort()
                val second = (first + sectors + 1).toShort()

                indices.add(first); indices.add(second); indices.add((first + 1).toShort())
                indices.add(second); indices.add((second + 1).toShort()); indices.add((first + 1).toShort())
            }
        }
        numIndices = indices.size

        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4).run { order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(vertices.toFloatArray()); position(0) } }
        texBuffer = ByteBuffer.allocateDirect(texCoords.size * 4).run { order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(texCoords.toFloatArray()); position(0) } }
        drawListBuffer = ByteBuffer.allocateDirect(indices.size * 2).run { order(ByteOrder.nativeOrder()); asShortBuffer().apply { put(indices.toShortArray()); position(0) } }

        program = GLES20.glCreateProgram().also {
            val vShader = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also { s -> GLES20.glShaderSource(s, vertexShaderCode); GLES20.glCompileShader(s) }
            val fShader = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also { s -> GLES20.glShaderSource(s, fragmentShaderCode); GLES20.glCompileShader(s) }
            GLES20.glAttachShader(it, vShader)
            GLES20.glAttachShader(it, fShader)
            GLES20.glLinkProgram(it)
        }
    }

    // Обратите внимание: добавлен параметр time
    fun draw(mvpMatrix: FloatArray, textureId: Int, time: Float) {
        GLES20.glUseProgram(program)

        val posHandle = GLES20.glGetAttribLocation(program, "vPosition")
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 12, vertexBuffer)

        val texHandle = GLES20.glGetAttribLocation(program, "aTexCoord")
        GLES20.glEnableVertexAttribArray(texHandle)
        GLES20.glVertexAttribPointer(texHandle, 2, GLES20.GL_FLOAT, false, 8, texBuffer)

        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program, "uMVPMatrix"), 1, false, mvpMatrix, 0)

        // Передаем текущее время в шейдер
        GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "uTime"), time)

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "uTexture"), 0)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, numIndices, GLES20.GL_UNSIGNED_SHORT, drawListBuffer)

        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisableVertexAttribArray(texHandle)
    }
}
