package es.huellas

import es.huellas.model.EstadoAnimal
import es.huellas.model.Rol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Cuentas y mascotas: lo que ya hacía la aplicación en el Sprint 1, ahora sobre la base de datos. */
class HuellasServiceTest : PruebaBase() {

    @Test
    fun elRegistroGuardaLosDatosLimpios() {
        servicio.registrar(
            datosUsuario(email = " Ana@Huellas.ES ", rol = Rol.CUIDADOR).copy(telefono = "926 123 456")
        )

        val ana = servicio.login("ana@huellas.es", CLAVE)
        assertEquals("ana@huellas.es", ana.email)
        assertEquals("926123456", ana.telefono)
        assertEquals(Rol.CUIDADOR, ana.rol)
    }

    @Test
    fun noSeRepiteElEmail() {
        servicio.registrar(datosUsuario("ana@huellas.es"))
        seRechaza("Ya existe un usuario con ese email") { servicio.registrar(datosUsuario("ANA@huellas.es")) }
    }

    @Test
    fun faltanDatosDeLaCuenta() {
        seRechaza("El nombre es obligatorio") { servicio.registrar(datosUsuario().copy(nombre = "  ")) }
        seRechaza("La dirección es obligatoria") { servicio.registrar(datosUsuario().copy(direccion = "")) }
    }

    @Test
    fun emailsNoValidos() {
        listOf("sin-arroba", "a@", "@huellas.es", "a@huellas").forEach { email ->
            seRechaza("El email no es válido") { servicio.registrar(datosUsuario().copy(email = email)) }
        }
    }

    @Test
    fun telefonosNoValidos() {
        listOf("12345678", "1234567890123456", "letras").forEach { telefono ->
            seRechaza("El teléfono debe tener entre 9 y 15 dígitos") {
                servicio.registrar(datosUsuario().copy(telefono = telefono))
            }
        }
    }

    @Test
    fun laContrasenaNecesitaOchoCaracteres() {
        seRechaza("La contraseña debe tener al menos 8 caracteres") {
            servicio.registrar(datosUsuario().copy(password = "1234567"))
        }
        servicio.registrar(datosUsuario().copy(password = "12345678"))
    }

    @Test
    fun edadesLimiteDeUnaCuenta() {
        listOf(13, 121).forEach { edad ->
            seRechaza("La edad debe estar entre 14 y 120 años") { servicio.registrar(datosUsuario(edad = edad)) }
        }
        servicio.registrar(datosUsuario("joven@huellas.es", edad = 14))
        servicio.registrar(datosUsuario("mayor@huellas.es", edad = 120))
    }

    @Test
    fun elLoginIgnoraMayusculasYEspaciosEnElEmail() {
        servicio.registrar(datosUsuario("ana@huellas.es"))
        assertEquals("ana", servicio.login("  ANA@Huellas.es ", CLAVE).nombre)
    }

    @Test
    fun elErrorDelLoginNoDiceQueHaFallado() {
        servicio.registrar(datosUsuario("ana@huellas.es"))
        seRechaza("Email o contraseña incorrectos") { servicio.login("ana@huellas.es", "OtraClave") }
        seRechaza("Email o contraseña incorrectos") { servicio.login("nadie@huellas.es", CLAVE) }
    }

    @Test
    fun laContrasenaSeGuardaCifradaYNoSaleDelServicio() {
        servicio.registrar(datosUsuario("ana@huellas.es"))
        servicio.registrar(datosUsuario("luis@huellas.es"))

        val guardada = bd.usuarioDAO().buscarPorEmail("ana@huellas.es")!!.password
        assertEquals(64, guardada.length)
        assertFalse(guardada.contains(CLAVE))
        assertFalse(guardada == bd.usuarioDAO().buscarPorEmail("luis@huellas.es")!!.password)
        assertEquals("", servicio.login("ana@huellas.es", CLAVE).password)
    }

    @Test
    fun unaMascotaNuevaQuedaEnCasaConSuDueno() {
        val ana = entrarComo("ana@huellas.es")
        servicio.registrarMascota(ana, datosAnimal(" Toby "))

        val toby = servicio.listarMascotas(ana).single()
        assertEquals("Toby", toby.nombre)
        assertEquals(EstadoAnimal.EN_CASA, toby.estado)
        assertEquals(ana.id, toby.idDueno)
    }

    @Test
    fun cadaUnoVeSoloSusMascotas() {
        val ana = entrarComo("ana@huellas.es")
        val luis = entrarComo("luis@huellas.es")
        servicio.registrarMascota(ana, datosAnimal())

        assertEquals(1, servicio.listarMascotas(ana).size)
        assertTrue(servicio.listarMascotas(luis).isEmpty())
    }

    @Test
    fun mascotasConDatosNoValidos() {
        val ana = entrarComo("ana@huellas.es")
        seRechaza("El nombre del animal es obligatorio") {
            servicio.registrarMascota(ana, datosAnimal(nombre = " "))
        }
        seRechaza("La especie del animal es obligatoria") {
            servicio.registrarMascota(ana, datosAnimal().copy(especie = ""))
        }
        listOf(-1, 41).forEach { edad ->
            seRechaza("La edad debe estar entre 0 y 40 años") {
                servicio.registrarMascota(ana, datosAnimal(edad = edad))
            }
        }
    }

    @Test
    fun seAceptanLasEdadesLimiteDeUnaMascota() {
        val ana = entrarComo("ana@huellas.es")
        servicio.registrarMascota(ana, datosAnimal("Cachorro", edad = 0))
        servicio.registrarMascota(ana, datosAnimal("Tortuga", edad = 40))
        assertEquals(2, servicio.listarMascotas(ana).size)
    }
}
