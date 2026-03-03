package com.example.astroguide.opengl

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class PhongSphere(rings: Int, sectors: Int) {
    private val vertexBuffer: FloatBuffer
    private val texBuffer: FloatBuffer
    private val normalBuffer: FloatBuffer
    private val drawListBuffer: ShortBuffer
    private val numIndices: Int

    // Вершинный шейдер: вычисляет позицию и передает нормали
    private val vertexShaderCode = """
        uniform mat4 uMVPMatrix;
        uniform mat4 uModelMatrix;
        attribute vec4 vPosition;
        attribute vec2 aTexCoord;
        attribute vec3 aNormal;
        
        varying vec2 vTexCoord;
        varying vec3 vFragPos;
        varying vec3 vNormal;
        
        void main() {
            gl_Position = uMVPMatrix * vPosition;
            vFragPos = vec3(uModelMatrix * vPosition);
            // Для простой сферы (без неравномерного масштаба) нормали можно умножить на модельную матрицу
            vNormal = mat3(uModelMatrix) * aNormal; 
            vTexCoord = aTexCoord;
        }
    """.trimIndent()

    // Фрагментный шейдер: Модель Фонга (Ambient + Diffuse + Specular)
    private val fragmentShaderCode = """
        precision mediump float;
        varying vec2 vTexCoord;
        varying vec3 vFragPos;
        varying vec3 vNormal;
        
        uniform sampler2D uTexture;
        uniform vec3 uLightPos;
        uniform vec3 uViewPos;
        
        void main() {
            // Ambient (Фоновое освещение)
            float ambientStrength = 0.1;
            vec3 ambient = ambientStrength * vec3(1.0, 1.0, 1.0);
            
            // Diffuse (Рассеянное освещение)
            vec3 norm = normalize(vNormal);
            vec3 lightDir = normalize(uLightPos - vFragPos);
            float diff = max(dot(norm, lightDir), 0.0);
            vec3 diffuse = diff * vec3(1.0, 1.0, 1.0);
            
            // Specular (Блики)
            float specularStrength = 0.6;
            vec3 viewDir = normalize(uViewPos - vFragPos);
            vec3 reflectDir = reflect(-lightDir, norm);
            float spec = pow(max(dot(viewDir, reflectDir), 0.0), 32.0);
            vec3 specular = specularStrength * spec * vec3(1.0, 1.0, 1.0);
            
            vec4 texColor = texture2D(uTexture, vTexCoord);
            vec3 result = (ambient + diffuse + specular) * texColor.rgb;
            gl_FragColor = vec4(result, texColor.a);
        }
    """.trimIndent()

    private var program: Int

    init {
        val radius = 1.0f
        val vertices = ArrayList<Float>()
        val texCoords = ArrayList<Float>()
        val normals = ArrayList<Float>()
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

                // Для сферы с центром в 0,0,0 нормаль равна самой координате
                normals.add(x.toFloat())
                normals.add(y.toFloat())
                normals.add(z.toFloat())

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
        normalBuffer = ByteBuffer.allocateDirect(normals.size * 4).run { order(ByteOrder.nativeOrder()); asFloatBuffer().apply { put(normals.toFloatArray()); position(0) } }
        drawListBuffer = ByteBuffer.allocateDirect(indices.size * 2).run { order(ByteOrder.nativeOrder()); asShortBuffer().apply { put(indices.toShortArray()); position(0) } }

        program = GLES20.glCreateProgram().also {
            val vShader = GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER).also { s -> GLES20.glShaderSource(s, vertexShaderCode); GLES20.glCompileShader(s) }
            val fShader = GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER).also { s -> GLES20.glShaderSource(s, fragmentShaderCode); GLES20.glCompileShader(s) }
            GLES20.glAttachShader(it, vShader)
            GLES20.glAttachShader(it, fShader)
            GLES20.glLinkProgram(it)
        }
    }

    fun draw(mvpMatrix: FloatArray, modelMatrix: FloatArray, textureId: Int, lightPos: FloatArray, viewPos: FloatArray) {
        GLES20.glUseProgram(program)

        val posHandle = GLES20.glGetAttribLocation(program, "vPosition")
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 12, vertexBuffer)

        val texHandle = GLES20.glGetAttribLocation(program, "aTexCoord")
        GLES20.glEnableVertexAttribArray(texHandle)
        GLES20.glVertexAttribPointer(texHandle, 2, GLES20.GL_FLOAT, false, 8, texBuffer)

        val normHandle = GLES20.glGetAttribLocation(program, "aNormal")
        GLES20.glEnableVertexAttribArray(normHandle)
        GLES20.glVertexAttribPointer(normHandle, 3, GLES20.GL_FLOAT, false, 12, normalBuffer)

        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program, "uMVPMatrix"), 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(program, "uModelMatrix"), 1, false, modelMatrix, 0)

        GLES20.glUniform3fv(GLES20.glGetUniformLocation(program, "uLightPos"), 1, lightPos, 0)
        GLES20.glUniform3fv(GLES20.glGetUniformLocation(program, "uViewPos"), 1, viewPos, 0)

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(GLES20.glGetUniformLocation(program, "uTexture"), 0)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, numIndices, GLES20.GL_UNSIGNED_SHORT, drawListBuffer)

        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisableVertexAttribArray(texHandle)
        GLES20.glDisableVertexAttribArray(normHandle)
    }
}
