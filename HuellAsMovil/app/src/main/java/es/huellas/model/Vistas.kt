package es.huellas.model

import androidx.room.ColumnInfo
import androidx.room.DatabaseView
import androidx.room.Embedded
import java.io.Serializable

/**
 * Animal que está ahora mismo en un refugio, con el nombre de ese refugio.
 *
 * Es una vista de la base de datos: el JOIN se escribe una sola vez aquí y las consultas de los DAO la
 * usan como si fuera una tabla. Con `@Embedded`, las columnas de `animal` rellenan un [Animal] completo. Las
 * demás vistas de este fichero funcionan igual.
 */
@DatabaseView(
    viewName = "animal_acogido",
    value = """
        SELECT a.*, r.id_refugio, r.nombre AS refugio
        FROM animal a
        JOIN acogida ac ON ac.id_animal = a.id_animal
        JOIN refugio r ON r.id_refugio = ac.id_refugio
        WHERE ac.fecha_salida IS NULL
    """
)
data class AnimalAcogido(
    @Embedded val animal: Animal,
    @ColumnInfo(name = "id_refugio") val idRefugio: Int,
    val refugio: String
) : Serializable

/** Adopción con los nombres de quienes participan y el teléfono de quien la pide. */
@DatabaseView(
    viewName = "adopcion_detalle",
    value = """
        SELECT ad.*, a.nombre AS animal, r.nombre AS refugio, u.nombre AS solicitante, u.telefono
        FROM adopcion ad
        JOIN animal a ON a.id_animal = ad.id_animal
        JOIN refugio r ON r.id_refugio = ad.id_refugio
        JOIN usuario u ON u.id_usuario = ad.id_usuario
    """
)
data class AdopcionDetalle(
    @Embedded val adopcion: Adopcion,
    val animal: String,
    val refugio: String,
    val solicitante: String,
    val telefono: String
) : Serializable

/** Donación con el nombre de quien la hace. */
@DatabaseView(
    viewName = "donacion_detalle",
    value = """
        SELECT d.*, u.nombre AS donante
        FROM donacion d
        JOIN usuario u ON u.id_usuario = d.id_usuario
    """
)
data class DonacionDetalle(
    @Embedded val donacion: Donacion,
    val donante: String
) : Serializable

/** Oferta de voluntariado que sigue abierta, con el nombre y el teléfono del refugio. */
@DatabaseView(
    viewName = "oferta_activa",
    value = """
        SELECT o.*, r.nombre AS refugio, r.telefono
        FROM oferta_voluntariado o
        JOIN refugio r ON r.id_refugio = o.id_refugio
        WHERE o.activa = 1
    """
)
data class OfertaActiva(
    @Embedded val oferta: OfertaVoluntariado,
    val refugio: String,
    val telefono: String
) : Serializable

/**
 * Refugio con sus totales. No es una vista porque depende de quién pregunta: lo rellena
 * [es.huellas.repository.RefugioDAO.listar].
 *
 * @property ocupadas animales que viven ahora en el refugio
 * @property recaudado suma de todas sus donaciones, en euros
 * @property gestionado `true` si quien pregunta es uno de sus cuidadores
 */
data class RefugioDetalle(
    @Embedded val refugio: Refugio,
    val ocupadas: Int,
    val recaudado: Double,
    val gestionado: Boolean
) : Serializable

/**
 * Todo lo que ve un cuidador al entrar a gestionar uno de sus refugios.
 *
 * @property cuidadores nombres de las personas que lo gestionan
 * @property solicitudes adopciones que están pendientes de respuesta
 */
data class FichaRefugio(
    val refugio: Refugio,
    val cuidadores: List<String>,
    val animales: List<AnimalAcogido>,
    val solicitudes: List<AdopcionDetalle>,
    val ofertas: List<OfertaActiva>,
    val donaciones: List<DonacionDetalle>
) : Serializable
