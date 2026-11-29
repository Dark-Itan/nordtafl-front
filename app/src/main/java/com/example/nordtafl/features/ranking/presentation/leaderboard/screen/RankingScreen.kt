package com.example.nordtafl.features.ranking.presentation.leaderboard.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.nordtafl.features.ranking.presentation.leaderboard.viewmodels.RankingViewModel

@Composable
fun RankingScreen(
    viewModel: RankingViewModel,
    currentUserId: String? = null,
    onBackToLobby: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = true) {
        onBackToLobby()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F1115),
                        Color(0xFF1A1D24),
                        Color(0xFF0F1115)
                    )
                )
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // --- HEADER ACTUALIZADO (ESTILO PERFIL) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "CLASIFICACIÓN ELO",
                color = Color(0xFFD4AF37),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                modifier = Modifier.padding(start = 8.dp)
            )
            IconButton(onClick = onBackToLobby) {
                Text(text = "⚔️", fontSize = 24.sp)
            }
        }

        if (uiState.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFFD4AF37), strokeWidth = 3.dp)
            }
            return
        }

        if (uiState.errorMessage != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = Color(0xFF8B0000),
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.retry() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD4AF37),
                            contentColor = Color(0xFF0F1115)
                        )
                    ) {
                        Text("REINTENTAR", fontWeight = FontWeight.Bold)
                    }
                }
            }
            return
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(uiState.entries) { index, entry ->
                val isFirstPlace = entry.rank == 1
                val isSecondPlace = entry.rank == 2
                val isCurrentUser = currentUserId != null && entry.userId == currentUserId

                val rankColor = when {
                    isFirstPlace -> Color(0xFFD4AF37) // Oro
                    isSecondPlace -> Color(0xFFC0C0C0) // Plata
                    else -> Color(0xFF8A90A2) // Gris
                }

                val cardColor = when {
                    isFirstPlace -> Color(0xFF2A2F3D)
                    isCurrentUser -> Color(0xFF1F2A3D)
                    else -> Color(0xFF1A1D24)
                }

                val borderColor = if (isCurrentUser && !isFirstPlace) Color(0xFF4A90E2) else rankColor

                Card(
                    colors = CardDefaults.cardColors(containerColor = cardColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.5.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            
                            // AVATAR REAL O ESCUDO
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color(0xFF0F1115), CircleShape)
                                    .border(1.dp, rankColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!entry.avatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = entry.avatarUrl,
                                        contentDescription = "Avatar de ${entry.nombre}",
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(text = "🛡️", fontSize = 20.sp)
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = entry.nombre,
                                        color = if (isCurrentUser) Color(0xFF4A90E2) else Color(0xFFE8EAF0),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                    // MEDALLAS AL LADO DEL NOMBRE
                                    if (isFirstPlace) {
                                        Text(" 🥇", fontSize = 18.sp)
                                    } else if (isSecondPlace) {
                                        Text(" 🥈", fontSize = 18.sp)
                                    }
                                }
                                if (isCurrentUser) {
                                    Text(
                                        text = "TÚ",
                                        color = Color(0xFF4A90E2),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Text(
                            text = "${entry.elo} PTS",
                            color = rankColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
    }
}