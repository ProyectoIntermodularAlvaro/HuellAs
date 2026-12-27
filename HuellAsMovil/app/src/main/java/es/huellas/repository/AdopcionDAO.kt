package es.huellas.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import es.huellas.model.Adopcion
import es.huellas.model.AdopcionDetalle

/** Acceso a la tabla `adopcion`. */
@Dao
interface AdopcionDAO {

    /** Guarda una solicitud nueva. */
    @Insert
    fun insertar(adopcion: Adopcion)

    /** Guarda los cambios de una solicitud que ya existe. */
    @Update
    fun actualizar(adopcion: Adopcion)

    /** Devuelve la solicitud identificada por su clave primaria, o `null` si no existe. */
    @Query(
        """
        SELECT * FROM adopcion
        WHERE id_animal = :idAnimal AND id_usuario = :idUsuario AND id_refugio = :idRefugio
        """
    )
    fun buscar(idAnimal: Int, idUsuario: Int, idRefugio: Int): Adopcion?

    /** Rechaza a la vez todas las solicitudes de un animal que sigan sin respuesta. */
    @Query("UPDATE adopcion SET estado = 'RECHAZADA' WHERE id_animal = :idAnimal AND estado = 'PENDIENTE'")
    fun rechazarPendientes(idAnimal: Int)

    /** Solicitudes que ha hecho un usuario, de la más reciente a la más antigua. */
    @Query("SELECT * FROM adopcion_detalle WHERE id_usuario = :idUsuario ORDER BY fecha DESC")
    fun listarPorUsuario(idUsuario: Int): List<AdopcionDetalle>

    /** Solicitudes que un refugio tiene sin contestar, por orden de llegada. */
    @Query("SELECT * FROM adopcion_detalle WHERE id_refugio = :idRefugio AND estado = 'PENDIENTE' ORDER BY fecha")
    fun listarPendientes(idRefugio: Int): List<AdopcionDetalle>
}
