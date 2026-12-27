package es.huellas.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

/**
 * Refugio de animales. Es la tabla `refugio`.
 *
 * @property nombre no se puede repetir, tampoco cambiando mayúsculas por minúsculas
 * @property capacidad número de animales que caben a la vez
 */
@Entity(tableName = "refugio", indices = [Index("nombre", unique = true)])
data class Refugio(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id_refugio") val id: Int = 0,
    @ColumnInfo(collate = ColumnInfo.NOCASE) val nombre: String,
    val direccion: String,
    val telefono: String,
    val email: String,
    val capacidad: Int
) : Serializable

/**
 * Relación N:M entre usuarios y refugios: un cuidador puede llevar varios refugios y un refugio puede
 * tener varios cuidadores. Es la tabla `cuidador_refugio`.
 */
@Entity(
    tableName = "cuidador_refugio",
    primaryKeys = ["id_usuario", "id_refugio"],
    foreignKeys = [
        ForeignKey(Usuario::class, parentColumns = ["id_usuario"], childColumns = ["id_usuario"]),
        ForeignKey(Refugio::class, parentColumns = ["id_refugio"], childColumns = ["id_refugio"])
    ],
    indices = [Index("id_refugio")]
)
data class CuidadorRefugio(
    @ColumnInfo(name = "id_usuario") val idUsuario: Int,
    @ColumnInfo(name = "id_refugio") val idRefugio: Int
)

/**
 * Relación N:M entre animales y refugios: un animal puede pasar por varios refugios a lo largo de su
 * vida. Es la tabla `acogida`.
 *
 * @property fechaEntrada momento en el que llega, en milisegundos
 * @property fechaSalida momento en el que se va, o `null` mientras siga en el refugio
 */
@Entity(
    tableName = "acogida",
    primaryKeys = ["id_animal", "id_refugio", "fecha_entrada"],
    foreignKeys = [
        ForeignKey(Animal::class, parentColumns = ["id_animal"], childColumns = ["id_animal"]),
        ForeignKey(Refugio::class, parentColumns = ["id_refugio"], childColumns = ["id_refugio"])
    ],
    indices = [Index("id_refugio")]
)
data class Acogida(
    @ColumnInfo(name = "id_animal") val idAnimal: Int,
    @ColumnInfo(name = "id_refugio") val idRefugio: Int,
    @ColumnInfo(name = "fecha_entrada") val fechaEntrada: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "fecha_salida") val fechaSalida: Long? = null
)
