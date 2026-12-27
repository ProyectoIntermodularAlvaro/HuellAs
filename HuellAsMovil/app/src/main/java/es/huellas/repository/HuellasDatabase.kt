package es.huellas.repository

import androidx.room.Database
import androidx.room.RoomDatabase
import es.huellas.model.Acogida
import es.huellas.model.Adopcion
import es.huellas.model.AdopcionDetalle
import es.huellas.model.Animal
import es.huellas.model.AnimalAcogido
import es.huellas.model.CuidadorRefugio
import es.huellas.model.Donacion
import es.huellas.model.DonacionDetalle
import es.huellas.model.OfertaActiva
import es.huellas.model.OfertaVoluntariado
import es.huellas.model.Refugio
import es.huellas.model.Usuario

/**
 * Base de datos SQLite de la aplicación, creada con Room.
 *
 * Sustituye a los ficheros binarios del Sprint 1. Se abre una sola vez, en [es.huellas.HuellasApplication].
 * Cada función devuelve el DAO de un módulo; su código lo genera Room al compilar.
 *
 * Las funciones de los DAO no son `suspend` porque solo las llama el servidor, que ya atiende a cada
 * cliente en su propio hilo.
 */
@Database(
    entities = [
        Usuario::class, Animal::class, Refugio::class, CuidadorRefugio::class,
        Acogida::class, Adopcion::class, Donacion::class, OfertaVoluntariado::class
    ],
    views = [AnimalAcogido::class, AdopcionDetalle::class, DonacionDetalle::class, OfertaActiva::class],
    version = 1,
    exportSchema = false
)
abstract class HuellasDatabase : RoomDatabase() {
    abstract fun usuarioDAO(): UsuarioDAO
    abstract fun animalDAO(): AnimalDAO
    abstract fun refugioDAO(): RefugioDAO
    abstract fun adopcionDAO(): AdopcionDAO
    abstract fun donacionDAO(): DonacionDAO
    abstract fun voluntariadoDAO(): VoluntariadoDAO
}
