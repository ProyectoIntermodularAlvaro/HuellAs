package es.huellas.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import es.huellas.HuellasApplication
import es.huellas.controller.HuellasController
import es.huellas.model.Animal
import es.huellas.model.MetodoPago
import es.huellas.model.Refugio
import es.huellas.model.Usuario
import es.huellas.net.ConexionServidor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Guarda el estado de la interfaz y habla con el servidor por ella.
 *
 * Las pantallas leen [estado] y llaman a estas funciones; ninguna espera a que termine, porque el resultado
 * les llega como un cambio en el estado. Al girar el móvil la actividad se crea de nuevo, pero este objeto no.
 */
class HuellasViewModel(application: Application) : AndroidViewModel(application) {

    private val _estado = MutableStateFlow(EstadoUi())

    /** Estado actual de la interfaz. */
    val estado: StateFlow<EstadoUi> = _estado.asStateFlow()

    // La conexión se abre la primera vez que se usa, ya dentro de lanzar().
    private val conexion = lazy { ConexionServidor((application as HuellasApplication).puerto) }
    private val controlador by lazy { HuellasController(conexion.value) }

    /** Cambia de pantalla. */
    fun irA(pantalla: Pantalla) = _estado.update { it.copy(pantalla = pantalla) }

    /** Vuelve atrás desde el registro o desde la gestión de un refugio. */
    fun volver() = _estado.update {
        val anterior = if (it.usuario == null) Pantalla.ACCESO else Pantalla.REFUGIOS
        it.copy(pantalla = anterior, ficha = null)
    }

    /** Borra el aviso una vez que se ha enseñado. */
    fun avisoMostrado() = _estado.update { it.copy(aviso = null) }

    /** Inicia sesión y abre la pantalla de mascotas. */
    fun entrar(email: String, password: String) = lanzar {
        val usuario = controlador.login(email, password)
        recargar()
        _estado.update { it.copy(usuario = usuario, pantalla = Pantalla.MASCOTAS) }
    }

    /** Crea una cuenta y vuelve a la pantalla de acceso con el email ya escrito. */
    fun registrar(usuario: Usuario) = lanzar {
        val mensaje = controlador.registrar(usuario)
        _estado.update {
            it.copy(pantalla = Pantalla.ACCESO, emailRecordado = usuario.email, aviso = mensaje)
        }
    }

    /** Cierra la sesión y borra de la pantalla los datos del usuario. */
    fun cerrarSesion() = lanzar {
        controlador.logout()
        _estado.update { EstadoUi(emailRecordado = it.usuario?.email.orEmpty()) }
    }

    /** Registra una mascota del usuario. */
    fun nuevaMascota(animal: Animal) = enviar { it.nuevaMascota(animal) }

    /** Pide un animal en adopción. */
    fun solicitarAdopcion(idAnimal: Int) = enviar { it.solicitarAdopcion(idAnimal) }

    /** Dona a un refugio. */
    fun donar(idRefugio: Int, importe: Double, metodoPago: MetodoPago) =
        enviar { it.donar(idRefugio, importe, metodoPago) }

    /** Crea un refugio, que gestionará el usuario. */
    fun crearRefugio(refugio: Refugio) = enviar { it.crearRefugio(refugio) }

    /** Abre la pantalla de gestión de un refugio. */
    fun abrirRefugio(idRefugio: Int) = lanzar {
        val ficha = controlador.verFicha(idRefugio)
        _estado.update { it.copy(ficha = ficha, pantalla = Pantalla.GESTION) }
    }

    /** Añade otro cuidador al refugio. */
    fun anadirCuidador(idRefugio: Int, email: String) = enviar { it.anadirCuidador(idRefugio, email) }

    /** Da entrada a un animal en el refugio. */
    fun acoger(idRefugio: Int, animal: Animal) = enviar { it.acoger(idRefugio, animal) }

    /** Anuncia un animal del refugio para que lo adopten. */
    fun publicarAdopcion(idAnimal: Int, descripcion: String) =
        enviar { it.publicarAdopcion(idAnimal, descripcion) }

    /** Aprueba o rechaza la solicitud de un usuario sobre un animal. */
    fun resolverAdopcion(idAnimal: Int, idUsuario: Int, aprobar: Boolean) =
        enviar { it.resolverAdopcion(idAnimal, idUsuario, aprobar) }

    /** Publica una oferta de voluntariado. */
    fun publicarOferta(idRefugio: Int, titulo: String, descripcion: String) =
        enviar { it.publicarOferta(idRefugio, titulo, descripcion) }

    /** Cierra una oferta de voluntariado. */
    fun cerrarOferta(idOferta: Int) = enviar { it.cerrarOferta(idOferta) }

    /** Envía un cambio al servidor, vuelve a cargar las listas y enseña el mensaje de confirmación. */
    private fun enviar(cambio: (HuellasController) -> String) = lanzar {
        val mensaje = cambio(controlador)
        recargar()
        _estado.update { it.copy(aviso = mensaje) }
    }

    /** Pide al servidor todas las listas, y la ficha si hay un refugio abierto. */
    private fun recargar() {
        val mascotas = controlador.listarMascotas()
        val enAdopcion = controlador.listarEnAdopcion()
        val solicitudes = controlador.listarSolicitudes()
        val refugios = controlador.listarRefugios()
        val ofertas = controlador.listarOfertas()
        val ficha = _estado.value.ficha?.let { controlador.verFicha(it.refugio.id) }
        _estado.update {
            it.copy(
                mascotas = mascotas, enAdopcion = enAdopcion, solicitudes = solicitudes,
                refugios = refugios, ofertas = ofertas, ficha = ficha
            )
        }
    }

    /**
     * Ejecuta una tarea en segundo plano, porque Android no deja usar la red en el hilo que dibuja la
     * interfaz. Si falla, enseña el motivo.
     */
    private fun lanzar(tarea: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            _estado.update { it.copy(cargando = true) }
            try {
                tarea()
            } catch (e: Exception) {
                _estado.update { it.copy(aviso = e.message ?: "No se pudo contactar con el servidor") }
            } finally {
                _estado.update { it.copy(cargando = false) }
            }
        }
    }

    /** Corta la conexión al cerrar la aplicación, si se llegó a abrir. */
    override fun onCleared() {
        if (conexion.isInitialized()) conexion.value.close()
    }
}
