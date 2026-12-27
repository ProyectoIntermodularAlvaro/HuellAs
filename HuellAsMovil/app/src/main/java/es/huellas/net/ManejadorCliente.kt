package es.huellas.net

import android.database.sqlite.SQLiteException
import es.huellas.model.Usuario
import es.huellas.net.Accion.*
import es.huellas.service.HuellasService
import java.io.IOException
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.net.Socket

/**
 * Atiende a un cliente mientras dura su conexión.
 *
 * Recuerda qué usuario ha iniciado sesión en ella. Como la sesión está en el servidor, el cliente no puede
 * hacerse pasar por otro.
 */
internal class ManejadorCliente(private val socket: Socket, private val servicio: HuellasService) {

    private var sesion: Usuario? = null

    /** Lee peticiones y las contesta de una en una hasta que el cliente se desconecta. */
    fun atender() {
        try {
            socket.use {
                val salida = ObjectOutputStream(it.getOutputStream()).apply { flush() }
                val entrada = ObjectInputStream(it.getInputStream())
                while (true) {
                    salida.writeObject(responder(entrada.readObject() as MensajeRequest))
                    salida.reset()
                    salida.flush()
                }
            }
        } catch (e: IOException) {
            println("Cliente desconectado")
        }
    }

    /** Ejecuta una petición. Si algo falla lo cuenta en la respuesta y la conexión sigue abierta. */
    private fun responder(peticion: MensajeRequest): MensajeResponse = try {
        ejecutar(peticion)
    } catch (e: IllegalArgumentException) {
        MensajeResponse(false, e.message ?: "Datos no válidos")
    } catch (e: SQLiteException) {
        MensajeResponse(false, "No se pudieron guardar los datos")
    }

    /**
     * Llama a la función del servicio que corresponde a cada acción.
     *
     * Las que usan [usuario] exigen haber iniciado sesión. Los animales en adopción y el voluntariado no la
     * piden porque son anuncios públicos.
     */
    private fun ejecutar(peticion: MensajeRequest): MensajeResponse = when (peticion.accion) {
        REGISTRAR -> orden("Cuenta creada, ya puedes entrar") {
            servicio.registrar(peticion.dato("usuario"))
        }
        LOGIN -> consulta {
            servicio.login(peticion.dato("email"), peticion.dato("password")).also { sesion = it }
        }
        LOGOUT -> orden("Sesión cerrada") { sesion = null }

        NUEVA_MASCOTA -> orden("Mascota registrada") {
            servicio.registrarMascota(usuario(), peticion.dato("animal"))
        }
        LISTAR_MASCOTAS -> consulta { servicio.listarMascotas(usuario()) }

        CREAR_REFUGIO -> orden("Refugio creado") {
            servicio.refugios.crear(usuario(), peticion.dato("refugio"))
        }
        LISTAR_REFUGIOS -> consulta { servicio.refugios.listar(usuario()) }
        VER_FICHA -> consulta { servicio.refugios.ficha(usuario(), peticion.dato("idRefugio")) }
        ANADIR_CUIDADOR -> orden("Cuidador añadido") {
            servicio.refugios.anadirCuidador(usuario(), peticion.dato("idRefugio"), peticion.dato("email"))
        }
        ACOGER -> orden("Animal acogido") {
            servicio.refugios.acoger(usuario(), peticion.dato("idRefugio"), peticion.dato("animal"))
        }

        PUBLICAR_ADOPCION -> orden("Animal publicado en adopción") {
            servicio.adopciones.publicar(usuario(), peticion.dato("idAnimal"), peticion.dato("descripcion"))
        }
        LISTAR_EN_ADOPCION -> consulta { servicio.adopciones.listarEnAdopcion() }
        SOLICITAR_ADOPCION -> orden("Solicitud enviada al refugio") {
            servicio.adopciones.solicitar(usuario(), peticion.dato("idAnimal"))
        }
        LISTAR_SOLICITUDES -> consulta { servicio.adopciones.listarSolicitudes(usuario()) }
        RESOLVER_ADOPCION -> orden("Solicitud contestada") {
            servicio.adopciones.resolver(
                usuario(), peticion.dato("idAnimal"), peticion.dato("idUsuario"), peticion.dato("aprobar")
            )
        }

        DONAR -> orden("Donación registrada, ¡gracias!") {
            servicio.refugios.donar(
                usuario(), peticion.dato("idRefugio"), peticion.dato("importe"), peticion.dato("metodoPago")
            )
        }

        PUBLICAR_OFERTA -> orden("Oferta publicada") {
            servicio.refugios.publicarOferta(
                usuario(), peticion.dato("idRefugio"), peticion.dato("titulo"), peticion.dato("descripcion")
            )
        }
        LISTAR_OFERTAS -> consulta { servicio.refugios.listarOfertas() }
        CERRAR_OFERTA -> orden("Oferta cerrada") {
            servicio.refugios.cerrarOferta(usuario(), peticion.dato("idOferta"))
        }
    }

    /** Usuario que ha iniciado sesión en esta conexión. Si no hay ninguno, la petición se rechaza. */
    private fun usuario(): Usuario = requireNotNull(sesion) { "Debes iniciar sesión" }

    /** Hace una operación que cambia datos y contesta con el [mensaje] que verá el usuario. */
    private fun orden(mensaje: String, operacion: () -> Unit): MensajeResponse {
        operacion()
        return MensajeResponse(true, mensaje)
    }

    /** Contesta con los datos que devuelve la [operacion]. */
    private fun consulta(operacion: () -> Any) = MensajeResponse(true, datos = operacion())
}
