package es.huellas.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

/**
 * Animal registrado en la aplicación. Es la tabla `animal`.
 *
 * Puede ser la mascota de un usuario o vivir en un refugio. En el segundo caso no tiene dueño, y el
 * refugio en el que está se sabe por la tabla `acogida`.
 *
 * @property raza vacía si no se conoce
 * @property descripcion texto del anuncio de adopción, vacío hasta que se publica
 * @property idDueno usuario con el que vive, o `null` si está en un refugio
 */
@Entity(
    tableName = "animal",
    foreignKeys = [
        ForeignKey(Usuario::class, parentColumns = ["id_usuario"], childColumns = ["id_dueno"])
    ],
    indices = [Index("id_dueno")]
)
data class Animal(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id_animal") val id: Int = 0,
    val nombre: String,
    val especie: String,
    val raza: String = "",
    val edad: Int,
    val descripcion: String = "",
    val estado: EstadoAnimal = EstadoAnimal.EN_CASA,
    @ColumnInfo(name = "id_dueno") val idDueno: Int? = null
) : Serializable
