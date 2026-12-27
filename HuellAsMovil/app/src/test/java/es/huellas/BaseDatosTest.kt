package es.huellas

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import es.huellas.model.Adopcion
import es.huellas.model.Rol
import es.huellas.repository.HuellasDatabase
import es.huellas.service.HuellasService
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.robolectric.RuntimeEnvironment

/** Lo que garantiza la propia base de datos, aunque el servicio no lo comprobara. */
class BaseDatosTest : PruebaBase() {

    @Test
    fun losDatosSiguenAlCerrarYVolverAAbrir() {
        fun abrir() = Room
            .databaseBuilder(RuntimeEnvironment.getApplication(), HuellasDatabase::class.java, "prueba.db3")
            .allowMainThreadQueries()
            .build()

        val primera = abrir()
        HuellasService(primera).apply {
            registrar(datosUsuario("ana@huellas.es"))
            registrarMascota(login("ana@huellas.es", CLAVE), datosAnimal("Toby"))
        }
        primera.close()

        val segunda = abrir()
        val despues = HuellasService(segunda)
        val ana = despues.login("ana@huellas.es", CLAVE)
        assertEquals("Toby", despues.listarMascotas(ana).single().nombre)
        segunda.close()
    }

    @Test
    fun noAdmiteDosUsuariosConElMismoEmail() {
        bd.usuarioDAO().insertar(datosUsuario("ana@huellas.es"))
        assertThrows(SQLiteConstraintException::class.java) {
            bd.usuarioDAO().insertar(datosUsuario("ana@huellas.es"))
        }
    }

    @Test
    fun laClavePrimariaImpideRepetirUnaAdopcion() {
        val marta = entrarComo("marta@huellas.es", Rol.CUIDADOR)
        val refugio = crearRefugio(marta)
        val toby = acoger(marta, refugio)

        bd.adopcionDAO().insertar(Adopcion(toby, marta.id, refugio))
        assertThrows(SQLiteConstraintException::class.java) {
            bd.adopcionDAO().insertar(Adopcion(toby, marta.id, refugio))
        }
    }

    @Test
    fun noAdmiteMascotasDeUnDuenoQueNoExiste() {
        assertThrows(SQLiteConstraintException::class.java) {
            bd.animalDAO().insertar(datosAnimal().copy(idDueno = 999))
        }
    }
}
