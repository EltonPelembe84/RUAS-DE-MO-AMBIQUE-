package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.model.MissionLog
import com.example.model.MissionSpec
import com.example.model.PlayerProfile
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.AsphaltSurface
import com.example.ui.theme.CapulanaEmerald
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.IndianOceanTeal
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SunsetGold
import com.example.viewmodel.ActiveSheet
import com.example.viewmodel.UiState

@Composable
fun MissionBriefingDialog(
    mission: MissionSpec,
    isCompleted: Boolean,
    onDismiss: () -> Unit,
    onAccept: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.72f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = AsphaltSurface,
            border = BorderStroke(1.5.dp, SunsetGold),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = SunsetGold.copy(alpha = 0.16f),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = null,
                                tint = SunsetGold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mission.contactName,
                            style = MaterialTheme.typography.titleMedium,
                            color = SunsetGold
                        )
                        Text(
                            text = mission.contactRole,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fechar diálogo",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = mission.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"${mission.briefing}\"",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AsphaltElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "RECOMPENSA",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "+${mission.rewardMzn} MZN • +${mission.rewardRep} REP",
                                style = MaterialTheme.typography.labelMedium,
                                color = CapulanaEmerald
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "PRAZO",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${mission.timeLimitSec} seg",
                                style = MaterialTheme.typography.labelMedium,
                                color = SunsetGold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Mais Tarde")
                    }
                    Button(
                        onClick = onAccept,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SunsetGold,
                            contentColor = ObsidianNight
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("accept_mission_button")
                    ) {
                        Text(
                            text = if (isCompleted) "Repetir Missão" else "Aceitar Missão",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ManagementSheetOverlay(
    activeSheet: ActiveSheet,
    profile: PlayerProfile,
    onDismiss: () -> Unit,
    onStartMission: (MissionSpec) -> Unit,
    onBuyOrEquipVehicle: (String, Long) -> Unit,
    onBuyBusiness: (String, Long, String) -> Unit,
    onCollectIncome: () -> Unit,
    onSwitchProvince: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianNight.copy(alpha = 0.72f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = AsphaltSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .heightIn(max = 520.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val title = when (activeSheet) {
                        ActiveSheet.MISSIONS -> "Missões de Moçambique"
                        ActiveSheet.GARAGE -> "Garagem & Chapas"
                        ActiveSheet.BUSINESSES -> "Império & Negócios"
                        ActiveSheet.PROVINCES -> "Províncias de Moçambique"
                        ActiveSheet.NONE -> ""
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = SunsetGold
                        )
                        Text(
                            text = "${profile.moneyMzn} MZN disponíveis • ${profile.reputation} REP",
                            style = MaterialTheme.typography.labelMedium,
                            color = CapulanaEmerald
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fechar",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outline
                )

                when (activeSheet) {
                    ActiveSheet.MISSIONS -> MissionsList(profile, onStartMission)
                    ActiveSheet.GARAGE -> GarageList(profile, onBuyOrEquipVehicle)
                    ActiveSheet.BUSINESSES -> BusinessesList(profile, onBuyBusiness, onCollectIncome)
                    ActiveSheet.PROVINCES -> ProvincesList(profile, onSwitchProvince)
                    ActiveSheet.NONE -> Unit
                }
            }
        }
    }
}

@Composable
private fun MissionsList(
    profile: PlayerProfile,
    onSelectMission: (MissionSpec) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(GameCatalog.missions, key = { it.id }) { mission ->
            val province = GameCatalog.provinceById(mission.provinceId.key)
            val unlocked = mission.provinceId.key in profile.unlockedProvinces
            val completed = mission.id in profile.completedMissionIds
            val inCurrentProvince = mission.provinceId.key == profile.activeProvinceId

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AsphaltElevated,
                border = BorderStroke(
                    1.dp,
                    if (completed) CapulanaEmerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = province.name.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(province.accentColorHex),
                                fontWeight = FontWeight.Bold
                            )
                            if (completed) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Concluída",
                                    tint = CapulanaEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = mission.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${mission.contactName} • +${mission.rewardMzn} MZN • +${mission.rewardRep} REP",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))
                    Button(
                        onClick = { onSelectMission(mission) },
                        enabled = unlocked && inCurrentProvince,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SunsetGold,
                            contentColor = ObsidianNight
                        ),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text(
                            text = when {
                                !unlocked -> "Bloq."
                                !inCurrentProvince -> "Viajar"
                                completed -> "Repetir"
                                else -> "Jogar"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GarageList(
    profile: PlayerProfile,
    onBuyOrEquip: (String, Long) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(GameCatalog.vehicles, key = { it.id }) { vehicle ->
            val owned = vehicle.id in profile.ownedVehicles
            val equipped = vehicle.id == profile.activeVehicleId
            val canAfford = profile.moneyMzn >= vehicle.priceMzn

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AsphaltElevated,
                border = BorderStroke(
                    1.dp,
                    if (equipped) SunsetGold else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(
                            red = vehicle.primaryColorRgba[0],
                            green = vehicle.primaryColorRgba[1],
                            blue = vehicle.primaryColorRgba[2]
                        ).copy(alpha = 0.25f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsCar,
                                contentDescription = null,
                                tint = SunsetGold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vehicle.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = vehicle.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Vel. ${(vehicle.maxSpeed * 3.2f).toInt()} km/h",
                            style = MaterialTheme.typography.labelSmall,
                            color = IndianOceanTeal
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onBuyOrEquip(vehicle.id, vehicle.priceMzn) },
                        enabled = !equipped && (owned || canAfford),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (owned) IndianOceanTeal else SunsetGold,
                            contentColor = ObsidianNight
                        ),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text(
                            text = when {
                                equipped -> "Ativo"
                                owned -> "Usar"
                                else -> "${vehicle.priceMzn} MZN"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BusinessesList(
    profile: PlayerProfile,
    onBuyBusiness: (String, Long, String) -> Unit,
    onCollectIncome: () -> Unit
) {
    val ownedIncome = GameCatalog.businesses
        .filter { it.id in profile.ownedBusinesses }
        .sumOf { it.incomeMzn }

    Column {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = CapulanaEmerald.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, CapulanaEmerald.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Rendimento dos Negócios",
                        style = MaterialTheme.typography.titleMedium,
                        color = CapulanaEmerald
                    )
                    Text(
                        text = if (ownedIncome > 0) "+$ownedIncome MZN por recolha" else "Adquire negócios locais",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Button(
                    onClick = onCollectIncome,
                    enabled = ownedIncome > 0L,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CapulanaEmerald,
                        contentColor = ObsidianNight
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Recolher", fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(GameCatalog.businesses, key = { it.id }) { biz ->
                val owned = biz.id in profile.ownedBusinesses
                val canAfford = profile.moneyMzn >= biz.priceMzn

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AsphaltElevated,
                    border = BorderStroke(
                        1.dp,
                        if (owned) CapulanaEmerald.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = SunsetGold,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = biz.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${biz.district} • +${biz.incomeMzn} MZN/recolha",
                                style = MaterialTheme.typography.labelSmall,
                                color = IndianOceanTeal
                            )
                            Text(
                                text = biz.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onBuyBusiness(biz.id, biz.priceMzn, biz.name) },
                            enabled = !owned && canAfford,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SunsetGold,
                                contentColor = ObsidianNight
                            )
                        ) {
                            Text(
                                text = if (owned) "Teu" else "${biz.priceMzn}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProvincesList(
    profile: PlayerProfile,
    onSwitchProvince: (String) -> Unit
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(GameCatalog.provinces, key = { it.id.key }) { prov ->
            val unlocked = prov.id.key in profile.unlockedProvinces
            val active = prov.id.key == profile.activeProvinceId

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = AsphaltElevated,
                border = BorderStroke(
                    1.5.dp,
                    if (active) Color(prov.accentColorHex) else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(prov.accentColorHex).copy(alpha = 0.2f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (unlocked) Icons.Rounded.Public else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = Color(prov.accentColorHex)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${prov.name} — ${prov.cityTitle}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = prov.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!unlocked) {
                            Text(
                                text = "Requer ${prov.unlockRep} REP para desbloquear",
                                style = MaterialTheme.typography.labelSmall,
                                color = SunsetGold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSwitchProvince(prov.id.key) },
                        enabled = unlocked && !active,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(prov.accentColorHex),
                            contentColor = ObsidianNight
                        )
                    ) {
                        Text(
                            text = when {
                                active -> "Atual"
                                unlocked -> "Viajar"
                                else -> "${prov.unlockRep} REP"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileContent(
    profile: PlayerProfile,
    logsUi: UiState<List<MissionLog>>,
    onSignOut: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.img_nelson_avatar_1795772256687),
                contentDescription = "Avatar de Nelson",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .border(2.dp, SunsetGold, CircleShape)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = profile.displayName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Ganhos totais: ${profile.totalEarningsMzn} MZN",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CapulanaEmerald
                )
                Text(
                    text = "${profile.ownedVehicles.size} Veículos • ${profile.ownedBusinesses.size} Negócios • ${profile.unlockedProvinces.size}/6 Províncias",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "Registo Recente de Missões",
            style = MaterialTheme.typography.titleMedium,
            color = SunsetGold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f, fill = false).heightIn(max = 260.dp)) {
            when (logsUi) {
                is UiState.Loading -> Text(
                    text = "A carregar histórico...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                is UiState.Error -> Text(
                    text = logsUi.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DangerCrimson
                )
                is UiState.Success -> {
                    if (logsUi.data.isEmpty()) {
                        Text(
                            text = "Ainda não concluíste missões. Abre o menu Missões para começar a história em Maputo!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(logsUi.data, key = { it.id }) { log ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AsphaltElevated,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = log.missionTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = GameCatalog.provinceById(log.provinceId).name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = IndianOceanTeal
                                            )
                                        }
                                        Text(
                                            text = "+${log.rewardMzn} MZN",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = CapulanaEmerald
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        OutlinedButton(
            onClick = onSignOut,
            border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("sign_out_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Logout,
                contentDescription = null,
                tint = DangerCrimson,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Terminar Sessão",
                color = DangerCrimson,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
