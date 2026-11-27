package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.model.MissionLog
import com.example.model.PlayerProfile
import com.example.ui.theme.AsphaltElevated
import com.example.ui.theme.AsphaltSurface
import com.example.ui.theme.CapulanaEmerald
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.IndianOceanTeal
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.SunsetGold
import com.example.viewmodel.UiState

@Composable
fun ProfileScreen(
    profileUi: UiState<PlayerProfile>,
    logsUi: UiState<List<MissionLog>>,
    userEmail: String?,
    onBackToGame: () -> Unit,
    onSignOut: () -> Unit
) {
    BackHandler(onBack = onBackToGame)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF131D1A), ObsidianNight)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = AsphaltSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        IconButton(
                            onClick = onBackToGame,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("profile_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Voltar ao jogo",
                                tint = SunsetGold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Perfil do Jogador",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Estatísticas em tempo real • Firestore",
                            style = MaterialTheme.typography.labelSmall,
                            color = IndianOceanTeal
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, DangerCrimson.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Logout,
                            contentDescription = null,
                            tint = DangerCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sair",
                            color = DangerCrimson,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onBackToGame,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SunsetGold,
                            contentColor = ObsidianNight
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("profile_resume_game_button")
                    ) {
                        Text(
                            text = "Voltar às Ruas",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            when (profileUi) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SunsetGold)
                    }
                }

                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = profileUi.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = DangerCrimson
                        )
                    }
                }

                is UiState.Success -> {
                    val profile = profileUi.data
                    val province = GameCatalog.provinceById(profile.activeProvinceId)

                    // Horizontal two-pane landscape layout
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Left Pane: Player Identity + Key Stats (Cash Balance, Reputation, Current Province)
                        Column(
                            modifier = Modifier
                                .weight(1.15f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = AsphaltSurface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_nelson_avatar_1795772256687),
                                        contentDescription = "Avatar de Nelson",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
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
                                        if (!userEmail.isNullOrBlank()) {
                                            Text(
                                                text = userEmail,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "Ganhos acumulados: ${profile.totalEarningsMzn} MZN",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CapulanaEmerald
                                        )
                                    }
                                }
                            }

                            // Primary 3 Statistics requested: Cash Balance, Reputation, Current Province
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatHighlightCard(
                                    icon = Icons.Rounded.AccountBalanceWallet,
                                    label = "Saldo (Cash)",
                                    value = "${profile.moneyMzn} MZN",
                                    accent = CapulanaEmerald,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("stat_cash_balance")
                                )
                                StatHighlightCard(
                                    icon = Icons.Rounded.MilitaryTech,
                                    label = "Reputação",
                                    value = "${profile.reputation} REP",
                                    accent = SunsetGold,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("stat_reputation")
                                )
                                StatHighlightCard(
                                    icon = Icons.Rounded.Explore,
                                    label = "Província Atual",
                                    value = province.name,
                                    accent = Color(province.accentColorHex),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("stat_current_province")
                                )
                            }

                            // Secondary Career Breakdown
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MiniCareerPill(
                                    icon = Icons.Rounded.CheckCircle,
                                    title = "Missões",
                                    value = "${profile.missionsCompletedCount}",
                                    modifier = Modifier.weight(1f)
                                )
                                MiniCareerPill(
                                    icon = Icons.Rounded.DirectionsCar,
                                    title = "Veículos",
                                    value = "${profile.ownedVehicles.size}/${GameCatalog.vehicles.size}",
                                    modifier = Modifier.weight(1f)
                                )
                                MiniCareerPill(
                                    icon = Icons.Rounded.Storefront,
                                    title = "Negócios",
                                    value = "${profile.ownedBusinesses.size}/${GameCatalog.businesses.size}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Right Pane: Firestore Mission Logs History
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = AsphaltSurface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Histórico de Missões",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = SunsetGold
                                )
                                Text(
                                    text = "Províncias desbloqueadas: ${profile.unlockedProvinces.size}/6",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                when (logsUi) {
                                    is UiState.Loading -> {
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = SunsetGold,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }

                                    is UiState.Error -> {
                                        Text(
                                            text = logsUi.message,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DangerCrimson
                                        )
                                    }

                                    is UiState.Success -> {
                                        if (logsUi.data.isEmpty()) {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "Nenhuma missão registada ainda. Completa a primeira missão em Maputo!",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        } else {
                                            LazyColumn(
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxSize()
                                            ) {
                                                items(logsUi.data, key = { it.id }) { log ->
                                                    Surface(
                                                        shape = RoundedCornerShape(14.dp),
                                                        color = AsphaltElevated,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(12.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text(
                                                                    text = log.missionTitle,
                                                                    style = MaterialTheme.typography.titleMedium,
                                                                    color = MaterialTheme.colorScheme.onSurface,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                Text(
                                                                    text = GameCatalog.provinceById(log.provinceId).name,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = IndianOceanTeal
                                                                )
                                                            }
                                                            Column(horizontalAlignment = Alignment.End) {
                                                                Text(
                                                                    text = "+${log.rewardMzn} MZN",
                                                                    style = MaterialTheme.typography.labelMedium,
                                                                    color = CapulanaEmerald
                                                                )
                                                                Text(
                                                                    text = "+${log.reputationGained} REP",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = SunsetGold
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatHighlightCard(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = AsphaltSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MiniCareerPill(
    icon: ImageVector,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = AsphaltElevated,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SunsetGold,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
