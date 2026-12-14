# Guía: crear una app Android con Compose, Hilt y Retrofit

Esta guía muestra cómo montar una aplicación pequeña que consulta una API REST. La idea es entender qué responsabilidad tiene cada pieza y cómo viajan los datos; no copiar una configuración sin saber por qué funciona.

El ejemplo del repositorio también contiene pantallas y modelos de demostración que no forman parte del flujo Retrofit. Para aprender la parte de red, fíjate sobre todo en `data/remote/api`, `data/remote/di/NetworkModule.kt` y `data/repositories`.

## 1. Flujo de datos

Una petición de lectura suele recorrer esta cadena:

```text
Composable -> ViewModel -> Repository -> interfaz Retrofit -> OkHttp -> servidor
                 <- estado <- resultado <- respuesta HTTP <-
```

- **API (interfaz Retrofit):** describe rutas, verbos HTTP, parámetros y cuerpos.
- **DTO/modelo de red:** representa el JSON que se envía o recibe.
- **OkHttp/Retrofit:** ejecutan la petición y convierten JSON en objetos Kotlin.
- **Repository:** coordina el acceso a datos y traduce fallos técnicos a resultados que entiende la app.
- **ViewModel:** inicia operaciones en una coroutine y expone estado observable.
- **Compose:** observa ese estado y presenta carga, contenido o error.

La UI no debería construir URLs ni ejecutar llamadas HTTP directamente.

## 2. Crear el proyecto y añadir dependencias

En Android Studio, crea un proyecto **Empty Activity** con Kotlin y Jetpack Compose. En el módulo `app`, añade Retrofit, un convertidor JSON, OkHttp y Hilt. Este repositorio usa el catálogo `gradle/libs.versions.toml`; sus alias principales son:

En `app/build.gradle.kts`, aplica los plugins que usa el proyecto (los alias concretos dependen del catálogo):

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
}
```

En el `build.gradle.kts` raíz, declara esos plugins con `apply false` si la estructura generada por Gradle lo requiere. Evita mezclar KSP y KAPT para procesar Hilt en el mismo módulo.

```toml
[libraries]
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
retrofit-converter-gson = { group = "com.squareup.retrofit2", name = "converter-gson", version.ref = "retrofit" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-logging-interceptor = { group = "com.squareup.okhttp3", name = "logging-interceptor", version.ref = "okhttp" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeKtx" }
```

Y en `app/build.gradle.kts`:

```kotlin
dependencies {
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    implementation(libs.androidx.lifecycle.runtime.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)
}
```

Los alias y las versiones deben existir en el catálogo, y los plugins de Android, Compose, Hilt y KSP deben estar configurados en Gradle. Si el proyecto parte de una plantilla oficial con Hilt, conserva su configuración y usa el mismo procesador de anotaciones (KSP o KAPT) de forma consistente. No hace falta copiar las versiones de este ejemplo: usa versiones compatibles con la versión de Android Gradle Plugin y Kotlin de tu proyecto.

Hilt necesita una clase `Application` anotada y declarada en el manifest:

```kotlin
@HiltAndroidApp
class MyApplication : Application()
```

```xml
<application android:name=".MyApplication" ...>
```

La actividad que inicia Compose se anota `@AndroidEntryPoint`. Cuando un ViewModel recibe dependencias, anótalo `@HiltViewModel` y marca su constructor con `@Inject`.

## 3. Permiso de Internet

En `app/src/main/AndroidManifest.xml`, declara el permiso fuera de `<application>`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

Es un permiso normal: no se solicita en tiempo de ejecución. Usa HTTPS. Si durante el desarrollo el servidor local solo ofrece HTTP, configura una excepción de tráfico sin cifrar limitada al entorno de desarrollo; no habilites HTTP globalmente en una versión de producción.

## 4. Definir los modelos que corresponden al JSON

Supongamos que `GET /posts` devuelve elementos con `id`, `title` y `body`:

```kotlin
data class PostDto(
    val id: Int,
    val title: String,
    val body: String
)
```

Gson usa los nombres de las propiedades por defecto. Si los nombres JSON son distintos, indícalos explícitamente:

```kotlin
data class UsuarioDto(
    @SerializedName("user_name") val username: String
)
```

Importa `com.google.gson.annotations.SerializedName` para usar esa anotación.

Los valores por defecto y los tipos anulables solo deben usarse cuando realmente representen los datos que puede devolver la API. Si el JSON cambia de forma o un campo obligatorio no coincide, la conversión puede fallar o producir valores inesperados.

Para una app más grande, separa el DTO de red del modelo que usa la UI y conviértelo mediante una función de mapeo. Así, un cambio del servidor no obliga a modificar toda la interfaz.

## 5. Declarar los endpoints

Retrofit genera la implementación de esta interfaz:

```kotlin
data class NewPostDto(
    val title: String,
    val body: String,
    val userId: Int
)

interface PostsApi {
    @GET("posts")
    suspend fun getPosts(): List<PostDto>

    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): PostDto

    @POST("posts")
    suspend fun createPost(@Body post: NewPostDto): PostDto
}
```

Anotaciones habituales:

- `@GET`, `@POST`, `@PUT`, `@PATCH`, `@DELETE`: verbo HTTP y ruta.
- `@Path`: sustituye una parte de la ruta, como `{id}`.
- `@Query`: añade un parámetro de consulta, como `?page=2`.
- `@Body`: serializa un objeto como cuerpo JSON.
- `@Header`: añade una cabecera a una petición.

Las funciones `suspend` permiten llamar a Retrofit desde una coroutine sin bloquear el hilo de la interfaz. Con tipos de retorno directos, los códigos HTTP no exitosos normalmente se propagan como `HttpException`; si necesitas inspeccionar código, cabeceras o cuerpo de error, puedes devolver `Response<T>`.

## 6. Configurar OkHttp y Retrofit con Hilt

La URL base de Retrofit **debe terminar en `/`**. La ruta de `@GET` se resuelve respecto a esa URL:

```kotlin
private const val POSTS_BASE_URL = "https://jsonplaceholder.typicode.com/"
```

Un módulo de Hilt básico:

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(POSTS_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun providePostsApi(retrofit: Retrofit): PostsApi =
        retrofit.create(PostsApi::class.java)
}
```

Importa las anotaciones de Dagger/Hilt (`@Module`, `@Provides`, `@InstallIn`, `@Singleton`) y los tipos de Retrofit/OkHttp correspondientes. Marca la clase `Application` con `@HiltAndroidApp` y la actividad anfitriona con `@AndroidEntryPoint`; los ViewModels inyectados usan `@HiltViewModel` y un constructor `@Inject`.

El nivel `BASIC` registra información resumida. `BODY` puede revelar credenciales, tokens y contenido privado en Logcat; resérvalo para depuración local y no lo dejes activo en producción. Nunca registres tokens ni secretos.

### Cuando hay más de una API

Si una app consume varios servidores, cada URL necesita su propio `Retrofit`. Como Hilt no puede distinguir varios objetos del mismo tipo por sí solos, usa calificadores, por ejemplo `@Named("posts")` y `@Named("events")`, tanto en el proveedor como en el parámetro que lo recibe. Es fácil compilar y, aun así, inyectar la API equivocada si se omite o se repite una etiqueta.

## 7. Encapsular la llamada en un repositorio

Una forma sencilla de modelar el resultado:

```kotlin
sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Error(val message: String) : NetworkResult<Nothing>
}
```

Y el repositorio:

```kotlin
class PostsRepository @Inject constructor(
    private val postsApi: PostsApi
) {
    suspend fun getPosts(): NetworkResult<List<PostDto>> =
        try {
            NetworkResult.Success(postsApi.getPosts())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            NetworkResult.Error("Error HTTP ${e.code()}")
        } catch (e: IOException) {
            NetworkResult.Error("No se pudo conectar con el servidor")
        } catch (e: Exception) {
            NetworkResult.Error("No se pudo procesar la respuesta")
        }
}
```

Importa `kotlinx.coroutines.CancellationException`, `retrofit2.HttpException` y `java.io.IOException`. No conviertas una cancelación de coroutine en un error de red: vuelve a lanzarla para que `viewModelScope` pueda detener el trabajo correctamente. En una app real, proporciona mensajes útiles a la UI y conserva el detalle técnico en logs seguros; no muestres al usuario excepciones internas sin filtrar.

## 8. ViewModel y estado de UI

El ViewModel inicia la petición y publica un estado:

```kotlin
data class PostsUiState(
    val loading: Boolean = false,
    val posts: List<PostDto> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class PostsViewModel @Inject constructor(
    private val repository: PostsRepository
) : ViewModel() {
    private val _state = MutableStateFlow(PostsUiState())
    val state: StateFlow<PostsUiState> = _state.asStateFlow()

    fun loadPosts() {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }
            when (val result = repository.getPosts()) {
                is NetworkResult.Success ->
                    _state.update {
                        it.copy(loading = false, posts = result.data)
                    }
                is NetworkResult.Error ->
                    _state.update {
                        it.copy(loading = false, error = result.message)
                    }
            }
        }
    }
}
```

Añade los imports de `ViewModel`, `viewModelScope`, `MutableStateFlow`, `StateFlow`, `asStateFlow`, `update` y `launch`. Para evitar una petición en cada recomposición, dispara `loadPosts()` desde una acción explícita o un efecto de Compose como `LaunchedEffect`, no directamente en el cuerpo de un composable.

## 9. Observar el estado en Compose

La pantalla recoge el flujo y representa cada caso:

```kotlin
@Composable
fun PostsScreen(viewModel: PostsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val error = state.error

    LaunchedEffect(Unit) {
        viewModel.loadPosts()
    }

    when {
        state.loading -> CircularProgressIndicator()
        error != null -> Text(error)
        else -> LazyColumn {
            items(state.posts, key = { it.id }) { post ->
                Text(post.title)
            }
        }
    }
}
```

`collectAsStateWithLifecycle()` requiere la integración Lifecycle Compose que usa el proyecto. En pantallas reales, trata también la lista vacía, reintentos y errores de forma intencional; evita forzar nulos si puedes expresar el estado con ramas o tipos seguros.

## 10. Comprobar el flujo y diagnosticar errores

1. Verifica primero la URL y el endpoint con una petición sencilla.
2. Comprueba en Logcat que se genera la petición, sin imprimir credenciales.
3. Prueba respuesta correcta, error HTTP, falta de conexión y JSON inesperado.
4. Comprueba que la UI muestra carga, contenido y error y que no se bloquea.
5. Si usas un servidor local, recuerda que `localhost` en un emulador Android apunta al propio emulador, no al ordenador anfitrión. La dirección depende del emulador o dispositivo; no fijes una IP de una red concreta para todas las compilaciones.

## Trampas que enseña este proyecto de ejemplo

- **`baseUrl` sin barra final:** Retrofit no puede construir el cliente; termina la URL base en `/`.
- **API/Retrofit equivocado en Hilt:** cuando hay varias bases, los `@Named` deben coincidir en proveedor e inyección.
- **Ignorar la respuesta de una operación:** si un repositorio llama a una actualización y luego devuelve éxito incondicionalmente, puede ocultar un error HTTP. Devuelve el resultado real y no continúes con un éxito después de un fallo.
- **Usar un servicio de demostración como si persistiera datos:** JSONPlaceholder simula operaciones; que responda a `POST`, `PUT` o `DELETE` no implica que guarde los cambios para futuras consultas.
- **Capturar `Exception` sin tratar cancelación:** puede ocultar la cancelación normal de una coroutine. Relanza `CancellationException`.
- **Logging de `BODY` en producción:** puede filtrar datos personales, contraseñas o tokens.
- **HTTP y direcciones locales globales:** habilitar tráfico sin cifrar para toda la app o fijar una IP local hace que el proyecto sea inseguro o deje de funcionar fuera de esa red.
- **Pantalla de ejemplo ≠ flujo de red:** la pantalla inicial de este proyecto trabaja con una lista local de piratas; no llama a los repositorios Retrofit. Sigue las dependencias desde el ViewModel antes de asumir qué API usa una pantalla.

## Mapa de archivos recomendado

```text
data/
  remote/
    api/          # Interfaces Retrofit
    di/           # Retrofit, OkHttp y proveedores Hilt
  repositories/  # Coordinación de datos y tratamiento de errores
  model/          # DTO de red, si se separan de los modelos de dominio
domain/
  model/          # Modelos que usa la lógica de la app
ui/
  ...             # Pantallas Compose, estado y ViewModels
```

En el repositorio de ejemplo, los equivalentes más cercanos son `data/remote/api/EventsApi.kt`, `data/remote/di/NetworkModule.kt`, `data/repositories/EventsRepository.kt`, `data/commons/NetworkResult.kt` y `ui/main/MainViewModel.kt`. La organización exacta puede cambiar; lo importante es mantener claras las responsabilidades y seguir el recorrido de una petición de extremo a extremo.
