package es.huellas.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import es.huellas.R
import es.huellas.model.Animal

/** Lista que ocupa toda la pantalla, con los márgenes que comparten todas. Se rellena con [apartado]. */
@Composable
fun Lista(contenido: LazyListScope.() -> Unit) = LazyColumn(
    modifier = Modifier.fillMaxSize(),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
    content = contenido
)

/**
 * Añade un apartado a una [Lista]: el título y una tarjeta por cada elemento.
 *
 * @param vacio texto que sale cuando no hay elementos
 * @param boton acción que se pone al lado del título, normalmente la de crear un elemento
 * @param tarjeta cómo se dibuja cada elemento
 */
fun <T> LazyListScope.apartado(
    @StringRes titulo: Int,
    elementos: List<T>,
    @StringRes vacio: Int,
    boton: @Composable () -> Unit = {},
    tarjeta: @Composable (T) -> Unit
) {
    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(titulo), style = MaterialTheme.typography.titleLarge)
            boton()
        }
    }
    if (elementos.isEmpty()) {
        item { Text(stringResource(vacio)) }
    }
    items(elementos) { tarjeta(it) }
}

/**
 * Tarjeta con un título, varias líneas de texto y sus botones.
 *
 * @param lineas textos que van debajo del título; los que estén vacíos no se dibujan
 * @param estado situación del elemento, que se destaca en otro color
 * @param botones van en fila, debajo de todo lo demás
 */
@Composable
fun Tarjeta(
    titulo: String,
    vararg lineas: String,
    estado: String = "",
    botones: @Composable () -> Unit = {}
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            lineas.filter { it.isNotEmpty() }.forEach { linea -> Text(linea) }
            if (estado.isNotEmpty()) {
                Text(estado, color = MaterialTheme.colorScheme.primary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { botones() }
        }
    }
}

/** Resume un animal en una línea, por ejemplo «Perro · Mestizo · 3 años». */
@Composable
fun resumen(animal: Animal): String {
    val edad = pluralStringResource(R.plurals.anios, animal.edad, animal.edad)
    return listOf(animal.especie, animal.raza, edad).filter { it.isNotEmpty() }.joinToString(" · ")
}
