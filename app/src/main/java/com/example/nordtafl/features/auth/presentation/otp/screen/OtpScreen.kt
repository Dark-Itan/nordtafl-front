package com.example.nordtafl.features.auth.presentation.otp.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nordtafl.features.auth.presentation.otp.viewmodels.OtpViewModel
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun OtpScreen(
    viewModel: OtpViewModel, // <-- TIPO CORREGIDO
    correo: String,
    onOtpVerified: () -> Unit = {}
) {
    // 1. Escuchamos el estado del ViewModel
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // 2. Variable local para el texto (UI pura)
    var otpCode by remember { mutableStateOf("") }

    // 3. Iniciamos el temporizador en el ViewModel al entrar
    LaunchedEffect(Unit) {
        viewModel.startOtpTimer()
    }

    // 4. Si el OTP es correcto, navegamos
    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) onOtpVerified()
    }

    // 5. Formateamos el tiempo que viene del ViewModel
    val timeString = String.format("%02d:%02d", uiState.timeLeft / 60, uiState.timeLeft % 60)

    // --- DISEÑO VISUAL (Intacto) ---
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1115))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "VERIFICACIÓN OTP",
            color = Color(0xFFD4AF37),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Ingresa el código enviado a:\n$correo",
            color = Color(0xFF8A90A2),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = otpCode,
            onValueChange = { input ->
                // Solo permitimos números y máximo 6 caracteres
                if (input.length <= 6 && input.all { it.isDigit() }) otpCode = input
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFD4AF37),
                unfocusedBorderColor = Color(0xFF2A2F3D),
                focusedTextColor = Color(0xFFE8EAF0),
                unfocusedTextColor = Color(0xFFE8EAF0)
            ),
            modifier = Modifier.fillMaxWidth(0.8f),
            enabled = !uiState.isLoading,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "El código expira en $timeString",
            color = if (uiState.timeLeft < 60) Color(0xFFE17055) else Color(0xFF8A90A2),
            fontSize = 12.sp
        )

        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiState.errorMessage!!,
                color = Color(0xFFE17055),
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.verifyOtp(correo, otpCode) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            enabled = !uiState.isLoading && otpCode.length == 6
        ) {
            if (uiState.isLoading) CircularProgressIndicator(color = Color(0xFFD4AF37), modifier = Modifier.size(24.dp))
            else Text("VERIFICAR CÓDIGO", color = Color(0xFFE8EAF0), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // BOTÓN REENVIAR (Usa el cooldown del ViewModel)
        TextButton(
            onClick = { viewModel.resendOtp(correo) },
            enabled = uiState.resendCooldown == 0 && !uiState.isLoading
        ) {
            Text(
                text = if (uiState.resendCooldown > 0) "Reenviar en ${uiState.resendCooldown}s" else "Reenviar código",
                color = if (uiState.resendCooldown > 0) Color(0xFF8A90A2) else Color(0xFFD4AF37),
                fontSize = 14.sp
            )
        }

        // EL BOTÓN "EDITAR CORREO" SE ELIMINÓ.
        // Como acordamos, la edición se hace en el Perfil.
    }
}