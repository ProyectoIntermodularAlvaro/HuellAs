package es.huellas.ui

import androidx.compose.runtime.Composable
import es.huellas.R
import es.huellas.viewmodel.EstadoUi
import es.huellas.viewmodel.HuellasViewModel

/** Animales que viven con el usuario, incluidos los que ha adoptado. */
@Composable
fun PantallaMascotas(estado: EstadoUi, modelo: HuellasViewModel) = Lista {
    apartado(
        titulo = R.string.mis_mascotas,
        elementos = estado.mascotas,
        vacio = R.string.sin_mascotas,
        boton = { BotonAnimal(R.string.registrar_mascota, onGuardar = modelo::nuevaMascota) }
    ) { animal ->
        Tarjeta(animal.nombre, resumen(animal), estado = animal.estado.descripcion)
    }
}
