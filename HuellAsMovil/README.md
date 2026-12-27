# HuellAs - Sprint 2 (Android / Kotlin)

Proyecto intermodular de 2.º DAM. IES Maestre de Calatrava.

Sprint 2 (28/11/2026 - 28/12/2026): refugios, adopciones, donaciones y voluntariado, sobre la
aplicación del Sprint 1. Los datos pasan de ficheros binarios a una base de datos SQLite con Room.

## Abrir y ejecutar

1. Android Studio: **File > Open** y elegir esta carpeta.
2. Esperar a que Gradle descargue las dependencias (necesita internet la primera vez).
3. **Run 'app'** en un emulador o en un móvil con Android 7.0 (API 24) o superior.

Las cuentas del Sprint 1 no se conservan, porque estaban en los ficheros `.dat`: hay que registrarse
otra vez.

## Uso

Para ver una adopción completa hacen falta dos cuentas, una de cuidador y otra de usuario:

1. Registrarse como **Cuidador de refugio** y entrar.
2. En **Refugios**, crear uno con **Nuevo refugio** y pulsar **Gestionar**.
3. Con **Acoger animal** se le da entrada; con **Publicar en adopción**, se anuncia.
4. Cerrar sesión, registrarse como **Usuario** y entrar.
5. En **Adoptar**, pulsar **Solicitar adopción**. Desde **Refugios** también se puede donar.
6. Volver a entrar con el cuidador y, en **Gestionar**, aprobar la solicitud: el animal pasa a las
   mascotas de quien lo pidió y su plaza queda libre.

## Arquitectura

La aplicación arranca un servidor de sockets dentro del propio proceso y la interfaz se conecta a él
como cliente. Cada cosa que pulsa el usuario recorre las capas en este orden:

```
ui -> viewmodel -> controller -> net (cliente) ~ socket ~ net (servidor) -> service -> repository -> SQLite
```

```
app/src/main/java/es/huellas/
├── model/        Tablas (Usuario, Animal, Refugio...), estados y vistas
├── repository/   HuellasDatabase y un DAO por cada módulo
├── service/      HuellasService, RefugioService, AdopcionService, Validaciones
├── net/          Accion, MensajeRequest, MensajeResponse, Servidor, ManejadorCliente, ConexionServidor
├── controller/   HuellasController
├── viewmodel/    HuellasViewModel, EstadoUi
├── ui/           Pantallas Jetpack Compose
├── HuellasApplication.kt
└── MainActivity.kt
```

Para añadir una función nueva: una acción en `Accion`, su caso en `ManejadorCliente`, la función en
`HuellasController` y otra en `HuellasViewModel` para que la llame la pantalla.

## Base de datos

Está en `huellas.db3`, en la carpeta privada de la aplicación. Se puede consultar con la aplicación
abierta desde Android Studio, en **View > Tool Windows > App Inspection**.

| Tabla | Qué guarda |
|---|---|
| `usuario` | Cuentas, con su rol (usuario o cuidador) y la contraseña cifrada |
| `animal` | Animales y su estado; `id_dueno` está vacío mientras viven en un refugio |
| `refugio` | Refugios y su número de plazas |
| `cuidador_refugio` | Qué cuidadores llevan cada refugio (N:M) |
| `acogida` | En qué refugios ha estado cada animal y entre qué fechas (N:M) |
| `adopcion` | Relación ternaria entre animal, usuario y refugio, con el estado de la solicitud |
| `donacion` | Donaciones de un usuario a un refugio |
| `oferta_voluntariado` | Ofertas de voluntariado de los refugios |

Si se cambia una tabla hay que subir `version` en `HuellasDatabase` y añadir una migración. Mientras
la aplicación esté en desarrollo basta con desinstalarla del emulador.

## Pruebas

```
./gradlew test
```

60 pruebas con JUnit 4. No necesitan emulador: Robolectric simula Android en el ordenador para poder
usar la base de datos. La primera vez descarga unos 150 MB.
