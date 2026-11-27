package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class PlayerProfile(
    val userId: String = "",
    val displayName: String = "Nelson",
    val moneyMzn: Long = 2500L,
    val reputation: Long = 0L,
    val activeProvinceId: String = "maputo",
    val activeVehicleId: String = "chapa_100",
    val ownedVehicles: List<String> = listOf("chapa_100"),
    val ownedBusinesses: List<String> = emptyList(),
    val completedMissionIds: List<String> = emptyList(),
    val unlockedProvinces: List<String> = listOf("maputo"),
    val missionsCompletedCount: Long = 0L,
    val totalEarningsMzn: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MissionLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val missionId: String = "",
    val missionTitle: String = "",
    val provinceId: String = "maputo",
    val rewardMzn: Long = 0L,
    val reputationGained: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class ProvinceId(val key: String) {
    MAPUTO("maputo"),
    GAZA("gaza"),
    INHAMBANE("inhambane"),
    SOFALA("sofala"),
    NAMPULA("nampula"),
    CABO_DELGADO("cabo_delgado");

    companion object {
        fun fromKey(raw: String): ProvinceId =
            entries.firstOrNull { it.key == raw } ?: MAPUTO
    }
}

data class ProvinceSpec(
    val id: ProvinceId,
    val name: String,
    val cityTitle: String,
    val tagline: String,
    val unlockRep: Long,
    val skyColorHex: Long,
    val groundColorHex: Long,
    val waterColorHex: Long,
    val accentColorHex: Long
)

enum class VehicleBodyType {
    CHAPA,
    TXOPELA,
    SEDAN,
    MOTO,
    COUPE,
    POLICE
}

data class VehicleSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val bodyType: VehicleBodyType,
    val priceMzn: Long,
    val maxSpeed: Float,
    val acceleration: Float,
    val turnSpeed: Float,
    val primaryColorRgba: FloatArray,
    val secondaryColorRgba: FloatArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is VehicleSpec) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}

data class BusinessSpec(
    val id: String,
    val name: String,
    val district: String,
    val description: String,
    val priceMzn: Long,
    val incomeMzn: Long
)

data class MissionSpec(
    val id: String,
    val provinceId: ProvinceId,
    val title: String,
    val contactName: String,
    val contactRole: String,
    val briefing: String,
    val objectiveHint: String,
    val targetX: Float,
    val targetZ: Float,
    val radius: Float,
    val requiresVehicle: Boolean,
    val triggersPolice: Boolean,
    val timeLimitSec: Int,
    val rewardMzn: Long,
    val rewardRep: Long
)

data class WorldVehicle(
    val uid: String,
    val spec: VehicleSpec,
    var x: Float,
    var z: Float,
    var yawRad: Float,
    var speed: Float,
    val isPlayerOwned: Boolean,
    val isPolice: Boolean,
    val isTraffic: Boolean,
    var aiTargetIndex: Int = 0
)

data class BuildingBlock(
    val x: Float,
    val z: Float,
    val width: Float,
    val depth: Float,
    val height: Float,
    val colorRgb: FloatArray,
    val roofColorRgb: FloatArray,
    val isMarketStall: Boolean = false
)

data class WorldStateSnapshot(
    val playerX: Float = 0f,
    val playerZ: Float = 24f,
    val playerYawRad: Float = 0f,
    val isDriving: Boolean = false,
    val drivingVehicleName: String? = null,
    val speedKmh: Int = 0,
    val healthPercent: Int = 100,
    val staminaPercent: Int = 100,
    val wantedStars: Int = 0,
    val canEnterVehicle: Boolean = false,
    val nearestVehicleName: String? = null,
    val activeMission: MissionSpec? = null,
    val missionTimeRemainingSec: Int = 0,
    val distanceToObjectiveMeters: Int = 0,
    val objectiveX: Float = 0f,
    val objectiveZ: Float = 0f,
    val hasObjective: Boolean = false,
    val nearbyVehicleDots: List<Pair<Float, Float>> = emptyList(),
    val policeDots: List<Pair<Float, Float>> = emptyList(),
    val radioStationName: String = "Rádio Baixa FM",
    val cameraTopAngle: Boolean = false
)
