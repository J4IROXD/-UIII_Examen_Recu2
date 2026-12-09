# Pronóstico GPS

App Android con Kotlin + Jetpack Compose, arquitectura MVVM, Room y Retrofit (API Open-Meteo).

## Archivos (app/src/main/java/com/example/pronosticogps/)
- **MainActivity.kt** → VISTA: pantalla con botón GPS, campos Latitud* y Longitud*, botones Guardar e Historial.
- **PronosticoViewModel.kt** → VIEWMODEL: obtiene la ubicación con LocationManager, valida los campos,
  consulta la API en una corrutina y guarda el resultado en Room.
- **Database.kt** → MODELO: Room (entidad `Pronostico`, `PronosticoDao`, `AppDatabase`).
- **Api.kt** → MODELO: Retrofit, GET a
  `https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current_weather=true`

## Flujo
GPS → llena latitud/longitud → Guardar → Retrofit consulta Open-Meteo → se guarda en Room →
el historial (Flow) se actualiza solo.

## Si el Gradle Sync falla con "Incompatible Gradle JVM version"
Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK → versión 21.
