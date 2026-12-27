package es.huellas

import es.huellas.controller.HuellasController
import es.huellas.model.EstadoAnimal
import es.huellas.model.MetodoPago
import es.huellas.model.Rol
import es.huellas.net.Accion
import es.huellas.net.ConexionServidor
import es.huellas.net.MensajeRequest
import es.huellas.net.Servidor
import java.io.IOException
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Comunicación real por sockets, con el servidor en marcha y varios clientes conectados. */
class ServidorTest : PruebaBase() {

    private lateinit var servidor: Servidor
    private val conexiones = mutableListOf<ConexionServidor>()

    @Before
    fun arrancar() {
        servidor = Servidor(servicio)
        servidor.iniciar()
    }

    @After
    fun parar() {
        conexiones.forEach { it.close() }
        servidor.detener()
    }

    private fun conectar() = ConexionServidor(servidor.puerto).also { conexiones.add(it) }

    /** Abre una conexión nueva, crea una cuenta e inicia sesión con ella. */
    private fun clienteDe(email: String, rol: Rol = Rol.USUARIO): HuellasController {
        val cliente = HuellasController(conectar())
        cliente.registrar(datosUsuario(email, rol))
        cliente.login(email, CLAVE)
        return cliente
    }

    @Test
    fun registroYAccesoPorLaRed() {
        val cliente = HuellasController(conectar())
        assertEquals("Cuenta creada, ya puedes entrar", cliente.registrar(datosUsuario("ana@huellas.es")))

        val ana = cliente.login("ana@huellas.es", CLAVE)
        assertEquals("ana", ana.nombre)
        assertEquals("", ana.password)
    }

    @Test
    fun losErroresLleganConSuMensajeYNoCortanLaConexion() {
        val cliente = clienteDe("ana@huellas.es")
        seRechaza("La edad debe estar entre 0 y 40 años") { cliente.nuevaMascota(datosAnimal(edad = -1)) }
        cliente.nuevaMascota(datosAnimal("Toby"))
        assertEquals("Toby", cliente.listarMascotas().single().nombre)
    }

    @Test
    fun sinIniciarSesionNoSePuedeOperar() {
        val cliente = HuellasController(conectar())
        seRechaza("Debes iniciar sesión") { cliente.listarMascotas() }
        seRechaza("Debes iniciar sesión") { cliente.crearRefugio(datosRefugio()) }
        seRechaza("Debes iniciar sesión") { cliente.donar(1, 10.0, MetodoPago.BIZUM) }
    }

    @Test
    fun alCerrarSesionSeDejaDePoderOperar() {
        val cliente = clienteDe("ana@huellas.es")
        cliente.logout()
        seRechaza("Debes iniciar sesión") { cliente.listarMascotas() }
    }

    @Test
    fun cadaConexionTieneSuSesion() {
        val ana = clienteDe("ana@huellas.es")
        val luis = clienteDe("luis@huellas.es")
        ana.nuevaMascota(datosAnimal("Toby"))

        assertEquals(1, ana.listarMascotas().size)
        assertTrue(luis.listarMascotas().isEmpty())
    }

    @Test
    fun unaPeticionIncompletaSeContestaConError() {
        val respuesta = conectar().enviar(MensajeRequest(Accion.LOGIN, mapOf("email" to "ana@huellas.es")))
        assertFalse(respuesta.correcto)
        assertEquals("Falta el dato password", respuesta.mensaje)
    }

    @Test
    fun siLaBaseDeDatosRechazaUnCambioElClienteRecibeUnAviso() {
        val ana = clienteDe("ana@huellas.es")
        seRechaza("No se pudieron guardar los datos") { ana.donar(999, 10.0, MetodoPago.BIZUM) }
    }

    @Test
    fun adopcionCompletaEntreDosClientes() {
        val marta = clienteDe("marta@huellas.es", Rol.CUIDADOR)
        val ana = clienteDe("ana@huellas.es")

        marta.crearRefugio(datosRefugio("La Huella"))
        val refugio = marta.listarRefugios().single().refugio.id
        marta.acoger(refugio, datosAnimal("Toby"))
        val toby = marta.verFicha(refugio).animales.single().animal.id
        marta.publicarAdopcion(toby, "Muy cariñoso")

        assertEquals("La Huella", ana.listarEnAdopcion().single().refugio)
        ana.solicitarAdopcion(toby)

        val solicitud = marta.verFicha(refugio).solicitudes.single().adopcion
        marta.resolverAdopcion(toby, solicitud.idUsuario, aprobar = true)
        assertEquals(EstadoAnimal.ADOPTADO, ana.listarMascotas().single().estado)
        assertEquals("Aprobada", ana.listarSolicitudes().single().adopcion.estado.descripcion)
    }

    @Test
    fun donacionesYVoluntariadoEntreDosClientes() {
        val marta = clienteDe("marta@huellas.es", Rol.CUIDADOR)
        val ana = clienteDe("ana@huellas.es")
        marta.crearRefugio(datosRefugio())
        val refugio = marta.listarRefugios().single().refugio.id

        ana.donar(refugio, 15.0, MetodoPago.TRANSFERENCIA)
        assertEquals("ana", marta.verFicha(refugio).donaciones.single().donante)

        marta.publicarOferta(refugio, "Paseos", "Sábados por la mañana")
        val oferta = ana.listarOfertas().single().oferta
        marta.cerrarOferta(oferta.id)
        assertTrue(ana.listarOfertas().isEmpty())
    }

    @Test
    fun laUltimaPlazaEsParaUnoSolo() {
        val marta = clienteDe("marta@huellas.es", Rol.CUIDADOR)
        marta.crearRefugio(datosRefugio(capacidad = 1))
        val refugio = marta.listarRefugios().single().refugio.id
        val clientes = List(8) { HuellasController(conectar()).apply { login("marta@huellas.es", CLAVE) } }

        val hilos = Executors.newFixedThreadPool(clientes.size)
        val resultados = hilos.invokeAll(clientes.map { cliente ->
            Callable { runCatching { cliente.acoger(refugio, datosAnimal()) }.isSuccess }
        }).map { it.get() }
        hilos.shutdown()

        assertEquals(1, resultados.count { it })
        assertEquals(1, marta.verFicha(refugio).animales.size)
    }

    @Test
    fun alDetenerloNoAdmiteClientesNuevos() {
        servidor.detener()
        assertThrows(IOException::class.java) { conectar() }
    }
}
