package com.example.engine3d

import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer

/**
 * Lightweight OpenGL ES 2.0 3D Mesh Builder.
 * Every vertex packs: x, y, z, nx, ny, nz (6 floats per vertex).
 */
class MeshData(val vertexBuffer: FloatBuffer, val vertexCount: Int)

object CityGeometryBuilder {

    fun createUnitCubeMesh(): MeshData {
        val s = 0.5f
        // 6 faces * 2 triangles * 3 vertices = 36 vertices
        val data = floatArrayOf(
            // Front (+Z)
            -s, -s,  s,  0f,  0f,  1f,
             s, -s,  s,  0f,  0f,  1f,
             s,  s,  s,  0f,  0f,  1f,
            -s, -s,  s,  0f,  0f,  1f,
             s,  s,  s,  0f,  0f,  1f,
            -s,  s,  s,  0f,  0f,  1f,
            // Back (-Z)
             s, -s, -s,  0f,  0f, -1f,
            -s, -s, -s,  0f,  0f, -1f,
            -s,  s, -s,  0f,  0f, -1f,
             s, -s, -s,  0f,  0f, -1f,
            -s,  s, -s,  0f,  0f, -1f,
             s,  s, -s,  0f,  0f, -1f,
            // Left (-X)
            -s, -s, -s, -1f,  0f,  0f,
            -s, -s,  s, -1f,  0f,  0f,
            -s,  s,  s, -1f,  0f,  0f,
            -s, -s, -s, -1f,  0f,  0f,
            -s,  s,  s, -1f,  0f,  0f,
            -s,  s, -s, -1f,  0f,  0f,
            // Right (+X)
             s, -s,  s,  1f,  0f,  0f,
             s, -s, -s,  1f,  0f,  0f,
             s,  s, -s,  1f,  0f,  0f,
             s, -s,  s,  1f,  0f,  0f,
             s,  s, -s,  1f,  0f,  0f,
             s,  s,  s,  1f,  0f,  0f,
            // Top (+Y)
            -s,  s,  s,  0f,  1f,  0f,
             s,  s,  s,  0f,  1f,  0f,
             s,  s, -s,  0f,  1f,  0f,
            -s,  s,  s,  0f,  1f,  0f,
             s,  s, -s,  0f,  1f,  0f,
            -s,  s, -s,  0f,  1f,  0f,
            // Bottom (-Y)
            -s, -s, -s,  0f, -1f,  0f,
             s, -s, -s,  0f, -1f,  0f,
             s, -s,  s,  0f, -1f,  0f,
            -s, -s, -s,  0f, -1f,  0f,
             s, -s,  s,  0f, -1f,  0f,
            -s, -s,  s,  0f, -1f,  0f
        )
        return toMesh(data)
    }

    fun createGroundQuadMesh(): MeshData {
        val s = 0.5f
        val data = floatArrayOf(
            -s, 0f,  s, 0f, 1f, 0f,
             s, 0f,  s, 0f, 1f, 0f,
             s, 0f, -s, 0f, 1f, 0f,
            -s, 0f,  s, 0f, 1f, 0f,
             s, 0f, -s, 0f, 1f, 0f,
            -s, 0f, -s, 0f, 1f, 0f
        )
        return toMesh(data)
    }

    private fun toMesh(data: FloatArray): MeshData {
        val bb = ByteBuffer.allocateDirect(data.size * 4)
        bb.order(ByteOrder.nativeOrder())
        val fb = bb.asFloatBuffer()
        fb.put(data)
        fb.position(0)
        return MeshData(fb, data.size / 6)
    }
}
