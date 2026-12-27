package es.huellas.service

import es.huellas.model.Acogida
import es.huellas.model.Animal
import es.huellas.model.CuidadorRefugio
import es.huellas.model.Donacion
import es.huellas.model.EstadoAnimal
import es.huellas.model.FichaRefugio
import es.huellas.model.MetodoPago
import es.huellas.model.OfertaActiva
import es.huellas.model.OfertaVoluntariado
import es.huellas.model.Refugio
import es.huellas.model.RefugioDetalle
import es.huellas.model.Rol
import es.huellas.model.Usuario
import es.huellas.repository.HuellasDatabase

/**
 * Reglas de negocio de los refugios: quién los gestiona, qué animales acogen, qué donaciones reciben y qué
 * voluntariado ofrecen.
 *
 * El parámetro `cuidador` es siempre el usuario que ha iniciado sesión. Si no gestiona el refugio sobre el
 * que quiere actuar, se lanza una [IllegalArgumentException].
 */
class RefugioService(private val bd: HuellasDatabase) {

    private val usuarios = bd.usuarioDAO()
    private val refugios = bd.refugioDAO()
    private val animales = bd.animalDAO()
    private val adopciones = bd.adopcionDAO()
    private val donaciones = bd.donacionDAO()
    private val voluntariado = bd.voluntariadoDAO()

    /**
     * Crea un refugio y pone a quien lo crea como su primer cuidador.
     *
     * Las dos altas van en una transacción: si la segunda falla, la primera se deshace.
     *
     * @throws IllegalArgumentException si el usuario no tiene el rol de cuidador, algún dato no es válido o
     *   ya hay un refugio con ese nombre
     */
    fun crear(cuidador: Usuario, refugio: Refugio) {
        require(cuidador.rol == Rol.CUIDADOR) { "Solo un cuidador puede crear refugios" }
        val nuevo = refugio.copy(
            nombre = validarTexto(refugio.nombre, "El nombre es obligatorio"),
            direccion = validarTexto(refugio.direccion, "La dirección es obligatoria"),
            telefono = validarTelefono(refugio.telefono),
            email = validarEmail(refugio.email)
        )
        require(nuevo.capacidad > 0) { "El refugio debe tener al menos una plaza" }
        require(refugios.buscarPorNombre(nuevo.nombre) == null) { "Ya existe un refugio con ese nombre" }

        bd.runInTransaction {
            val idRefugio = refugios.insertar(nuevo).toInt()
            refugios.insertarCuidador(CuidadorRefugio(cuidador.id, idRefugio))
        }
    }

    /**
     * Añade otro cuidador a un refugio.
     *
     * @param email cuenta de la persona que se añade, que debe haberse registrado como cuidador
     * @throws IllegalArgumentException si no hay ningún cuidador con ese email o ya está en el refugio
     */
    fun anadirCuidador(cuidador: Usuario, idRefugio: Int, email: String) {
        refugios.exigirCuidador(cuidador, idRefugio)
        val nuevo = usuarios.buscarPorEmail(email.trim().lowercase())
        require(nuevo != null && nuevo.rol == Rol.CUIDADOR) { "No hay ningún cuidador con ese email" }
        require(refugios.buscarGestionado(idRefugio, nuevo.id) == null) { "Ya es cuidador de este refugio" }
        refugios.insertarCuidador(CuidadorRefugio(nuevo.id, idRefugio))
    }

    /**
     * Da entrada a un animal, que ocupa una plaza y queda [EstadoAnimal.EN_REFUGIO].
     *
     * Es una transacción para que dos cuidadores no puedan ocupar a la vez la última plaza.
     *
     * @throws IllegalArgumentException si los datos del animal no son válidos o no quedan plazas
     */
    fun acoger(cuidador: Usuario, idRefugio: Int, animal: Animal) = bd.runInTransaction {
        val refugio = refugios.exigirCuidador(cuidador, idRefugio)
        val nuevo = validarAnimal(animal).copy(estado = EstadoAnimal.EN_REFUGIO, idDueno = null)
        require(animales.listarPorRefugio(idRefugio).size < refugio.capacidad) { "El refugio está completo" }

        val idAnimal = animales.insertar(nuevo).toInt()
        animales.insertarAcogida(Acogida(idAnimal, idRefugio))
    }

    /**
     * Registra una donación. Puede donar cualquier usuario, no solo los cuidadores.
     *
     * @throws IllegalArgumentException si el importe no llega a un céntimo
     */
    fun donar(donante: Usuario, idRefugio: Int, importe: Double, metodoPago: MetodoPago) {
        require(importe.isFinite() && importe >= 0.01) { "El importe debe ser mayor que cero" }
        donaciones.insertar(
            Donacion(
                idUsuario = donante.id, idRefugio = idRefugio, importe = importe, metodoPago = metodoPago
            )
        )
    }

    /**
     * Publica una oferta de voluntariado, que verán todos los usuarios.
     *
     * @throws IllegalArgumentException si falta el título o la descripción
     */
    fun publicarOferta(cuidador: Usuario, idRefugio: Int, titulo: String, descripcion: String) {
        refugios.exigirCuidador(cuidador, idRefugio)
        voluntariado.insertar(
            OfertaVoluntariado(
                idRefugio = idRefugio,
                titulo = validarTexto(titulo, "El título es obligatorio"),
                descripcion = validarTexto(descripcion, "La descripción es obligatoria")
            )
        )
    }

    /**
     * Cierra una oferta de voluntariado cuando el refugio ya no necesita más gente.
     *
     * @throws IllegalArgumentException si la oferta ya estaba cerrada
     */
    fun cerrarOferta(cuidador: Usuario, idOferta: Int) {
        val activa = requireNotNull(voluntariado.buscar(idOferta)) { "La oferta ya está cerrada" }
        refugios.exigirCuidador(cuidador, activa.oferta.idRefugio)
        voluntariado.cerrar(idOferta)
    }

    /** Ofertas de voluntariado abiertas, de todos los refugios. */
    fun listarOfertas(): List<OfertaActiva> = voluntariado.listar()

    /** Todos los refugios, con sus plazas ocupadas, lo recaudado y si los gestiona [usuario]. */
    fun listar(usuario: Usuario): List<RefugioDetalle> = refugios.listar(usuario.id)

    /** Reúne toda la información que necesita un cuidador para gestionar su refugio. */
    fun ficha(cuidador: Usuario, idRefugio: Int) = FichaRefugio(
        refugio = refugios.exigirCuidador(cuidador, idRefugio),
        cuidadores = refugios.listarCuidadores(idRefugio),
        animales = animales.listarPorRefugio(idRefugio),
        solicitudes = adopciones.listarPendientes(idRefugio),
        ofertas = voluntariado.listarPorRefugio(idRefugio),
        donaciones = donaciones.listarPorRefugio(idRefugio)
    )
}
