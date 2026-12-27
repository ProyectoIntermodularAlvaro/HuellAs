package es.huellas.controller

import es.huellas.model.AdopcionDetalle
import es.huellas.model.Animal
import es.huellas.model.AnimalAcogido
import es.huellas.model.FichaRefugio
import es.huellas.model.MetodoPago
import es.huellas.model.OfertaActiva
import es.huellas.model.Refugio
import es.huellas.model.RefugioDetalle
import es.huellas.model.Usuario
import es.huellas.net.Accion
import es.huellas.net.ConexionServidor
import es.huellas.net.MensajeRequest
import es.huellas.net.MensajeResponse

/**
 * Une la interfaz con el servidor: convierte cada acción del usuario en una petición.
 *
 * Las funciones que cambian datos devuelven el mensaje de confirmación del servidor y las que consultan
 * devuelven lo que se ha pedido. Todas lanzan una [IllegalArgumentException] con el motivo si el servidor
 * rechaza la petición, y una [java.io.IOException] si se ha perdido la conexión.
 */
class HuellasController(private val conexion: ConexionServidor) {

    /** Crea una cuenta. */
    fun registrar(usuario: Usuario): String = ordenar(Accion.REGISTRAR, "usuario" to usuario)

    /** Inicia sesión y devuelve los datos de la cuenta. */
    fun login(email: String, password: String): Usuario =
        consultar(Accion.LOGIN, "email" to email, "password" to password)

    /** Cierra la sesión sin cortar la conexión. */
    fun logout(): String = ordenar(Accion.LOGOUT)

    /** Registra una mascota del usuario. */
    fun nuevaMascota(animal: Animal): String = ordenar(Accion.NUEVA_MASCOTA, "animal" to animal)

    /** Animales que viven con el usuario. */
    fun listarMascotas(): List<Animal> = consultar(Accion.LISTAR_MASCOTAS)

    /** Crea un refugio que gestionará el usuario. */
    fun crearRefugio(refugio: Refugio): String = ordenar(Accion.CREAR_REFUGIO, "refugio" to refugio)

    /** Todos los refugios de la aplicación. */
    fun listarRefugios(): List<RefugioDetalle> = consultar(Accion.LISTAR_REFUGIOS)

    /** Información completa de un refugio que gestiona el usuario. */
    fun verFicha(idRefugio: Int): FichaRefugio = consultar(Accion.VER_FICHA, "idRefugio" to idRefugio)

    /** Añade otro cuidador a un refugio, a partir del email de su cuenta. */
    fun anadirCuidador(idRefugio: Int, email: String): String =
        ordenar(Accion.ANADIR_CUIDADOR, "idRefugio" to idRefugio, "email" to email)

    /** Da entrada a un animal en un refugio. */
    fun acoger(idRefugio: Int, animal: Animal): String =
        ordenar(Accion.ACOGER, "idRefugio" to idRefugio, "animal" to animal)

    /** Anuncia un animal del refugio para que lo adopten. */
    fun publicarAdopcion(idAnimal: Int, descripcion: String): String =
        ordenar(Accion.PUBLICAR_ADOPCION, "idAnimal" to idAnimal, "descripcion" to descripcion)

    /** Animales que se pueden adoptar. */
    fun listarEnAdopcion(): List<AnimalAcogido> = consultar(Accion.LISTAR_EN_ADOPCION)

    /** Pide un animal en adopción. */
    fun solicitarAdopcion(idAnimal: Int): String =
        ordenar(Accion.SOLICITAR_ADOPCION, "idAnimal" to idAnimal)

    /** Solicitudes de adopción que ha hecho el usuario. */
    fun listarSolicitudes(): List<AdopcionDetalle> = consultar(Accion.LISTAR_SOLICITUDES)

    /** Aprueba o rechaza la solicitud que hizo [idUsuario] sobre un animal. */
    fun resolverAdopcion(idAnimal: Int, idUsuario: Int, aprobar: Boolean): String = ordenar(
        Accion.RESOLVER_ADOPCION, "idAnimal" to idAnimal, "idUsuario" to idUsuario, "aprobar" to aprobar
    )

    /** Registra una donación a un refugio. */
    fun donar(idRefugio: Int, importe: Double, metodoPago: MetodoPago): String =
        ordenar(Accion.DONAR, "idRefugio" to idRefugio, "importe" to importe, "metodoPago" to metodoPago)

    /** Publica una oferta de voluntariado. */
    fun publicarOferta(idRefugio: Int, titulo: String, descripcion: String): String = ordenar(
        Accion.PUBLICAR_OFERTA, "idRefugio" to idRefugio, "titulo" to titulo, "descripcion" to descripcion
    )

    /** Ofertas de voluntariado abiertas. */
    fun listarOfertas(): List<OfertaActiva> = consultar(Accion.LISTAR_OFERTAS)

    /** Cierra una oferta de voluntariado. */
    fun cerrarOferta(idOferta: Int): String = ordenar(Accion.CERRAR_OFERTA, "idOferta" to idOferta)

    /** Pide un cambio y devuelve el mensaje de confirmación. */
    private fun ordenar(accion: Accion, vararg datos: Pair<String, Any>): String =
        enviar(accion, datos).mensaje

    /** Pide datos y los devuelve con el tipo que espera quien llama. */
    @Suppress("UNCHECKED_CAST")
    private fun <T> consultar(accion: Accion, vararg datos: Pair<String, Any>): T =
        enviar(accion, datos).datos as T

    /** Envía una petición y convierte las respuestas negativas en una excepción. */
    private fun enviar(accion: Accion, datos: Array<out Pair<String, Any>>): MensajeResponse {
        val respuesta = conexion.enviar(MensajeRequest(accion, mapOf(*datos)))
        require(respuesta.correcto) { respuesta.mensaje }
        return respuesta
    }
}
