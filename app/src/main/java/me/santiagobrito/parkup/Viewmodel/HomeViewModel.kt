package me.santiagobrito.parkup.Viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.launch
import me.santiagobrito.parkup.data.ParkingRepository
import me.santiagobrito.parkup.data.ParkingSpot

class HomeViewModel : ViewModel() {
    // Nota: Si ParkingRepository tiene métodos estáticos, lo usamos directo.
    // Si no, dejamos la instancia aquí.
    private val _parkingSpots = mutableStateOf<List<ParkingSpot>>(emptyList())
    val parkingSpots: State<List<ParkingSpot>> = _parkingSpots

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    init {
        fetchParkings()
    }

    fun fetchParkings() {
        _isLoading.value = true
        // Usamos el método listenAllParkings que ya tenías en tu repositorio
        ParkingRepository.listenAllParkings { spots ->
            _parkingSpots.value = spots
            _isLoading.value = false
        }
    }

    fun searchParking(query: String, onFound: (LatLng) -> Unit) {
        val match = _parkingSpots.value.firstOrNull {
            it.name.contains(query, ignoreCase = true) ||
                    it.address.contains(query, ignoreCase = true)
        }
        match?.let {
            onFound(LatLng(it.latitude, it.longitude))
        }
    }
}