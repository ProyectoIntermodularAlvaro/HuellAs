package es.huellas.repository

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import es.huellas.model.Acogida
import es.huellas.model.Animal
import es.huellas.model.AnimalAcogido

/** Acceso a la tabla `animal` y a `acogida`, que dice en qué refugio está cada uno. */
@Dao
interface AnimalDAO {

    /** Guarda un animal y devuelve el id que le ha dado la base de datos. */
    @Insert
    fun insertar(animal: Animal): Long

    /** Guarda los cambios de un animal que ya existe. */
    @Update
    fun actualizar(animal: Animal)

    /** Animales que viven con un usuario, también los que ha adoptado. */
    @Query("SELECT * FROM animal WHERE id_dueno = :idUsuario ORDER BY nombre")
    fun listarPorDueno(idUsuario: Int): List<Animal>

    /** Apunta la llegada de un animal a un refugio. */
    @Insert
    fun insertarAcogida(acogida: Acogida)

    /** Apunta la salida de un animal de su refugio, que recupera la plaza. */
    @Query("UPDATE acogida SET fecha_salida = :fecha WHERE id_animal = :idAnimal AND fecha_salida IS NULL")
    fun cerrarAcogida(idAnimal: Int, fecha: Long = System.currentTimeMillis())

    /** Devuelve un animal con su refugio actual, o `null` si no está en ninguno. */
    @Query("SELECT * FROM animal_acogido WHERE id_animal = :idAnimal")
    fun buscarAcogido(idAnimal: Int): AnimalAcogido?

    /** Animales que están ahora en un refugio. */
    @Query("SELECT * FROM animal_acogido WHERE id_refugio = :idRefugio ORDER BY nombre")
    fun listarPorRefugio(idRefugio: Int): List<AnimalAcogido>

    /** Animales anunciados por cualquier refugio. */
    @Query("SELECT * FROM animal_acogido WHERE estado = 'EN_ADOPCION' ORDER BY nombre")
    fun listarEnAdopcion(): List<AnimalAcogido>
}
