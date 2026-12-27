package es.huellas.ui

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import es.huellas.R
import es.huellas.model.EstadoAnimal
import es.huellas.model.FichaRefugio
import es.huellas.viewmodel.HuellasViewModel
import java.text.DateFormat

/** Gestión de un refugio. Solo llegan aquí sus cuidadores. */
@Composable
fun PantallaGestion(ficha: FichaRefugio, modelo: HuellasViewModel) {
    val idRefugio = ficha.refugio.id

    Lista {
        apartado(R.string.solicitudes, ficha.solicitudes, vacio = R.string.sin_solicitudes) { solicitud ->
            val (idAnimal, idUsuario) = solicitud.adopcion
            Tarjeta(solicitud.animal, "${solicitud.solicitante} · ${solicitud.telefono}") {
                Button(onClick = { modelo.resolverAdopcion(idAnimal, idUsuario, aprobar = true) }) {
                    Text(stringResource(R.string.aprobar))
                }
                OutlinedButton(onClick = { modelo.resolverAdopcion(idAnimal, idUsuario, aprobar = false) }) {
                    Text(stringResource(R.string.rechazar))
                }
            }
        }
        apartado(
            titulo = R.string.animales,
            elementos = ficha.animales,
            vacio = R.string.sin_animales,
            boton = { BotonAnimal(R.string.acoger) { modelo.acoger(idRefugio, it) } }
        ) { (animal) ->
            Tarjeta(animal.nombre, resumen(animal), animal.descripcion, estado = animal.estado.descripcion) {
                if (animal.estado == EstadoAnimal.EN_REFUGIO) {
                    BotonFormulario(
                        R.string.publicar_adopcion, listOf(Campo(R.string.descripcion))
                    ) { (descripcion) -> modelo.publicarAdopcion(animal.id, descripcion) }
                }
            }
        }
        apartado(
            titulo = R.string.voluntariado,
            elementos = ficha.ofertas,
            vacio = R.string.sin_ofertas,
            boton = {
                BotonFormulario(
                    R.string.nueva_oferta, listOf(Campo(R.string.titulo), Campo(R.string.descripcion))
                ) { (titulo, descripcion) -> modelo.publicarOferta(idRefugio, titulo, descripcion) }
            }
        ) { (oferta) ->
            Tarjeta(oferta.titulo, oferta.descripcion) {
                OutlinedButton(onClick = { modelo.cerrarOferta(oferta.id) }) {
                    Text(stringResource(R.string.cerrar_oferta))
                }
            }
        }
        apartado(R.string.donaciones, ficha.donaciones, vacio = R.string.sin_donaciones) { (donacion, donante) ->
            val fecha = DateFormat.getDateInstance().format(donacion.fecha)
            Tarjeta(
                stringResource(R.string.euros, donacion.importe),
                "$donante · ${donacion.metodoPago.descripcion} · $fecha"
            )
        }
        apartado(
            titulo = R.string.cuidadores,
            elementos = ficha.cuidadores,
            vacio = R.string.sin_cuidadores,
            boton = {
                BotonFormulario(
                    R.string.anadir_cuidador, listOf(Campo(R.string.email, KeyboardType.Email))
                ) { (email) -> modelo.anadirCuidador(idRefugio, email) }
            }
        ) { nombre -> Tarjeta(nombre) }
    }
}
