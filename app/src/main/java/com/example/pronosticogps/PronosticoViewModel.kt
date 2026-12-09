package com.example.pronosticogps

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ===================== VIEWMODEL (la lógica de la app) =====================
// AndroidViewModel nos da "application": lo necesitamos para el GPS, Room y los Toast.
class PronosticoViewModel(application: Application) : AndroidViewModel(application) {

    // ---------- Estado que la pantalla observa ----------
    // Cuando cambian, Compose redibuja la pantalla automáticamente.
    var latitud by mutableStateOf("")            // Texto del campo Latitud
        private set
    var longitud by mutableStateOf("")           // Texto del campo Longitud
        private set
    var cargando by mutableStateOf(false)        // true mientras se consulta la API o el GPS
        private set
    var ultimo by mutableStateOf<Pronostico?>(null) // Último pronóstico obtenido (para mostrarlo)
        private set

    // ---------- Fuentes de datos ----------
    private val dao = AppDatabase.obtener(application).pronosticoDao() // Room
    private val api = RetrofitClient.api                               // Retrofit

    // Lista de pronósticos guardados (Flow de Room, se actualiza sola)
    val historial = dao.obtenerTodos()

    // GPS: servicio del sistema que da la ubicación
    private val locationManager =
        application.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    // Los llama la pantalla cuando el usuario escribe en los campos
    fun cambiarLatitud(valor: String) { latitud = valor }
    fun cambiarLongitud(valor: String) { longitud = valor }

    // ---------------------- GPS ----------------------
    // @SuppressLint: la pantalla ya pidió el permiso antes de llamar esta función
    @SuppressLint("MissingPermission")
    fun obtenerUbicacion() {
        // ¿Está prendido el GPS o la ubicación por red?
        val gpsActivo = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val redActiva = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        if (!gpsActivo && !redActiva) {
            mostrarToast("Activa la ubicación del teléfono")
            return
        }
        val proveedor = if (gpsActivo) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER

        // 1) Intentar con la última ubicación conocida (es instantáneo)
        val ultima = locationManager.getLastKnownLocation(proveedor)
        if (ultima != null) {
            ponerUbicacion(ultima)
            return
        }

        // 2) Si no hay, pedir una ubicación nueva y dejar de escuchar al recibir la primera
        cargando = true
        mostrarToast("Buscando señal GPS...")
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                ponerUbicacion(location)
                cargando = false
                locationManager.removeUpdates(this) // Ya la tenemos, dejamos de escuchar (ahorra batería)
            }
            // Métodos obligatorios en Android viejitos (no los usamos)
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        locationManager.requestLocationUpdates(proveedor, 0L, 0f, listener, Looper.getMainLooper())
    }

    // Pone la latitud y longitud del GPS en los campos de texto
    private fun ponerUbicacion(location: Location) {
        latitud = "%.4f".format(Locale.US, location.latitude)   // Locale.US: usa punto decimal
        longitud = "%.4f".format(Locale.US, location.longitude)
    }

    // ---------------------- BOTÓN GUARDAR ----------------------
    // Valida los campos, consulta la API con Retrofit y guarda el resultado en Room.
    fun guardar() {
        // Validación: latitud y longitud son obligatorios (*) y deben ser números válidos
        val lat = latitud.toDoubleOrNull()
        val lon = longitud.toDoubleOrNull()
        if (lat == null || lon == null) {
            mostrarToast("Latitud y longitud son obligatorias y deben ser números")
            return
        }
        if (lat !in -90.0..90.0 || lon !in -180.0..180.0) {
            mostrarToast("Latitud: -90 a 90, Longitud: -180 a 180")
            return
        }

        // Corrutina: la petición de red y la BD no congelan la pantalla.
        // viewModelScope se cancela solo cuando se destruye el ViewModel.
        viewModelScope.launch {
            cargando = true
            try {
                // 1) Pedir el pronóstico a Open-Meteo
                val respuesta = api.obtenerPronostico(lat, lon)
                val clima = respuesta.climaActual
                if (clima == null) {
                    mostrarToast("La API no regresó el clima actual")
                } else {
                    // 2) Convertir la respuesta en una fila de la tabla
                    val pronostico = Pronostico(
                        fecha = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date()),
                        latitud = lat,
                        longitud = lon,
                        temperatura = clima.temperature,
                        viento = clima.windspeed,
                        descripcion = describirClima(clima.weathercode)
                    )
                    // 3) Guardar en Room y mostrarlo en pantalla
                    dao.insertar(pronostico)
                    ultimo = pronostico
                    mostrarToast("Pronóstico guardado")
                }
            } catch (e: IOException) {
                // Sin internet, timeout, servidor caído...
                mostrarToast("No se pudo conectar al servidor")
            } catch (e: HttpException) {
                // El servidor respondió con error (400, 404, 500...)
                mostrarToast("Error del servidor: código ${e.code()}")
            } catch (e: Exception) {
                // Cualquier otro error inesperado
                mostrarToast("Error: ${e.message}")
            } finally {
                cargando = false // Se ejecuta siempre, haya error o no
            }
        }
    }

    // Muestra un mensaje flotante corto
    fun mostrarToast(texto: String) {
        Toast.makeText(getApplication(), texto, Toast.LENGTH_SHORT).show()
    }
}
