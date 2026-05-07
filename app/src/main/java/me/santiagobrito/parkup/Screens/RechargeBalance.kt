package me.santiagobrito.parkup.Screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import me.santiagobrito.parkup.data.* private val Blue = Color(0xFF3B82F6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopUpScreen(
    onBack: () -> Unit,
    openMethods: (Long) -> Unit
) {
    var amountText by remember { mutableStateOf("") }
    val amount = amountText.filter { it.isDigit() }.toLongOrNull() ?: 0L

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recargar saldo") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Saldo actual: $ ${formatCOP(FakeWallet.balance)}",
                style = MaterialTheme.typography.titleMedium,
                color = Color.DarkGray
            )

            Spacer(Modifier.height(20.dp))

            // LA CORRECCIÓN ESTÁ AQUÍ ABAJO:
            OutlinedTextField(
                value = amountText,
                onValueChange = { if (it.all { char -> char.isDigit() }) amountText = it },
                prefix = { Text("$ ") },
                label = { Text("Monto a recargar") },
                placeholder = { Text("Ej: 50000") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Blue,
                    focusedLabelColor = Blue,
                    cursorColor = Blue
                )
            )

            Spacer(Modifier.height(24.dp))

            Button(
                enabled = amount >= 1000L,
                onClick = { openMethods(amount) },
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue
                )
            ) {
                Text("Elegir método de pago", color = Color.White)
            }

            if (amount > 0 && amount < 1000L) {
                Text(
                    text = "El monto mínimo es $1,000",
                    color = Color.Red,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}