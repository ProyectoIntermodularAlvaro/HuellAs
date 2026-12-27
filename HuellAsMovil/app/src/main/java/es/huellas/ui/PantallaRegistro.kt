package es.huellas.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import es.huellas.R
import es.huellas.model.Rol
import es.huellas.model.Usuario
import es.huellas.viewmodel.EstadoUi
import es.huellas.viewmodel.HuellasViewModel

private val camposRegistro = listOf(
    Campo(R.string.nombre),
    Campo(R.string.email, KeyboardType.Email),
    Campo(R.string.password_nueva, KeyboardType.Password),
    Campo(R.string.telefono, KeyboardType.Phone),
    Campo(R.string.direccion),
    Campo(R.string.edad, KeyboardType.Number)
)

/** Formulario para crear una cuenta, de usuario o de cuidador. */
@Composable
fun PantallaRegistro(estado: EstadoUi, modelo: HuellasViewModel) {
    val textos = recordarTextos(camposRegistro.map { "" })
    var rol by rememberSaveable { mutableStateOf(Rol.USUARIO) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Text(stringResource(R.string.crear_cuenta), style = MaterialTheme.typography.headlineSmall)

        CamposTexto(camposRegistro, textos)

        Rol.entries.forEach { opcion ->
            Opcion(opcion.descripcion, marcada = opcion == rol, onMarcar = { rol = opcion })
        }

        Button(
            onClick = {
                modelo.registrar(
                    Usuario(
                        nombre = textos[0],
                        email = textos[1],
                        password = textos[2],
                        telefono = textos[3],
                        direccion = textos[4],
                        edad = textos[5].toIntOrNull() ?: 0,
                        rol = rol
                    )
                )
            },
            enabled = !estado.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) { Text(stringResource(R.string.registrarse)) }

        TextButton(onClick = modelo::volver) { Text(stringResource(R.string.volver)) }
    }
}
