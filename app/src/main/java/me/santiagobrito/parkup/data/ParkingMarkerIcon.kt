package me.santiagobrito.parkup.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import me.santiagobrito.parkup.R

/**
 * Genera un icono personalizado para los marcadores del mapa
 * a partir de un recurso drawable.
 */
fun parkingMarkerIcon(
    context: Context,
    size: Int = 96
): BitmapDescriptor {
    // Intentamos decodificar el recurso ic_parqueadero
    val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.ic_parqueadero)
        ?: return BitmapDescriptorFactory.defaultMarker() // Si no existe el icono, usa el rojo por defecto

    // Escalamos el bitmap al tamaño deseado para que no tape todo el mapa
    val scaled = Bitmap.createScaledBitmap(bitmap, size, size, true)

    return BitmapDescriptorFactory.fromBitmap(scaled)
}