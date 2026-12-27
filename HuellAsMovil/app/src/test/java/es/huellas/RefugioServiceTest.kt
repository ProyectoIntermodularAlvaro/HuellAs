package es.huellas

import android.database.sqlite.SQLiteConstraintException
import es.huellas.model.EstadoAnimal
import es.huellas.model.MetodoPago
import es.huellas.model.Rol
import es.huellas.model.Usuario
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Refugios, cuidadores, donaciones y voluntariado. */
class RefugioServiceTest : PruebaBase() {

    private lateinit var marta: Usuario
    private lateinit var ana: Usuario

    @Before
    fun crearUsuarios() {
        marta = entrarComo("marta@huellas.es", Rol.CUIDADOR)
        ana = entrarComo("ana@huellas.es")
    }

    // Refugios y cuidadores

    @Test
    fun quienCreaElRefugioLoGestiona() {
        crearRefugio(marta)
        assertTrue(servicio.refugios.listar(marta).single().gestionado)
        assertFalse(servicio.refugios.listar(ana).single().gestionado)
    }

    @Test
    fun unUsuarioNormalNoPuedeCrearRefugios() {
        seRechaza("Solo un cuidador puede crear refugios") { servicio.refugios.crear(ana, datosRefugio()) }
    }

    @Test
    fun refugiosConDatosNoValidos() {
        val refugio = datosRefugio()
        mapOf(
            refugio.copy(nombre = " ") to "El nombre es obligatorio",
            refugio.copy(direccion = "") to "La dirección es obligatoria",
            refugio.copy(telefono = "926") to "El teléfono debe tener entre 9 y 15 dígitos",
            refugio.copy(email = "refugio") to "El email no es válido",
            refugio.copy(capacidad = 0) to "El refugio debe tener al menos una plaza"
        ).forEach { (datos, mensaje) ->
            seRechaza(mensaje) { servicio.refugios.crear(marta, datos) }
        }
    }

    @Test
    fun noSeRepiteElNombreDeUnRefugio() {
        crearRefugio(marta, "La Huella")
        seRechaza("Ya existe un refugio con ese nombre") {
            servicio.refugios.crear(marta, datosRefugio(" LA HUELLA "))
        }
    }

    @Test
    fun siFallaLaSegundaAltaNoQuedaElRefugio() {
        val fantasma = marta.copy(id = 999)
        assertThrows(SQLiteConstraintException::class.java) {
            servicio.refugios.crear(fantasma, datosRefugio())
        }
        assertTrue(servicio.refugios.listar(marta).isEmpty())
    }

    @Test
    fun cuidadoresYRefugiosSonVariosAVarios() {
        val pablo = entrarComo("pablo@huellas.es", Rol.CUIDADOR)
        val huella = crearRefugio(marta, "La Huella")
        crearRefugio(marta, "Patas")
        servicio.refugios.anadirCuidador(marta, huella, " Pablo@huellas.es ")

        assertEquals(2, servicio.refugios.listar(marta).count { it.gestionado })
        assertEquals(1, servicio.refugios.listar(pablo).count { it.gestionado })
        assertEquals(listOf("marta", "pablo"), servicio.refugios.ficha(pablo, huella).cuidadores)
    }

    @Test
    fun soloSeAnadenCuentasDeCuidadorYUnaVez() {
        val refugio = crearRefugio(marta)
        listOf("ana@huellas.es", "nadie@huellas.es").forEach { email ->
            seRechaza("No hay ningún cuidador con ese email") {
                servicio.refugios.anadirCuidador(marta, refugio, email)
            }
        }
        seRechaza("Ya es cuidador de este refugio") {
            servicio.refugios.anadirCuidador(marta, refugio, "marta@huellas.es")
        }
    }

    @Test
    fun soloGestionanSusCuidadores() {
        val pablo = entrarComo("pablo@huellas.es", Rol.CUIDADOR)
        val refugio = crearRefugio(marta)
        servicio.refugios.publicarOferta(marta, refugio, "Paseos", "Sábados por la mañana")
        val oferta = servicio.refugios.listarOfertas().single().oferta

        listOf<() -> Unit>(
            { servicio.refugios.ficha(pablo, refugio) },
            { servicio.refugios.anadirCuidador(pablo, refugio, "pablo@huellas.es") },
            { servicio.refugios.acoger(pablo, refugio, datosAnimal()) },
            { servicio.refugios.publicarOferta(pablo, refugio, "Paseos", "Domingos") },
            { servicio.refugios.cerrarOferta(pablo, oferta.id) }
        ).forEach { operacion ->
            seRechaza("No eres cuidador de este refugio", operacion)
        }
    }

    // Animales

    @Test
    fun unAnimalAcogidoOcupaPlazaYNoTieneDueno() {
        val refugio = crearRefugio(marta)
        acoger(marta, refugio)

        val toby = servicio.refugios.ficha(marta, refugio).animales.single().animal
        assertEquals(EstadoAnimal.EN_REFUGIO, toby.estado)
        assertEquals(null, toby.idDueno)
        assertEquals(1, servicio.refugios.listar(ana).single().ocupadas)
    }

    @Test
    fun noEntranMasAnimalesQuePlazas() {
        val refugio = crearRefugio(marta, capacidad = 2)
        acoger(marta, refugio, "Toby")
        acoger(marta, refugio, "Luna")

        seRechaza("El refugio está completo") {
            servicio.refugios.acoger(marta, refugio, datosAnimal("Rex"))
        }
        assertEquals(2, servicio.refugios.ficha(marta, refugio).animales.size)
    }

    // Donaciones

    @Test
    fun lasDonacionesSumanYGuardanQuienDona() {
        val refugio = crearRefugio(marta)
        servicio.refugios.donar(ana, refugio, 20.0, MetodoPago.BIZUM)
        servicio.refugios.donar(marta, refugio, 5.5, MetodoPago.METALICO)

        assertEquals(25.5, servicio.refugios.listar(ana).single().recaudado, 0.001)
        val donaciones = servicio.refugios.ficha(marta, refugio).donaciones
        assertEquals(setOf("ana", "marta"), donaciones.map { it.donante }.toSet())
        assertEquals(MetodoPago.BIZUM, donaciones.first { it.donante == "ana" }.donacion.metodoPago)
    }

    @Test
    fun cadaRefugioTieneSusDonaciones() {
        val huella = crearRefugio(marta, "La Huella")
        val patas = crearRefugio(marta, "Patas")
        servicio.refugios.donar(ana, huella, 0.01, MetodoPago.TRANSFERENCIA)

        assertEquals(1, servicio.refugios.ficha(marta, huella).donaciones.size)
        assertTrue(servicio.refugios.ficha(marta, patas).donaciones.isEmpty())
        assertEquals(0.0, servicio.refugios.listar(ana).first { it.refugio.id == patas }.recaudado, 0.0)
    }

    @Test
    fun importesNoValidos() {
        val refugio = crearRefugio(marta)
        listOf(0.0, -5.0, 0.001, Double.NaN, Double.POSITIVE_INFINITY).forEach { importe ->
            seRechaza("El importe debe ser mayor que cero") {
                servicio.refugios.donar(ana, refugio, importe, MetodoPago.BIZUM)
            }
        }
    }

    @Test
    fun laClaveAjenaImpideDonarAUnRefugioQueNoExiste() {
        assertThrows(SQLiteConstraintException::class.java) {
            servicio.refugios.donar(ana, 999, 10.0, MetodoPago.BIZUM)
        }
    }

    // Voluntariado

    @Test
    fun unaOfertaSeVeConLosDatosDelRefugio() {
        val refugio = crearRefugio(marta)
        servicio.refugios.publicarOferta(marta, refugio, " Paseos ", "Sábados por la mañana")

        val publicada = servicio.refugios.listarOfertas().single()
        assertEquals("Paseos", publicada.oferta.titulo)
        assertEquals("La Huella", publicada.refugio)
        assertEquals("926654321", publicada.telefono)
    }

    @Test
    fun ofertasSinTituloOSinDescripcion() {
        val refugio = crearRefugio(marta)
        seRechaza("El título es obligatorio") {
            servicio.refugios.publicarOferta(marta, refugio, "", "Sábados")
        }
        seRechaza("La descripción es obligatoria") {
            servicio.refugios.publicarOferta(marta, refugio, "Paseos", "  ")
        }
    }

    @Test
    fun unaOfertaCerradaDejaDeVerse() {
        val refugio = crearRefugio(marta)
        servicio.refugios.publicarOferta(marta, refugio, "Paseos", "Sábados")
        servicio.refugios.publicarOferta(marta, refugio, "Limpieza", "Domingos")
        val paseos = servicio.refugios.listarOfertas().first { it.oferta.titulo == "Paseos" }.oferta

        servicio.refugios.cerrarOferta(marta, paseos.id)
        assertEquals("Limpieza", servicio.refugios.listarOfertas().single().oferta.titulo)
        assertEquals("Limpieza", servicio.refugios.ficha(marta, refugio).ofertas.single().oferta.titulo)
        seRechaza("La oferta ya está cerrada") { servicio.refugios.cerrarOferta(marta, paseos.id) }
    }
}
