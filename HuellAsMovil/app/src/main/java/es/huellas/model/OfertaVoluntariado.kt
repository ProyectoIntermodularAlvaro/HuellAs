package es.huellas.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

/**
 * Anuncio con el que un refugio pide voluntarios. Es la tabla `oferta_voluntariado`.
 *
 * @property activa pasa a `false` cuando se cierra. No se borra, para conservar el historial
 */
@Entity(
    tableName = "oferta_voluntariado",
    foreignKeys = [
        ForeignKey(Refugio::class, parentColumns = ["id_refugio"], childColumns = ["id_refugio"])
    ],
    indices = [Index("id_refugio")]
)
data class OfertaVoluntariado(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id_oferta") val id: Int = 0,
    @ColumnInfo(name = "id_refugio") val idRefugio: Int,
    val titulo: String,
    val descripcion: String,
    val activa: Boolean = true
) : Serializable
