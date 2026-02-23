package com.example.astroguide.opengl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

class Cube {
    private val vertices = floatArrayOf(
        -0.5f,  0.5f,  0.5f,  0.5f,  0.5f,  0.5f,  0.5f, -0.5f,  0.5f, -0.5f, -0.5f,  0.5f, // Front
        -0.5f,  0.5f, -0.5f,  0.5f,  0.5f, -0.5f,  0.5f, -0.5f, -0.5f, -0.5f, -0.5f, -0.5f  // Back
    )

    private val drawOrder = shortArrayOf(
        0,1,2, 0,2,3, 4,5,6, 4,6,7, 0,4,5, 0,5,1, 3,7,6, 3,6,2, 1,5,6, 1,6,2, 0,4,7, 0,7,3
    )

    private val vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4).run {
        order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(vertices); position(0) }
    }

    private val drawListBuffer = ByteBuffer.allocateDirect(drawOrder.size * 2).run {
        order(ByteOrder.nativeOrder()); asShortBuffer().apply { put(drawOrder); position(0) }
    }

    private val vertexShaderCode = "uniform mat4 uMVPMatrix; attribute vec4 vPosition; void main() { gl_Position = uMVPMatrix * vPosition; }"
    private val fragmentShaderCode = "precision mediump float; void main() { gl_FragColor = vec4(0.0, 1.0, 1.0, 1.0); }" // Голубой куб

    private var program: Int = 0

    init {
        val vShader = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also { GLES20.glShaderSource(it, vertexShaderCode); GLES20.glCompileShader(it) }
        val fShader = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also { GLES20.glShaderSource(it, fragmentShaderCode); GLES20.glCompileShader(it) }
        program = GLES20.glCreateProgram().apply { GLES20.glAttachShader(this, vShader); GLES20.glAttachShader(this, fShader); GLES20.glLinkProgram(this) }
    }

    fun draw(mvpMatrix: FloatArray) {
        GLES20.glUseProgram(program)
        val posHandle = GLES20.glGetAttribLocation(program, "vPosition")
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 12, vertexBuffer)
        val matrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, mvpMatrix, 0)
        GLES20.glDrawElements(GLES20.GL_TRIANGLES, drawOrder.size, GLES20.GL_UNSIGNED_SHORT, drawListBuffer)
    }
}