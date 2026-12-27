package es.huellas.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import es.huellas.model.Donacion
import es.huellas.model.DonacionDetalle

/** Acceso a la tabla `donacion`. */
@Dao
interface DonacionDAO {

    /** Guarda una donación nueva. */
    @Insert
    fun insertar(donacion: Donacion)

    /** Donaciones que ha recibido un refugio, de la más reciente a la más antigua. */
    @Query("SELECT * FROM donacion_detalle WHERE id_refugio = :idRefugio ORDER BY fecha DESC")
    fun listarPorRefugio(idRefugio: Int): List<DonacionDetalle>
}
