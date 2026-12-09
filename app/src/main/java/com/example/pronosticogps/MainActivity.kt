package com.example.pronosticogps

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

// ===================== VISTA (la pantalla) =====================

// Activity principal: solo carga la pantalla de Compose
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaPronostico()
                }
            }
        }
    }
}

// La única pantalla de la app.
// viewModel() crea el ViewModel (o reutiliza el mismo si se gira la pantalla).
@Composable
fun PantallaPronostico(vm: PronosticoViewModel = viewModel()) {

    // Observa la lista de Room. Cada vez que se guarda un pronóstico, se actualiza.
    val historial by vm.historial.collectAsState(initial = emptyList())

    // Variable local para mostrar u ocultar el historial
    var mostrarHistorial by remember { mutableStateOf(false) }

    // Pide el permiso de ubicación en tiempo de ejecución (Android 6+ lo exige).
    // Cuando el usuario responde, se ejecuta este bloque con el resultado.
    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val concedido = permisos.values.any { it } // ¿Aceptó al menos uno (precisa o aproximada)?
        if (concedido) vm.obtenerUbicacion()
        else vm.mostrarToast("Sin permiso de ubicación no se puede usar el GPS")
    }

    // Column: acomoda los elementos uno debajo de otro
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Pronóstico", fontSize = 28.sp)

        // ---- Botón GPS: pide permiso y llena latitud/longitud ----
        OutlinedButton(onClick = {
            pedirPermiso.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }) {
            Text("Usar mi ubicación (GPS)")
        }

        // ---- Campos obligatorios (*) ----
        OutlinedTextField(
            value = vm.latitud,
            onValueChange = { vm.cambiarLatitud(it) }, // Avisa al ViewModel lo que se escribe
            label = { Text("Latitud *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), // Teclado numérico
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = vm.longitud,
            onValueChange = { vm.cambiarLongitud(it) },
            label = { Text("Longitud *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // ---- Botones Guardar e Historial ----
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(onClick = { vm.guardar() }, enabled = !vm.cargando) {
                Text("Guardar")
            }
            Button(onClick = { mostrarHistorial = !mostrarHistorial }) {
                Text(if (mostrarHistorial) "Ocultar historial" else "Historial")
            }
        }

        // ---- Indicador de carga ----
        if (vm.cargando) CircularProgressIndicator()

        // ---- Último pronóstico obtenido ----
        vm.ultimo?.let { TarjetaPronostico(it) }

        // ---- Historial (datos de Room) ----
        if (mostrarHistorial) {
            Text("Historial (${historial.size})", fontSize = 20.sp)
            // LazyColumn: lista con scroll que solo dibuja lo que se ve
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(historial) { pronostico ->
                    TarjetaPronostico(pronostico)
                }
            }
        }
    }
}

// Tarjeta que muestra un pronóstico (se reutiliza para el último y para el historial)
@Composable
fun TarjetaPronostico(p: Pronostico) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("${p.temperatura} °C  -  ${p.descripcion}", fontSize = 18.sp)
            Text("Viento: ${p.viento} km/h")
            Text("Lat: ${p.latitud}, Lon: ${p.longitud}")
            Text(p.fecha, fontSize = 12.sp)
        }
    }
}
