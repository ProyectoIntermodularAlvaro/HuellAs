package es.huellas.service

import es.huellas.model.Adopcion
import es.huellas.model.AdopcionDetalle
import es.huellas.model.AnimalAcogido
import es.huellas.model.EstadoAdopcion
import es.huellas.model.EstadoAnimal
import es.huellas.model.Usuario
import es.huellas.repository.HuellasDatabase

/**
 * Reglas de negocio de las adopciones.
 *
 * El recorrido completo tiene tres pasos: un cuidador publica el animal ([publicar]), uno o varios usuarios
 * lo piden ([solicitar]) y un cuidador contesta a cada uno ([resolver]).
 *
 * Los tres son transacciones. El servidor atiende a varios clientes a la vez, y así nadie puede cambiar la
 * situación del animal entre que se comprueba y se guarda.
 */
class AdopcionService(private val bd: HuellasDatabase) {

    private val animales = bd.animalDAO()
    private val refugios = bd.refugioDAO()
    private val adopciones = bd.adopcionDAO()

    /**
     * Anuncia un animal del refugio, que pasa a [EstadoAnimal.EN_ADOPCION].
     *
     * @param descripcion texto del anuncio
     * @throws IllegalArgumentException si el usuario no es cuidador de ese refugio, falta la descripción o el
     *   animal ya estaba publicado
     */
    fun publicar(cuidador: Usuario, idAnimal: Int, descripcion: String) = bd.runInTransaction {
        val (animal, idRefugio) = buscarAcogido(idAnimal)
        refugios.exigirCuidador(cuidador, idRefugio)
        require(animal.estado == EstadoAnimal.EN_REFUGIO) { "El animal ya está en adopción" }
        animales.actualizar(
            animal.copy(
                estado = EstadoAnimal.EN_ADOPCION,
                descripcion = validarTexto(descripcion, "La descripción es obligatoria")
            )
        )
    }

    /** Animales que se pueden adoptar en cualquier refugio. */
    fun listarEnAdopcion(): List<AnimalAcogido> = animales.listarEnAdopcion()

    /**
     * Pide un animal en adopción. La solicitud queda [EstadoAdopcion.PENDIENTE] hasta que conteste el refugio.
     *
     * @throws IllegalArgumentException si el usuario es menor de edad, el animal no está en adopción o ya lo
     *   había pedido
     */
    fun solicitar(usuario: Usuario, idAnimal: Int) = bd.runInTransaction {
        require(usuario.edad >= 18) { "Hay que ser mayor de edad para adoptar" }
        val (animal, idRefugio) = buscarAcogido(idAnimal)
        require(animal.estado == EstadoAnimal.EN_ADOPCION) { "El animal no está en adopción" }
        require(adopciones.buscar(idAnimal, usuario.id, idRefugio) == null) { "Ya has solicitado este animal" }
        adopciones.insertar(Adopcion(idAnimal, usuario.id, idRefugio))
    }

    /** Solicitudes que ha hecho un usuario, con la respuesta de cada una. */
    fun listarSolicitudes(usuario: Usuario): List<AdopcionDetalle> = adopciones.listarPorUsuario(usuario.id)

    /**
     * Contesta a una solicitud.
     *
     * Al aprobarla, el animal pasa a [EstadoAnimal.ADOPTADO] con su nuevo dueño, deja libre su plaza y se
     * rechazan las demás solicitudes que tuviera.
     *
     * @param idUsuario persona que hizo la solicitud
     * @param aprobar `true` para aprobarla, `false` para rechazarla
     * @throws IllegalArgumentException si el usuario no es cuidador de ese refugio o la solicitud no está pendiente
     */
    fun resolver(cuidador: Usuario, idAnimal: Int, idUsuario: Int, aprobar: Boolean) = bd.runInTransaction {
        val (animal, idRefugio) = buscarAcogido(idAnimal)
        refugios.exigirCuidador(cuidador, idRefugio)
        val solicitud = adopciones.buscar(idAnimal, idUsuario, idRefugio)
        require(solicitud != null && solicitud.estado == EstadoAdopcion.PENDIENTE) {
            "La solicitud no está pendiente"
        }

        if (aprobar) {
            adopciones.actualizar(solicitud.copy(estado = EstadoAdopcion.APROBADA))
            adopciones.rechazarPendientes(idAnimal)
            animales.actualizar(animal.copy(estado = EstadoAnimal.ADOPTADO, idDueno = idUsuario))
            animales.cerrarAcogida(idAnimal)
        } else {
            adopciones.actualizar(solicitud.copy(estado = EstadoAdopcion.RECHAZADA))
        }
    }

    /** Busca un animal que esté ahora en un refugio; las mascotas y los adoptados no valen. */
    private fun buscarAcogido(idAnimal: Int): AnimalAcogido =
        requireNotNull(animales.buscarAcogido(idAnimal)) { "El animal no está en ningún refugio" }
}
