package es.huellas.net

import java.io.Serializable

/**
 * Todo lo que el cliente puede pedir al servidor.
 *
 * Cada acción la envía una función de [es.huellas.controller.HuellasController] y la atiende
 * [ManejadorCliente], que llama al servicio que la resuelve.
 */
enum class Accion {
    REGISTRAR, LOGIN, LOGOUT,
    NUEVA_MASCOTA, LISTAR_MASCOTAS,
    CREAR_REFUGIO, LISTAR_REFUGIOS, VER_FICHA, ANADIR_CUIDADOR, ACOGER,
    PUBLICAR_ADOPCION, LISTAR_EN_ADOPCION, SOLICITAR_ADOPCION, LISTAR_SOLICITUDES, RESOLVER_ADOPCION,
    DONAR,
    PUBLICAR_OFERTA, LISTAR_OFERTAS, CERRAR_OFERTA
}

/**
 * Petición que viaja del cliente al servidor.
 *
 * @property accion operación que se pide
 * @property datos valores que necesita esa operación, cada uno con su nombre
 */
class MensajeRequest(val accion: Accion, private val datos: Map<String, Any> = emptyMap()) : Serializable {

    /**
     * Devuelve un dato con el tipo que espera quien lo pide.
     *
     * @throws IllegalArgumentException si la petición no lo trae
     */
    @Suppress("UNCHECKED_CAST")
    fun <T : Any> dato(nombre: String): T =
        requireNotNull(datos[nombre]) { "Falta el dato $nombre" } as T
}

/**
 * Respuesta que devuelve el servidor.
 *
 * @property correcto `false` si la petición se ha rechazado
 * @property mensaje texto para el usuario, con el motivo cuando se ha rechazado
 * @property datos resultado de las consultas, o `null` si la petición no devuelve nada
 */
class MensajeResponse(val correcto: Boolean, val mensaje: String = "", val datos: Any? = null) : Serializable
