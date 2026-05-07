package me.santiagobrito.parkup.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colores para que no marquen error
private val GrayM = Color(0xFFF9FAFB)
private val GrayDark = Color(0xFF1F2937)
private val GrayText = Color(0xFF6B7280)
private val BlueParkUp = Color(0xFF3B82F6)

@Composable
fun InfoPill(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(BlueParkUp.copy(alpha = 0.15f))
            .padding(vertical = 16.dp, horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = GrayDark,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
fun ProfileScreen(
    name: String,
    email: String,
    isAdmin: Boolean,
    daysLeft: Int,
    appVersion: String,
    onEdit: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrayM)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))

        // Círculo de Avatar (puedes poner una letra o imagen dentro luego)
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(BlueParkUp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.take(1).uppercase(),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(
            text = name,
            color = GrayDark,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = email,
            color = GrayText,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(24.dp))

        if (isAdmin) {
            InfoPill("Eres Admin de parquearse cabecera")
        } else {
            InfoPill("Tiempo de mensualidad restante: $daysLeft Día(s)")
        }

        Spacer(Modifier.height(32.dp))

        // Botón Editar Perfil (Reemplaza a PrimaryButton)
        Button(
            onClick = onEdit,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BlueParkUp)
        ) {
            Text("Editar perfil", color = Color.White)
        }

        Spacer(Modifier.height(12.dp))

        // Botón Cerrar Sesión (Reemplaza a DangerButton)
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red)
        ) {
            Text("Cerrar sesión")
        }

        Spacer(Modifier.weight(1f))

        Text(
            text = "Versión de la app: $appVersion",
            color = GrayText.copy(alpha = 0.6f),
            style = MaterialTheme.typography.labelSmall
        )
        Spacer(Modifier.height(24.dp))
    }
}