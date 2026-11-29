package com.example.nordtafl.features.profile.presentation.profile.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.nordtafl.features.profile.presentation.profile.viewmodels.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onBackToLobby: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showEditNameDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var currentPasswordVisible by remember { mutableStateOf(false) }
    var newPasswordVisible by remember { mutableStateOf(false) }

    var showAvatarSheet by remember { mutableStateOf(false) }
    var showFullAvatar by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val bytes = inputStream?.readBytes()
            inputStream?.close()
            if (bytes != null) {
                viewModel.uploadAvatar(bytes, "avatar.jpg")
            }
        }
    }

    // Si la cuenta fue eliminada, navegar al login
    LaunchedEffect(uiState.isAccountDeleted) {
        if (uiState.isAccountDeleted) {
            onLogout()
        }
    }

    // Mostrar Toast cuando se cambia la contraseña o el nombre
    LaunchedEffect(uiState.passwordChangedSuccess) {
        if (uiState.passwordChangedSuccess) {
            android.widget.Toast.makeText(context, "Contraseña cambiada con éxito", android.widget.Toast.LENGTH_SHORT).show()
            viewModel.resetSuccessStates()
        }
    }
    LaunchedEffect(uiState.nameUpdatedSuccess) {
        if (uiState.nameUpdatedSuccess) {
            android.widget.Toast.makeText(context, "Nombre actualizado", android.widget.Toast.LENGTH_SHORT).show()
            viewModel.resetSuccessStates()
        }
    }

    // Bottom sheet del avatar
    if (showAvatarSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAvatarSheet = false },
            containerColor = Color(0xFF1A1D24)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Opciones de avatar",
                    color = Color(0xFFD4AF37),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Button(
                    onClick = {
                        showAvatarSheet = false
                        imagePickerLauncher.launch("image/*")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000))
                ) {
                    Text("CAMBIAR AVATAR", color = Color(0xFFE8EAF0))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        showAvatarSheet = false
                        showFullAvatar = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFD4AF37))
                    )
                ) {
                    Text("VER AVATAR", color = Color(0xFFD4AF37))
                }
            }
        }
    }

    // Diálogo para ver avatar en grande
    if (showFullAvatar && uiState.avatarUrl != null) {
        Dialog(
            onDismissRequest = { },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            androidx.activity.compose.BackHandler(enabled = true) {
                showFullAvatar = false
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable(enabled = false) { },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(320.dp)
                        .background(Color(0xFF1A1D24), RoundedCornerShape(16.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = uiState.avatarUrl,
                        contentDescription = "Avatar completo",
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
                IconButton(
                    onClick = { showFullAvatar = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                ) {
                    Text(text = "⚔️", fontSize = 28.sp)
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1115))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PERFIL DEL JUGADOR",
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

            // Avatar
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(Color(0xFF1A1D24), CircleShape)
                    .border(2.dp, Color(0xFFD4AF37), CircleShape)
                    .clickable {
                        if (uiState.avatarUrl != null) {
                            showAvatarSheet = true
                        } else {
                            imagePickerLauncher.launch("image/*")
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (uiState.avatarUrl != null) {
                    AsyncImage(
                        model = uiState.avatarUrl,
                        contentDescription = "Avatar",
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(text = "🛡️", fontSize = 42.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (uiState.isLoading) "Cargando..." else uiState.nombre,
                    color = Color(0xFFE8EAF0),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
                IconButton(onClick = {
                    newName = uiState.nombre
                    showEditNameDialog = true
                }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar nombre",
                        tint = Color(0xFFD4AF37)
                    )
                }
            }

            Text(
                text = if (uiState.isLoading) "..." else uiState.correo,
                color = Color(0xFF8A90A2),
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Biometría
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1D24)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Acceso Biométrico",
                            color = Color(0xFFE8EAF0),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Usar huella para iniciar sesión rápido",
                            color = Color(0xFF8A90A2),
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = uiState.isBiometricsEnabled,
                        onCheckedChange = { viewModel.toggleBiometrics(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFFD4AF37),
                            checkedTrackColor = Color(0xFF8B0000)
                        )
                    )
                }
            }

            // Cambiar contraseña
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1D24)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Contraseña",
                            color = Color(0xFFE8EAF0),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Cambia tu contraseña de acceso",
                            color = Color(0xFF8A90A2),
                            fontSize = 11.sp
                        )
                    }
                    TextButton(onClick = { showChangePasswordDialog = true }) {
                        Text("CAMBIAR", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Botón de eliminar cuenta
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1D24)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Eliminar Cuenta",
                            color = Color(0xFFE8EAF0),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Borra todos tus datos permanentemente",
                            color = Color(0xFF8A90A2),
                            fontSize = 11.sp
                        )
                    }
                    TextButton(onClick = { viewModel.showDeleteDialog() }) {
                        Text("ELIMINAR", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Botón de logout
        Button(
            onClick = { viewModel.logout(onLogout) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(8.dp),
            enabled = !uiState.isLoggingOut
        ) {
            if (uiState.isLoggingOut) {
                CircularProgressIndicator(
                    color = Color(0xFFD4AF37),
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Text("CERRAR SESIÓN", color = Color(0xFFE8EAF0), fontWeight = FontWeight.Bold)
            }
        }
    }

    // Diálogo editar nombre
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = {/* Bloqueado */ },
            title = { Text("Editar Nombre", color = Color(0xFFD4AF37)) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nuevo nombre") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFD4AF37),
                        focusedTextColor = Color(0xFFE8EAF0)
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateName(newName)
                    showEditNameDialog = false
                }) {
                    Text("GUARDAR", color = Color(0xFFD4AF37))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("CANCELAR", color = Color(0xFF8A90A2))
                }
            },
            containerColor = Color(0xFF1A1D24)
        )
    }

    // DIÁLOGO ELIMINAR CUENTA
    if (uiState.showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = { /* Bloqueado */ },
            title = {
                Text(
                    text = if (uiState.deleteOtpSent) "Verificar código OTP" else "¿Eliminar cuenta?",
                    color = Color(0xFFFF6B6B),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    // El mensaje largo solo se muestra si NO se ha enviado el OTP
                    if (!uiState.deleteOtpSent) {
                        Text(
                            text = "Esta acción es permanente e irreversible. Perderás todo tu progreso: partidas jugadas, historial, puntuación ELO y tu cuenta. No podrás recuperar nada.",
                            color = Color(0xFFE8EAF0),
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.requestDeleteOtp() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
                            enabled = !uiState.isSendingOtp
                        ) {
                            if (uiState.isSendingOtp) {
                                CircularProgressIndicator(color = Color(0xFFD4AF37), modifier = Modifier.size(24.dp))
                            } else {
                                Text("ENVIAR CÓDIGO OTP", color = Color(0xFFE8EAF0))
                            }
                        }
                    } else {
                        // Si ya se envió, mostramos el input
                        OutlinedTextField(
                            value = uiState.deleteOtpInput,
                            onValueChange = { viewModel.onDeleteOtpChanged(it) },
                            label = { Text("Código OTP (6 dígitos)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFFD4AF37),
                                focusedTextColor = Color(0xFFE8EAF0),
                                unfocusedTextColor = Color(0xFFE8EAF0)
                            ),
                            singleLine = true,
                            enabled = !uiState.isOtpVerified && !uiState.isVerifyingOtp && !uiState.isDeletingAccount
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (!uiState.isOtpVerified) {
                            Button(
                                onClick = { viewModel.verifyDeleteOtp() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD4AF37)),
                                enabled = !uiState.isVerifyingOtp && uiState.deleteOtpInput.length == 6 && !uiState.isDeletingAccount
                            ) {
                                if (uiState.isVerifyingOtp) {
                                    CircularProgressIndicator(color = Color(0xFF1A1D24), modifier = Modifier.size(24.dp))
                                } else {
                                    Text("VERIFICAR CÓDIGO", color = Color(0xFF1A1D24), fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Text(
                                text = "Código verificado. Ya puedes eliminar tu cuenta.",
                                color = Color(0xFF4CAF50),
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }

                        // Botón de reenviar: SOLO si NO está verificado
                        if (!uiState.isOtpVerified) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = { viewModel.requestDeleteOtp() },
                                enabled = uiState.deleteCooldownSeconds == 0 && !uiState.isSendingOtp
                            ) {
                                Text(
                                    text = if (uiState.deleteCooldownSeconds > 0) "Reenviar en ${uiState.deleteCooldownSeconds}s" else "Reenviar OTP",
                                    color = if (uiState.deleteCooldownSeconds > 0) Color(0xFF8A90A2) else Color(0xFFD4AF37)
                                )
                            }
                        }

                        if (uiState.deleteOtpError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(uiState.deleteOtpError!!, color = Color(0xFFFF6B6B), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            },
            confirmButton = {
                if (uiState.deleteOtpSent && uiState.isOtpVerified) {
                    TextButton(
                        onClick = { viewModel.confirmDeleteAccount { onLogout() } },
                        enabled = !uiState.isDeletingAccount
                    ) {
                        if (uiState.isDeletingAccount) {
                            // Skeleton Loader visual
                            Box(
                                modifier = Modifier
                                    .height(20.dp)
                                    .width(120.dp)
                                    .background(Color(0xFF8A90A2).copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            )
                        } else {
                            Text("ELIMINAR CUENTA", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.hideDeleteDialog() }) {
                    Text("CANCELAR", color = Color(0xFF8A90A2))
                }
            },
            containerColor = Color(0xFF1A1D24)
        )
    }

    // DIÁLOGO CAMBIAR CONTRASEÑA
    if (showChangePasswordDialog) {
        AlertDialog(
            onDismissRequest = { /* Bloqueado: no se cierra al tocar fuera */ },
            title = { Text("Cambiar Contraseña", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = currentPassword,
                        onValueChange = { currentPassword = it },
                        label = { Text("Contraseña actual") },
                        visualTransformation = if (currentPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { currentPasswordVisible = !currentPasswordVisible }) {
                                Icon(
                                    imageVector = if (currentPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = "Ver contraseña",
                                    tint = Color(0xFFD4AF37)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD4AF37),
                            unfocusedBorderColor = Color(0xFF8A90A2),
                            focusedTextColor = Color(0xFFE8EAF0),
                            unfocusedTextColor = Color(0xFFE8EAF0)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("Nueva contraseña") },
                        visualTransformation = if (newPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { newPasswordVisible = !newPasswordVisible }) {
                                Icon(
                                    imageVector = if (newPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = "Ver contraseña",
                                    tint = Color(0xFFD4AF37)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFFD4AF37),
                            unfocusedBorderColor = Color(0xFF8A90A2),
                            focusedTextColor = Color(0xFFE8EAF0),
                            unfocusedTextColor = Color(0xFFE8EAF0)
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (uiState.errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(uiState.errorMessage!!, color = Color(0xFFFF6B6B), fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.changePassword(currentPassword, newPassword)
                    showChangePasswordDialog = false
                }) {
                    Text("CAMBIAR", color = Color(0xFFD4AF37), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePasswordDialog = false }) {
                    Text("CANCELAR", color = Color(0xFF8A90A2))
                }
            },
            containerColor = Color(0xFF1A1D24)
        )
    }
}
