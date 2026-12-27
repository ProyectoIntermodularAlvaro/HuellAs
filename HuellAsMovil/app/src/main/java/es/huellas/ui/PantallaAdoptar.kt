package es.huellas.ui

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import es.huellas.R
import es.huellas.viewmodel.EstadoUi
import es.huellas.viewmodel.HuellasViewModel

/** Animales que se pueden adoptar y, debajo, cómo van las solicitudes del usuario. */
@Composable
fun PantallaAdoptar(estado: EstadoUi, modelo: HuellasViewModel) = Lista {
    apartado(R.string.en_adopcion, estado.enAdopcion, vacio = R.string.sin_adopcion) { (animal, _, refugio) ->
        val solicitado = estado.solicitudes.any { it.adopcion.idAnimal == animal.id }
        Tarjeta(animal.nombre, resumen(animal), animal.descripcion, refugio) {
            Button(onClick = { modelo.solicitarAdopcion(animal.id) }, enabled = !solicitado) {
                Text(stringResource(if (solicitado) R.string.solicitado else R.string.solicitar))
            }
        }
    }
    apartado(R.string.mis_solicitudes, estado.solicitudes, vacio = R.string.sin_solicitudes) { solicitud ->
        Tarjeta(solicitud.animal, solicitud.refugio, estado = solicitud.adopcion.estado.descripcion)
    }
}
