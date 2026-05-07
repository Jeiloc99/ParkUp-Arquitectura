package me.santiagobrito.parkup.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.*
import java.util.concurrent.TimeUnit

// Definición del color base
private val Blue = Color(0xFF3B82F6)

// Estado Global Simple (Si lo tienes en la carpeta data, puedes borrar esto de aquí)
object FakeWallet {
    var balance by mutableStateOf(38_000L)
    var planExpiresAt by mutableStateOf(0L)
}

// Funciones de utilidad
fun formatCOP(v: Long): String =
    NumberFormat.getNumberInstance(Locale("es", "CO")).format(v)

private fun daysRemaining(targetMillis: Long): Int {
    val now = System.currentTimeMillis()
    val diff = kotlin.math.max(0L, targetMillis - now)
    return (diff / TimeUnit.DAYS.toMillis(1)).toInt()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    navigateToTopUp: () -> Unit,
    navigateToHistory: () -> Unit,
    navigateToMonthly: () -> Unit
) {
    val dias = daysRemaining(FakeWallet.planExpiresAt)
    val saldo = FakeWallet.balance
    val lightBlue = Blue.copy(alpha = 0.15f) // Ajusté la opacidad para que el texto sea legible

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Pagos y Saldo") })
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Selecciona una opción",
                style = MaterialTheme.typography.labelLarge,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            PaymentTile(
                title = "Pagar mensualidad",
                subtitle = "Días restantes: $dias Día(s)",
                containerColor = lightBlue,
                onClick = navigateToMonthly
            )

            Spacer(Modifier.height(12.dp))

            PaymentTile(
                title = "Recargar saldo (Por horas)",
                subtitle = "Saldo actual: $${formatCOP(saldo)}",
                containerColor = lightBlue,
                onClick = navigateToTopUp
            )

            Spacer(Modifier.height(12.dp))

            PaymentTile(
                title = "Historial de pagos",
                subtitle = "Revisa tus transacciones",
                containerColor = lightBlue,
                onClick = navigateToHistory
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PaymentTile(
    title: String,
    subtitle: String? = null,
    containerColor: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = Blue // El texto principal en el azul de la marca
        )
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Blue
            )
            subtitle?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.DarkGray
                )
            }
        }
    }
}