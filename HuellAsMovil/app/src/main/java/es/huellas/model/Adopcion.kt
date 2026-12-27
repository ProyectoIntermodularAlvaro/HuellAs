package es.huellas.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import java.io.Serializable

/**
 * Relación ternaria entre un animal, el usuario que quiere adoptarlo y el refugio que lo tiene. Es la
 * tabla `adopcion`.
 *
 * Se crea al solicitar un animal, por eso no hay una entidad aparte para las solicitudes. Como la clave
 * primaria son los tres identificadores, nadie puede pedir dos veces el mismo animal al mismo refugio.
 *
 * @property fecha momento de la solicitud, en milisegundos
 */
@Entity(
    tableName = "adopcion",
    primaryKeys = ["id_animal", "id_usuario", "id_refugio"],
    foreignKeys = [
        ForeignKey(Animal::class, parentColumns = ["id_animal"], childColumns = ["id_animal"]),
        ForeignKey(Usuario::class, parentColumns = ["id_usuario"], childColumns = ["id_usuario"]),
        ForeignKey(Refugio::class, parentColumns = ["id_refugio"], childColumns = ["id_refugio"])
    ],
    indices = [Index("id_usuario"), Index("id_refugio")]
)
data class Adopcion(
    @ColumnInfo(name = "id_animal") val idAnimal: Int,
    @ColumnInfo(name = "id_usuario") val idUsuario: Int,
    @ColumnInfo(name = "id_refugio") val idRefugio: Int,
    val fecha: Long = System.currentTimeMillis(),
    val estado: EstadoAdopcion = EstadoAdopcion.PENDIENTE
) : Serializable

/**
 * Respuesta del refugio a una solicitud.
 *
 * @property descripcion texto que se enseña en pantalla
 */
enum class EstadoAdopcion(val descripcion: String) {

    /** El refugio todavía no ha contestado. */
    PENDIENTE("Pendiente"),

    /** El animal es de quien lo pidió. */
    APROBADA("Aprobada"),

    /** Un cuidador la ha rechazado, o el animal se lo ha quedado otra persona. */
    RECHAZADA("Rechazada")
}
