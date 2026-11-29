package com.example.nordtafl.features.auth.presentation.register.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TerminosScreen(
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F1115))
            .padding(24.dp)
    ) {
        Text(
            text = "TÉRMINOS Y CONDICIONES",
            color = Color(0xFFD4AF37),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Serif
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Contenido legal con Scroll
        // Contenido legal con Scroll
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Última actualización: Noviembre 2026\n\n" +
                        "1. INFORMACIÓN QUE RECOPILAMOS\n" +
                        "Para que tu cuenta esté segura y NordTafl funcione correctamente, guardamos lo siguiente:\n" +
                        "• Nombre: Para identificarte y que otros jugadores te reconozcan.\n" +
                        "• Correo electrónico: Para proteger tu cuenta, enviarte códigos de verificación y ayudarte si olvidas tu contraseña.\n" +
                        "• Historial de partidas: Para calcular tu nivel (ELO) y mostrar tus estadísticas.\n\n" +
                        "2. USO DE TU INFORMACIÓN\n" +
                        "Tus datos son privados. Jamás los venderemos ni compartiremos con otras empresas. Solo los usamos para que el juego funcione.\n\n" +
                        "3. SEGURIDAD DE TU CUENTA\n" +
                        "Nos tomamos muy en serio tu seguridad. Tu contraseña está protegida con los más altos estándares de encriptación, por lo que nadie (ni siquiera nosotros) puede verla. Además, al cerrar sesión, tu acceso se destruye de forma segura.\n\n" +
                        "4. TUS DERECHOS\n" +
                        "Tú eres dueño de tus datos. Si algún día decides irte, puedes pedir que borremos tu cuenta y toda tu información desde los ajustes de tu perfil.\n\n" +
                        "Al unirte a NordTafl, aceptas estas reglas.",
                color = Color(0xFFE8EAF0),
                fontSize = 14.sp,
                lineHeight = 22.sp
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateBack,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text("ENTENDIDO", color = Color(0xFFE8EAF0), fontWeight = FontWeight.Bold)
        }
    }
}