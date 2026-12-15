# Documento de técnicas — Aplicando Android UI

**Autor:** Nicolás Ariel

> Intake de las guías de aprendizaje, instrucciones y pauta de la Experiencia 3 de "Desarrollo de Aplicaciones Móviles I (PMY2201)".
> Elaborado según el flujo SDD (3.1 y 3.3): extracción de conceptos, métodos, técnicas, librerías, clases y patrones, y transcripción literal de instrucciones y pauta.
>
> **Fuentes (carpeta `S3/`):**
> - `PMY2201_Exp3_S7_Guia_aprendizaje_Utilizando_patrones_arquitectonicos_en_app_moviles.html`
> - `PMY2201_Exp3_S8_GA_Aplicando_Android_UI_y_conceptos_adicionales.html`
> - `PMY2201_Exp3_S8_Instrucciones_especificas (forma B).html`
> - `PMY2201_Exp3_S8_Pauta_de_evaluación_sumativa.html`
>
> Nota: el código de ejemplo de las guías está embebido como imágenes (Figuras); se extrajo lo que consta en el texto (explicaciones, listados y ejercicios en texto).

---

## Sección 1 — Contenido de las guías de aprendizaje

### Semana 7 — Utilizando patrones arquitectónicos y principios de diseño

| Campo | Contenido |
|---|---|
| **Propósito** | Adoptar patrones arquitectónicos y de diseño para que la app sea escalable, mantenible y probable, más allá de "que funcione y se vea bien". |
| **Temas** | Patrones MVC, MVP y MVVM aplicados a un caso de login; separación de responsabilidades; principios SOLID (SRP como ejemplo central), KISS y DRY; repositorios, estados sellados (`sealed class`) y corrutinas; ejercicio guiado de inventario con alerta de stock bajo. |
| **Ideas clave** | La vista no contiene lógica de negocio. MVVM se integra de forma natural con el estado reactivo de Compose (ViewModel expone estado; la vista lo observa). El repositorio abstrae la fuente de datos (API, base de datos). Las capas permiten cambiar componentes sin afectar el resto. |
| **Tecnologías** | Kotlin, Android Studio, Jetpack Compose, `lifecycle-viewmodel-compose`, `kotlinx-coroutines-android`, `material3`, `viewModelScope`, `mutableStateOf` / `StateFlow`. |
| **Resultado de aprendizaje** | RA3 — Diseña y desarrolla aplicaciones móviles utilizando conceptos fundamentales de la tecnología Android para entregar componentes de acuerdo a los niveles y estándares esperados en la industria. |
| **Indicador de logro** | IL7 — Utiliza diversos patrones arquitectónicos y de diseño en el desarrollo de aplicaciones móviles con Kotlin y Android Studio, optimizando la estructura del proyecto y su programación. |

**Patrones y piezas del ejemplo de login (caso de estudio)**

| Patrón | Componentes | Rol de cada uno |
|---|---|---|
| **MVC** | `User` · `LoginActivity`/`LoginScreen` · `UserController` | Modelo = datos; Vista = UI; Controlador = intermediario que maneja la interacción. |
| **MVP** | `User` · `LoginView` (interfaz) + Activity · `LoginPresenter` · `UserRepository` | El Presentador maneja la lógica de la UI y actualiza la Vista a través de una interfaz. |
| **MVVM** | `User` · `UserRepository` · `LoginViewModel` (+ `LoginState`) · `LoginScreen` | El ViewModel expone estado reactivo; la Vista lo observa; `viewModel()` obtiene la instancia en Compose. |

**Ejercicio guiado (inventario minorista):** `Product` (id, name, quantity, minStockLevel, lastUpdated) · `InventoryState` (`Loading` / `Success` / `Error`) · `InventoryRepository` (`suspend` con `delay` para simular red) · `InventoryViewModel` (`viewModelScope.launch`, `try/catch` → `Error`) · `InventoryScreen` (`LazyColumn`, `OutlinedTextField`, `CircularProgressIndicator`).

---

### Semana 8 — Aplicando Android UI y conceptos adicionales

| Campo | Contenido |
|---|---|
| **Propósito** | Comprender los componentes esenciales de Android (Activity, Service, Content Provider, Broadcast Receiver) y diseñar UI moderna con Jetpack Compose e Intents. |
| **Temas** | Estructura básica de UI con Compose (`@Composable`); layouts (`Box`, `Row`, `Column`, `ConstraintLayout`); elementos básicos (`Text`, `TextField`/`OutlinedTextField`, `Button`, `Image`); Intents explícitos, implícitos e Intent Filters; Activity; Services; Content Providers; Broadcast Receivers; `Modifier`. |
| **Ideas clave** | Compose es declarativo: la UI es función del estado. Equivalencias: FrameLayout → `Box`; LinearLayout → `Row`/`Column`; RelativeLayout → combinación de `Box`/`Row`/`Column` + modificadores; ConstraintLayout → `constraintlayout-compose`. TextView → `Text`; EditText → `TextField`; ImageView → `Image`. Evitar anidar layouts en exceso. |
| **Tecnologías** | Kotlin, Jetpack Compose, Material Theme 3 (`Scaffold`, `TopAppBar`, `Card`), `constraintlayout-compose`, SQLite (`SQLiteOpenHelper`), `UriMatcher`, Custom Tabs, corrutinas. |
| **Resultado de aprendizaje** | RA3 (ver S7). |
| **Indicadores de logro** | IL8 — Implementa conceptos clave de Android para optimizar las utilidades de la aplicación móvil. · IL9 — Diseña diversos elementos de UI simple y elementos de interfaz frontend funcionales, integrando interacciones al aplicativo móvil acorde a los estándares de la industria. |

**Componentes avanzados (resumen de la guía)**

| Componente | Descripción | Pasos clave de la guía | Ejemplo de la guía |
|---|---|---|---|
| **Activity** | Una pantalla con UI; maneja navegación y ciclo de vida. Extiende `ComponentActivity`. | Declarar en el manifest · `setContent {}` · navegar con Intent. | `FeedActivity` / `ProfileActivity` (red social). |
| **Service** | Operaciones en segundo plano sin UI. *Started* (`startService()`) vs *Bound*. La guía usa *Started*. | Clase que extiende `Service` (`onStartCommand`, `onDestroy`, `onBind` → `null`) · corrutinas con `serviceScope` · `stopSelf()` · declarar `<service>` en el manifest · iniciar desde una Activity. | `SyncService` (sincronización simulada con `delay`). |
| **Content Provider** | Acceso estandarizado y seguro a datos estructurados, compartibles entre apps. | Clase que extiende `ContentProvider` (`query`, `insert`, `update`, `delete`, `getType`) · `AUTHORITY`, `CONTENT_URI`, `UriMatcher` · `notifyChange` · declarar `<provider>` con `authorities` y `exported`. | `SocialProvider` sobre SQLite (`PostContract`, `PostDataBaseHelper`). |
| **Broadcast Receiver** | Recibe Intents del sistema o de otras apps (conectividad, batería, SMS…). *Estático* (manifest) o *dinámico* (`registerReceiver`). | Declarar `<receiver>` + permiso `ACCESS_NETWORK_STATE` (estático) · o registrar/desregistrar en el ciclo de vida de la Activity (dinámico). | Aviso en pantalla del estado de conexión. |

**Intents**

| Tipo | Uso | Detalle de la guía |
|---|---|---|
| **Explícito** | Iniciar un componente concreto dentro de la app. | `SecondActivity` declarada en el manifest; navegación desde `MainActivity` con una función dedicada. |
| **Implícito** | Pedir al sistema una acción general (abrir web, compartir texto). | Custom Tabs (`CustomTabsIntent.Builder`) con `LocalContext.current`; compartir con `Intent.createChooser`, verificando que exista una app que lo maneje. |
| **Intent Filter** | Declarar en el manifest qué Intents maneja un componente. | `<action>`, `<category>`, `<data>`; ejemplo `ShareActivity` con `ACTION_SEND` + `text/plain` + `CATEGORY_DEFAULT`. |

**Actividad de cierre de la guía (QuickNote):** ejercicio guiado de notas con MVVM + SOLID — `Note` → `NoteRepository` (`suspend` + `delay`) → `NoteViewModel` (`MutableStateFlow`, `viewModelScope`, `UUID`) → `NoteScreen` (Compose, validación de campos vacíos con `Toast`) → `MainActivity`.

---

## Sección 2 — Complemento con conocimientos de Internet

Fuentes oficiales: documentación de Android Developers (`developer.android.com`). Verificar versiones al implementar.

| Tema | Detalle técnico aplicado en la solución |
|---|---|
| **Arquitectura recomendada (MVVM + capas)** | UI → ViewModel → Repositorio → fuente de datos. Estado inmutable expuesto como `StateFlow`/`State`; eventos hacia el ViewModel. Es la guía oficial de arquitectura de Android y encaja con el módulo `:ui` / `:datos` ya construido en S2. |
| **Instancia única de datos entre componentes** | Activity, Service, Content Provider y Receiver corren en el mismo proceso pero son instanciados por el sistema. Para que compartan el mismo estado hay que exponer el repositorio desde un punto único (p. ej. `Application` o un objeto singleton), no crearlo en cada componente. |
| **Service y límites en segundo plano (API 26+)** | Desde Android 8.0 una app en segundo plano no puede iniciar un `Service` simple con `startService()`; para trabajo visible al usuario se usa un **foreground service** (`startForegroundService()` + `startForeground()` con notificación) o `WorkManager` para trabajo diferible. |
| **Foreground service en API 34+** | Se debe declarar `android:foregroundServiceType` en el `<service>` y el permiso `FOREGROUND_SERVICE` más el específico del tipo (p. ej. `FOREGROUND_SERVICE_DATA_SYNC`). |
| **Notificaciones (API 33+)** | Requiere el permiso en tiempo de ejecución `POST_NOTIFICATIONS`, además de crear un `NotificationChannel` (API 26+). |
| **Content Provider seguro** | `android:exported="true"` solo si se comparte con otras apps; proteger con `android:readPermission` / `android:writePermission` apuntando a un `<permission>` propio (p. ej. `protectionLevel="signature"` o `dangerous`). Usar `UriMatcher`, `MatrixCursor`/`Cursor` y `ContentResolver` desde el cliente. Evitar SQL injection con argumentos de selección parametrizados. |
| **Broadcast Receiver y conectividad** | Los receptores declarados en el manifest ya no reciben `CONNECTIVITY_ACTION` (restricción desde Android 7/8). Opciones válidas: registrar el receiver **dinámicamente** (`registerReceiver` / `unregisterReceiver` en `onStart`/`onStop`) o usar `ConnectivityManager.registerNetworkCallback` con `NetworkCapabilities.TRANSPORT_WIFI`. Requiere `ACCESS_NETWORK_STATE`. |
| **Intents implícitos y visibilidad de paquetes (API 30+)** | Para consultar qué apps pueden resolver un Intent hay que declarar `<queries>` en el manifest; lanzar `ACTION_SEND` con `Intent.createChooser` no lo requiere. `ACTION_SEND` + `EXTRA_TEXT`/`EXTRA_SUBJECT` para compartir un pedido. |
| **Intent Filter para enlaces externos** | Actividad con `ACTION_VIEW` + `CATEGORY_DEFAULT` + `CATEGORY_BROWSABLE` + `<data android:scheme=… android:host=…>` (esquema propio o App Links). Desde Android 12 toda actividad con intent filter debe declarar `android:exported` explícitamente. |
| **Compose adaptable (responsividad)** | `Modifier.fillMaxWidth()`/pesos, `WindowSizeClass` (`material3-window-size-class`), `LazyColumn`/`LazyVerticalGrid`, `@Preview(device = …)` para probar distintos tamaños. Material 3: `MaterialTheme.colorScheme`, `typography`, `shapes`. |
| **Imagen en Compose** | `Image(painterResource(R.drawable.logo), contentDescription = …)`; `contentDescription` es requisito de accesibilidad. |
| **Pruebas** | Unitarias con JUnit (+ `kotlinx-coroutines-test` para `suspend`); de integración/instrumentadas con `androidx.test` (`ActivityScenario`, `ProviderTestCase2`/`ContentResolver`, `createComposeRule`). |
| **Despliegue/entrega** | Proyecto Gradle multimódulo reproducible con `./gradlew assembleDebug`; empaquetado en ZIP/RAR; repositorio Git. |

---

## Sección 3 — Instrucciones específicas (transcripción literal)

> Fuente: `PMY2201_Exp3_S8_Instrucciones_especificas (forma B).html`

**Semana 8 — Desarrollo App Móviles (PMY2201)**

**Instrucciones Específicas**

En esta octava semana realizarás una actividad sumativa individual llamada "Aplicando Android UI", en la cual deberás diseñar e implementar diversos elementos de interfaz de usuario (UI) simples y funcionales, integrando utilidades gráficas nativas de Android. Se espera que la solución final no solo mejore la experiencia de usuario con una interfaz visual atractiva y funcional, sino que también optimice el rendimiento general del aplicativo de acuerdo con los estándares de la industria.

### Descripción de la actividad

Durante las semanas anteriores, has desarrollado una aplicación funcional en Kotlin utilizando Android Studio, incorporando múltiples funcionalidades y mejoras en la experiencia de usuario.

En esta semana 8, tu objetivo será completar la aplicación utilizando todos los recursos vistos durante la semana como Activity, Services, Content providers, entre otros.

Esto garantizará que tu aplicación sea más modular, mantenible y escalable, cumpliendo con los estándares modernos de desarrollo móvil.

### Objetivo General

Implementar conceptos clave de Android y un diseño de UI simple utilizando Jetpack Compose y Material Theme 3, integrando funcionalidades previas y asegurando la escalabilidad y usabilidad del proyecto.

### Requerimientos

A continuación, se describen las tareas específicas a realizar para completar la actividad.

#### Paso 1: Integración de conceptos Android

**Activity:**
- Divide las funcionalidades principales en diferentes actividades (por ejemplo, una actividad para la gestión de pedidos y otra para el seguimiento de repartidores).
- Utiliza intents explícitos para navegar entre actividades.

**Services:**
- Implementa un servicio en segundo plano para enviar notificaciones automáticas a los clientes cuando su pedido esté en camino o haya llegado.
- Asegúrate de que el servicio se ejecute correctamente incluso cuando la aplicación esté en segundo plano.

**Content Provider:**
- Implementa un Content Provider para compartir datos de pedidos con otras aplicaciones (por ejemplo, exportar una lista de pedidos para gestión externa).
- Define permisos necesarios para acceder al Content Provider.

**Broadcast Receiver:**
- Crea un Broadcast Receiver para responder a eventos del sistema (por ejemplo, enviar una alerta cuando el dispositivo se conecte a una red Wi-Fi para sincronizar pedidos).
- Configura un Intent Filter para que el Broadcast Receiver escuche eventos específicos.

#### Paso 2: Diseño de UI con Jetpack Compose y Material Theme 3

**Pantalla Principal:**

Diseña un layout simple utilizando Material Theme 3 con elementos como:
- Buttons: Para navegar hacia las pantallas de pedidos, clientes y repartidores.
- ImageView: Para mostrar el logotipo de la pizzería.
- TextView: Para mostrar un resumen breve de la aplicación.

Aplica un diseño limpio y moderno utilizando Column, Row o Box según la necesidad.

**Formulario de pedido:**
- Incluye elementos como OutlinedTextField para la entrada de datos y un botón para confirmar el pedido.
- Aplica validaciones en tiempo real para garantizar la calidad de los datos ingresados.

**Pantalla de listado de pedidos:**
- Utiliza LazyColumn para mostrar los pedidos registrados dinámicamente.
- Cada elemento debe incluir un título (nombre del cliente), una descripción breve (estado del pedido) y un botón para actualizar o cancelar el pedido.

#### Paso 3: Configuración de Intents

**Explicit Intents:**
- Navega entre actividades (por ejemplo, de la pantalla principal al formulario de pedido) utilizando intents explícitos.

**Implicit Intents:**
- Implementa un intent implícito para compartir los datos de un pedido con otra aplicación (por ejemplo, enviar los datos por correo electrónico o compartirlos como mensaje de texto).

**Intent Filter:**
- Configura un filtro de intent para que la aplicación pueda ser lanzada desde una acción específica (por ejemplo, abrir la aplicación desde un enlace externo de confirmación de pedido).

#### Paso 4: Pruebas y validación

- Asegúrate de que todas las actividades y componentes (Service, Content Provider, Broadcast Receiver) se ejecuten correctamente y estén conectados.
- Valida que el diseño de la UI se adapte correctamente a diferentes tamaños de pantalla y cumpla con los principios de Material Theme 3.
- Realiza pruebas de integración entre los diferentes componentes del sistema.

#### Paso 5: Presentación y entrega

Debes entregar lo siguiente:
- Proyecto Android Studio funcional con:
  - Actividades, servicios, content providers y broadcast receivers correctamente implementados.
  - Interfaz diseñada con Jetpack Compose y Material Theme 3.
- Capturas de pantalla que muestren:
  - Las actividades principales funcionando.
  - El servicio y el broadcast receiver en acción.
  - La UI con un diseño limpio y funcional.

Comprimir todo el contenido en un archivo RAR/ZIP y enviarlo para su evaluación.

---

## Sección 4 — Pauta de evaluación (columna "Completamente Logrado 100%")

> Fuente: `PMY2201_Exp3_S8_Pauta_de_evaluación_sumativa.html` — "Aplicando Android UI" · Semana 8 · Desarrollo APP Móviles I (PMY2201).
> Solo se transcribe la columna **Completamente Logrado (100%)**: "Logro completo del manejo del indicador, se considera como el punto óptimo, de acuerdo al área evaluada, dentro del rango de competente".

| N° | Criterio | Completamente Logrado (100%) |
|---|---|---|
| 1 | Implementa los componentes fundamentales de Android. (25 puntos) | Implementa correctamente todos los componentes (Activity, Service, Content Provider, Broadcast Receiver), cumpliendo con los requisitos y configuraciones completas. (25 puntos) |
| 2 | Desarrolla una interfaz de usuario con Jetpack Compose y Material Theme 3. (25 puntos) | Desarrolla una UI completa, responsiva y estética, aplicando principios de Material Design en todas las pantallas. (25 puntos) |
| 3 | Configura Intents explícitos e implícitos. (20 puntos) | Configura todos los Intents requeridos correctamente, integrando funcionalidades entre actividades y aplicaciones externas. (20 puntos) |
| 4 | Realiza pruebas de funcionamiento e integración. (20 puntos) | Realiza pruebas exhaustivas verificando el funcionamiento y la integración de todos los componentes y la adaptabilidad de la UI. (20 puntos) |
| 5 | Entrega el proyecto con documentación y evidencias completas. (10 puntos) | Entrega un proyecto funcional con código documentado, estructura organizada y evidencias visuales claras. (10 puntos) |
