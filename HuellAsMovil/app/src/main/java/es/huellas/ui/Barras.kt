package es.huellas.ui

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import es.huellas.R
import es.huellas.viewmodel.Pantalla

/** Pestaña de la barra inferior y la pantalla que abre. */
private class Pestana(val pantalla: Pantalla, @StringRes val nombre: Int, val icono: ImageVector)

private val pestanas = listOf(
    Pestana(Pantalla.MASCOTAS, R.string.mascotas, Icons.Default.Face),
    Pestana(Pantalla.ADOPTAR, R.string.adoptar, Icons.Default.Favorite),
    Pestana(Pantalla.REFUGIOS, R.string.refugios, Icons.Default.Home),
    Pestana(Pantalla.VOLUNTARIADO, R.string.voluntariado, Icons.Default.ThumbUp)
)

/**
 * Barra de arriba, con el título y el botón de cerrar sesión.
 *
 * @param onVolver acción de la flecha de volver, o `null` si la pantalla no la lleva
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(titulo: String, onVolver: (() -> Unit)?, onCerrarSesion: () -> Unit) {
    TopAppBar(
        title = { Text(titulo) },
        navigationIcon = {
            if (onVolver != null) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Default.ArrowBack, stringResource(R.string.volver))
                }
            }
        },
        actions = {
            TextButton(onClick = onCerrarSesion) { Text(stringResource(R.string.cerrar_sesion)) }
        }
    )
}

/** Barra de abajo, con las cuatro pestañas. */
@Composable
fun BarraInferior(actual: Pantalla, onCambiar: (Pantalla) -> Unit) {
    NavigationBar {
        pestanas.forEach { pestana ->
            NavigationBarItem(
                selected = pestana.pantalla == actual,
                onClick = { onCambiar(pestana.pantalla) },
                icon = { Icon(pestana.icono, contentDescription = null) },
                label = { Text(stringResource(pestana.nombre)) }
            )
        }
    }
}
