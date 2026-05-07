package me.santiagobrito.parkup.Screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults.cardElevation
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import me.santiagobrito.parkup.data.Booking
import me.santiagobrito.parkup.data.BookingRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.*
import java.util.*

// Si no tienes definido "Blue" en un archivo de constantes, usa el color directo
private val BrandBlue = Color(0xFF3B82F6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(parkingId: String = "") {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { BookingRepository() }

    val todayMillis = remember { Instant.now().toEpochMilli() }
    val dateState = rememberDatePickerState(initialSelectedDateMillis = todayMillis)
    val timeState = rememberTimePickerState(is24Hour = true, initialHour = 14, initialMinute = 0)
    var showTime by remember { mutableStateOf(false) }

    val snackbar = remember { SnackbarHostState() }

    // Estado para "Mis reservas"
    var showMyBookings by remember { mutableStateOf(false) }
    // Importante: collectAsState requiere la dependencia de corrutinas en Compose
    val bookings by repo.listenMyBookings().collectAsState(initial = emptyList())

    fun canCancel(b: Booking, minAdvanceMin: Long = 30L): Boolean {
        val now = System.currentTimeMillis()
        return b.status == "reserved" && now < b.startAt - (minAdvanceMin * 60_000)
    }

    val scheme = MaterialTheme.colorScheme.copy(
        primary = BrandBlue,
        primaryContainer = BrandBlue,
        onPrimary = Color.White
    )

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Calendario") },
                    actions = {
                        TextButton(onClick = { showMyBookings = true }) {
                            Text("Mis reservas", color = BrandBlue)
                        }
                    }
                )
            },
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    "Programa tus próximas visitas.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF666666),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = cardElevation(defaultElevation = 2.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer(scaleX = 0.90f, scaleY = 0.90f)
                        ) {
                            DatePicker(
                                state = dateState,
                                showModeToggle = false,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(Modifier.height(6.dp))

                        OutlinedButton(
                            onClick = { showTime = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(String.format("%02d:%02d", timeState.hour, timeState.minute))
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                val canReserve = dateState.selectedDateMillis != null
                Button(
                    enabled = canReserve,
                    onClick = {
                        val millis = dateState.selectedDateMillis ?: return@Button
                        val selectedDate = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault()).toLocalDate()
                        val selectedTime = LocalTime.of(timeState.hour, timeState.minute)

                        val start = ZonedDateTime.of(
                            selectedDate, selectedTime, ZoneId.systemDefault()
                        ).toInstant().toEpochMilli()
                        val end = start + 60 * 60 * 1000L // 1h por defecto

                        scope.launch {
                            try {
                                repo.create(parkingId = if(parkingId.isEmpty()) "General" else parkingId,
                                    startAt = start,
                                    endAt = end)
                                snackbar.showSnackbar("Tu reserva se creó correctamente")
                            } catch (e: Exception) {
                                Toast.makeText(ctx, e.message ?: "Error al reservar", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandBlue,
                        contentColor = Color.White
                    )
                ) { Text("Reservar cita") }

                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showTime) {
        Dialog(onDismissRequest = { showTime = false }) {
            Surface(shape = RoundedCornerShape(16.dp), tonalElevation = 2.dp) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    TimePicker(state = timeState)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showTime = false }) { Text("Cancelar") }
                        Spacer(Modifier.width(8.dp))
                        TextButton(onClick = { showTime = false }) { Text("OK") }
                    }
                }
            }
        }
    }

    if (showMyBookings) {
        Dialog(onDismissRequest = { showMyBookings = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Mis reservas", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))

                    if (bookings.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Aún no tienes reservas")
                        }
                    } else {
                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(bookings, key = { it.id }) { b ->
                                val sdf = remember { SimpleDateFormat("EEE d MMM, HH:mm", Locale.getDefault()) }
                                val start = sdf.format(Date(b.startAt))
                                val cancellable = canCancel(b)

                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("ID Parqueo: ${b.parkingId}", style = MaterialTheme.typography.bodySmall)
                                        Text("Fecha: $start", style = MaterialTheme.typography.bodyMedium)
                                        Text("Estado: ${b.status.uppercase()}", color = if(b.status == "reserved") Color.Green else Color.Red)

                                        if (cancellable) {
                                            Button(
                                                onClick = {
                                                    scope.launch {
                                                        try {
                                                            repo.cancelBooking(b.id)
                                                            snackbar.showSnackbar("Reserva cancelada")
                                                        } catch (e: Exception) {
                                                            snackbar.showSnackbar(e.message ?: "Error")
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.align(Alignment.End).padding(top = 8.dp)
                                            ) { Text("Cancelar") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    TextButton(
                        onClick = { showMyBookings = false },
                        modifier = Modifier.align(Alignment.End)
                    ) { Text("Cerrar") }
                }
            }
        }
    }
}