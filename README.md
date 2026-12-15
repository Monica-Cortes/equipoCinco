# DogApp

App Android nativa en Kotlin para administrar citas de una veterinaria de mascotas.
Proyecto del curso Desarrollo de Aplicaciones Móviles (Univalle).

## Arquitectura

MVVM + Repository, con XML + DataBinding (sin Jetpack Compose), Dagger Hilt para la inyección
de dependencias y navegación con un único `NavHost`.

```
View (Fragment) → ViewModel → Repository → Firebase (Auth y Firestore) / Retrofit (API dog.ceo)
```

## Requisitos

- Android Studio reciente (el proyecto usa AGP 9.3.3 y Gradle 9.5)
- JDK 17 o superior
- compileSdk 37, minSdk 24

## Cómo ejecutar

```bash
./gradlew assembleDebug
```

O abrir el proyecto en Android Studio y ejecutarlo en un emulador o dispositivo.
Se necesita conexión a internet para iniciar sesión, leer las citas y cargar razas e imágenes.

Pruebas unitarias (JUnit y Mockito):

```bash
./gradlew testDebugUnitTest
```

## Estructura de paquetes

```
com.example.dogapp
├── DogApp.kt      Application con Hilt
├── di/            AppModule
├── model/         Cita, BreedsResponse, DogImageResponse
├── webservice/    ApiService (Retrofit)
├── repository/    AuthRepository, CitaRepository
├── utils/         Constants
├── viewmodel/     LoginViewModel, CitaViewModel
└── view/
    ├── MainActivity.kt
    ├── adapter/       CitaAdapter
    ├── viewholder/    CitaViewHolder
    └── fragment/      Splash, Login, Home, AddCita, DetailCita, EditCita
```

## Pantallas

| HU | Fragment | Descripción |
|----|----------|-------------|
| 0.1 | `SplashFragment` | Splash animado de 5 segundos |
| 1.0 | `LoginFragment` | Login y registro con email y contraseña (Firebase Auth) |
| 2.0 | `HomeFragment` | Lista de citas |
| 3.0 | `AddCitaFragment` | Nueva cita |
| 4.0 | `DetailCitaFragment` | Detalle y eliminación de la cita |
| 5.0 | `EditCitaFragment` | Editar cita |

Las acciones están en `res/navigation/nav_graph.xml`, nombradas `action_origen_to_destino`.
La cita se pasa entre pantallas con `Bundle.putSerializable("clave", cita)`.

## Datos

Cada usuario guarda sus citas en Firestore, en `users/{uid}/citas/{id}`.
El turno sale del contador `ultimoTurno` del documento del usuario, dentro de una transacción.

## API

[dog.ceo](https://dog.ceo/dog-api/) (`https://dog.ceo/api/`):

- `GET breeds/list/all`: lista de razas.
- `GET breed/{raza}/images/random`: imagen aleatoria de la raza.

La URL de la imagen se guarda en la cita al crearla o editarla.

## Librerías

Navigation, Lifecycle (ViewModel y LiveData), Coroutines, Hilt, Firebase Auth, Firestore,
Retrofit + Gson, Glide, Material, ConstraintLayout, CardView y RecyclerView.
Versiones en `gradle/libs.versions.toml`.
