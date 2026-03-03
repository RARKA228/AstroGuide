package com.example.astroguide.opengl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer

class Cube {
    private val vertices = floatArrayOf(
        -0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, 0.5f, -0.5f, 0.5f, -0.5f, -0.5f, 0.5f,
        -0.5f, 0.5f, -0.5f, 0.5f, 0.5f, -0.5f, 0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f
    )
    private val drawOrder = shortArrayOf(0,1,2, 0,2,3, 4,5,6, 4,6,7, 0,4,5, 0,5,1, 1,5,6, 1,6,2, 2,6,7, 2,7,3, 3,7,4, 3,4,0)

    private val vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4).run {
        order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(vertices); position(0) }
    }
    private val drawListBuffer: ShortBuffer = ByteBuffer.allocateDirect(drawOrder.size * 2).run {
        order(ByteOrder.nativeOrder()); asShortBuffer().apply { put(drawOrder); position(0) }
    }

    private val vertexShaderCode = "uniform mat4 uMVPMatrix; attribute vec4 vPosition; void main() { gl_Position = uMVPMatrix * vPosition; }"
    private val fragmentShaderCode = "precision mediump float; uniform vec4 uColor; void main() { gl_FragColor = uColor; }"

    private var program: Int = GLES20.glCreateProgram().also {
        val vShader = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also { s -> GLES20.glShaderSource(s, vertexShaderCode); GLES20.glCompileShader(s) }
        val fShader = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also { s -> GLES20.glShaderSource(s, fragmentShaderCode); GLES20.glCompileShader(s) }
        GLES20.glAttachShader(it, vShader); GLES20.glAttachShader(it, fShader); GLES20.glLinkProgram(it)
    }

    fun draw(mvpMatrix: FloatArray, color: FloatArray) {
        GLES20.glUseProgram(program)

        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val posHandle = GLES20.glGetAttribLocation(program, "vPosition").also {
            GLES20.glEnableVertexAttribArray(it)
            GLES20.glVertexAttribPointer(it, 3, GLES20.GL_FLOAT, false, 12, vertexBuffer)
        }

        val colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        GLES20.glUniform4fv(colorHandle, 1, color, 0)

        val matrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, mvpMatrix, 0)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, drawOrder.size, GLES20.GL_UNSIGNED_SHORT, drawListBuffer)

        GLES20.glDisableVertexAttribArray(posHandle)

        // --- ИЗМЕНЕНИЕ: Выключаем смешивание после отрисовки ---
        GLES20.glDisable(GLES20.GL_BLEND)
    }
}
