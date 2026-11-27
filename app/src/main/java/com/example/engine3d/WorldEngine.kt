package com.example.engine3d

import com.example.data.GameCatalog
import com.example.model.BuildingBlock
import com.example.model.MissionSpec
import com.example.model.ProvinceId
import com.example.model.VehicleSpec
import com.example.model.WorldStateSnapshot
import com.example.model.WorldVehicle
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class WorldEngine {

    val buildings: List<BuildingBlock> = buildCityBlocks()
    val palmPositions: List<Pair<Float, Float>> = buildPalmTrees()
    val streetLampPositions: List<Pair<Float, Float>> = buildStreetLamps()
    val vehicles: MutableList<WorldVehicle> = mutableListOf()

    @Volatile
    var playerX: Float = 0f
    @Volatile
    var playerZ: Float = 18f
    @Volatile
    var playerYawRad: Float = PI.toFloat() // Facing north (-Z)
    @Volatile
    var playerWalkCycle: Float = 0f
    @Volatile
    var playerSpeed: Float = 0f

    @Volatile
    var drivingVehicle: WorldVehicle? = null
    @Volatile
    var health: Float = 100f
    @Volatile
    var stamina: Float = 100f
    @Volatile
    var wantedStars: Int = 0
    private var wantedDecayTimer: Float = 0f

    @Volatile
    var activeProvinceId: ProvinceId = ProvinceId.MAPUTO
    @Volatile
    var activeMission: MissionSpec? = null
    @Volatile
    var missionTimeRemaining: Float = 0f

    @Volatile
    var inputMoveX: Float = 0f
    @Volatile
    var inputMoveY: Float = 0f
    @Volatile
    var isSprintingOrTurbo: Boolean = false
    @Volatile
    var cameraTopAngle: Boolean = false

    @Volatile
    var radioIndex: Int = 0
    @Volatile
    var sirenTimer: Float = 0f
    @Volatile
    var elapsedTime: Float = 0f

    var onMissionCompleted: ((MissionSpec) -> Unit)? = null
    var onMissionFailed: ((String) -> Unit)? = null
    var onStatusMessage: ((String) -> Unit)? = null

    private val trafficWaypoints = listOf(
        Pair(48f, 48f), Pair(48f, -48f),
        Pair(0f, -48f), Pair(-48f, -48f),
        Pair(-48f, 0f), Pair(-48f, 48f),
        Pair(0f, 48f)
    )

    init {
        resetWorldVehicles(GameCatalog.vehicles.first())
    }

    fun resetWorldVehicles(equippedSpec: VehicleSpec) {
        vehicles.clear()
        // Player's equipped vehicle parked nearby on the avenue
        vehicles.add(
            WorldVehicle(
                uid = "player_equipped",
                spec = equippedSpec,
                x = 4.8f,
                z = 12f,
                yawRad = PI.toFloat(),
                speed = 0f,
                isPlayerOwned = true,
                isPolice = false,
                isTraffic = false
            )
        )
        // Extra parked vehicles around Maputo districts
        vehicles.add(
            WorldVehicle(
                uid = "parked_txopela",
                spec = GameCatalog.vehicles[1],
                x = -23f,
                z = -18f,
                yawRad = 0f,
                speed = 0f,
                isPlayerOwned = false,
                isPolice = false,
                isTraffic = false
            )
        )
        vehicles.add(
            WorldVehicle(
                uid = "parked_taxi",
                spec = GameCatalog.vehicles[2],
                x = 24f,
                z = -24f,
                yawRad = (PI / 2).toFloat(),
                speed = 0f,
                isPlayerOwned = false,
                isPolice = false,
                isTraffic = false
            )
        )
        // Ambient AI traffic cruising avenues
        GameCatalog.trafficCars.forEachIndexed { idx, spec ->
            val wp = trafficWaypoints[idx * 2 % trafficWaypoints.size]
            vehicles.add(
                WorldVehicle(
                    uid = "traffic_$idx",
                    spec = spec,
                    x = wp.first,
                    z = wp.second,
                    yawRad = 0f,
                    speed = spec.maxSpeed * 0.65f,
                    isPlayerOwned = false,
                    isPolice = false,
                    isTraffic = true,
                    aiTargetIndex = (idx * 2 + 1) % trafficWaypoints.size
                )
            )
        }
        // Two Police patrol units
        vehicles.add(
            WorldVehicle(
                uid = "police_1",
                spec = GameCatalog.policeVehicle,
                x = -48f,
                z = -24f,
                yawRad = 0f,
                speed = 11f,
                isPlayerOwned = false,
                isPolice = true,
                isTraffic = true,
                aiTargetIndex = 4
            )
        )
        vehicles.add(
            WorldVehicle(
                uid = "police_2",
                spec = GameCatalog.policeVehicle,
                x = 48f,
                z = -24f,
                yawRad = PI.toFloat(),
                speed = 11f,
                isPlayerOwned = false,
                isPolice = true,
                isTraffic = true,
                aiTargetIndex = 1
            )
        )
    }

    fun swapEquippedVehicle(spec: VehicleSpec) {
        val current = drivingVehicle
        if (current != null && current.isPlayerOwned) {
            drivingVehicle = null
        }
        val idx = vehicles.indexOfFirst { it.uid == "player_equipped" }
        val spawnX = (playerX + 4.5f).coerceIn(-60f, 58f)
        val spawnZ = playerZ.coerceIn(-62f, 62f)
        val newCar = WorldVehicle(
            uid = "player_equipped",
            spec = spec,
            x = spawnX,
            z = spawnZ,
            yawRad = playerYawRad,
            speed = 0f,
            isPlayerOwned = true,
            isPolice = false,
            isTraffic = false
        )
        if (idx >= 0) {
            vehicles[idx] = newCar
        } else {
            vehicles.add(0, newCar)
        }
    }

    fun switchProvinceWorld(provinceId: ProvinceId, equippedSpec: VehicleSpec) {
        activeProvinceId = provinceId
        activeMission = null
        missionTimeRemaining = 0f
        wantedStars = 0
        health = 100f
        stamina = 100f
        drivingVehicle = null
        playerX = 0f
        playerZ = 18f
        playerYawRad = PI.toFloat()
        resetWorldVehicles(equippedSpec)
    }

    fun startMission(mission: MissionSpec) {
        activeMission = mission
        missionTimeRemaining = mission.timeLimitSec.toFloat()
        if (mission.triggersPolice) {
            wantedStars = 2
            wantedDecayTimer = 28f
        }
    }

    fun cancelMission() {
        activeMission = null
        missionTimeRemaining = 0f
    }

    fun toggleEnterExitVehicle(): Boolean {
        val current = drivingVehicle
        if (current != null) {
            // Exit vehicle safely beside the door
            val sideAngle = current.yawRad + (PI / 2f).toFloat()
            playerX = (current.x + sin(sideAngle) * 2.5f).coerceIn(-64f, 62f)
            playerZ = (current.z + cos(sideAngle) * 2.5f).coerceIn(-64f, 64f)
            playerYawRad = current.yawRad
            current.speed = 0f
            drivingVehicle = null
            return false
        }
        val nearest = findNearestEnterableVehicle() ?: return false
        drivingVehicle = nearest
        playerX = nearest.x
        playerZ = nearest.z
        playerYawRad = nearest.yawRad
        return true
    }

    fun cycleRadio(): String {
        radioIndex = (radioIndex + 1) % GameCatalog.radioStations.size
        return GameCatalog.radioStations[radioIndex]
    }

    fun triggerInteractOrHonk(): String? {
        if (drivingVehicle != null) {
            return "Buzina: Bi-biii! (${GameCatalog.radioStations[radioIndex]})"
        }
        return null
    }

    fun findNearestEnterableVehicle(): WorldVehicle? {
        var best: WorldVehicle? = null
        var bestDist = 4.6f
        for (v in vehicles) {
            val d = hypot(v.x - playerX, v.z - playerZ)
            if (d < bestDist) {
                bestDist = d
                best = v
            }
        }
        return best
    }

    fun step(dtRaw: Float) {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        elapsedTime += dt
        sirenTimer += dt * 5f

        val joyMag = hypot(inputMoveX, inputMoveY).coerceAtMost(1f)
        val currentCar = drivingVehicle

        if (currentCar == null) {
            // Walking / Running on foot
            val canSprint = isSprintingOrTurbo && stamina > 5f && joyMag > 0.1f
            if (canSprint) {
                stamina = (stamina - dt * 24f).coerceAtLeast(0f)
            } else {
                stamina = (stamina + dt * 16f).coerceAtMost(100f)
            }
            val moveSpeed = if (canSprint) 11.5f else 6.8f
            if (joyMag > 0.08f) {
                // Input Y negative = up on screen = North (-Z)
                val dirX = inputMoveX / joyMag
                val dirZ = inputMoveY / joyMag
                val targetYaw = atan2(dirX, dirZ)
                playerYawRad = lerpAngle(playerYawRad, targetYaw, dt * 10f)
                val nextX = playerX + dirX * moveSpeed * joyMag * dt
                val nextZ = playerZ + dirZ * moveSpeed * joyMag * dt
                val resolved = resolveCollisions(nextX, nextZ, 0.7f)
                playerX = resolved.first
                playerZ = resolved.second
                playerSpeed = moveSpeed * joyMag
                playerWalkCycle += dt * (if (canSprint) 14f else 9f) * joyMag
            } else {
                playerSpeed = 0f
            }
        } else {
            // Driving vehicle
            val throttle = -inputMoveY // Up on joystick = accelerate forward
            val steer = inputMoveX
            val boostMultiplier = if (isSprintingOrTurbo && stamina > 5f) {
                stamina = (stamina - dt * 20f).coerceAtLeast(0f)
                1.32f
            } else {
                stamina = (stamina + dt * 12f).coerceAtMost(100f)
                1.0f
            }
            val maxSpd = currentCar.spec.maxSpeed * boostMultiplier
            val accel = currentCar.spec.acceleration * boostMultiplier
            if (kotlin.math.abs(throttle) > 0.08f) {
                currentCar.speed = (currentCar.speed + throttle * accel * dt)
                    .coerceIn(-maxSpd * 0.42f, maxSpd)
            } else {
                // Natural rolling friction
                val drag = 10f * dt
                currentCar.speed = when {
                    currentCar.speed > drag -> currentCar.speed - drag
                    currentCar.speed < -drag -> currentCar.speed + drag
                    else -> 0f
                }
            }

            if (kotlin.math.abs(currentCar.speed) > 0.6f && kotlin.math.abs(steer) > 0.05f) {
                val speedFactor = (kotlin.math.abs(currentCar.speed) / maxSpd).coerceIn(0.35f, 1f)
                val reverseSign = if (currentCar.speed >= 0f) 1f else -1f
                currentCar.yawRad -= steer * currentCar.spec.turnSpeed * speedFactor * reverseSign * dt
            }

            val nextX = currentCar.x + sin(currentCar.yawRad) * currentCar.speed * dt
            val nextZ = currentCar.z + cos(currentCar.yawRad) * currentCar.speed * dt
            val resolved = resolveCollisions(nextX, nextZ, 1.45f)
            if (kotlin.math.abs(resolved.first - nextX) > 0.05f || kotlin.math.abs(resolved.second - nextZ) > 0.05f) {
                currentCar.speed *= 0.35f
            }
            currentCar.x = resolved.first
            currentCar.z = resolved.second
            playerX = currentCar.x
            playerZ = currentCar.z
            playerYawRad = currentCar.yawRad
            playerSpeed = kotlin.math.abs(currentCar.speed)
        }

        // Step AI Traffic & Police Pursuit
        stepTrafficAndPolice(dt)

        // Wanted level decay if far from police
        if (wantedStars > 0) {
            wantedDecayTimer -= dt
            if (wantedDecayTimer <= 0f) {
                wantedStars = (wantedStars - 1).coerceAtLeast(0)
                wantedDecayTimer = 18f
            }
        }

        // Step Active Mission Timer & Objective Check
        val mission = activeMission
        if (mission != null) {
            missionTimeRemaining -= dt
            val dist = hypot(mission.targetX - playerX, mission.targetZ - playerZ)
            if (dist <= mission.radius) {
                if (mission.requiresVehicle && drivingVehicle == null) {
                    // Remind player to bring a vehicle
                } else {
                    activeMission = null
                    wantedStars = 0
                    onMissionCompleted?.invoke(mission)
                }
            } else if (missionTimeRemaining <= 0f) {
                activeMission = null
                wantedStars = 0
                onMissionFailed?.invoke("Tempo esgotado na missão \"${mission.title}\". Tenta novamente!")
            }
        }
    }

    private fun stepTrafficAndPolice(dt: Float) {
        for (v in vehicles) {
            if (v === drivingVehicle || !v.isTraffic) continue

            if (v.isPolice && wantedStars > 0) {
                // Chase player
                val dx = playerX - v.x
                val dz = playerZ - v.z
                val dist = hypot(dx, dz)
                val targetYaw = atan2(dx, dz)
                v.yawRad = lerpAngle(v.yawRad, targetYaw, dt * 3.5f)
                val chaseSpeed = (v.spec.maxSpeed * (0.68f + wantedStars * 0.08f))
                val nextX = v.x + sin(v.yawRad) * chaseSpeed * dt
                val nextZ = v.z + cos(v.yawRad) * chaseSpeed * dt
                val resolved = resolveCollisions(nextX, nextZ, 1.4f)
                v.x = resolved.first
                v.z = resolved.second
                v.speed = chaseSpeed

                if (dist < 2.8f) {
                    health = (health - dt * 14f).coerceAtLeast(10f)
                    wantedDecayTimer = 22f
                }
            } else {
                // Cruise waypoints
                val wp = trafficWaypoints[v.aiTargetIndex % trafficWaypoints.size]
                val dx = wp.first - v.x
                val dz = wp.second - v.z
                val dist = hypot(dx, dz)
                if (dist < 4.5f) {
                    v.aiTargetIndex = (v.aiTargetIndex + 1) % trafficWaypoints.size
                } else {
                    val targetYaw = atan2(dx, dz)
                    v.yawRad = lerpAngle(v.yawRad, targetYaw, dt * 4f)
                    val spd = v.spec.maxSpeed * 0.55f
                    val nx = v.x + sin(v.yawRad) * spd * dt
                    val nz = v.z + cos(v.yawRad) * spd * dt
                    val resolved = resolveCollisions(nx, nz, 1.3f)
                    v.x = resolved.first
                    v.z = resolved.second
                    v.speed = spd
                }
            }

            // Check collision with player's driven car -> bump & raise wanted stars if hitting police!
            val current = drivingVehicle
            if (current != null) {
                val cd = hypot(v.x - current.x, v.z - current.z)
                if (cd < 2.6f && kotlin.math.abs(current.speed) > 9f) {
                    current.speed *= -0.25f
                    if (v.isPolice && wantedStars < 3) {
                        wantedStars = (wantedStars + 1).coerceAtMost(3)
                        wantedDecayTimer = 25f
                        onStatusMessage?.invoke("A Polícia PRM iniciou perseguição! (${wantedStars}★)")
                    }
                }
            }
        }
    }

    private fun resolveCollisions(x: Float, z: Float, radius: Float): Pair<Float, Float> {
        // Keep within city bounds and out of the Indian Ocean (X > 63.5f)
        var rx = x.coerceIn(-63.5f, 62.5f)
        var rz = z.coerceIn(-63.5f, 63.5f)

        for (b in buildings) {
            val halfW = b.width * 0.5f + radius
            val halfD = b.depth * 0.5f + radius
            val dx = rx - b.x
            val dz = rz - b.z
            if (kotlin.math.abs(dx) < halfW && kotlin.math.abs(dz) < halfD) {
                val overlapX = halfW - kotlin.math.abs(dx)
                val overlapZ = halfD - kotlin.math.abs(dz)
                if (overlapX < overlapZ) {
                    rx += if (dx >= 0f) overlapX else -overlapX
                } else {
                    rz += if (dz >= 0f) overlapZ else -overlapZ
                }
            }
        }
        return Pair(rx, rz)
    }

    fun snapshot(): WorldStateSnapshot {
        val mission = activeMission
        val distMeters = if (mission != null) {
            hypot(mission.targetX - playerX, mission.targetZ - playerZ).toInt()
        } else 0
        val nearest = if (drivingVehicle == null) findNearestEnterableVehicle() else null

        val carDots = vehicles.filter { !it.isPolice && it !== drivingVehicle }
            .map { Pair(it.x, it.z) }
        val policeDots = vehicles.filter { it.isPolice }
            .map { Pair(it.x, it.z) }

        return WorldStateSnapshot(
            playerX = playerX,
            playerZ = playerZ,
            playerYawRad = playerYawRad,
            isDriving = drivingVehicle != null,
            drivingVehicleName = drivingVehicle?.spec?.name,
            speedKmh = (playerSpeed * 3.2f).toInt(),
            healthPercent = health.toInt(),
            staminaPercent = stamina.toInt(),
            wantedStars = wantedStars,
            canEnterVehicle = nearest != null,
            nearestVehicleName = nearest?.spec?.name,
            activeMission = mission,
            missionTimeRemainingSec = missionTimeRemaining.toInt().coerceAtLeast(0),
            distanceToObjectiveMeters = distMeters,
            objectiveX = mission?.targetX ?: 0f,
            objectiveZ = mission?.targetZ ?: 0f,
            hasObjective = mission != null,
            nearbyVehicleDots = carDots,
            policeDots = policeDots,
            radioStationName = GameCatalog.radioStations[radioIndex],
            cameraTopAngle = cameraTopAngle
        )
    }

    private fun lerpAngle(a: Float, b: Float, t: Float): Float {
        var diff = (b - a) % (2f * PI.toFloat())
        if (diff > PI) diff -= (2f * PI).toFloat()
        if (diff < -PI) diff += (2f * PI).toFloat()
        return a + diff * t.coerceIn(0f, 1f)
    }

    private fun buildCityBlocks(): List<BuildingBlock> {
        val list = mutableListOf<BuildingBlock>()
        val blockCenters = listOf(-36f, -12f, 12f, 36f)
        val palette = listOf(
            floatArrayOf(0.84f, 0.72f, 0.56f), // Warm sandstone
            floatArrayOf(0.80f, 0.44f, 0.34f), // Maputo terracotta
            floatArrayOf(0.24f, 0.48f, 0.52f), // Coastal teal concrete
            floatArrayOf(0.88f, 0.85f, 0.78f), // Baixa cream
            floatArrayOf(0.45f, 0.48f, 0.52f)  // Modern urban slate
        )
        val roofDark = floatArrayOf(0.18f, 0.20f, 0.22f)
        val roofTerracotta = floatArrayOf(0.65f, 0.28f, 0.20f)

        var seed = 0
        for (bx in blockCenters) {
            for (bz in blockCenters) {
                // Keep Mercado Central open plaza around (-36, -12) with market stalls
                if (bx == -36f && bz == -12f) {
                    list.add(
                        BuildingBlock(
                            x = bx - 3.5f, z = bz - 3.5f, width = 4.5f, depth = 4.5f, height = 3.0f,
                            colorRgb = floatArrayOf(0.90f, 0.84f, 0.72f),
                            roofColorRgb = floatArrayOf(0.92f, 0.38f, 0.14f),
                            isMarketStall = true
                        )
                    )
                    list.add(
                        BuildingBlock(
                            x = bx + 3.5f, z = bz + 3.5f, width = 4.5f, depth = 4.5f, height = 3.0f,
                            colorRgb = floatArrayOf(0.90f, 0.84f, 0.72f),
                            roofColorRgb = floatArrayOf(0.08f, 0.62f, 0.54f),
                            isMarketStall = true
                        )
                    )
                    continue
                }
                // Keep central spawn plaza open near (12, 12) and (-12, 12)
                if (bz == 12f && (bx == 12f || bx == -12f)) {
                    list.add(
                        BuildingBlock(
                            x = bx + (if (bx > 0) 3.5f else -3.5f),
                            z = bz - 3.5f,
                            width = 6.5f,
                            depth = 6.5f,
                            height = 7.5f,
                            colorRgb = palette[seed % palette.size],
                            roofColorRgb = roofTerracotta
                        )
                    )
                    seed++
                    continue
                }

                val h1 = 6.5f + ((seed * 7) % 13)
                val h2 = 5.0f + ((seed * 5) % 9)
                val col1 = palette[seed % palette.size]
                val col2 = palette[(seed + 2) % palette.size]
                list.add(
                    BuildingBlock(
                        x = bx - 3.2f,
                        z = bz - 3.2f,
                        width = 6.2f,
                        depth = 6.2f,
                        height = h1,
                        colorRgb = col1,
                        roofColorRgb = if (seed % 2 == 0) roofDark else roofTerracotta
                    )
                )
                list.add(
                    BuildingBlock(
                        x = bx + 3.4f,
                        z = bz + 3.2f,
                        width = 5.8f,
                        depth = 5.8f,
                        height = h2,
                        colorRgb = col2,
                        roofColorRgb = roofDark
                    )
                )
                seed++
            }
        }
        return list
    }

    private fun buildPalmTrees(): List<Pair<Float, Float>> {
        val trees = mutableListOf<Pair<Float, Float>>()
        // Palm trees along Marginal beachfront (X = 56.5f)
        for (z in -58..58 step 14) {
            trees.add(Pair(56.5f, z.toFloat()))
        }
        // Boulevard palms
        trees.add(Pair(-18f, 18f))
        trees.add(Pair(18f, -18f))
        trees.add(Pair(-42f, -4f))
        trees.add(Pair(42f, 4f))
        return trees
    }

    private fun buildStreetLamps(): List<Pair<Float, Float>> {
        val lamps = mutableListOf<Pair<Float, Float>>()
        for (z in -52..52 step 24) {
            lamps.add(Pair(5.2f, z.toFloat()))
            lamps.add(Pair(53.2f, z.toFloat()))
        }
        return lamps
    }
}
