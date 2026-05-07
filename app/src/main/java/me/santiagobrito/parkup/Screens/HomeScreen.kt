package me.santiagobrito.parkup.Screens

import android.Manifest
import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import me.santiagobrito.parkup.Viewmodel.HomeViewModel
import me.santiagobrito.parkup.data.parkingMarkerIcon

@Composable
fun HomeScreen(
    paddingValues: PaddingValues,
    mapsApiKey: String,
    onAddParking: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Estados observados desde el ViewModel
    val parkings by viewModel.parkingSpots
    var searchText by remember { mutableStateOf("") }

    // Estados locales de UI
    var hasLocation by remember { mutableStateOf(false) }
    var myLocation by remember { mutableStateOf<LatLng?>(null) }
    var destinoLatLng by remember { mutableStateOf<LatLng?>(null) }

    val fused = remember { LocationServices.getFusedLocationProviderClient(context) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(7.1193, -73.1227), 12f)
    }

    // --------- Gestión de Permisos y Ubicación ----------
    val permisosLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        hasLocation = granted[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (hasLocation) {
            scope.launch {
                try {
                    @SuppressLint("MissingPermission")
                    val loc = fused.lastLocation.await()
                    loc?.let {
                        val pos = LatLng(it.latitude, it.longitude)
                        myLocation = pos
                        cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(pos, 15f))
                    }
                } catch (e: Exception) {
                    // Manejo silencioso de error de ubicación
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        permisosLauncher.launch(
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        // Buscador superior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Buscar parqueaderos") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        viewModel.searchParking(searchText) { foundLatLng ->
                            destinoLatLng = foundLatLng
                            scope.launch {
                                cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(foundLatLng, 17f))
                            }
                        }
                    }
                )
            )

            Button(
                onClick = {
                    viewModel.searchParking(searchText) { foundLatLng ->
                        destinoLatLng = foundLatLng
                        scope.launch {
                            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(foundLatLng, 17f))
                        }
                    }
                },
                enabled = searchText.isNotBlank()
            ) {
                Text("Ir")
            }
        }

        Button(
            onClick = onAddParking,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text("Publicar mi parqueadero")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Mapa con datos del ViewModel
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(isMyLocationEnabled = hasLocation),
            uiSettings = MapUiSettings(myLocationButtonEnabled = hasLocation)
        ) {
            // Marcadores de los parqueaderos en Firestore
            parkings.forEach { parking ->
                if (parking.latitude != 0.0 && parking.longitude != 0.0) {
                    Marker(
                        state = MarkerState(position = LatLng(parking.latitude, parking.longitude)),
                        title = parking.name,
                        snippet = "${parking.address} - $${parking.pricePerHour}/h",
                        icon = parkingMarkerIcon(context)
                    )
                }
            }

            // Marcador de destino si se buscó algo
            destinoLatLng?.let {
                Marker(
                    state = MarkerState(position = it),
                    title = "Destino seleccionado"
                )
            }
        }
    }
}
