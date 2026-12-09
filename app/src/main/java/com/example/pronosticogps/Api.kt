package com.example.pronosticogps

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// ===================== MODELO: CONEXIÓN A OPEN-METEO (RETROFIT) =====================

// La API responde un JSON como este:
// {
//   "latitude": 18.84, "longitude": -99.18,
//   "current_weather": { "temperature": 22.5, "windspeed": 8.3, "weathercode": 1, "time": "2026-12-09T08:00" }
// }
// Gson convierte ese JSON a estas clases automáticamente.

data class PronosticoResponse(
    val latitude: Double,
    val longitude: Double,
    // @SerializedName: el nombre en el JSON es "current_weather", en Kotlin lo llamamos climaActual
    @SerializedName("current_weather") val climaActual: ClimaActual?
)

data class ClimaActual(
    val temperature: Double,  // Temperatura en °C
    val windspeed: Double,    // Velocidad del viento en km/h
    val weathercode: Int,     // Código del clima (0 = despejado, 61 = lluvia, etc.)
    val time: String          // Hora de la medición
)

// Interfaz con el endpoint. Retrofit genera el código por nosotros.
interface ApiService {

    // GET https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current_weather=true
    // Cada @Query agrega un parámetro a la URL.
    @GET("v1/forecast")
    suspend fun obtenerPronostico(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current_weather") climaActual: Boolean = true
    ): PronosticoResponse
}

// Objeto que crea Retrofit una sola vez
object RetrofitClient {

    // Parte fija de la URL (la del proyector). Debe terminar en "/"
    private const val BASE_URL = "https://api.open-meteo.com/"

    val api: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create()) // JSON <-> objetos Kotlin
        .build()
        .create(ApiService::class.java)
}

// Convierte el código numérico del clima (estándar WMO) a texto
fun describirClima(codigo: Int): String = when (codigo) {
    0 -> "Despejado"
    1, 2 -> "Parcialmente nublado"
    3 -> "Nublado"
    45, 48 -> "Niebla"
    51, 53, 55, 56, 57 -> "Llovizna"
    61, 63, 65, 66, 67, 80, 81, 82 -> "Lluvia"
    71, 73, 75, 77, 85, 86 -> "Nieve"
    95, 96, 99 -> "Tormenta"
    else -> "Desconocido"
}
