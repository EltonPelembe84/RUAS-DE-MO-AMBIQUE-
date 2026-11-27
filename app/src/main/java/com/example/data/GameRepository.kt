package com.example.data

import android.content.Context
import com.example.R
import com.example.model.MissionLog
import com.example.model.MissionSpec
import com.example.model.PlayerProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class GameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Sessão Google necessária antes de aceder ao Firestore.")
    }

    fun observePlayerProfile(userId: String): Flow<PlayerProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Utilizador autenticado não corresponde ao perfil." }
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        PlayerProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeMissionLogs(userId: String): Flow<List<MissionLog>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Utilizador autenticado não corresponde." }
        val path = "users/$uid/missionLogs"
        emitAll(
            db.collection("users").document(uid).collection("missionLogs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MissionLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureProfileExists(userId: String, displayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "UID mismatch" }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName?.trim()?.take(60)?.ifBlank { "Nelson" } ?: "Nelson"
                val initialPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "moneyMzn" to 2500L,
                    "reputation" to 0L,
                    "activeProvinceId" to "maputo",
                    "activeVehicleId" to "chapa_100",
                    "ownedVehicles" to listOf("chapa_100"),
                    "ownedBusinesses" to emptyList<String>(),
                    "completedMissionIds" to emptyList<String>(),
                    "unlockedProvinces" to listOf("maputo"),
                    "missionsCompletedCount" to 0L,
                    "totalEarningsMzn" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(initialPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordMissionCompletion(
        profile: PlayerProfile,
        mission: MissionSpec
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val userPath = "users/${uid ?: "unauthenticated"}"
        return try {
            val activeUid = requireUserId()
            check(activeUid == profile.userId) { "UID mismatch" }

            val newRep = (profile.reputation + mission.rewardRep).coerceAtMost(1_000_000L)
            val newMoney = (profile.moneyMzn + mission.rewardMzn).coerceAtMost(100_000_000L)
            val newTotalEarnings = (profile.totalEarningsMzn + mission.rewardMzn).coerceAtMost(500_000_000L)
            val updatedCompleted = (profile.completedMissionIds + mission.id).distinct().take(50)
            val newlyUnlocked = GameCatalog.provinces
                .filter { newRep >= it.unlockRep }
                .map { it.id.key }
                .ifEmpty { listOf("maputo") }

            val userRef = db.collection("users").document(activeUid)
            val logRef = userRef.collection("missionLogs").document()

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "moneyMzn" to newMoney,
                    "reputation" to newRep,
                    "completedMissionIds" to updatedCompleted,
                    "unlockedProvinces" to newlyUnlocked,
                    "missionsCompletedCount" to (profile.missionsCompletedCount + 1L),
                    "totalEarningsMzn" to newTotalEarnings,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                logRef,
                mapOf(
                    "userId" to activeUid,
                    "missionId" to mission.id,
                    "missionTitle" to mission.title.take(80),
                    "provinceId" to mission.provinceId.key,
                    "rewardMzn" to mission.rewardMzn,
                    "reputationGained" to mission.rewardRep,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun buyOrEquipVehicle(profile: PlayerProfile, vehicleId: String, priceMzn: Long): Result<Unit> {
        val path = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId)
            val alreadyOwned = vehicleId in profile.ownedVehicles
            if (!alreadyOwned && profile.moneyMzn < priceMzn) {
                return Result.failure(IllegalStateException("Meticais insuficientes para comprar este veículo."))
            }
            val updatedMoney = if (alreadyOwned) profile.moneyMzn else profile.moneyMzn - priceMzn
            val updatedVehicles = if (alreadyOwned) profile.ownedVehicles else (profile.ownedVehicles + vehicleId).take(20)

            db.collection("users").document(uid).update(
                mapOf(
                    "moneyMzn" to updatedMoney,
                    "ownedVehicles" to updatedVehicles,
                    "activeVehicleId" to vehicleId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun buyBusiness(profile: PlayerProfile, businessId: String, priceMzn: Long): Result<Unit> {
        val path = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId)
            if (businessId in profile.ownedBusinesses) {
                return Result.success(Unit)
            }
            if (profile.moneyMzn < priceMzn) {
                return Result.failure(IllegalStateException("Meticais insuficientes para adquirir este negócio."))
            }
            val updatedBusinesses = (profile.ownedBusinesses + businessId).take(20)
            val updatedRep = (profile.reputation + 20L).coerceAtMost(1_000_000L)
            val newlyUnlocked = GameCatalog.provinces
                .filter { updatedRep >= it.unlockRep }
                .map { it.id.key }
                .ifEmpty { listOf("maputo") }

            db.collection("users").document(uid).update(
                mapOf(
                    "moneyMzn" to (profile.moneyMzn - priceMzn),
                    "reputation" to updatedRep,
                    "ownedBusinesses" to updatedBusinesses,
                    "unlockedProvinces" to newlyUnlocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun collectBusinessesIncome(profile: PlayerProfile, amountMzn: Long): Result<Unit> {
        val path = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId)
            require(amountMzn > 0L)
            db.collection("users").document(uid).update(
                mapOf(
                    "moneyMzn" to (profile.moneyMzn + amountMzn).coerceAtMost(100_000_000L),
                    "totalEarningsMzn" to (profile.totalEarningsMzn + amountMzn).coerceAtMost(500_000_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun switchProvince(profile: PlayerProfile, provinceId: String): Result<Unit> {
        val path = "users/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId)
            if (provinceId !in profile.unlockedProvinces) {
                return Result.failure(IllegalStateException("Província ainda bloqueada. Ganha mais reputação!"))
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "activeProvinceId" to provinceId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
