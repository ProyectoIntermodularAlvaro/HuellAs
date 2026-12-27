package es.huellas.net

import es.huellas.service.HuellasService
import java.io.IOException
import java.net.ServerSocket
import kotlin.concurrent.thread

/**
 * Servidor de sockets de la aplicación. Atiende a cada cliente en un hilo distinto.
 *
 * @param servicio reglas de negocio, las mismas para todos los clientes
 */
class Servidor(private val servicio: HuellasService) {

    // Con el puerto 0 es el sistema quien elige uno que esté libre.
    private val serverSocket = ServerSocket(0)

    /** Puerto al que se tienen que conectar los clientes. */
    val puerto: Int = serverSocket.localPort

    /** Empieza a aceptar clientes, en segundo plano para no bloquear a quien lo arranca. */
    fun iniciar() {
        thread(name = "servidor-huellas") {
            while (!serverSocket.isClosed) {
                try {
                    val cliente = serverSocket.accept()
                    thread { ManejadorCliente(cliente, servicio).atender() }
                } catch (e: IOException) {
                    println("Servidor: ${e.message}")
                }
            }
        }
    }

    /**
     * Deja de aceptar clientes nuevos. Los que ya estaban conectados siguen hasta que se marchan.
     *
     * Solo lo usan las pruebas: en el móvil, el servidor funciona mientras la aplicación esté abierta.
     */
    fun detener() = serverSocket.close()
}
