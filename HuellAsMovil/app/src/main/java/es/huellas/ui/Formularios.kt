package es.huellas.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import es.huellas.R
import es.huellas.model.Animal

/**
 * Un campo de texto de un formulario.
 *
 * @property etiqueta nombre que se ve dentro del campo
 * @property teclado teclado que se abre al pulsarlo; con [KeyboardType.Password] lo escrito no se ve
 */
class Campo(@StringRes val etiqueta: Int, val teclado: KeyboardType = KeyboardType.Text)

/**
 * Crea la lista en la que un formulario guarda lo que se escribe. No se pierde al girar el móvil.
 *
 * @param iniciales texto con el que empieza cada campo
 */
@Composable
fun recordarTextos(iniciales: List<String>): SnapshotStateList<String> = rememberSaveable(
    saver = listSaver(save = { it.toList() }, restore = { it.toMutableStateList() })
) { iniciales.toMutableStateList() }

/**
 * Dibuja los campos de un formulario, uno debajo de otro.
 *
 * @param textos lista creada con [recordarTextos], con una posición por cada campo
 */
@Composable
fun CamposTexto(campos: List<Campo>, textos: SnapshotStateList<String>) {
    campos.forEachIndexed { i, campo ->
        val oculto = campo.teclado == KeyboardType.Password
        OutlinedTextField(
            value = textos[i],
            onValueChange = { textos[i] = it },
            label = { Text(stringResource(campo.etiqueta)) },
            singleLine = true,
            visualTransformation = if (oculto) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = campo.teclado,
                imeAction = if (i == campos.lastIndex) ImeAction.Done else ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
    }
}

/** Una de las opciones de un grupo en el que solo se puede marcar una. */
@Composable
fun Opcion(texto: String, marcada: Boolean, onMarcar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = marcada, onClick = onMarcar)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = marcada, onClick = null)
        Text(texto, modifier = Modifier.padding(start = 8.dp))
    }
}

/**
 * Botón que abre un diálogo con un formulario. Lo usan todas las altas de la aplicación.
 *
 * @param texto nombre del botón, que también es el título del diálogo
 * @param opciones contenido que va debajo de los campos, si hace falta algo más que texto
 * @param onGuardar recibe lo que se ha escrito, en el mismo orden que [campos]
 */
@Composable
fun BotonFormulario(
    @StringRes texto: Int,
    campos: List<Campo>,
    opciones: @Composable () -> Unit = {},
    onGuardar: (List<String>) -> Unit
) {
    var abierto by rememberSaveable { mutableStateOf(false) }

    Button(onClick = { abierto = true }) { Text(stringResource(texto)) }

    if (abierto) {
        val textos = recordarTextos(campos.map { "" })
        AlertDialog(
            onDismissRequest = { abierto = false },
            title = { Text(stringResource(texto)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    CamposTexto(campos, textos)
                    opciones()
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        abierto = false
                        onGuardar(textos.toList())
                    }
                ) { Text(stringResource(R.string.guardar)) }
            },
            dismissButton = {
                TextButton(onClick = { abierto = false }) { Text(stringResource(R.string.cancelar)) }
            }
        )
    }
}

/**
 * Botón con el formulario de un animal. Sirve igual para una mascota que para uno que llega al refugio.
 *
 * Si la edad no es un número se manda −1, y el servidor contesta que no es válida.
 */
@Composable
fun BotonAnimal(@StringRes texto: Int, onGuardar: (Animal) -> Unit) = BotonFormulario(
    texto = texto,
    campos = listOf(
        Campo(R.string.nombre),
        Campo(R.string.especie),
        Campo(R.string.raza),
        Campo(R.string.edad, KeyboardType.Number)
    )
) { (nombre, especie, raza, edad) ->
    onGuardar(Animal(nombre = nombre, especie = especie, raza = raza, edad = edad.toIntOrNull() ?: -1))
}
