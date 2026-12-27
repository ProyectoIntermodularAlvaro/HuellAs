package es.huellas.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import es.huellas.model.CuidadorRefugio
import es.huellas.model.Refugio
import es.huellas.model.RefugioDetalle

/** Acceso a la tabla `refugio` y a `cuidador_refugio`, que dice quién gestiona cada uno. */
@Dao
interface RefugioDAO {

    /** Guarda un refugio y devuelve el id que le ha dado la base de datos. */
    @Insert
    fun insertar(refugio: Refugio): Long

    /** Asigna un cuidador a un refugio. */
    @Insert
    fun insertarCuidador(cuidador: CuidadorRefugio)

    /** Devuelve el refugio que tiene ese nombre, o `null` si está libre. */
    @Query("SELECT * FROM refugio WHERE nombre = :nombre")
    fun buscarPorNombre(nombre: String): Refugio?

    /** Devuelve el refugio solo si lo gestiona ese usuario; si no, `null`. */
    @Query(
        """
        SELECT r.* FROM refugio r
        JOIN cuidador_refugio c ON c.id_refugio = r.id_refugio
        WHERE r.id_refugio = :idRefugio AND c.id_usuario = :idUsuario
        """
    )
    fun buscarGestionado(idRefugio: Int, idUsuario: Int): Refugio?

    /** Nombres de los cuidadores de un refugio. */
    @Query(
        """
        SELECT u.nombre FROM usuario u
        JOIN cuidador_refugio c ON c.id_usuario = u.id_usuario
        WHERE c.id_refugio = :idRefugio
        ORDER BY u.nombre
        """
    )
    fun listarCuidadores(idRefugio: Int): List<String>

    /**
     * Todos los refugios con sus totales, indicando cuáles gestiona [idUsuario].
     *
     * Cada total es una subconsulta para que también salgan, con cero, los refugios sin animales o sin
     * donaciones.
     */
    @Query(
        """
        SELECT r.*,
            (SELECT COUNT(*) FROM acogida a
             WHERE a.id_refugio = r.id_refugio AND a.fecha_salida IS NULL) AS ocupadas,
            (SELECT COALESCE(SUM(d.importe), 0) FROM donacion d
             WHERE d.id_refugio = r.id_refugio) AS recaudado,
            EXISTS (SELECT 1 FROM cuidador_refugio c
             WHERE c.id_refugio = r.id_refugio AND c.id_usuario = :idUsuario) AS gestionado
        FROM refugio r
        ORDER BY r.nombre
        """
    )
    fun listar(idUsuario: Int): List<RefugioDetalle>
}
