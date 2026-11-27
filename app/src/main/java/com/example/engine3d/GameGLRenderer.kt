package com.example.engine3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.data.GameCatalog
import com.example.model.BuildingBlock
import com.example.model.VehicleBodyType
import com.example.model.WorldVehicle
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class GameGLRenderer(
    private val world: WorldEngine,
    private val onFrameTick: () -> Unit
) : GLSurfaceView.Renderer {

    private var programId: Int = 0
    private var aPositionHandle: Int = 0
    private var aNormalHandle: Int = 0
    private var uMvpMatrixHandle: Int = 0
    private var uModelMatrixHandle: Int = 0
    private var uColorHandle: Int = 0
    private var uFogColorHandle: Int = 0
    private var uCameraPosHandle: Int = 0

    private lateinit var cubeMesh: MeshData
    private lateinit var quadMesh: MeshData

    private val projectionMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private var camX = 0f
    private var camY = 12f
    private var camZ = 34f
    private var lastFrameNanos = System.nanoTime()

    private var skyRgb = floatArrayOf(0.95f, 0.58f, 0.36f)
    private var groundRgb = floatArrayOf(0.24f, 0.29f, 0.24f)
    private var waterRgb = floatArrayOf(0.05f, 0.48f, 0.52f)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val vShader = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fShader = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        programId = GLES20.glCreateProgram().also { prog ->
            GLES20.glAttachShader(prog, vShader)
            GLES20.glAttachShader(prog, fShader)
            GLES20.glLinkProgram(prog)
        }

        aPositionHandle = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormalHandle = GLES20.glGetAttribLocation(programId, "aNormal")
        uMvpMatrixHandle = GLES20.glGetUniformLocation(programId, "uMvpMatrix")
        uModelMatrixHandle = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uColorHandle = GLES20.glGetUniformLocation(programId, "uColor")
        uFogColorHandle = GLES20.glGetUniformLocation(programId, "uFogColor")
        uCameraPosHandle = GLES20.glGetUniformLocation(programId, "uCameraPos")

        cubeMesh = CityGeometryBuilder.createUnitCubeMesh()
        quadMesh = CityGeometryBuilder.createGroundQuadMesh()
        lastFrameNanos = System.nanoTime()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projectionMatrix, 0, 52f, ratio, 0.8f, 220f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val now = System.nanoTime()
        val dt = ((now - lastFrameNanos) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
        lastFrameNanos = now

        world.step(dt)
        onFrameTick()

        updateProvincePalette()
        GLES20.glClearColor(skyRgb[0], skyRgb[1], skyRgb[2], 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        GLES20.glUseProgram(programId)
        GLES20.glUniform3f(uFogColorHandle, skyRgb[0], skyRgb[1], skyRgb[2])

        // Smooth third-person chase camera
        val targetYaw = world.playerYawRad
        val followDist = if (world.cameraTopAngle) 16f else if (world.drivingVehicle != null) 13.5f else 9.5f
        val followHeight = if (world.cameraTopAngle) 24f else if (world.drivingVehicle != null) 6.5f else 5.2f

        val desiredCamX = world.playerX - sin(targetYaw) * followDist
        val desiredCamZ = world.playerZ - cos(targetYaw) * followDist
        val desiredCamY = followHeight

        val smooth = (dt * 7.5f).coerceIn(0f, 1f)
        camX += (desiredCamX - camX) * smooth
        camY += (desiredCamY - camY) * smooth
        camZ += (desiredCamZ - camZ) * smooth

        val lookX = world.playerX + sin(targetYaw) * 4f
        val lookZ = world.playerZ + cos(targetYaw) * 4f
        val lookY = if (world.drivingVehicle != null) 1.6f else 1.8f
        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, lookX, lookY, lookZ, 0f, 1f, 0f)
        GLES20.glUniform3f(uCameraPosHandle, camX, camY, camZ)

        // 1. Ground, Beach & Indian Ocean
        drawTerrainAndOcean()

        // 2. Roads & Lane Stripes
        drawRoads()

        // 3. Katembe Suspension Bridge across the Bay
        drawKatembeBridge()

        // 4. City Buildings & Market Stalls
        for (b in world.buildings) {
            drawBuilding(b)
        }

        // 5. Palm Trees & Street Lamps
        val sway = sin(world.elapsedTime * 1.8f) * 0.08f
        for ((px, pz) in world.palmPositions) {
            drawPalmTree(px, pz, sway)
        }
        for ((lx, lz) in world.streetLampPositions) {
            drawStreetLamp(lx, lz)
        }

        // 6. Vehicles
        for (v in world.vehicles) {
            drawVehicle(v)
        }

        // 7. Nelson (when on foot)
        if (world.drivingVehicle == null) {
            drawNelson(world.playerX, world.playerZ, world.playerYawRad, world.playerWalkCycle)
        }

        // 8. Active Mission Glowing Objective Beacon
        val mission = world.activeMission
        if (mission != null) {
            drawMissionBeacon(mission.targetX, mission.targetZ, world.elapsedTime)
        }
    }

    private fun updateProvincePalette() {
        val spec = GameCatalog.provinceById(world.activeProvinceId.key)
        skyRgb = hexToRgbArray(spec.skyColorHex)
        groundRgb = hexToRgbArray(spec.groundColorHex)
        waterRgb = hexToRgbArray(spec.waterColorHex)
    }

    private fun hexToRgbArray(hex: Long): FloatArray = floatArrayOf(
        ((hex shr 16) and 0xFF) / 255f,
        ((hex shr 8) and 0xFF) / 255f,
        (hex and 0xFF) / 255f
    )

    private fun drawTerrainAndOcean() {
        // City landmass
        drawQuad(0f, 0f, 0f, 134f, 150f, groundRgb[0], groundRgb[1], groundRgb[2], 1f)
        // Golden sandy Marginal beach strip
        drawQuad(63.5f, 0.02f, 0f, 12f, 155f, 0.86f, 0.77f, 0.56f, 1f)
        // Shimmering Indian Ocean Bay
        val shimmer = sin(world.elapsedTime * 2.2f) * 0.03f
        drawQuad(
            115f, -0.15f, 0f, 110f, 220f,
            (waterRgb[0] + shimmer).coerceIn(0f, 1f),
            (waterRgb[1] + shimmer).coerceIn(0f, 1f),
            (waterRgb[2] + shimmer * 1.2f).coerceIn(0f, 1f),
            1f
        )
    }

    private fun drawRoads() {
        val roadCenters = listOf(-48f, -24f, 0f, 24f, 48f)
        // Asphalt avenues
        for (c in roadCenters) {
            // N-S avenue
            drawQuad(c, 0.04f, 0f, 9.2f, 130f, 0.16f, 0.17f, 0.19f, 1f)
            // E-W avenue
            drawQuad(0f, 0.045f, c, 124f, 9.2f, 0.16f, 0.17f, 0.19f, 1f)

            // Dashed road markings
            for (d in -56..56 step 10) {
                drawQuad(c, 0.06f, d.toFloat(), 0.28f, 3.6f, 0.94f, 0.78f, 0.24f, 1f)
                drawQuad(d.toFloat(), 0.06f, c, 3.6f, 0.28f, 0.94f, 0.78f, 0.24f, 1f)
            }
        }
        // Avenida Marginal coastal boardwalk
        drawQuad(55f, 0.05f, 0f, 4.5f, 134f, 0.62f, 0.59f, 0.52f, 1f)
    }

    private fun drawKatembeBridge() {
        // Bridge deck stretching out over the bay
        drawBox(86f, 4.2f, -28f, 52f, 0.8f, 5.2f, 0f, 0.34f, 0.36f, 0.40f, 1f)
        // Two tall suspension towers
        drawBox(76f, 11f, -28f, 1.4f, 22f, 4.5f, 0f, 0.84f, 0.85f, 0.88f, 1f)
        drawBox(98f, 11f, -28f, 1.4f, 22f, 4.5f, 0f, 0.84f, 0.85f, 0.88f, 1f)
        // Top crossbeam
        drawBox(76f, 19f, -28f, 1.0f, 1.2f, 5.0f, 0f, 0.94f, 0.58f, 0.18f, 1f)
        drawBox(98f, 19f, -28f, 1.0f, 1.2f, 5.0f, 0f, 0.94f, 0.58f, 0.18f, 1f)
    }

    private fun drawBuilding(b: BuildingBlock) {
        drawBox(
            b.x, b.height * 0.5f, b.z,
            b.width, b.height, b.depth,
            0f,
            b.colorRgb[0], b.colorRgb[1], b.colorRgb[2], 1f
        )
        // Roof / Awning
        val roofW = if (b.isMarketStall) b.width + 1.0f else b.width + 0.3f
        val roofD = if (b.isMarketStall) b.depth + 1.0f else b.depth + 0.3f
        drawBox(
            b.x, b.height + 0.25f, b.z,
            roofW, 0.5f, roofD,
            0f,
            b.roofColorRgb[0], b.roofColorRgb[1], b.roofColorRgb[2], 1f
        )
        // Window bands for taller buildings
        if (!b.isMarketStall && b.height >= 7f) {
            var wy = 2.6f
            while (wy < b.height - 1.2f) {
                drawBox(
                    b.x, wy, b.z,
                    b.width + 0.08f, 0.65f, b.depth + 0.08f,
                    0f,
                    0.16f, 0.26f, 0.34f, 1f
                )
                wy += 2.4f
            }
        }
    }

    private fun drawPalmTree(x: Float, z: Float, sway: Float) {
        // Trunk
        drawBox(x, 2.6f, z, 0.45f, 5.2f, 0.45f, sway, 0.46f, 0.30f, 0.18f, 1f)
        // Crown fronds
        for (i in 0 until 4) {
            val angle = i * (PI.toFloat() / 2f) + sway
            drawBox(
                x + sin(angle) * 0.8f,
                5.3f,
                z + cos(angle) * 0.8f,
                2.5f, 0.25f, 0.7f,
                angle,
                0.14f, 0.56f, 0.24f, 1f
            )
        }
    }

    private fun drawStreetLamp(x: Float, z: Float) {
        drawBox(x, 2.2f, z, 0.18f, 4.4f, 0.18f, 0f, 0.22f, 0.24f, 0.26f, 1f)
        drawBox(x, 4.45f, z, 0.45f, 0.25f, 0.45f, 0f, 1.0f, 0.88f, 0.45f, 1f)
    }

    private fun drawNelson(x: Float, z: Float, yaw: Float, walkCycle: Float) {
        val swing = sin(walkCycle) * 0.45f
        // Shadow disc
        drawQuad(x, 0.07f, z, 1.1f, 1.1f, 0.06f, 0.08f, 0.08f, 0.55f)
        // Left & right legs (dark trousers)
        drawBox(
            x - cos(yaw) * 0.18f + sin(yaw) * swing * 0.3f,
            0.48f,
            z + sin(yaw) * 0.18f + cos(yaw) * swing * 0.3f,
            0.24f, 0.85f, 0.26f, yaw, 0.14f, 0.16f, 0.20f, 1f
        )
        drawBox(
            x + cos(yaw) * 0.18f - sin(yaw) * swing * 0.3f,
            0.48f,
            z - sin(yaw) * 0.18f - cos(yaw) * swing * 0.3f,
            0.24f, 0.85f, 0.26f, yaw, 0.14f, 0.16f, 0.20f, 1f
        )
        // Torso (Capulana emerald jacket + golden stripe)
        drawBox(x, 1.25f, z, 0.64f, 0.82f, 0.36f, yaw, 0.08f, 0.52f, 0.36f, 1f)
        drawBox(x, 1.25f, z, 0.67f, 0.20f, 0.38f, yaw, 0.96f, 0.68f, 0.08f, 1f)
        // Arms
        drawBox(
            x - cos(yaw) * 0.44f - sin(yaw) * swing * 0.25f,
            1.22f,
            z + sin(yaw) * 0.44f - cos(yaw) * swing * 0.25f,
            0.20f, 0.72f, 0.22f, yaw, 0.08f, 0.52f, 0.36f, 1f
        )
        drawBox(
            x + cos(yaw) * 0.44f + sin(yaw) * swing * 0.25f,
            1.22f,
            z - sin(yaw) * 0.44f + cos(yaw) * swing * 0.25f,
            0.20f, 0.72f, 0.22f, yaw, 0.08f, 0.52f, 0.36f, 1f
        )
        // Head + hair
        drawBox(x, 1.92f, z, 0.40f, 0.42f, 0.40f, yaw, 0.42f, 0.26f, 0.18f, 1f)
        drawBox(x, 2.15f, z, 0.42f, 0.14f, 0.42f, yaw, 0.08f, 0.07f, 0.07f, 1f)
    }

    private fun drawVehicle(v: WorldVehicle) {
        val p = v.spec.primaryColorRgba
        val s = v.spec.secondaryColorRgba
        val x = v.x
        val z = v.z
        val yaw = v.yawRad

        // Ground shadow
        drawQuad(x, 0.065f, z, 2.4f, 4.2f, 0.05f, 0.06f, 0.06f, 0.5f)

        when (v.spec.bodyType) {
            VehicleBodyType.CHAPA -> {
                // Minibus body (two-tone blue & white)
                drawBox(x, 0.95f, z, 2.0f, 1.25f, 4.2f, yaw, p[0], p[1], p[2], 1f)
                drawBox(x, 1.68f, z, 1.92f, 0.55f, 3.9f, yaw, s[0], s[1], s[2], 1f)
                // Roof rack
                drawBox(x, 2.02f, z, 1.6f, 0.14f, 2.8f, yaw, 0.22f, 0.24f, 0.26f, 1f)
                drawWheels(x, z, yaw, 0.98f, 1.35f)
            }
            VehicleBodyType.TXOPELA -> {
                // 3-wheel compact rickshaw
                drawBox(x, 0.75f, z, 1.55f, 0.85f, 2.6f, yaw, p[0], p[1], p[2], 1f)
                drawBox(x, 1.48f, z - cos(yaw) * 0.1f, 1.48f, 0.65f, 2.0f, yaw, s[0], s[1], s[2], 1f)
                drawWheels(x, z, yaw, 0.78f, 0.85f)
            }
            VehicleBodyType.MOTO -> {
                drawBox(x, 0.65f, z, 0.62f, 0.72f, 2.2f, yaw, p[0], p[1], p[2], 1f)
                drawBox(x, 1.15f, z + cos(yaw) * 0.5f, 0.95f, 0.14f, 0.25f, yaw, 0.8f, 0.82f, 0.85f, 1f)
            }
            VehicleBodyType.POLICE -> {
                drawBox(x, 0.78f, z, 2.0f, 0.95f, 4.1f, yaw, p[0], p[1], p[2], 1f)
                drawBox(x, 1.48f, z, 1.75f, 0.62f, 2.4f, yaw, s[0], s[1], s[2], 1f)
                // Flashing red/blue siren bar
                val flashRed = sin(world.sirenTimer) > 0f
                drawBox(
                    x, 1.88f, z, 1.1f, 0.20f, 0.35f, yaw,
                    if (flashRed) 0.95f else 0.15f,
                    0.18f,
                    if (flashRed) 0.18f else 0.98f,
                    1f
                )
                drawWheels(x, z, yaw, 0.98f, 1.35f)
            }
            else -> {
                // Sedan or Sports Coupe
                val bodyH = if (v.spec.bodyType == VehicleBodyType.COUPE) 0.72f else 0.85f
                drawBox(x, 0.65f, z, 1.92f, bodyH, 3.9f, yaw, p[0], p[1], p[2], 1f)
                drawBox(x, 1.24f, z - cos(yaw) * 0.15f, 1.62f, 0.54f, 2.0f, yaw, s[0], s[1], s[2], 1f)
                drawWheels(x, z, yaw, 0.96f, 1.25f)
            }
        }
    }

    private fun drawWheels(x: Float, z: Float, yaw: Float, halfW: Float, halfL: Float) {
        val offsets = listOf(
            Pair(-halfW, halfL),
            Pair(halfW, halfL),
            Pair(-halfW, -halfL),
            Pair(halfW, -halfL)
        )
        for ((ox, oz) in offsets) {
            val wx = x + cos(yaw) * ox + sin(yaw) * oz
            val wz = z - sin(yaw) * ox + cos(yaw) * oz
            drawBox(wx, 0.34f, wz, 0.26f, 0.65f, 0.65f, yaw, 0.08f, 0.08f, 0.09f, 1f)
        }
    }

    private fun drawMissionBeacon(x: Float, z: Float, elapsed: Float) {
        val pulse = 0.75f + 0.25f * sin(elapsed * 4f)
        drawQuad(x, 0.08f, z, 6.0f * pulse, 6.0f * pulse, 0.98f, 0.72f, 0.12f, 0.45f)
        drawBox(x, 10f, z, 1.3f * pulse, 20f, 1.3f * pulse, elapsed * 1.4f, 0.98f, 0.76f, 0.14f, 0.38f)
    }

    private fun drawBox(
        x: Float, y: Float, z: Float,
        sx: Float, sy: Float, sz: Float,
        yawRad: Float,
        r: Float, g: Float, b: Float, a: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (yawRad != 0f) {
            Matrix.rotateM(modelMatrix, 0, Math.toDegrees(yawRad.toDouble()).toFloat(), 0f, 1f, 0f)
        }
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        renderMesh(cubeMesh, r, g, b, a)
    }

    private fun drawQuad(
        x: Float, y: Float, z: Float,
        sx: Float, sz: Float,
        r: Float, g: Float, b: Float, a: Float
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        Matrix.scaleM(modelMatrix, 0, sx, 1f, sz)
        renderMesh(quadMesh, r, g, b, a)
    }

    private fun renderMesh(mesh: MeshData, r: Float, g: Float, b: Float, a: Float) {
        Matrix.multiplyMM(mvMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, mvMatrix, 0)

        GLES20.glUniformMatrix4fv(uMvpMatrixHandle, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixHandle, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColorHandle, r, g, b, a)

        val stride = 6 * 4
        mesh.vertexBuffer.position(0)
        GLES20.glEnableVertexAttribArray(aPositionHandle)
        GLES20.glVertexAttribPointer(aPositionHandle, 3, GLES20.GL_FLOAT, false, stride, mesh.vertexBuffer)

        mesh.vertexBuffer.position(3)
        GLES20.glEnableVertexAttribArray(aNormalHandle)
        GLES20.glVertexAttribPointer(aNormalHandle, 3, GLES20.GL_FLOAT, false, stride, mesh.vertexBuffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }

    companion object {
        private const val VERTEX_SHADER = """
            uniform mat4 uMvpMatrix;
            uniform mat4 uModelMatrix;
            attribute vec4 aPosition;
            attribute vec3 aNormal;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            void main() {
                vec4 worldPos = uModelMatrix * aPosition;
                vWorldPos = worldPos.xyz;
                vNormal = normalize(mat3(uModelMatrix) * aNormal);
                gl_Position = uMvpMatrix * aPosition;
            }
        """

        private const val FRAGMENT_SHADER = """
            precision mediump float;
            uniform vec4 uColor;
            uniform vec3 uFogColor;
            uniform vec3 uCameraPos;
            varying vec3 vWorldPos;
            varying vec3 vNormal;
            void main() {
                vec3 sunDir = normalize(vec3(0.65, 0.72, 0.35));
                float diff = max(dot(normalize(vNormal), sunDir), 0.0);
                float hemi = 0.42 + 0.14 * vNormal.y;
                vec3 litColor = uColor.rgb * (hemi + diff * 0.62);
                float dist = length(vWorldPos - uCameraPos);
                float fogFactor = clamp((dist - 55.0) / 130.0, 0.0, 0.72);
                vec3 finalRgb = mix(litColor, uFogColor, fogFactor);
                gl_FragColor = vec4(finalRgb, uColor.a);
            }
        """
    }
}
