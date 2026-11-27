package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameCatalog
import com.example.engine3d.WorldGLSurfaceView
import com.example.model.PlayerProfile
import com.example.model.WorldStateSnapshot
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.AsphaltSurface
import com.example.ui.theme.CapulanaEmerald
import com.example.ui.theme.CoralSunset
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.IndianOceanTeal
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.PoliceBlue
import com.example.ui.theme.SunsetGold
import com.example.viewmodel.ActiveSheet
import com.example.viewmodel.GameViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

@Composable
fun GameHudScreen(
    viewModel: GameViewModel,
    onSignOutClick: () -> Unit
) {
    val profileUi by viewModel.profileState.collectAsStateWithLifecycle()
    val logsUi by viewModel.missionLogsState.collectAsStateWithLifecycle()
    val world by viewModel.worldState.collectAsStateWithLifecycle()
    val activeSheet by viewModel.activeSheet.collectAsStateWithLifecycle()
    val isProfileOpen by viewModel.isProfileOpen.collectAsStateWithLifecycle()
    val dialogueMission by viewModel.dialogueMission.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()

    if (isProfileOpen) {
        ProfileScreen(
            profileUi = profileUi,
            logsUi = logsUi,
            userEmail = Firebase.auth.currentUser?.email,
            onBackToGame = viewModel::closeProfileScreen,
            onSignOut = onSignOutClick
        )
        return
    }

    BackHandler(enabled = activeSheet != ActiveSheet.NONE || dialogueMission != null) {
        if (dialogueMission != null) {
            viewModel.dismissMissionDialogue()
        } else {
            viewModel.closeSheet()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Real-time 3D OpenGL ES City Viewport
        WorldGLSurfaceView(
            worldEngine = viewModel.worldEngine,
            onFrameTick = viewModel::onRenderTick,
            modifier = Modifier.fillMaxSize()
        )

        when (val state = profileUi) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianNight.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SunsetGold)
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "A carregar Maputo e o teu perfil...",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ObsidianNight.copy(alpha = 0.85f))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = AsphaltSurface,
                        border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Erro de Ligação",
                                style = MaterialTheme.typography.titleLarge,
                                color = DangerCrimson
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onSignOutClick) {
                                Text("Voltar ao Início")
                            }
                        }
                    }
                }
            }

            is UiState.Success -> {
                val profile = state.data
                HudOverlayContent(
                    profile = profile,
                    world = world,
                    bannerMessage = bannerMessage,
                    isSaving = isSaving,
                    onArrowInput = viewModel::updateJoystick,
                    onSprintOrTurbo = viewModel::setSprintOrTurbo,
                    onToggleEnterExit = viewModel::toggleEnterExitVehicle,
                    onCycleRadioOrTalk = viewModel::cycleRadioOrTalk,
                    onToggleCamera = viewModel::toggleCameraAngle,
                    onCancelMission = viewModel::cancelActiveMission,
                    onOpenSheet = viewModel::openSheet,
                    onOpenProfile = viewModel::openProfileScreen
                )

                val currentDialogue = dialogueMission
                if (currentDialogue != null) {
                    MissionBriefingDialog(
                        mission = currentDialogue,
                        isCompleted = currentDialogue.id in profile.completedMissionIds,
                        onDismiss = viewModel::dismissMissionDialogue,
                        onAccept = { viewModel.startMission(currentDialogue) }
                    )
                }

                if (activeSheet != ActiveSheet.NONE) {
                    ManagementSheetOverlay(
                        activeSheet = activeSheet,
                        profile = profile,
                        onDismiss = viewModel::closeSheet,
                        onStartMission = viewModel::openMissionDialogue,
                        onBuyOrEquipVehicle = viewModel::buyOrEquipVehicle,
                        onBuyBusiness = viewModel::buyBusiness,
                        onCollectIncome = viewModel::collectBusinessIncome,
                        onSwitchProvince = viewModel::switchProvince
                    )
                }
            }
        }
    }
}

@Composable
private fun HudOverlayContent(
    profile: PlayerProfile,
    world: WorldStateSnapshot,
    bannerMessage: String?,
    isSaving: Boolean,
    onArrowInput: (Float, Float) -> Unit,
    onSprintOrTurbo: (Boolean) -> Unit,
    onToggleEnterExit: () -> Unit,
    onCycleRadioOrTalk: () -> Unit,
    onToggleCamera: () -> Unit,
    onCancelMission: () -> Unit,
    onOpenSheet: (ActiveSheet) -> Unit,
    onOpenProfile: () -> Unit
) {
    val provinceSpec = GameCatalog.provinceById(profile.activeProvinceId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        // TOP ROW: Minimap Radar (left) + Mission Banner (center) + Stats & Profile (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left: Minimap + Province Badge
            Row(verticalAlignment = Alignment.Top) {
                MinimapRadar(
                    world = world,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(2.dp, SunsetGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .clickable { onOpenSheet(ActiveSheet.PROVINCES) }
                        .testTag("minimap_radar")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = AsphaltSurface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, Color(provinceSpec.accentColorHex).copy(alpha = 0.55f)),
                    modifier = Modifier.clickable { onOpenSheet(ActiveSheet.PROVINCES) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = "Província ativa",
                            tint = Color(provinceSpec.accentColorHex),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = provinceSpec.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Center: Active Mission / Vehicle Prompt / Toast Banner
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(horizontal = 10.dp)
                    .widthIn(max = 360.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val activeMission = world.activeMission
                if (activeMission != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianNight.copy(alpha = 0.88f),
                        border = BorderStroke(1.5.dp, SunsetGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = SunsetGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${activeMission.title} • ${world.missionTimeRemainingSec}s",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SunsetGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${activeMission.objectiveHint} (${world.distanceToObjectiveMeters}m)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = onCancelMission,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Cancelar missão",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                } else if (!world.isDriving && world.nearestVehicleName != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = IndianOceanTeal.copy(alpha = 0.92f)
                    ) {
                        Text(
                            text = "Entrar: ${world.nearestVehicleName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ObsidianNight,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = bannerMessage != null,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    if (bannerMessage != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = AsphaltElevated.copy(alpha = 0.94f),
                            border = BorderStroke(1.dp, IndianOceanTeal)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = IndianOceanTeal,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = bannerMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Right: Cash, REP, Health/Stamina, Camera, Profile Screen Button
            Column(horizontalAlignment = Alignment.End) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AsphaltSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "${profile.moneyMzn} MZN",
                                style = MaterialTheme.typography.labelMedium,
                                color = CapulanaEmerald,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${profile.reputation} REP • ${profile.missionsCompletedCount} Missões",
                                style = MaterialTheme.typography.labelSmall,
                                color = SunsetGold
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = AsphaltSurface.copy(alpha = 0.88f),
                        border = BorderStroke(1.5.dp, SunsetGold.copy(alpha = 0.75f)),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenProfile)
                            .testTag("profile_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = SunsetGold,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = "Abrir Perfil do Jogador",
                                    tint = SunsetGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = AsphaltSurface.copy(alpha = 0.85f),
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleCamera)
                            .testTag("camera_toggle_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = "Mudar câmara",
                                tint = IndianOceanTeal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = AsphaltSurface.copy(alpha = 0.85f),
                        modifier = Modifier.width(116.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            LinearProgressIndicator(
                                progress = { world.healthPercent / 100f },
                                color = CapulanaEmerald,
                                trackColor = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { world.staminaPercent / 100f },
                                color = SunsetGold,
                                trackColor = Color.White.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }

                if (world.wantedStars > 0) {
                    Spacer(modifier = Modifier.height(5.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DangerCrimson.copy(alpha = 0.90f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PROCURADO",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            repeat(world.wantedStars) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color.Yellow,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // BOTTOM CONTROLS: Left Arrow D-Pad, Bottom Center Quick Dock, Right Action Cluster
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            // Left: Directional Arrow Controls (Setas)
            ArrowControlsPad(
                onDirectionChanged = onArrowInput,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 4.dp)
                    .testTag("arrow_controls_pad")
            )

            // Bottom Center Navigation Dock
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianNight.copy(alpha = 0.90f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 380.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DockItem(
                        icon = Icons.Rounded.Flag,
                        label = "Missões",
                        onClick = { onOpenSheet(ActiveSheet.MISSIONS) },
                        modifier = Modifier.testTag("dock_missions")
                    )
                    DockItem(
                        icon = Icons.Rounded.DirectionsCar,
                        label = "Garagem",
                        onClick = { onOpenSheet(ActiveSheet.GARAGE) },
                        modifier = Modifier.testTag("dock_garage")
                    )
                    DockItem(
                        icon = Icons.Rounded.Storefront,
                        label = "Negócios",
                        onClick = { onOpenSheet(ActiveSheet.BUSINESSES) },
                        modifier = Modifier.testTag("dock_businesses")
                    )
                    DockItem(
                        icon = Icons.Rounded.Apartment,
                        label = "Províncias",
                        onClick = { onOpenSheet(ActiveSheet.PROVINCES) },
                        modifier = Modifier.testTag("dock_provinces")
                    )
                }
            }

            // Right: Action Cluster
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 4.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (world.isDriving) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianNight.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, IndianOceanTeal.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = null,
                                tint = IndianOceanTeal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "${world.speedKmh} km/h",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HudCircleActionButton(
                        icon = if (world.isDriving) Icons.Rounded.Radio else Icons.Rounded.PlayArrow,
                        label = if (world.isDriving) "Rádio" else "Missão",
                        containerColor = AsphaltElevated.copy(alpha = 0.9f),
                        contentColor = IndianOceanTeal,
                        onClick = onCycleRadioOrTalk,
                        modifier = Modifier.testTag("action_talk_radio")
                    )

                    HudCircleActionButton(
                        icon = Icons.Rounded.DirectionsCar,
                        label = if (world.isDriving) "Sair" else "Entrar",
                        containerColor = if (world.isDriving || world.canEnterVehicle) SunsetGold else AsphaltSurface.copy(alpha = 0.78f),
                        contentColor = if (world.isDriving || world.canEnterVehicle) ObsidianNight else Color.Gray,
                        onClick = onToggleEnterExit,
                        modifier = Modifier.testTag("action_vehicle_toggle")
                    )
                }

                HoldActionButton(
                    icon = Icons.Rounded.Bolt,
                    label = if (world.isDriving) "TURBO" else "CORRER",
                    onHoldChanged = onSprintOrTurbo,
                    modifier = Modifier.testTag("action_sprint_turbo")
                )
            }
        }
    }
}

@Composable
private fun ArrowControlsPad(
    onDirectionChanged: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var upActive by remember { mutableStateOf(false) }
    var downActive by remember { mutableStateOf(false) }
    var leftActive by remember { mutableStateOf(false) }
    var rightActive by remember { mutableStateOf(false) }

    fun emitDirection() {
        val x = (if (rightActive) 1f else 0f) - (if (leftActive) 1f else 0f)
        val y = (if (downActive) 1f else 0f) - (if (upActive) 1f else 0f)
        onDirectionChanged(x, y)
    }

    Box(
        modifier = modifier
            .size(162.dp)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        var u = false
                        var d = false
                        var l = false
                        var r = false
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        for (change in event.changes) {
                            if (change.pressed) {
                                change.consume()
                                val nx = (change.position.x / w) * 2f - 1f
                                val ny = (change.position.y / h) * 2f - 1f
                                if (ny < -0.22f) u = true
                                if (ny > 0.22f) d = true
                                if (nx < -0.22f) l = true
                                if (nx > 0.22f) r = true
                            }
                        }
                        if (u != upActive || d != downActive || l != leftActive || r != rightActive) {
                            upActive = u
                            downActive = d
                            leftActive = l
                            rightActive = r
                            emitDirection()
                        }
                    }
                }
            }
    ) {
        ArrowButtonVisual(
            icon = Icons.Rounded.KeyboardArrowUp,
            contentDescription = "Seta Frente",
            active = upActive,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .testTag("arrow_up")
        )
        ArrowButtonVisual(
            icon = Icons.Rounded.KeyboardArrowDown,
            contentDescription = "Seta Trás",
            active = downActive,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .testTag("arrow_down")
        )
        ArrowButtonVisual(
            icon = Icons.Rounded.KeyboardArrowLeft,
            contentDescription = "Seta Esquerda",
            active = leftActive,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .testTag("arrow_left")
        )
        ArrowButtonVisual(
            icon = Icons.Rounded.KeyboardArrowRight,
            contentDescription = "Seta Direita",
            active = rightActive,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .testTag("arrow_right")
        )
    }
}

@Composable
private fun ArrowButtonVisual(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) SunsetGold else ObsidianNight.copy(alpha = 0.72f),
        border = BorderStroke(
            1.5.dp,
            if (active) Color.White else Color.White.copy(alpha = 0.28f)
        ),
        modifier = modifier.size(52.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active) ObsidianNight else Color.White,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun MinimapRadar(
    world: WorldStateSnapshot,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.background(Color(0xFF13221D))) {
        val w = size.width
        val h = size.height
        val scale = w / 150f

        fun toMapX(wx: Float): Float = w * 0.5f + wx * scale
        fun toMapY(wz: Float): Float = h * 0.5f + wz * scale

        drawRect(
            color = Color(0xFF0E7C86),
            topLeft = Offset(toMapX(62f), 0f),
            size = Size(w - toMapX(62f), h)
        )

        val roads = listOf(-48f, -24f, 0f, 24f, 48f)
        for (r in roads) {
            drawLine(
                color = Color(0xFF394642),
                start = Offset(toMapX(r), 0f),
                end = Offset(toMapX(r), h),
                strokeWidth = 3f
            )
            drawLine(
                color = Color(0xFF394642),
                start = Offset(0f, toMapY(r)),
                end = Offset(toMapX(62f), toMapY(r)),
                strokeWidth = 3f
            )
        }

        for ((vx, vz) in world.nearbyVehicleDots) {
            drawCircle(
                color = Color(0xFF94A3B8),
                radius = 2.6f,
                center = Offset(toMapX(vx), toMapY(vz))
            )
        }

        for ((px, pz) in world.policeDots) {
            drawCircle(
                color = PoliceBlue,
                radius = 3.5f,
                center = Offset(toMapX(px), toMapY(pz))
            )
        }

        if (world.hasObjective) {
            val ox = toMapX(world.objectiveX)
            val oy = toMapY(world.objectiveZ)
            drawCircle(
                color = SunsetGold.copy(alpha = 0.35f),
                radius = 9f,
                center = Offset(ox, oy)
            )
            drawCircle(
                color = SunsetGold,
                radius = 4.5f,
                center = Offset(ox, oy)
            )
        }

        val px = toMapX(world.playerX)
        val py = toMapY(world.playerZ)
        val deg = Math.toDegrees((-world.playerYawRad).toDouble()).toFloat() + 180f
        rotate(degrees = deg, pivot = Offset(px, py)) {
            val path = Path().apply {
                moveTo(px, py - 6.5f)
                lineTo(px + 4.8f, py + 5f)
                lineTo(px, py + 2.5f)
                lineTo(px - 4.8f, py + 5f)
                close()
            }
            drawPath(path, color = CapulanaEmerald)
        }
    }
}

@Composable
private fun HudCircleActionButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.24f)),
        modifier = modifier
            .size(54.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HoldActionButton(
    icon: ImageVector,
    label: String,
    onHoldChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (pressed) CoralSunset else IndianOceanTeal.copy(alpha = 0.92f),
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
        modifier = modifier
            .height(48.dp)
            .width(120.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onHoldChanged(true)
                        tryAwaitRelease()
                        pressed = false
                        onHoldChanged(false)
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = ObsidianNight,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = ObsidianNight,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DockItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = SunsetGold,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
