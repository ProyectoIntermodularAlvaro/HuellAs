package es.huellas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import es.huellas.ui.BarraInferior
import es.huellas.ui.BarraSuperior
import es.huellas.ui.HuellAsTema
import es.huellas.ui.PantallaAcceso
import es.huellas.ui.PantallaAdoptar
import es.huellas.ui.PantallaGestion
import es.huellas.ui.PantallaMascotas
import es.huellas.ui.PantallaRefugios
import es.huellas.ui.PantallaRegistro
import es.huellas.ui.PantallaVoluntariado
import es.huellas.viewmodel.HuellasViewModel
import es.huellas.viewmodel.Pantalla

/** Única actividad de la aplicación. Las pantallas son funciones de Compose que se van cambiando. */
class MainActivity : ComponentActivity() {

    private val modelo: HuellasViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HuellAsTema { AppHuellAs(modelo) }
        }
    }
}

/** Dibuja la pantalla que indica el estado y lo que comparten todas: las barras, los avisos y la carga. */
@Composable
private fun AppHuellAs(modelo: HuellasViewModel) {
    val estado by modelo.estado.collectAsStateWithLifecycle()
    val avisos = remember { SnackbarHostState() }
    val ficha = estado.ficha

    LaunchedEffect(estado.aviso) {
        estado.aviso?.let {
            avisos.showSnackbar(it)
            modelo.avisoMostrado()
        }
    }

    // El botón atrás del móvil: en estas dos pantallas vuelve a la anterior en vez de salir.
    BackHandler(estado.pantalla == Pantalla.REGISTRO || estado.pantalla == Pantalla.GESTION, modelo::volver)

    Scaffold(
        topBar = {
            estado.usuario?.let { usuario ->
                if (ficha == null) {
                    BarraSuperior(usuario.nombre, onVolver = null, modelo::cerrarSesion)
                } else {
                    BarraSuperior(ficha.refugio.nombre, modelo::volver, modelo::cerrarSesion)
                }
            }
        },
        bottomBar = {
            if (estado.usuario != null && ficha == null) BarraInferior(estado.pantalla, modelo::irA)
        },
        snackbarHost = { SnackbarHost(avisos) }
    ) { margenes ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes)
        ) {
            when (estado.pantalla) {
                Pantalla.ACCESO -> PantallaAcceso(estado, modelo)
                Pantalla.REGISTRO -> PantallaRegistro(estado, modelo)
                Pantalla.MASCOTAS -> PantallaMascotas(estado, modelo)
                Pantalla.ADOPTAR -> PantallaAdoptar(estado, modelo)
                Pantalla.REFUGIOS -> PantallaRefugios(estado, modelo)
                Pantalla.VOLUNTARIADO -> PantallaVoluntariado(estado)
                Pantalla.GESTION -> if (ficha != null) PantallaGestion(ficha, modelo)
            }
            if (estado.cargando) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
    }
}
