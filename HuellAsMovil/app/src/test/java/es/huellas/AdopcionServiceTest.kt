package es.huellas

import es.huellas.model.EstadoAdopcion
import es.huellas.model.EstadoAnimal
import es.huellas.model.Rol
import es.huellas.model.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Recorrido completo de una adopción y todo lo que puede salir mal en cada paso. */
class AdopcionServiceTest : PruebaBase() {

    private lateinit var marta: Usuario
    private lateinit var ana: Usuario
    private lateinit var luis: Usuario
    private var refugio = 0
    private var toby = 0

    /** Marta es cuidadora y tiene acogido a Toby, todavía sin publicar. Ana y Luis son usuarios. */
    @Before
    fun prepararRefugio() {
        marta = entrarComo("marta@huellas.es", Rol.CUIDADOR)
        ana = entrarComo("ana@huellas.es")
        luis = entrarComo("luis@huellas.es")
        refugio = crearRefugio(marta, capacidad = 1)
        toby = acoger(marta, refugio, "Toby")
    }

    private fun publicarToby() = servicio.adopciones.publicar(marta, toby, "Muy cariñoso")

    // Publicar

    @Test
    fun unAnimalPublicadoSalePorTodosLosRefugios() {
        assertTrue(servicio.adopciones.listarEnAdopcion().isEmpty())
        publicarToby()

        val anuncio = servicio.adopciones.listarEnAdopcion().single()
        assertEquals("La Huella", anuncio.refugio)
        assertEquals("Muy cariñoso", anuncio.animal.descripcion)
        assertEquals(EstadoAnimal.EN_ADOPCION, anuncio.animal.estado)
    }

    @Test
    fun noSePublicaSinDescripcionNiDosVeces() {
        seRechaza("La descripción es obligatoria") { servicio.adopciones.publicar(marta, toby, " ") }
        publicarToby()
        seRechaza("El animal ya está en adopción") { publicarToby() }
    }

    @Test
    fun soloPublicanLosCuidadoresDeEseRefugio() {
        val pablo = entrarComo("pablo@huellas.es", Rol.CUIDADOR)
        crearRefugio(pablo, "Patas")
        seRechaza("No eres cuidador de este refugio") { servicio.adopciones.publicar(pablo, toby, "Bueno") }
    }

    @Test
    fun unaMascotaDeCasaNoSePuedePublicar() {
        servicio.registrarMascota(marta, datosAnimal("Luna"))
        val luna = servicio.listarMascotas(marta).single()
        seRechaza("El animal no está en ningún refugio") {
            servicio.adopciones.publicar(marta, luna.id, "Buena")
        }
    }

    // Solicitar

    @Test
    fun unaSolicitudNuevaQuedaPendiente() {
        publicarToby()
        servicio.adopciones.solicitar(ana, toby)

        val solicitud = servicio.adopciones.listarSolicitudes(ana).single()
        assertEquals(EstadoAdopcion.PENDIENTE, solicitud.adopcion.estado)
        assertEquals("Toby", solicitud.animal)
        assertEquals("ana", servicio.refugios.ficha(marta, refugio).solicitudes.single().solicitante)
    }

    @Test
    fun noSePideDosVecesElMismoAnimal() {
        publicarToby()
        servicio.adopciones.solicitar(ana, toby)
        seRechaza("Ya has solicitado este animal") { servicio.adopciones.solicitar(ana, toby) }
    }

    @Test
    fun noSePideUnAnimalSinPublicar() {
        seRechaza("El animal no está en adopción") { servicio.adopciones.solicitar(ana, toby) }
    }

    @Test
    fun paraAdoptarHayQueSerMayorDeEdad() {
        publicarToby()
        seRechaza("Hay que ser mayor de edad para adoptar") {
            servicio.adopciones.solicitar(entrarComo("nora@huellas.es", edad = 17), toby)
        }
        servicio.adopciones.solicitar(entrarComo("hugo@huellas.es", edad = 18), toby)
    }

    // Resolver

    @Test
    fun alAprobarElAnimalCambiaDeDuenoYDejaSuPlaza() {
        publicarToby()
        servicio.adopciones.solicitar(ana, toby)
        servicio.adopciones.resolver(marta, toby, ana.id, aprobar = true)

        val adoptado = servicio.listarMascotas(ana).single()
        assertEquals("Toby", adoptado.nombre)
        assertEquals(EstadoAnimal.ADOPTADO, adoptado.estado)
        assertTrue(servicio.adopciones.listarEnAdopcion().isEmpty())
        assertEquals(0, servicio.refugios.listar(ana).single().ocupadas)
        acoger(marta, refugio, "Luna")
    }

    @Test
    fun alAprobarUnaSeRechazanLasDemas() {
        publicarToby()
        servicio.adopciones.solicitar(ana, toby)
        servicio.adopciones.solicitar(luis, toby)
        servicio.adopciones.resolver(marta, toby, luis.id, aprobar = true)

        assertEquals(EstadoAdopcion.APROBADA, servicio.adopciones.listarSolicitudes(luis).single().adopcion.estado)
        assertEquals(EstadoAdopcion.RECHAZADA, servicio.adopciones.listarSolicitudes(ana).single().adopcion.estado)
        assertTrue(servicio.refugios.ficha(marta, refugio).solicitudes.isEmpty())
    }

    @Test
    fun alRechazarUnaElAnimalSigueEnAdopcion() {
        publicarToby()
        servicio.adopciones.solicitar(ana, toby)
        servicio.adopciones.solicitar(luis, toby)
        servicio.adopciones.resolver(marta, toby, ana.id, aprobar = false)

        assertEquals(1, servicio.adopciones.listarEnAdopcion().size)
        assertEquals("luis", servicio.refugios.ficha(marta, refugio).solicitudes.single().solicitante)
        assertTrue(servicio.listarMascotas(ana).isEmpty())
    }

    @Test
    fun unaSolicitudSeContestaUnaSolaVez() {
        publicarToby()
        servicio.adopciones.solicitar(ana, toby)
        servicio.adopciones.resolver(marta, toby, ana.id, aprobar = false)

        seRechaza("La solicitud no está pendiente") {
            servicio.adopciones.resolver(marta, toby, ana.id, aprobar = true)
        }
        seRechaza("La solicitud no está pendiente") {
            servicio.adopciones.resolver(marta, toby, luis.id, aprobar = true)
        }
    }

    @Test
    fun soloContestanLosCuidadoresDeEseRefugio() {
        publicarToby()
        servicio.adopciones.solicitar(ana, toby)
        seRechaza("No eres cuidador de este refugio") {
            servicio.adopciones.resolver(ana, toby, ana.id, aprobar = true)
        }
    }

    @Test
    fun unAnimalAdoptadoYaNoSePuedePedir() {
        publicarToby()
        servicio.adopciones.solicitar(ana, toby)
        servicio.adopciones.resolver(marta, toby, ana.id, aprobar = true)
        seRechaza("El animal no está en ningún refugio") { servicio.adopciones.solicitar(luis, toby) }
    }
}
