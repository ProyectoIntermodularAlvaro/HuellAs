package es.huellas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import es.huellas.R
import es.huellas.viewmodel.EstadoUi
import es.huellas.viewmodel.HuellasViewModel
import es.huellas.viewmodel.Pantalla

private val camposAcceso = listOf(
    Campo(R.string.email, KeyboardType.Email),
    Campo(R.string.password, KeyboardType.Password)
)

/** Primera pantalla: iniciar sesión o ir a crear una cuenta. */
@Composable
fun PantallaAcceso(estado: EstadoUi, modelo: HuellasViewModel) {
    val textos = recordarTextos(listOf(estado.emailRecordado, ""))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(R.string.lema), modifier = Modifier.padding(bottom = 24.dp))

        CamposTexto(camposAcceso, textos)

        Button(
            onClick = { modelo.entrar(email = textos[0], password = textos[1]) },
            enabled = !estado.cargando,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
        ) { Text(stringResource(R.string.entrar)) }

        TextButton(onClick = { modelo.irA(Pantalla.REGISTRO) }) {
            Text(stringResource(R.string.ir_a_registro))
        }
    }
}
