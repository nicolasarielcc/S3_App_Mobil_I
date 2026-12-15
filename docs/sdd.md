# SDD — Aplicando Android UI

Actividad sumativa individual — Semana 8 · Desarrollo de Aplicaciones Móviles I (PMY2201)

**Autor:** Nicolás Ariel

---

## 1. Visión general

**Contexto.** La actividad "Aplicando Android UI" cierra la Experiencia 3. Se parte de la aplicación de **pizzería** construida en S1 (dominio en Kotlin) y S2 (app Android multimódulo con Compose, ViewModel, animaciones, menú e indicador de carga), y se completa con los componentes fundamentales de Android (Activity, Service, Content Provider, Broadcast Receiver), una UI con Jetpack Compose y Material Theme 3, y la configuración de Intents.

**Alcance.** La aplicación debe:
- Dividir las funcionalidades en varias Activities conectadas con Intents explícitos.
- Notificar a los clientes en segundo plano (Service) cuando su pedido esté en camino o haya llegado.
- Compartir datos de pedidos con otras apps mediante un Content Provider protegido por permisos.
- Reaccionar a eventos del sistema (conexión a Wi-Fi) mediante un Broadcast Receiver con Intent Filter.
- Ofrecer pantalla principal, formulario de pedido con validación en tiempo real y listado de pedidos con `LazyColumn`.
- Compartir un pedido (Intent implícito) y abrirse desde un enlace externo (Intent Filter).
- Demostrar su funcionamiento con pruebas, capturas y documentación.

**Base (reutilizar, no rehacer).**

| Origen | Se reutiliza |
|---|---|
| S1 | Reglas de validación (Regex y rangos): correo, teléfono `+XX (XXX) XXX-XXXX`, cantidad 1–100. |
| S2 `:datos` | `Cliente`, `Producto`, `ItemPedido`, `Pedido`, `EstadoPedido`, `PizzeriaRepositorio` (suspend + latencia simulada). |
| S2 `:utilidades` | `Validaciones`, `formatearPesos` y sus pruebas unitarias. |
| S2 `:ui` | `PizzeriaViewModel`, `PizzeriaTema` (Material 3), navegación, `IndicadorCarga`, animaciones Fade. |
| S2 `:app` | `MainActivity`, manifest, recursos. |
| S7 (guía) | Patrón MVVM + repositorio + estados + SOLID/KISS como estructura de capas. |

**Decisiones de diseño (derivadas del análisis de las guías y de la plataforma).**

| # | Decisión | Motivo |
|---|---|---|
| D1 | Mantener multimódulo `:app` / `:ui` / `:datos` / `:utilidades` y agregar los componentes Android en `:app` (y pantallas nuevas en `:ui`). | Continuidad con S2; cumple "más modular, mantenible y escalable". |
| D2 | Exponer **una única instancia** del repositorio vía una clase `Application` (p. ej. `PizzeriaApp`). | Activity, Service, Provider y Receiver son creados por el sistema; deben compartir el mismo estado de pedidos. |
| D3 | El Service de notificaciones se implementa como **foreground service** (o con `startForegroundService`), con canal de notificación y permiso `POST_NOTIFICATIONS`. | Desde API 26 un `startService()` en segundo plano falla; la instrucción exige que funcione con la app en segundo plano. |
| D4 | El Broadcast Receiver de Wi-Fi se **registra dinámicamente** (y/o `NetworkCallback`), no solo en el manifest. | Los receivers del manifest no reciben cambios de conectividad en versiones modernas. |
| D5 | **Content Provider propio** (`query`/`getType`, `UriMatcher`) con `<permission>` propio y `readPermission`/`writePermission` para exponer la lista de pedidos; **complemento** con `FileProvider` (patrón del ejemplo del profesor) para compartir un CSV de pedidos por `EXTRA_STREAM` con permiso temporal. | La instrucción exige "compartir datos de pedidos con otras aplicaciones" y "definir permisos". El ejemplo del profesor solo usa `FileProvider`; el provider propio cubre el criterio completo (guía S8). |
| D6 | Intent Filter con esquema propio `pizzeria://pedido/{id}` (`VIEW` + `DEFAULT` + `BROWSABLE`). | Permite abrir la app desde un enlace de confirmación de pedido. |
| D7 | Pantallas de "repartidores" y "cancelar pedido": se agregan como extensión del dominio (`Repartidor`; estados `EN_PREPARACION → LISTO → EN_CAMINO → ENTREGADO`, más `CANCELADO`). | Las instrucciones las mencionan y el dominio de S2 (solo `EN_PREPARACION`/`ENVIADO`) no las tiene. Las notificaciones del Service se disparan en `EN_CAMINO` y `ENTREGADO`. |
| D8 | Declarar `minSdk = 26` (como S2) y `targetSdk = 35`; el ejemplo del profesor usa `minSdk 31`, por lo que se valida en emulador API 31+ y 34+ además de API 26. | Mantener compatibilidad de S2 sin perder el comportamiento moderno de permisos y foreground services. |

**Fases (local → nube).** El desarrollo y la verificación se realizan en local (Android Studio, emulador/dispositivo, `./gradlew`). La "nube" corresponde al repositorio Git remoto y a la entrega comprimida en la plataforma.

---

## 2. Requerimientos funcionales

### RF1 — Integración de conceptos Android
**Objetivo:** implementar los cuatro componentes fundamentales de Android (Activity, Service, Content Provider, Broadcast Receiver), correctamente declarados, configurados y conectados entre sí.
**Specs:**
- S1.1 — **Activity:** dividir las funcionalidades principales en diferentes actividades (p. ej. gestión de pedidos y seguimiento de repartidores).
- S1.2 — **Activity:** navegar entre actividades utilizando intents explícitos.
- S1.3 — **Service:** implementar un servicio en segundo plano que envíe notificaciones automáticas a los clientes cuando su pedido esté en camino o haya llegado.
- S1.4 — **Service:** asegurar que el servicio se ejecute correctamente incluso cuando la aplicación esté en segundo plano.
- S1.5 — **Content Provider:** implementar un Content Provider que comparta datos de pedidos con otras aplicaciones (p. ej. exportar una lista de pedidos para gestión externa).
- S1.6 — **Content Provider:** definir los permisos necesarios para acceder al Content Provider.
- S1.7 — **Broadcast Receiver:** crear un Broadcast Receiver que responda a eventos del sistema (p. ej. alerta al conectarse a una red Wi-Fi para sincronizar pedidos).
- S1.8 — **Broadcast Receiver:** configurar un Intent Filter para que el Broadcast Receiver escuche eventos específicos.

**Notas de implementación (aplican D2–D5):** declarar cada componente en el `AndroidManifest.xml` con su `android:exported` explícito; foreground service con `foregroundServiceType` y permisos asociados; `NotificationChannel` + `POST_NOTIFICATIONS`; `UriMatcher` con `query`/`getType` (y `insert`/`update`/`delete` si aplica) y `notifyChange`; receiver con `ACCESS_NETWORK_STATE`.

**Criterio de aceptación (CL 100%):** > Implementa correctamente todos los componentes (Activity, Service, Content Provider, Broadcast Receiver), cumpliendo con los requisitos y configuraciones completas. (25 puntos)

### RF2 — Diseño de UI con Jetpack Compose y Material Theme 3
**Objetivo:** construir una UI completa, responsiva y estética con Compose y Material Theme 3 en todas las pantallas.
**Specs:**
- S2.1 — **Pantalla principal:** `Button`s para navegar hacia las pantallas de pedidos, clientes y repartidores.
- S2.2 — **Pantalla principal:** `Image` (ImageView) para mostrar el logotipo de la pizzería.
- S2.3 — **Pantalla principal:** `Text` (TextView) para mostrar un resumen breve de la aplicación.
- S2.4 — **Pantalla principal:** aplicar un diseño limpio y moderno utilizando `Column`, `Row` o `Box` según la necesidad (con Material Theme 3).
- S2.5 — **Formulario de pedido:** `OutlinedTextField` para la entrada de datos y un botón para confirmar el pedido.
- S2.6 — **Formulario de pedido:** validaciones en tiempo real (reutilizando `Validaciones` de S1/S2) para garantizar la calidad de los datos.
- S2.7 — **Listado de pedidos:** `LazyColumn` que muestre los pedidos registrados dinámicamente.
- S2.8 — **Listado de pedidos:** cada elemento incluye título (nombre del cliente), descripción breve (estado del pedido) y un botón para actualizar o cancelar el pedido.

**Notas de implementación:** `MaterialTheme.colorScheme/typography/shapes` (tema `PizzeriaTema`); estados `isError` + `supportingText` en tiempo real; `contentDescription` en imágenes; layouts con `fillMaxWidth`/pesos y `WindowSizeClass` o `@Preview` en varios tamaños para la responsividad; estado vía ViewModel (MVVM, S7).

**Criterio de aceptación (CL 100%):** > Desarrolla una UI completa, responsiva y estética, aplicando principios de Material Design en todas las pantallas. (25 puntos)

### RF3 — Configuración de Intents
**Objetivo:** integrar funcionalidades entre actividades y con aplicaciones externas mediante Intents explícitos, implícitos e Intent Filters.
**Specs:**
- S3.1 — **Explicit Intents:** navegar entre actividades (p. ej. de la pantalla principal al formulario de pedido) utilizando intents explícitos.
- S3.2 — **Implicit Intents:** implementar un intent implícito para compartir los datos de un pedido con otra aplicación (correo electrónico o mensaje de texto).
- S3.3 — **Intent Filter:** configurar un filtro de intent para que la aplicación pueda ser lanzada desde una acción específica (p. ej. enlace externo de confirmación de pedido).

**Notas de implementación (aplica D6):** `Intent(context, X::class.java)` + `startActivity`; `ACTION_SEND` + `EXTRA_SUBJECT`/`EXTRA_TEXT` con `Intent.createChooser` y verificación de app disponible; filtro `VIEW`/`DEFAULT`/`BROWSABLE` con `<data android:scheme="pizzeria" android:host="pedido"/>` y lectura de `intent.data` en la Activity de destino.

**Criterio de aceptación (CL 100%):** > Configura todos los Intents requeridos correctamente, integrando funcionalidades entre actividades y aplicaciones externas. (20 puntos)

### RF4 — Pruebas y validación
**Objetivo:** verificar de forma exhaustiva el funcionamiento y la integración de todos los componentes y la adaptabilidad de la UI.
**Specs:**
- S4.1 — Asegurar que todas las actividades y componentes (Service, Content Provider, Broadcast Receiver) se ejecuten correctamente y estén conectados.
- S4.2 — Validar que el diseño de la UI se adapte correctamente a diferentes tamaños de pantalla y cumpla con los principios de Material Theme 3.
- S4.3 — Realizar pruebas de integración entre los diferentes componentes del sistema.

**Plan de pruebas (derivado):**

| Prueba | Tipo | Qué verifica | Spec |
|---|---|---|---|
| Validaciones y formato | Unitaria (JUnit, ya existe en S2) | Reglas de correo, teléfono, cantidad, pesos. | S4.1 |
| Repositorio / ViewModel (estados y cancelar/actualizar pedido) | Unitaria (JUnit + `kotlinx-coroutines-test`) | Lógica de negocio y transiciones de estado. | S4.1 |
| Content Provider (`query`/`getType`/permisos) | Integración/instrumentada (`ContentResolver`) | Datos de pedidos accesibles solo con el permiso definido. | S4.1, S4.3 |
| Service ↔ notificación | Integración (emulador/dispositivo + `adb shell dumpsys notification`) | La notificación se emite con la app en segundo plano. | S4.1, S4.3 |
| Receiver Wi-Fi | Integración (emulador: cambiar red / `adb`) | Alerta/sincronización al conectarse a Wi-Fi. | S4.1, S4.3 |
| Intents (explícito, compartir, enlace externo) | Instrumentada / manual con `adb shell am start -d pizzeria://pedido/1` | Navegación, chooser y apertura desde enlace. | S4.1, S4.3 |
| UI en varios tamaños | `@Preview(device=…)` + emulador teléfono/tablet + orientación | Sin recortes ni desbordes; uso consistente de Material 3. | S4.2 |
| Flujo completo | Manual guiado (capturas) | Pedido → notificación → compartir → listado actualizado. | S4.3 |

**Criterio de aceptación (CL 100%):** > Realiza pruebas exhaustivas verificando el funcionamiento y la integración de todos los componentes y la adaptabilidad de la UI. (20 puntos)

### RF5 — Presentación y entrega
**Objetivo:** entregar un proyecto funcional, con código documentado, estructura organizada y evidencias visuales claras, en el formato solicitado.
**Specs:**
- S5.1 — Entregar un proyecto Android Studio funcional.
- S5.2 — El proyecto incluye actividades, servicios, content providers y broadcast receivers correctamente implementados.
- S5.3 — El proyecto incluye una interfaz diseñada con Jetpack Compose y Material Theme 3.
- S5.4 — Capturas de pantalla de las actividades principales funcionando.
- S5.5 — Capturas de pantalla del servicio y el broadcast receiver en acción.
- S5.6 — Capturas de pantalla de la UI con un diseño limpio y funcional.
- S5.7 — Comprimir todo el contenido en un archivo RAR/ZIP y enviarlo para su evaluación.

**Notas de implementación:** `README.md` (objetivo, estructura, ejecución, permisos, cómo probar cada componente); KDoc en clases públicas; capturas propias en `docs/evidencias/` con índice; nomenclatura del comprimido `S3_App_Mobil_I.zip` (coherente con S1; las instrucciones no fijan nombre). Excluir `build/`, `.gradle/` y `local.properties` del comprimido.

**Criterio de aceptación (CL 100%):** > Entrega un proyecto funcional con código documentado, estructura organizada y evidencias visuales claras. (10 puntos)

---

## 3. Fases de desarrollo (local → nube)

| Fase | Actividad | Evidencia |
|---|---|---|
| **Local** | Partir de la base S2 y extender el dominio (repartidor, estados `EN_CAMINO`/`ENTREGADO`/`CANCELADO`, exportación de pedidos). | `datos/…/modelo`, `datos/…/repositorio` |
| **Local** | `PizzeriaApp` (Application) con repositorio único; arquitectura MVVM. | `app/…/PizzeriaApp.kt` |
| **Local** | RF2: pantalla principal, formulario de pedido y listado (`LazyColumn`) en Compose + Material 3. | `ui/…/` |
| **Local** | RF1: Activities (pedidos, repartidores, principal) + intents explícitos. | `app/…/*Activity.kt`, manifest |
| **Local** | RF1: Service de notificaciones, Content Provider con permisos y Broadcast Receiver Wi-Fi. | `app/…/servicio`, `…/proveedor`, `…/receptor` |
| **Local** | RF3: compartir pedido (implícito) y Intent Filter de enlace externo. | manifest, `ui/…/` |
| **Local** | RF4: pruebas unitarias, de integración y de adaptabilidad de UI. | `*/src/test`, `app/src/androidTest`, `docs/evidencias/` |
| **Local** | Verificación de compilación y ejecución. | `./gradlew build` · `./gradlew :app:assembleDebug` · `./gradlew test` |
| **Local** | RF5: README, capturas y empaquetado. | `README.md`, `docs/evidencias/`, `S3_App_Mobil_I.zip` |
| **Nube** | Publicación del código y documentación; entrega del ZIP en la plataforma. | Repositorio GitHub (URL por definir) + ZIP |

---

## 4. Criterios de aceptación (tabla resumen)

| N° | RF | Criterio de aceptación (100%) | Puntos |
|---|---|---|---|
| 1 | Integración de conceptos Android | Implementa correctamente todos los componentes (Activity, Service, Content Provider, Broadcast Receiver), cumpliendo con los requisitos y configuraciones completas. | 25 |
| 2 | UI con Jetpack Compose y Material Theme 3 | Desarrolla una UI completa, responsiva y estética, aplicando principios de Material Design en todas las pantallas. | 25 |
| 3 | Configuración de Intents | Configura todos los Intents requeridos correctamente, integrando funcionalidades entre actividades y aplicaciones externas. | 20 |
| 4 | Pruebas y validación | Realiza pruebas exhaustivas verificando el funcionamiento y la integración de todos los componentes y la adaptabilidad de la UI. | 20 |
| 5 | Presentación y entrega | Entrega un proyecto funcional con código documentado, estructura organizada y evidencias visuales claras. | 10 |
| | | **Total** | **100** |

---

## 5. Trazabilidad: RF → implementación → pruebas

| RF | Specs | Implementación | Pruebas (todas pasan) |
|---|---|---|---|
| RF1 Activity | S1.1, S1.2 | `MainActivity`, `PedidosActivity`, `ClientesActivity`, `RepartidoresActivity`, `PedidoDetalleActivity`, `BaseActivity.abrir()` | `ComponentesManifestTest`, `NavegacionIntentsTest` |
| RF1 Service | S1.3, S1.4 | `servicio/SeguimientoPedidosService` (foreground `dataSync`), `notificaciones/Notificaciones` | `SeguimientoPedidosServiceTest` (8) |
| RF1 Content Provider | S1.5, S1.6 | `proveedor/PedidosProvider` + `PedidosContract`, permiso `LEER_PEDIDOS`, `FileProvider` | `PedidosProviderTest` (9), `ComponentesManifestTest` |
| RF1 Broadcast Receiver | S1.7, S1.8 | `receptor/ConectividadReceiver` (+ `IntentFilter`), registro en `PizzeriaApp` | `ConectividadReceiverTest` (7), `ConectividadTest` |
| RF2 UI | S2.1–S2.8 | `ui/PantallaInicio`, `PantallaPedidos`, `PantallaClientes`, `PantallaRepartidores`, `PantallaDetallePedido`, `Tema`, `Componentes` | `PantallasUiTest` (14), `AdaptabilidadUiTest` (15); capturas 01–16 en emulador |
| RF3 Intents | S3.1–S3.3 | `BaseActivity.abrir()` (explícito), `ui/Compartir` (implícito), `<intent-filter>` de `PedidoDetalleActivity` | `NavegacionIntentsTest` (14), `ComponentesManifestTest`, `CompartirTest` |
| RF4 Pruebas | S4.1–S4.3 | 121 pruebas JVM + prueba funcional en emulador Android 15 (Robolectric + Compose UI Test), `lintDebug` | Ver `README.md`, sección Pruebas |
| RF5 Entrega | S5.1–S5.7 | `README.md`, `docs/`, `docs/evidencias/`, `S3_App_Mobil_I.zip` | — |

### Límites conocidos de la verificación

- La prueba funcional y las capturas se hicieron en un **emulador** Android 15 (API 35), no en un dispositivo físico. No hay pruebas instrumentadas (`androidTest`); las 121 pruebas automatizadas corren en la JVM (Robolectric y Compose UI Test).
- Cambios respecto del plan inicial: el estado `ENVIADO` de S2 se reemplazó por el ciclo completo (D7); el receiver es solo dinámico (D4) porque el manifest no recibe cambios de conectividad.

## 6. Referencias técnicas

- Google Developers. (s. f.). *Kotlin for Android Developers*. https://developer.android.com/kotlin
- Google Developers. (s. f.). *Jetpack Compose*. https://developer.android.com/compose
- Google Developers. (s. f.). *Material Design 3 in Compose*. https://developer.android.com/develop/ui/compose/designsystems/material3
- Google Developers. (s. f.). *Guide to app architecture*. https://developer.android.com/topic/architecture
- Google Developers. (s. f.). *Intents and intent filters*. https://developer.android.com/guide/components/intents-filters
- Google Developers. (s. f.). *Services overview* y *Foreground services*. https://developer.android.com/develop/background-work/services
- Google Developers. (s. f.). *Content providers*. https://developer.android.com/guide/topics/providers/content-providers
- Google Developers. (s. f.). *Broadcasts overview*. https://developer.android.com/develop/background-work/background-tasks/broadcasts
- Google Developers. (s. f.). *Notification runtime permission*. https://developer.android.com/develop/ui/views/notifications/notification-permission
- Google Developers. (s. f.). *Modifiers in Compose*. https://developer.android.com/develop/ui/compose/modifiers
- JetBrains. (s. f.). *Kotlin Programming Language*. https://kotlinlang.org/
- Oracle. (s. f.). *Java SE Development Kit Downloads*. https://www.oracle.com/java/technologies/javase-downloads.html
