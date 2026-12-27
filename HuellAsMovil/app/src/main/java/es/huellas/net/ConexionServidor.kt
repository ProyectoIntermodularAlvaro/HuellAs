package es.huellas.net

import java.io.Closeable
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.net.Socket

/**
 * Conexión del cliente con el servidor. Es la única clase del cliente que trabaja con sockets.
 *
 * @param puerto puerto del propio móvil en el que escucha el [Servidor]
 */
class ConexionServidor(puerto: Int) : Closeable {

    private val socket = Socket("127.0.0.1", puerto)

    // Primero la salida, y vaciándola: ObjectInputStream se queda esperando hasta que le llega la
    // cabecera del otro extremo, así que si los dos empezaran por la entrada no arrancaría ninguno.
    private val salida = ObjectOutputStream(socket.getOutputStream()).apply { flush() }
    private val entrada = ObjectInputStream(socket.getInputStream())

    /**
     * Envía una petición y espera su respuesta. Si se llama desde dos hilos, el segundo espera su turno.
     *
     * @throws java.io.IOException si se ha perdido la conexión
     */
    @Synchronized
    fun enviar(peticion: MensajeRequest): MensajeResponse {
        salida.writeObject(peticion)
        salida.reset() // Olvida lo ya enviado; si no, se iría acumulando en memoria.
        salida.flush()
        return entrada.readObject() as MensajeResponse
    }

    /** Corta la conexión. El servidor lo detecta y termina el hilo que la atendía. */
    override fun close() = socket.close()
}
