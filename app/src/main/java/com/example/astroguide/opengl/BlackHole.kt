package com.example.astroguide.opengl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

class BlackHole {
    private val vertices = floatArrayOf(
        -1.0f,  1.0f, 0.0f,
        -1.0f, -1.0f, 0.0f,
        1.0f, -1.0f, 0.0f,
        1.0f,  1.0f, 0.0f
    )
    private val textureCoords = floatArrayOf(0f, 0f, 0f, 1f, 1f, 1f, 1f, 0f)
    private val drawOrder = shortArrayOf(0, 1, 2, 0, 2, 3)

    private val vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4).run {
        order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(vertices); position(0) }
    }
    private val texBuffer: FloatBuffer = ByteBuffer.allocateDirect(textureCoords.size * 4).run {
        order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(textureCoords); position(0) }
    }
    private val drawListBuffer = ByteBuffer.allocateDirect(drawOrder.size * 2).run {
        order(ByteOrder.nativeOrder()); asShortBuffer().apply { put(drawOrder); position(0) }
    }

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

    // Шейдер черной дыры: рисует черный круг с оранжевым свечением вокруг
    private val fragmentShaderCode = """
        precision mediump float;
        varying vec2 vTexCoord;
        void main() {
            float dist = distance(vTexCoord, vec2(0.5, 0.5));
            if (dist < 0.25) {
                gl_FragColor = vec4(0.0, 0.0, 0.0, 1.0); // Сингулярность
            } else if (dist < 0.45) {
                float alpha = (0.45 - dist) * 5.0;
                gl_FragColor = vec4(1.0, 0.5, 0.0, alpha); // Аккреционный диск
            } else {
                discard;
            }
        }
    """.trimIndent()

    private var program: Int = GLES20.glCreateProgram().also {
        val v = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also { s -> GLES20.glShaderSource(s, vertexShaderCode); GLES20.glCompileShader(s) }
        val f = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also { s -> GLES20.glShaderSource(s, fragmentShaderCode); GLES20.glCompileShader(s) }
        GLES20.glAttachShader(it, v); GLES20.glAttachShader(it, f); GLES20.glLinkProgram(it)
    }

    fun draw(mvpMatrix: FloatArray) {
        GLES20.glUseProgram(program)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val posHandle = GLES20.glGetAttribLocation(program, "vPosition").also {
            GLES20.glEnableVertexAttribArray(it)
            GLES20.glVertexAttribPointer(it, 3, GLES20.GL_FLOAT, false, 12, vertexBuffer)
        }
        val matrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, mvpMatrix, 0)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, drawOrder.size, GLES20.GL_UNSIGNED_SHORT, drawListBuffer)
        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisable(GLES20.GL_BLEND)
    }
}