package es.huellas.ui

import androidx.compose.runtime.Composable
import es.huellas.R
import es.huellas.viewmodel.EstadoUi

/** Ofertas de voluntariado abiertas, con el teléfono del refugio para apuntarse. */
@Composable
fun PantallaVoluntariado(estado: EstadoUi) = Lista {
    apartado(R.string.voluntariado, estado.ofertas, vacio = R.string.sin_ofertas) { (oferta, refugio, telefono) ->
        Tarjeta(oferta.titulo, oferta.descripcion, "$refugio · $telefono")
    }
}
