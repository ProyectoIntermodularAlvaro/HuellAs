package es.huellas.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import es.huellas.model.Usuario

/** Acceso a la tabla `usuario`. */
@Dao
interface UsuarioDAO {

    /** Guarda una cuenta nueva. */
    @Insert
    fun insertar(usuario: Usuario)

    /** Devuelve la cuenta que tiene ese email, escrito en minúsculas, o `null` si no hay ninguna. */
    @Query("SELECT * FROM usuario WHERE email = :email")
    fun buscarPorEmail(email: String): Usuario?
}
