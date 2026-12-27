package es.huellas.viewmodel

import es.huellas.model.AdopcionDetalle
import es.huellas.model.Animal
import es.huellas.model.AnimalAcogido
import es.huellas.model.FichaRefugio
import es.huellas.model.OfertaActiva
import es.huellas.model.RefugioDetalle
import es.huellas.model.Usuario

/** Pantallas de la aplicación. Las cuatro del medio son las pestañas de la barra inferior. */
enum class Pantalla { ACCESO, REGISTRO, MASCOTAS, ADOPTAR, REFUGIOS, VOLUNTARIADO, GESTION }

/**
 * Todo lo que necesita la interfaz para dibujarse. Es inmutable: cada cambio crea una copia nueva.
 *
 * @property cargando `true` mientras se espera una respuesta del servidor
 * @property aviso mensaje que hay que enseñar, o `null` si no hay ninguno
 * @property emailRecordado email que aparece ya escrito en la pantalla de acceso
 * @property usuario quien ha iniciado sesión, o `null` si no ha entrado nadie
 * @property ficha refugio que se está gestionando, o `null` fuera de esa pantalla
 */
data class EstadoUi(
    val pantalla: Pantalla = Pantalla.ACCESO,
    val cargando: Boolean = false,
    val aviso: String? = null,
    val emailRecordado: String = "",
    val usuario: Usuario? = null,
    val mascotas: List<Animal> = emptyList(),
    val enAdopcion: List<AnimalAcogido> = emptyList(),
    val solicitudes: List<AdopcionDetalle> = emptyList(),
    val refugios: List<RefugioDetalle> = emptyList(),
    val ofertas: List<OfertaActiva> = emptyList(),
    val ficha: FichaRefugio? = null
)
