package es.huellas.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.io.Serializable

/**
 * Persona con cuenta en HuellAs. Es la tabla `usuario`.
 *
 * Sustituye a las clases Usuario y Dueno del Sprint 1: cualquier usuario puede tener mascotas, así que
 * «dueño» ya no es una clase aparte. Lo que distingue a un cuidador es su [rol].
 *
 * @property id lo genera la base de datos al guardar el usuario
 * @property email se guarda en minúsculas y no se puede repetir
 * @property password en la base de datos solo se guarda cifrada; en el usuario que recibe el cliente va vacía
 * @property edad se pide porque para adoptar hay que ser mayor de edad
 */
@Entity(tableName = "usuario", indices = [Index("email", unique = true)])
data class Usuario(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id_usuario") val id: Int = 0,
    val nombre: String,
    val email: String,
    val password: String,
    val telefono: String,
    val direccion: String,
    val edad: Int,
    val rol: Rol = Rol.USUARIO
) : Serializable

/**
 * Lo que puede hacer un usuario en la aplicación.
 *
 * @property descripcion texto que se enseña en pantalla
 */
enum class Rol(val descripcion: String) {

    /** Registra mascotas, adopta, dona y consulta las ofertas de voluntariado. */
    USUARIO("Usuario"),

    /** Hace lo mismo que un usuario y, además, crea refugios y gestiona los suyos. */
    CUIDADOR("Cuidador de refugio")
}
