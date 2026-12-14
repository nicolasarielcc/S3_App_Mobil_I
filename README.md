# S3_App_Mobil_I — Aplicando Android UI

Actividad sumativa individual · Semana 8 · Desarrollo de Aplicaciones Móviles I (PMY2201)

App Android de gestión de una **pizzería** (pedidos, clientes y repartidores) construida con **Kotlin, Jetpack Compose y Material Theme 3**. Completa la aplicación de S1/S2 con los cuatro componentes fundamentales de Android (**Activity, Service, Content Provider, Broadcast Receiver**) y Intents explícitos, implícitos e Intent Filter.

## Resumen

La app permite a una pizzería **registrar pedidos, gestionar clientes y seguir a los repartidores**. Un pedido recorre el ciclo *En preparación → Listo → En camino → Entregado* (o *Cancelado*); al pasar a **En camino** o **Entregado**, un **Service** en segundo plano avisa al cliente con una notificación. Al conectarse a **Wi-Fi**, un **Broadcast Receiver** sincroniza los pedidos y muestra una alerta. Otras aplicaciones pueden leer los pedidos mediante un **Content Provider** protegido con permiso propio, y un pedido se puede **compartir** (intent implícito) o abrir desde un **enlace externo** `pizzeria://pedido/{id}` (Intent Filter).

- **Stack:** Kotlin · Jetpack Compose · Material Theme 3 · MVVM · Gradle multimódulo · Robolectric / Compose UI Test.
- **Verificación:** 133 pruebas automatizadas sin fallos y `lintDebug` sin errores. Véase [Alcance y límites](#alcance-y-límites-de-la-verificación).

## Capturas de pantalla

> Renderizados de la UI real con Robolectric (no de un emulador). Índice completo y salida de los componentes en [`docs/evidencias/`](docs/evidencias/README.md).

| Pantalla principal | Formulario con validación | Listado de pedidos |
|:--:|:--:|:--:|
| ![Pantalla principal](docs/evidencias/01_inicio_telefono.png) | ![Validación en tiempo real](docs/evidencias/03_pedidos_validacion_telefono.png) | ![Listado de pedidos](docs/evidencias/04_pedidos_listado_telefono.png) |

| Clientes | Repartidores | Detalle por enlace externo |
|:--:|:--:|:--:|
| ![Clientes](docs/evidencias/05_clientes_telefono.png) | ![Repartidores](docs/evidencias/06_repartidores_telefono.png) | ![Detalle abierto con pizzeria://pedido/2](docs/evidencias/07_detalle_enlace_externo_telefono.png) |

| Receiver + Service en acción | Tablet (horizontal) | Tema oscuro |
|:--:|:--:|:--:|
| ![Sincronización Wi-Fi y servicio activo](docs/evidencias/11_receiver_y_servicio_en_accion.png) | ![Pedidos en tablet](docs/evidencias/09_pedidos_tablet.png) | ![Tema oscuro](docs/evidencias/10_inicio_tema_oscuro.png) |

**Service, Receiver, Content Provider e Intents "en acción":** [`docs/evidencias/salida_componentes.txt`](docs/evidencias/salida_componentes.txt) es la salida de la ejecución real de esos componentes (notificaciones "Tu pedido #2 está en camino" / "ha llegado", alerta "Wi-Fi conectado", filas devueltas por el Provider, intent de compartir y deep link).

## Cumplimiento de la pauta de evaluación (100 puntos)

| # | Criterio (100%) | Pts | Dónde se cumple |
|---|---|:-:|---|
| 1 | **Componentes Android completos** (Activity, Service, Content Provider, Broadcast Receiver) con requisitos y configuraciones completas | 25 | 5 Activities; Service en primer plano (`dataSync`, notificaciones, funciona en segundo plano); Provider con permiso propio `dangerous`, `UriMatcher`, MIME y solo lectura; Receiver con `IntentFilter` y alerta. Ver [Componentes de Android](#componentes-de-android). |
| 2 | **UI completa, responsiva y estética** con Material 3 en todas las pantallas | 25 | 5 pantallas Compose + Material 3 (tema claro/oscuro, `TopAppBar`, `Card`, `Snackbar`, `LazyColumn`, `LazyVerticalGrid`), validación en tiempo real, dos columnas en tablet. Capturas 01–11. |
| 3 | **Todos los Intents** (explícitos e implícitos) integrando actividades y apps externas | 20 | Explícitos entre Activities; implícito `ACTION_SEND` (texto) y exportación CSV con `FileProvider`; Intent Filter `pizzeria://`. Ver `salida_componentes.txt` §4. |
| 4 | **Pruebas exhaustivas** de funcionamiento, integración y adaptabilidad de la UI | 20 | 133 pruebas: unitarias, de integración entre componentes y de UI en 5 tamaños de pantalla + tema oscuro. Ver [Pruebas](#pruebas). |
| 5 | **Proyecto funcional con código documentado, estructura organizada y evidencias visuales** | 10 | KDoc en el código, módulos `app/ui/datos/utilidades`, este README, `docs/` (SDD) y `docs/evidencias/`. |

## Requisitos

- Android Studio Koala Feature Drop (2024.1.2) o superior o JDK 17+ con el Android SDK (`compileSdk 35`)
- Dispositivo o emulador con Android 8.0 (API 26) o superior
- Gradle: se usa el wrapper (`./gradlew`)

## Ejecución

```bash
./gradlew :app:assembleDebug        # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:installDebug         # instala en el emulador/dispositivo conectado
./gradlew test :app:testDebugUnitTest   # 133 pruebas (JVM, sin emulador)
./gradlew :app:lintDebug
```

Si Gradle no encuentra el SDK, cree `local.properties` con `sdk.dir=/ruta/al/Android/Sdk` (no se versiona).

## Arquitectura

MVVM por capas, en módulos Gradle (continuidad con S2):

```
S3_App_Mobil_I/
├── app/          Activities, Service, Content Provider, Broadcast Receiver, manifest, Application
├── ui/           Pantallas Compose (Material 3), tema, ViewModel, helper de Intents implícitos
├── datos/        Modelo de dominio y repositorio en memoria (Kotlin/JVM puro)
├── utilidades/   Validaciones (Regex y rangos), formato de moneda (Kotlin/JVM puro)
└── docs/         SDD (tecnicas.md, metodologia.md, sdd.md) y evidencias/
```

`PizzeriaApp` (clase `Application`) conserva **una sola instancia** del repositorio. Activities, Service, Provider y Receiver los crea el sistema, así que todos obtienen ese repositorio desde la `Application` y ven los mismos pedidos.

## Componentes de Android

| Requisito | Implementación | Archivo |
|---|---|---|
| **Activity** (varias, intents explícitos) | `MainActivity` → `PedidosActivity`, `ClientesActivity`, `RepartidoresActivity` → `PedidoDetalleActivity` | `app/src/main/java/com/nicolasariel/pizzeria/*Activity.kt` |
| **Service** en segundo plano | `SeguimientoPedidosService`: servicio en primer plano (`dataSync`) que notifica cuando un pedido va **en camino** o **ha llegado** | `servicio/SeguimientoPedidosService.kt` |
| **Content Provider** + permisos | `PedidosProvider` (solo lectura, `UriMatcher`) protegido por el permiso propio `…permission.LEER_PEDIDOS`; además `FileProvider` para compartir el CSV | `proveedor/PedidosProvider.kt`, `AndroidManifest.xml` |
| **Broadcast Receiver** + Intent Filter | `ConectividadReceiver`: al conectarse a **Wi-Fi** sincroniza pedidos y muestra una alerta | `receptor/ConectividadReceiver.kt` |
| **Intent explícito** | Botones de la pantalla principal y de las listas | `BaseActivity.abrir()` |
| **Intent implícito** | Compartir un pedido (`ACTION_SEND`, texto plano) y exportar CSV (`EXTRA_STREAM`) | `ui/…/Compartir.kt` |
| **Intent Filter** | `pizzeria://pedido/{id}` abre el detalle desde un enlace externo o desde una notificación | `PedidoDetalleActivity` en el manifest |

### Decisiones técnicas

- **Service en primer plano:** desde Android 8 un `startService()` en segundo plano falla; un foreground service con su notificación permanente sigue activo con la app en segundo plano. Declara `foregroundServiceType="dataSync"` y los permisos `FOREGROUND_SERVICE_DATA_SYNC` y `POST_NOTIFICATIONS` (Android 13+). Se activa al abrir la app y se puede detener con el interruptor de la pantalla principal.
- **Receiver dinámico:** Android no entrega los cambios de conectividad a receivers declarados solo en el manifest. Se registra en `PizzeriaApp` con su `IntentFilter` (`CONNECTIVITY_ACTION`) y reacciona solo a la **transición** sin Wi-Fi → con Wi-Fi.
- **Content Provider:** `exported="true"` con `readPermission` de nivel `dangerous` (otra app debe pedir el permiso y el usuario concederlo). Es de solo lectura: `insert/update/delete` lanzan `UnsupportedOperationException`.
- **Ciclo del pedido:** `EN_PREPARACION → LISTO → EN_CAMINO → ENTREGADO` (+ `CANCELADO`). Al pasar a `EN_CAMINO` se asigna un repartidor disponible; si no hay, la operación falla con un mensaje claro.

## Cómo probar cada componente (emulador o dispositivo)

```bash
APP=com.nicolasariel.pizzeria
adb shell pm grant $APP android.permission.POST_NOTIFICATIONS      # Android 13+

# Service: en Pedidos pulse "Actualizar" dos veces sobre un pedido (→ Listo → En camino) y baje la
# barra de notificaciones; con la app en segundo plano (botón Inicio) debe seguir avisando.
adb shell dumpsys activity services $APP
adb logcat -s SeguimientoPedidos ConectividadReceiver

# Intent Filter (enlace externo):
adb shell am start -a android.intent.action.VIEW -d "pizzeria://pedido/2" $APP

# Broadcast Receiver (el emulador parte conectado a Wi-Fi: apagar y volver a encender):
adb shell svc wifi disable && sleep 3 && adb shell svc wifi enable
#   → alerta "Wi-Fi conectado: pedidos sincronizados"; la pantalla principal muestra la hora de sincronización

# Content Provider: desde otra app con el permiso LEER_PEDIDOS:
#   content://com.nicolasariel.pizzeria.pedidos/pedidos     (todos)
#   content://com.nicolasariel.pizzeria.pedidos/pedidos/2   (uno)
# Desde `adb shell` la lectura debería rechazarse con SecurityException (el shell no tiene el permiso).
adb shell content query --uri content://com.nicolasariel.pizzeria.pedidos/pedidos
```

## Pruebas

**133 pruebas automatizadas, 0 fallos.** Se ejecutan en la JVM (sin emulador); los componentes de Android se prueban con **Robolectric** y la UI con **Compose UI Test**.

| Módulo | Clase | Pruebas | Qué verifica |
|---|---|---|---|
| utilidades | `ValidacionesTest`, `FormatoTest`, `ConectividadTest` | 13 | Regex/rangos, formato, regla de transición a Wi-Fi |
| datos | `PizzeriaRepositorioTest` | 18 | Ciclo de estados, repartidores, cancelación, eventos, concurrencia |
| datos | `CompartirTest` | 4 | Enlace `pizzeria://`, texto y CSV |
| ui | `PizzeriaViewModelTest` | 8 | Estado, mensajes y errores del ViewModel |
| app | `ComponentesManifestTest` | 11 | Cada componente declarado y configurado (exported, permisos, tipo de servicio, intent filter) |
| app | `SeguimientoPedidosServiceTest` | 8 | Service real: primer plano, notificación "en camino"/"llegó", sin permiso, detención |
| app | `PedidosProviderTest` | 9 | Consultas por `ContentResolver`, MIME, solo lectura, observadores |
| app | `ConectividadReceiverTest` | 7 | Alerta al conectarse a Wi-Fi, sin repetición, filtro, broadcast real |
| app | `NavegacionIntentsTest` | 14 | Intents explícitos, implícitos (texto, CSV) y enlace externo, desde la UI |
| app | `PantallasUiTest` | 14 | Validación en tiempo real, actualizar/cancelar, clientes, repartidores |
| app | `AdaptabilidadUiTest` | 15 | Geometría en 5 tamaños de pantalla (teléfono, horizontal, tablet) y tema oscuro |
| app | `CapturasEvidenciaTest` | 11 | Renderiza las pantallas y genera las capturas |
| app | `EvidenciaComponentesTest` | 1 | Ejecuta Service, Receiver, Provider e Intents y genera `salida_componentes.txt` |

Regenerar capturas y salida de componentes: `./gradlew -Pevidencias :app:testDebugUnitTest --tests '*CapturasEvidenciaTest' --tests '*EvidenciaComponentesTest'`.

### Alcance y límites de la verificación

- **No se probó en un emulador ni en un dispositivo físico** (no hay emulador disponible en el entorno de desarrollo). Lo anterior se verificó con Robolectric: reproduce el comportamiento del framework, pero no es idéntico a un dispositivo.
- Las **capturas** en `docs/evidencias/` son renderizados de la UI real con Robolectric (gráficos nativos), no capturas de un emulador. Las **notificaciones** y el selector de "Compartir" del sistema no aparecen en ellas (no existen fuera de un dispositivo real): su evidencia es el contenido exacto de cada notificación e intent en `docs/evidencias/salida_componentes.txt` y las pruebas. En un emulador/dispositivo se pueden reproducir con los comandos de la sección anterior.
- El rechazo del Content Provider por falta de permiso depende del sistema operativo (en las pruebas la app se lee a sí misma): está verificado que el permiso se declara y se exige en el manifest, no el rechazo en ejecución.
- Los datos están **en memoria**: se reinician al cerrar la app (igual que S2).

## Documentación SDD

`docs/tecnicas.md` (intake de guías, instrucciones y pauta) · `docs/metodologia.md` (marco de trabajo) · `docs/sdd.md` (requerimientos, criterios y trazabilidad).
