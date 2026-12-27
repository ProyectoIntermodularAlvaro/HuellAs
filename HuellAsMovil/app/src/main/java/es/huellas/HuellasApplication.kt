package es.huellas

import android.app.Application
import androidx.room.Room
import es.huellas.net.Servidor
import es.huellas.repository.HuellasDatabase
import es.huellas.service.HuellasService

/**
 * Punto de arranque de la aplicación: abre la base de datos y pone en marcha el servidor.
 *
 * El servidor funciona dentro del propio móvil, pero la interfaz se comunica con él por sockets, como si
 * estuviera en otro ordenador. Así la arquitectura cliente-servidor es real.
 *
 * Android crea esta clase una sola vez, así que también hay una sola base de datos y un solo servidor.
 */
class HuellasApplication : Application() {

    private lateinit var servidor: Servidor

    /** Puerto en el que escucha el servidor. */
    val puerto: Int get() = servidor.puerto

    override fun onCreate() {
        super.onCreate()
        val bd = Room.databaseBuilder(this, HuellasDatabase::class.java, "huellas.db3").build()
        servidor = Servidor(HuellasService(bd))
        servidor.iniciar()
    }
}
