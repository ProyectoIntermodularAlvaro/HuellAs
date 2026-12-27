package es.huellas.service

import es.huellas.model.Animal
import es.huellas.model.Refugio
import es.huellas.model.Usuario
import es.huellas.repository.RefugioDAO

/*
 * Comprobaciones que comparten los tres servicios. Todas funcionan igual: devuelven el dato ya limpio o
 * lanzan una IllegalArgumentException con el mensaje que verá el usuario.
 */

private val EMAIL = Regex("^[\\w.%+-]+@[\\w.-]+\\.[A-Za-z]{2,}$")
private val TELEFONO = Regex("^\\d{9,15}$")

/** Quita los espacios de los extremos de un texto obligatorio. Si se queda vacío, avisa con [error]. */
internal fun validarTexto(texto: String, error: String): String =
    texto.trim().also { require(it.isNotEmpty()) { error } }

/** Pasa el email a minúsculas y comprueba que tiene la forma `nombre@dominio.es`. */
internal fun validarEmail(email: String): String =
    email.trim().lowercase().also { require(EMAIL.matches(it)) { "El email no es válido" } }

/** Quita los espacios del teléfono y comprueba que solo quedan números. */
internal fun validarTelefono(telefono: String): String =
    telefono.replace(" ", "").also {
        require(TELEFONO.matches(it)) { "El teléfono debe tener entre 9 y 15 dígitos" }
    }

/** Comprueba los datos de un animal, sea una mascota o uno que llega a un refugio. */
internal fun validarAnimal(animal: Animal): Animal {
    require(animal.edad in 0..40) { "La edad debe estar entre 0 y 40 años" }
    return animal.copy(
        nombre = validarTexto(animal.nombre, "El nombre del animal es obligatorio"),
        especie = validarTexto(animal.especie, "La especie del animal es obligatoria"),
        raza = animal.raza.trim()
    )
}

/** Devuelve el refugio si [usuario] es uno de sus cuidadores. Es el control de permisos de la gestión. */
internal fun RefugioDAO.exigirCuidador(usuario: Usuario, idRefugio: Int): Refugio =
    requireNotNull(buscarGestionado(idRefugio, usuario.id)) { "No eres cuidador de este refugio" }
