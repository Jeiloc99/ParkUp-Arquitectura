package me.santiagobrito.parkup.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Colores locales para evitar errores de referencia
private val GrayDark = Color(0xFF444444)
private val GrayText = Color(0xFF888888)
private val White = Color(0xFFFFFFFF)
private val Blue = Color(0xFF3B82F6)

@Composable
fun MonthlyPaymentScreen(
    currentPlan: String,
    price: Int,
    dueInDays: Int,
    onBack: () -> Unit,
    onSelectMethod: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text(
                text = "Pagar mensualidad",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = GrayDark
            )
        }

        Spacer(Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = White,
            shadowElevation = 2.dp
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = currentPlan,
                    fontWeight = FontWeight.SemiBold,
                    color = GrayDark,
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(8.dp))
                // Formateo de precio con separador de miles
                Text(
                    text = "Valor: $ ${"%,d".format(price)}",
                    color = GrayText,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Vence en: $dueInDays días",
                    color = GrayText,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Usamos el botón estándar de Material3 para evitar el error de PrimaryButton
        Button(
            onClick = onSelectMethod,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Blue)
        ) {
            Text("Elegir método de pago", color = Color.White)
        }
    }
}