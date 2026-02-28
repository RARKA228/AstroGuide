package com.example.astroguide.opengl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

class Sphere(rings: Int, sectors: Int) {
    private val vertexBuffer: FloatBuffer
    private val drawListBuffer: ShortBuffer
    private val numIndices: Int
    private val vertexShaderCode = "uniform mat4 uMVPMatrix; attribute vec4 vPosition; void main() { gl_Position = uMVPMatrix * vPosition; }"
    private val fragmentShaderCode = "precision mediump float; uniform vec4 uColor; void main() { gl_FragColor = uColor; }"
    private var program: Int

    init {
        val radius = 1.0f
        val vertices = ArrayList<Float>()
        val indices = ArrayList<Short>()

        for (r in 0..rings) {
            val v = r.toFloat() / rings
            val phi = v * PI
            for (s in 0..sectors) {
                val u = s.toFloat() / sectors
                val theta = u * PI * 2f

                val x = (cos(theta) * sin(phi)) * radius
                val y = cos(phi) * radius
                val z = (sin(theta) * sin(phi)) * radius

                vertices.add(x.toFloat())
                vertices.add(y.toFloat())
                vertices.add(z.toFloat())
            }
        }
        for (r in 0 until rings) {
            for (s in 0 until sectors) {
                val first = (r * (sectors + 1) + s).toShort()
                val second = (first + sectors + 1).toShort()

                indices.add(first)
                indices.add(second)
                indices.add((first + 1).toShort())

                indices.add(second)
                indices.add((second + 1).toShort())
                indices.add((first + 1).toShort())
            }
        }
        numIndices = indices.size

        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4).run {
            order(ByteOrder.nativeOrder())
            asFloatBuffer().apply { put(vertices.toFloatArray()); position(0) }
        }

        drawListBuffer = ByteBuffer.allocateDirect(indices.size * 2).run {
            order(ByteOrder.nativeOrder())
            asShortBuffer().apply { put(indices.toShortArray()); position(0) }
        }

        program = GLES20.glCreateProgram().also {
            val vShader = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also { s ->
                GLES20.glShaderSource(s, vertexShaderCode)
                GLES20.glCompileShader(s)
            }
            val fShader = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also { s ->
                GLES20.glShaderSource(s, fragmentShaderCode)
                GLES20.glCompileShader(s)
            }
            GLES20.glAttachShader(it, vShader)
            GLES20.glAttachShader(it, fShader)
            GLES20.glLinkProgram(it)
        }
    }

    fun draw(mvpMatrix: FloatArray, color: FloatArray) {
        GLES20.glUseProgram(program)

        val posHandle = GLES20.glGetAttribLocation(program, "vPosition")
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 12, vertexBuffer)

        val colorHandle = GLES20.glGetUniformLocation(program, "uColor")
        GLES20.glUniform4fv(colorHandle, 1, color, 0)

        val matrixHandle = GLES20.glGetUniformLocation(program, "uMVPMatrix")
        GLES20.glUniformMatrix4fv(matrixHandle, 1, false, mvpMatrix, 0)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, numIndices, GLES20.GL_UNSIGNED_SHORT, drawListBuffer)
        GLES20.glDisableVertexAttribArray(posHandle)
    }
}