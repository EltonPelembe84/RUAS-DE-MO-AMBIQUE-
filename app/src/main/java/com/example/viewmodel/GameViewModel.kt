package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GameCatalog
import com.example.data.GameRepository
import com.example.engine3d.WorldEngine
import com.example.model.MissionLog
import com.example.model.MissionSpec
import com.example.model.PlayerProfile
import com.example.model.ProvinceId
import com.example.model.WorldStateSnapshot
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ActiveSheet {
    NONE,
    MISSIONS,
    GARAGE,
    BUSINESSES,
    PROVINCES
}

class GameViewModel(
    private val repository: GameRepository,
    private val currentUserId: String
) : ViewModel() {

    val worldEngine = WorldEngine()

    private val _worldState = MutableStateFlow(worldEngine.snapshot())
    val worldState: StateFlow<WorldStateSnapshot> = _worldState.asStateFlow()

    private val _activeSheet = MutableStateFlow(ActiveSheet.NONE)
    val activeSheet: StateFlow<ActiveSheet> = _activeSheet.asStateFlow()

    private val _isProfileOpen = MutableStateFlow(false)
    val isProfileOpen: StateFlow<Boolean> = _isProfileOpen.asStateFlow()

    private val _dialogueMission = MutableStateFlow<MissionSpec?>(null)
    val dialogueMission: StateFlow<MissionSpec?> = _dialogueMission.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private var lastSyncedProvince: String? = null
    private var lastSyncedVehicle: String? = null

    val profileState: StateFlow<UiState<PlayerProfile>> = repository.observePlayerProfile(currentUserId)
        .map<PlayerProfile?, UiState<PlayerProfile>> { profile ->
            if (profile != null) {
                syncWorldWithProfile(profile)
                UiState.Success(profile)
            } else {
                UiState.Loading
            }
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing player profile", rootError)
            emit(UiState.Error(rootError.message ?: "Erro ao carregar perfil"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val missionLogsState: StateFlow<UiState<List<MissionLog>>> = repository.observeMissionLogs(currentUserId)
        .map<List<MissionLog>, UiState<List<MissionLog>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing mission logs", rootError)
            emit(UiState.Error(rootError.message ?: "Erro ao carregar histórico"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            val displayName = Firebase.auth.currentUser?.displayName ?: "Nelson"
            repository.ensureProfileExists(currentUserId, displayName).onFailure { err ->
                showBanner(err.localizedMessage ?: "Falha ao inicializar perfil na nuvem.")
            }
        }

        worldEngine.onMissionCompleted = { mission ->
            viewModelScope.launch {
                val currentProfile = (profileState.value as? UiState.Success)?.data
                if (currentProfile != null) {
                    _isSaving.value = true
                    val res = repository.recordMissionCompletion(currentProfile, mission)
                    _isSaving.value = false
                    res.onSuccess {
                        showBanner("Missão concluída! +${mission.rewardMzn} MZN • +${mission.rewardRep} REP")
                    }.onFailure { err ->
                        showBanner(err.localizedMessage ?: "Erro ao guardar recompensa.")
                    }
                }
            }
        }

        worldEngine.onMissionFailed = { msg ->
            showBanner(msg)
        }

        worldEngine.onStatusMessage = { msg ->
            showBanner(msg)
        }
    }

    private fun syncWorldWithProfile(profile: PlayerProfile) {
        if (lastSyncedProvince == null) {
            val prov = ProvinceId.fromKey(profile.activeProvinceId)
            val veh = GameCatalog.vehicleById(profile.activeVehicleId)
            worldEngine.switchProvinceWorld(prov, veh)
            lastSyncedProvince = profile.activeProvinceId
            lastSyncedVehicle = profile.activeVehicleId
        } else {
            if (lastSyncedProvince != profile.activeProvinceId) {
                val prov = ProvinceId.fromKey(profile.activeProvinceId)
                val veh = GameCatalog.vehicleById(profile.activeVehicleId)
                worldEngine.switchProvinceWorld(prov, veh)
                lastSyncedProvince = profile.activeProvinceId
                lastSyncedVehicle = profile.activeVehicleId
            } else if (lastSyncedVehicle != profile.activeVehicleId) {
                worldEngine.swapEquippedVehicle(GameCatalog.vehicleById(profile.activeVehicleId))
                lastSyncedVehicle = profile.activeVehicleId
            }
        }
    }

    fun onRenderTick() {
        _worldState.value = worldEngine.snapshot()
    }

    fun updateJoystick(x: Float, y: Float) {
        worldEngine.inputMoveX = x
        worldEngine.inputMoveY = y
    }

    fun setSprintOrTurbo(active: Boolean) {
        worldEngine.isSprintingOrTurbo = active
    }

    fun toggleEnterExitVehicle() {
        val entered = worldEngine.toggleEnterExitVehicle()
        if (entered) {
            val name = worldEngine.drivingVehicle?.spec?.name ?: "veículo"
            showBanner("Entraste em $name")
        } else if (worldEngine.drivingVehicle == null) {
            // Check if no car was nearby
        }
        onRenderTick()
    }

    fun toggleCameraAngle() {
        worldEngine.cameraTopAngle = !worldEngine.cameraTopAngle
        onRenderTick()
    }

    fun cycleRadioOrTalk() {
        val msg = worldEngine.triggerInteractOrHonk()
        if (msg != null) {
            val station = worldEngine.cycleRadio()
            showBanner("Rádio: $station")
        } else {
            // Open next available mission in this province
            val profile = (profileState.value as? UiState.Success)?.data
            val provinceId = ProvinceId.fromKey(profile?.activeProvinceId ?: "maputo")
            val nextMission = GameCatalog.missions
                .filter { it.provinceId == provinceId }
                .firstOrNull { profile == null || it.id !in profile.completedMissionIds }
                ?: GameCatalog.missions.firstOrNull { it.provinceId == provinceId }
            if (nextMission != null) {
                _dialogueMission.value = nextMission
            }
        }
    }

    fun openSheet(sheet: ActiveSheet) {
        _activeSheet.value = sheet
    }

    fun closeSheet() {
        _activeSheet.value = ActiveSheet.NONE
    }

    fun openProfileScreen() {
        _activeSheet.value = ActiveSheet.NONE
        _isProfileOpen.value = true
    }

    fun closeProfileScreen() {
        _isProfileOpen.value = false
    }

    fun openMissionDialogue(mission: MissionSpec) {
        _activeSheet.value = ActiveSheet.NONE
        _dialogueMission.value = mission
    }

    fun dismissMissionDialogue() {
        _dialogueMission.value = null
    }

    fun startMission(mission: MissionSpec) {
        _dialogueMission.value = null
        _activeSheet.value = ActiveSheet.NONE
        worldEngine.startMission(mission)
        showBanner("Missão ativa: ${mission.title}")
        onRenderTick()
    }

    fun cancelActiveMission() {
        worldEngine.cancelMission()
        showBanner("Missão cancelada.")
        onRenderTick()
    }

    fun buyOrEquipVehicle(vehicleId: String, priceMzn: Long) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.buyOrEquipVehicle(profile, vehicleId, priceMzn)
            _isSaving.value = false
            res.onSuccess {
                val spec = GameCatalog.vehicleById(vehicleId)
                showBanner("${spec.name} pronto na avenida!")
                _activeSheet.value = ActiveSheet.NONE
            }.onFailure { err ->
                showBanner(err.localizedMessage ?: "Não foi possível adquirir o veículo.")
            }
        }
    }

    fun buyBusiness(businessId: String, priceMzn: Long, name: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.buyBusiness(profile, businessId, priceMzn)
            _isSaving.value = false
            res.onSuccess {
                showBanner("Negócio adquirido: $name (+20 REP)")
            }.onFailure { err ->
                showBanner(err.localizedMessage ?: "Não foi possível comprar o negócio.")
            }
        }
    }

    fun collectBusinessIncome() {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        val totalIncome = GameCatalog.businesses
            .filter { it.id in profile.ownedBusinesses }
            .sumOf { it.incomeMzn }
        if (totalIncome <= 0L) {
            showBanner("Compra primeiro um negócio para gerar lucros!")
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.collectBusinessesIncome(profile, totalIncome)
            _isSaving.value = false
            res.onSuccess {
                showBanner("Lucros recolhidos: +$totalIncome MZN!")
            }.onFailure { err ->
                showBanner(err.localizedMessage ?: "Erro ao recolher lucros.")
            }
        }
    }

    fun switchProvince(provinceId: String) {
        val profile = (profileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.switchProvince(profile, provinceId)
            _isSaving.value = false
            res.onSuccess {
                val p = GameCatalog.provinceById(provinceId)
                showBanner("Viajaste para ${p.name}: ${p.cityTitle}")
                _activeSheet.value = ActiveSheet.NONE
            }.onFailure { err ->
                showBanner(err.localizedMessage ?: "Província bloqueada.")
            }
        }
    }

    private fun showBanner(message: String) {
        _bannerMessage.value = message
        viewModelScope.launch {
            delay(3600L)
            if (_bannerMessage.value == message) {
                _bannerMessage.value = null
            }
        }
    }

    private companion object {
        const val TAG = "GameViewModel"
    }
}
