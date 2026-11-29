package com.example.nordtafl.features.auth.presentation.register.screen

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.nordtafl.BuildConfig
import com.example.nordtafl.features.auth.presentation.register.viewmodels.RegisterViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onRegisterSuccess: (String) -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateToTerminos: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    var passwordVisible by remember { mutableStateOf(false) }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                val idToken = account?.idToken
                if (idToken != null) {
                    viewModel.loginWithGoogle(idToken)
                }
            } catch (e: ApiException) {}
        }
    }

    LaunchedEffect(uiState.isRegisterSuccess) {
        if (uiState.isRegisterSuccess) {
            onRegisterSuccess(uiState.correo)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF0F1115)).verticalScroll(scrollState).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("CREAR CUENTA", color = Color(0xFFD4AF37), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Serif)
        Spacer(modifier = Modifier.height(32.dp))

        // 1. CAMPO NOMBRE
        OutlinedTextField(
            value = uiState.nombre, onValueChange = { viewModel.onNombreChange(it) },
            label = { Text("Nombre completo", color = Color(0xFF8A90A2)) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD4AF37), unfocusedBorderColor = Color(0xFF2A2F3D), focusedTextColor = Color(0xFFE8EAF0), unfocusedTextColor = Color(0xFFE8EAF0)),
            modifier = Modifier.fillMaxWidth(), enabled = !uiState.isLoading, singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 2. CAMPO CORREO
        OutlinedTextField(
            value = uiState.correo, onValueChange = { viewModel.onCorreoChange(it) },
            label = { Text("Correo electrónico", color = Color(0xFF8A90A2)) },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD4AF37), unfocusedBorderColor = Color(0xFF2A2F3D), focusedTextColor = Color(0xFFE8EAF0), unfocusedTextColor = Color(0xFFE8EAF0)),
            modifier = Modifier.fillMaxWidth(), enabled = !uiState.isLoading, singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))

        // 3. CAMPO CONTRASEÑA
        OutlinedTextField(
            value = uiState.password, onValueChange = { viewModel.onPasswordChange(it) },
            label = { Text("Contraseña (mín. 12 caracteres)", color = Color(0xFF8A90A2)) },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, "Ojito", tint = Color(0xFFD4AF37))
                }
            },
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFFD4AF37), unfocusedBorderColor = Color(0xFF2A2F3D), focusedTextColor = Color(0xFFE8EAF0), unfocusedTextColor = Color(0xFFE8EAF0)),
            modifier = Modifier.fillMaxWidth(), enabled = !uiState.isLoading, singleLine = true
        )

        // MENSAJE DE ERROR
        if (uiState.errorMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(uiState.errorMessage!!, color = Color(0xFFE17055), fontSize = 12.sp, modifier = Modifier.fillMaxWidth())
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. CHECKBOX DE TÉRMINOS
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = uiState.aceptoTerminos,
                onCheckedChange = { viewModel.onAceptoTerminosChange(it) },
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFFD4AF37),
                    uncheckedColor = Color(0xFF8A90A2),
                    checkmarkColor = Color(0xFF0F1115)
                )
            )
            Text(text = "Acepto los ", color = Color(0xFFE8EAF0), fontSize = 12.sp)
            Text(
                text = "términos y condiciones",
                color = Color(0xFFD4AF37),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { onNavigateToTerminos() }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 5. BOTÓN PRINCIPAL DE REGISTRO (Siempre habilitado si no está cargando)
        Button(
            onClick = { viewModel.register() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(8.dp),
            enabled = !uiState.isLoading
        ) {
            if (uiState.isLoading) CircularProgressIndicator(color = Color(0xFFD4AF37), modifier = Modifier.size(24.dp))
            else Text("REGISTRARME", color = Color(0xFFE8EAF0), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 6. BOTÓN DE GOOGLE (Siempre habilitado, valida al dar clic)
        Button(
            onClick = {
                // Interceptamos el clic para validar los términos
                if (!viewModel.validarTerminosParaGoogle()) return@Button

                val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                    .requestIdToken(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                    .requestEmail()
                    .build()
                val googleSignInClient = GoogleSignIn.getClient(context, gso)
                googleSignInClient.signOut().addOnCompleteListener {
                    googleSignInLauncher.launch(googleSignInClient.signInIntent)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(8.dp),
            enabled = !uiState.isLoading // Solo se bloquea mientras carga
        ) {
            Text("Continuar con Google", color = Color.Black, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 7. BOTÓN PARA VOLVER AL LOGIN
        TextButton(onClick = onNavigateToLogin) {
            Text("¿Ya tienes cuenta? Inicia sesión", color = Color(0xFFD4AF37), fontSize = 14.sp)
        }
    }
}