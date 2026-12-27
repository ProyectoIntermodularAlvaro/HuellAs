package es.huellas

import androidx.room.Room
import es.huellas.model.Animal
import es.huellas.model.Refugio
import es.huellas.model.Rol
import es.huellas.model.Usuario
import es.huellas.repository.HuellasDatabase
import es.huellas.service.HuellasService
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

/**
 * Lo que comparten las pruebas: una base de datos en memoria, vacía al empezar cada una, y datos de ejemplo.
 *
 * Robolectric simula Android en el ordenador, por eso Room funciona sin emulador.
 */
@RunWith(RobolectricTestRunner::class)
abstract class PruebaBase {

    protected lateinit var bd: HuellasDatabase
    protected lateinit var servicio: HuellasService

    @Before
    fun abrirBaseDatos() {
        bd = Room.inMemoryDatabaseBuilder(RuntimeEnvironment.getApplication(), HuellasDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        servicio = HuellasService(bd)
    }

    @After
    fun cerrarBaseDatos() = bd.close()

    /** Datos correctos de una cuenta. Cada prueba cambia solo el que quiere comprobar. */
    protected fun datosUsuario(email: String = "ana@huellas.es", rol: Rol = Rol.USUARIO, edad: Int = 30) =
        Usuario(
            nombre = email.substringBefore('@'), email = email, password = CLAVE, telefono = "926123456",
            direccion = "Calle Toledo 1", edad = edad, rol = rol
        )

    /** Datos correctos de un refugio. */
    protected fun datosRefugio(nombre: String = "La Huella", capacidad: Int = 5) = Refugio(
        nombre = nombre, direccion = "Camino Viejo 3", telefono = "926654321",
        email = "refugio@huellas.es", capacidad = capacidad
    )

    /** Datos correctos de un animal. */
    protected fun datosAnimal(nombre: String = "Toby", edad: Int = 3) =
        Animal(nombre = nombre, especie = "Perro", raza = "Mestizo", edad = edad)

    /** Registra una cuenta y devuelve el usuario con la sesión iniciada. */
    protected fun entrarComo(email: String, rol: Rol = Rol.USUARIO, edad: Int = 30): Usuario {
        servicio.registrar(datosUsuario(email, rol, edad))
        return servicio.login(email, CLAVE)
    }

    /** Crea un refugio y devuelve su id. */
    protected fun crearRefugio(cuidador: Usuario, nombre: String = "La Huella", capacidad: Int = 5): Int {
        servicio.refugios.crear(cuidador, datosRefugio(nombre, capacidad))
        return servicio.refugios.listar(cuidador).first { it.refugio.nombre == nombre }.refugio.id
    }

    /** Mete un animal en un refugio y devuelve su id. */
    protected fun acoger(cuidador: Usuario, idRefugio: Int, nombre: String = "Toby"): Int {
        servicio.refugios.acoger(cuidador, idRefugio, datosAnimal(nombre))
        return bd.animalDAO().listarPorRefugio(idRefugio).first { it.animal.nombre == nombre }.animal.id
    }

    /** Comprueba que una operación se rechaza y que lo hace con ese mensaje. */
    protected fun seRechaza(mensaje: String, operacion: () -> Unit) {
        val error = assertThrows(IllegalArgumentException::class.java) { operacion() }
        assertEquals(mensaje, error.message)
    }

    protected companion object {
        const val CLAVE = "Clave1234"
    }
}
