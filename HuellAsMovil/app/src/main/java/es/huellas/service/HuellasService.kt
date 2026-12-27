package es.huellas.service

import es.huellas.model.Animal
import es.huellas.model.EstadoAnimal
import es.huellas.model.Usuario
import es.huellas.repository.HuellasDatabase
import java.security.MessageDigest

/**
 * Reglas de negocio de las cuentas y las mascotas, y acceso a los módulos del Sprint 2.
 *
 * Aquí y en los otros dos servicios están todas las comprobaciones; las pantallas no validan nada. Cuando un
 * dato no es correcto se lanza una [IllegalArgumentException] y su mensaje es el que lee el usuario.
 */
class HuellasService(bd: HuellasDatabase) {

    private val usuarios = bd.usuarioDAO()
    private val animales = bd.animalDAO()

    /** Módulo de refugios, donaciones y voluntariado. */
    val refugios = RefugioService(bd)

    /** Módulo de adopciones. */
    val adopciones = AdopcionService(bd)

    /**
     * Crea una cuenta y guarda su contraseña cifrada.
     *
     * @param usuario datos del formulario, con la contraseña tal y como se ha escrito
     * @throws IllegalArgumentException si falta algún dato, no es válido o el email ya está registrado
     */
    fun registrar(usuario: Usuario) {
        val cuenta = usuario.copy(
            nombre = validarTexto(usuario.nombre, "El nombre es obligatorio"),
            email = validarEmail(usuario.email),
            telefono = validarTelefono(usuario.telefono),
            direccion = validarTexto(usuario.direccion, "La dirección es obligatoria")
        )
        require(cuenta.password.length >= 8) { "La contraseña debe tener al menos 8 caracteres" }
        require(cuenta.edad in 14..120) { "La edad debe estar entre 14 y 120 años" }
        require(usuarios.buscarPorEmail(cuenta.email) == null) { "Ya existe un usuario con ese email" }
        usuarios.insertar(cuenta.copy(password = cifrar(cuenta.email, cuenta.password)))
    }

    /**
     * Comprueba el email y la contraseña.
     *
     * El error es el mismo falle uno u otra, para no dar pistas de qué emails tienen cuenta.
     *
     * @return el usuario sin su contraseña, que nunca sale de aquí
     * @throws IllegalArgumentException si los datos no son correctos
     */
    fun login(email: String, password: String): Usuario {
        val usuario = usuarios.buscarPorEmail(email.trim().lowercase())
        require(usuario != null && usuario.password == cifrar(usuario.email, password)) {
            "Email o contraseña incorrectos"
        }
        return usuario.copy(password = "")
    }

    /**
     * Registra una mascota, que queda [EstadoAnimal.EN_CASA] con su dueño.
     *
     * @throws IllegalArgumentException si falta el nombre o la especie, o la edad no está entre 0 y 40
     */
    fun registrarMascota(dueno: Usuario, animal: Animal) {
        animales.insertar(validarAnimal(animal).copy(estado = EstadoAnimal.EN_CASA, idDueno = dueno.id))
    }

    /** Animales de un usuario: los que ha registrado y los que ha adoptado. */
    fun listarMascotas(dueno: Usuario): List<Animal> = animales.listarPorDueno(dueno.id)

    /**
     * Calcula el resumen SHA-256 de una contraseña, del que no se puede volver atrás.
     *
     * El email se añade para que dos personas con la misma contraseña no tengan el mismo resumen.
     */
    private fun cifrar(email: String, password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((email + password).toByteArray())
            .joinToString("") { "%02x".format(it) }
}
