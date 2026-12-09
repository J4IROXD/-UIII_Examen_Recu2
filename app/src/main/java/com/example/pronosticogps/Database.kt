package com.example.pronosticogps

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

// ===================== MODELO: BASE DE DATOS LOCAL (ROOM) =====================

// ENTIDAD: representa la tabla "pronosticos". Cada objeto Pronostico es una fila.
@Entity(tableName = "pronosticos")
data class Pronostico(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // Llave primaria, se genera sola
    val fecha: String,        // Cuándo se guardó, ej. "09/12/2026 08:10:00"
    val latitud: Double,      // Ej. 18.8428
    val longitud: Double,     // Ej. -99.1828
    val temperatura: Double,  // °C
    val viento: Double,       // km/h
    val descripcion: String   // Ej. "Despejado", "Lluvia"
)

// DAO (Data Access Object): las operaciones sobre la tabla.
@Dao
interface PronosticoDao {

    // Inserta un pronóstico. "suspend" = se ejecuta dentro de una corrutina (no bloquea la pantalla)
    @Insert
    suspend fun insertar(pronostico: Pronostico)

    // Obtiene todos los pronósticos, del más nuevo al más viejo.
    // Regresa un Flow: cada vez que la tabla cambia, la lista se actualiza sola en la pantalla.
    @Query("SELECT * FROM pronosticos ORDER BY id DESC")
    fun obtenerTodos(): Flow<List<Pronostico>>
}

// BASE DE DATOS: une las entidades con sus DAOs.
@Database(entities = [Pronostico::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pronosticoDao(): PronosticoDao

    companion object {
        private var instancia: AppDatabase? = null

        // Crea la base de datos solo una vez (patrón Singleton) y después reutiliza la misma
        fun obtener(context: Context): AppDatabase {
            if (instancia == null) {
                instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "pronosticos.db" // Nombre del archivo de la base de datos
                ).build()
            }
            return instancia!!
        }
    }
}
