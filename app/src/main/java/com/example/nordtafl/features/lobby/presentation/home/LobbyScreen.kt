package com.example.nordtafl.features.lobby.presentation.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import com.example.nordtafl.features.lobby.presentation.viewmodels.LobbyViewModel

@Composable
fun LobbyScreen(
    viewModel: LobbyViewModel,
    onNavigateToGame: (String) -> Unit,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToRanking: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Estado para el diálogo de salida
    var showExitDialog by remember { mutableStateOf(false) }

    // --- EL BACKHANDLER (Para interceptar el botón atrás) ---
    BackHandler(enabled = true) {
        showExitDialog = true
    }

    // DIÁLOGO DE CONFIRMACIÓN DE SALIDA
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { /* Bloqueado: el usuario debe elegir */ },
            title = { Text("¿Abandonar la batalla?", color = Color(0xFFD4AF37)) },
            text = { Text("Si sales ahora, perderás tu progreso en la partida actual.", color = Color(0xFFE8EAF0)) },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onLogout()
                }) {
                    Text("SALIR", color = Color(0xFFD4AF37)) // <-- Dorado
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("CANCELAR", color = Color(0xFFD4AF37))
                }
            },
            containerColor = Color(0xFF1A1D24)
        )
    }

    // Navegación al Juego
    LaunchedEffect(uiState.gameIdToStart) {
        if (uiState.gameIdToStart != null) {
            onNavigateToGame(uiState.gameIdToStart!!)
        }
    }

    // DIÁLOGO DE BÚSQUEDA
    if (uiState.isSearchingMatch) {
        AlertDialog(
            onDismissRequest = { /* Bloqueado: no se cierra al dar clic afuera */ },
            title = { Text("Buscando oponente...", color = Color(0xFFD4AF37)) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFFD4AF37))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Esperando a que otro vikingo se una a la batalla...", color = Color(0xFFE8EAF0))
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.cancelSearch() }) {
                    Text("Cancelar", color =  Color(0xFFD4AF37))
                }
            },
            containerColor = Color(0xFF1A1D24)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0F1115)).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // ... (El resto de tu diseño se queda EXACTAMENTE igual hasta el Row del avatar)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color(0xFF1A1D24), CircleShape)
                        .border(1.5.dp, Color(0xFFD4AF37), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.userProfile?.avatarUrl != null) {
                        AsyncImage(
                            model = uiState.userProfile?.avatarUrl,
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(text = "🛡️", fontSize = 22.sp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (uiState.isLoading) "Cargando..." else (uiState.userProfile?.nombre ?: "Invitado"),
                        color = Color(0xFFE8EAF0),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = if (uiState.isLoading) "..." else "ELO: ${uiState.userProfile?.elo ?: 1200} pts",
                        color = Color(0xFFD4AF37),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            IconButton(onClick = onNavigateToProfile) {
                Text(text = "⚙️", fontSize = 20.sp)
            }
        }

        // ... (El resto del código: el Box del Dragón, los botones, etc. se quedan igual)
        Box(
            modifier = Modifier.fillMaxWidth().height(200.dp)
                .background(Brush.verticalGradient(listOf(Color(0xFF8B0000).copy(alpha = 0.3f), Color(0xFF1A1D24))), RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFFD4AF37).copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🐉", fontSize = 64.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "JÖRMUNGANDR ESPERA", color = Color(0xFFE8EAF0), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Serif, letterSpacing = 2.sp)
                Text(text = "Sin IA que juegue por ti. Solo estrategia explicable.", color = Color(0xFF8A90A2), fontSize = 11.sp)
            }
        }

        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { viewModel.findMatch() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(8.dp),
                enabled = !uiState.isSearchingMatch
            ) {
                Text(text = "⚔️ JUGAR PARTIDA", color = Color(0xFFE8EAF0), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = onNavigateToHistory,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFF2A2F3D)))
                ) { Text(text = "📜 HISTORIAL", color = Color(0xFFE8EAF0), fontSize = 12.sp) }

                OutlinedButton(
                    onClick = onNavigateToRanking,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFD4AF37)))
                ) { Text(text = "🏆 RANKING", color = Color(0xFFD4AF37), fontSize = 12.sp) }
            }
        }
    }
}