package es.huellas.ui

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import es.huellas.R
import es.huellas.model.MetodoPago
import es.huellas.model.Refugio
import es.huellas.model.Rol
import es.huellas.viewmodel.EstadoUi
import es.huellas.viewmodel.HuellasViewModel

/** Todos los refugios. Cualquiera puede donar; los cuidadores, además, crean refugios y gestionan los suyos. */
@Composable
fun PantallaRefugios(estado: EstadoUi, modelo: HuellasViewModel) = Lista {
    apartado(
        titulo = R.string.refugios,
        elementos = estado.refugios,
        vacio = R.string.sin_refugios,
        boton = { if (estado.usuario?.rol == Rol.CUIDADOR) BotonRefugio(modelo::crearRefugio) }
    ) { (refugio, ocupadas, recaudado, gestionado) ->
        Tarjeta(
            refugio.nombre,
            "${refugio.direccion} · ${refugio.telefono}",
            refugio.email,
            stringResource(R.string.plazas, refugio.capacidad - ocupadas, refugio.capacidad),
            stringResource(R.string.recaudado, recaudado)
        ) {
            BotonDonar { importe, metodo -> modelo.donar(refugio.id, importe, metodo) }
            if (gestionado) {
                OutlinedButton(onClick = { modelo.abrirRefugio(refugio.id) }) {
                    Text(stringResource(R.string.gestionar))
                }
            }
        }
    }
}

/** Botón con el formulario de un refugio nuevo. */
@Composable
private fun BotonRefugio(onGuardar: (Refugio) -> Unit) = BotonFormulario(
    texto = R.string.nuevo_refugio,
    campos = listOf(
        Campo(R.string.nombre),
        Campo(R.string.direccion),
        Campo(R.string.telefono, KeyboardType.Phone),
        Campo(R.string.email, KeyboardType.Email),
        Campo(R.string.capacidad, KeyboardType.Number)
    )
) { (nombre, direccion, telefono, email, capacidad) ->
    onGuardar(
        Refugio(
            nombre = nombre, direccion = direccion, telefono = telefono, email = email,
            capacidad = capacidad.toIntOrNull() ?: 0
        )
    )
}

/** Botón con el formulario de una donación: el importe, que admite coma o punto, y la forma de pago. */
@Composable
private fun BotonDonar(onDonar: (Double, MetodoPago) -> Unit) {
    var metodo by rememberSaveable { mutableStateOf(MetodoPago.METALICO) }

    BotonFormulario(
        texto = R.string.donar,
        campos = listOf(Campo(R.string.importe, KeyboardType.Decimal)),
        opciones = {
            MetodoPago.entries.forEach { opcion ->
                Opcion(opcion.descripcion, marcada = opcion == metodo, onMarcar = { metodo = opcion })
            }
        }
    ) { (importe) -> onDonar(importe.replace(',', '.').toDoubleOrNull() ?: 0.0, metodo) }
}
