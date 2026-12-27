package es.huellas.model

/**
 * Situación en la que está un animal.
 *
 * Una adopción pasa siempre por [EN_REFUGIO], [EN_ADOPCION] y [ADOPTADO], en ese orden.
 *
 * @property descripcion texto que se enseña en pantalla
 */
enum class EstadoAnimal(val descripcion: String) {

    /** Vive con el usuario que lo registró. */
    EN_CASA("En casa"),

    /** Lo ha acogido un refugio, pero todavía no se ha anunciado. */
    EN_REFUGIO("En refugio"),

    /** Está anunciado y cualquier usuario mayor de edad puede solicitarlo. */
    EN_ADOPCION("En adopción"),

    /** Un cuidador ha aprobado una solicitud y el animal ya tiene dueño. */
    ADOPTADO("Adoptado"),

    /** Todavía no se usa: llegará con la localización por GPS del Sprint 3. */
    PERDIDO("Perdido")
}
