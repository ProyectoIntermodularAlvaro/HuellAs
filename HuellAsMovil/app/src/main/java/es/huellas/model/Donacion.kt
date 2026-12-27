package es.huellas.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

/**
 * Dinero que un usuario da a un refugio. Es la tabla `donacion`.
 *
 * La aplicación solo lleva el registro, no cobra nada.
 *
 * @property importe cantidad en euros
 * @property fecha momento de la donación, en milisegundos
 */
@Entity(
    tableName = "donacion",
    foreignKeys = [
        ForeignKey(Usuario::class, parentColumns = ["id_usuario"], childColumns = ["id_usuario"]),
        ForeignKey(Refugio::class, parentColumns = ["id_refugio"], childColumns = ["id_refugio"])
    ],
    indices = [Index("id_usuario"), Index("id_refugio")]
)
data class Donacion(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id_donacion") val id: Int = 0,
    @ColumnInfo(name = "id_usuario") val idUsuario: Int,
    @ColumnInfo(name = "id_refugio") val idRefugio: Int,
    val importe: Double,
    @ColumnInfo(name = "metodo_pago") val metodoPago: MetodoPago,
    val fecha: Long = System.currentTimeMillis()
) : Serializable

/**
 * Forma en la que se entrega una donación.
 *
 * @property descripcion texto que se enseña en pantalla
 */
enum class MetodoPago(val descripcion: String) {
    METALICO("Metálico"),
    BIZUM("Bizum"),
    TRANSFERENCIA("Transferencia")
}
