package es.huellas.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import es.huellas.model.OfertaActiva
import es.huellas.model.OfertaVoluntariado

/** Acceso a la tabla `oferta_voluntariado`. */
@Dao
interface VoluntariadoDAO {

    /** Guarda una oferta nueva. */
    @Insert
    fun insertar(oferta: OfertaVoluntariado)

    /** Cierra una oferta, que deja de salir en las listas. */
    @Query("UPDATE oferta_voluntariado SET activa = 0 WHERE id_oferta = :idOferta")
    fun cerrar(idOferta: Int)

    /** Devuelve una oferta abierta, o `null` si no existe o ya está cerrada. */
    @Query("SELECT * FROM oferta_activa WHERE id_oferta = :idOferta")
    fun buscar(idOferta: Int): OfertaActiva?

    /** Ofertas abiertas de todos los refugios. */
    @Query("SELECT * FROM oferta_activa ORDER BY id_oferta DESC")
    fun listar(): List<OfertaActiva>

    /** Ofertas abiertas de un refugio. */
    @Query("SELECT * FROM oferta_activa WHERE id_refugio = :idRefugio ORDER BY id_oferta DESC")
    fun listarPorRefugio(idRefugio: Int): List<OfertaActiva>
}
