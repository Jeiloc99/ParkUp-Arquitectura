package me.santiagobrito.parkup.data

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// --- Si tienes estos colores definidos en otro lado, cámbialos o déjalos así ---
private val GrayDark = Color(0xFF444444)
private val White = Color(0xFFFFFFFF)
private val Blue = Color(0xFF3B82F6)

// Modelos de datos
data class PaymentEvent(
    val id: String = UUID.randomUUID().toString(),
    val type: String,
    val method: PayMethod, // Asegúrate de que PayMethod esté en la carpeta data
    val amount: Long,
    val createdAt: Long = System.currentTimeMillis()
)

object FakePayments {
    val events = mutableStateListOf<PaymentEvent>()
}

// Formateadores privados
private fun cop(amount: Long): String =
    NumberFormat.getNumberInstance(Locale.US).format(amount)

private fun labelFor(type: String): String = when (type) {
    "MONTHLY" -> "Mensualidad"
    "TOPUP"   -> "Recarga saldo"
    "USAGE"   -> "Uso por horas"
    else      -> type
}

// ---------- UI ----------
@Composable
fun PaymentHistoryScreen(onBack: () -> Unit) {
    val items = FakePayments.events
    val sdf = SimpleDateFormat("dd/MM hh:mm a", Locale("es","CO"))

    Column(Modifier.fillMaxSize().padding(20.dp)) {

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
            }
            Spacer(Modifier.width(4.dp))
            Text("Historial de pagos", style = MaterialTheme.typography.titleLarge, color = GrayDark)
        }

        Spacer(Modifier.height(12.dp))

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = White,
            shadowElevation = 2.dp // TonalElevation se cambió por shadowElevation en Material3
        ) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                if (items.isEmpty()) {
                    Text("Aún no tienes pagos registrados.", color = Color.Gray)
                } else {
                    LazyColumn {
                        items(items.sortedByDescending { it.createdAt }, key = { it.id }) { p ->
                            val date = sdf.format(Date(p.createdAt))
                                .replace(" a. m.", " a.m.")
                                .replace(" p. m.", " p.m.")

                            Column {
                                Text(
                                    text = "${labelFor(p.type)} — $${cop(p.amount)}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Blue
                                )
                                Text(
                                    text = date,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                                HorizontalDivider(Modifier.padding(vertical = 8.dp), thickness = 0.5.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}