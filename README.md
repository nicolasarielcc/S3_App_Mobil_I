# S3_App_Mobil_I — Aplicando Android UI

Actividad sumativa individual · Semana 8 · Desarrollo de Aplicaciones Móviles I (PMY2201)

**Autor:** Nicolás Ariel · Duoc UC

App Android de gestión de una **pizzería** (pedidos, clientes y repartidores) construida con **Kotlin, Jetpack Compose y Material Theme 3**. Completa la aplicación de S1/S2 con los cuatro componentes fundamentales de Android (**Activity, Service, Content Provider, Broadcast Receiver**) y Intents explícitos, implícitos e Intent Filter.

## Resumen

La app permite a una pizzería **registrar pedidos, gestionar clientes y seguir a los repartidores**. Un pedido recorre el ciclo *En preparación → Listo → En camino → Entregado* (o *Cancelado*); al pasar a **En camino** o **Entregado**, un **Service** en segundo plano avisa al cliente con una notificación. Al conectarse a **Wi-Fi**, un **Broadcast Receiver** sincroniza los pedidos y muestra una alerta. Otras aplicaciones pueden leer los pedidos mediante un **Content Provider** protegido con permiso propio, y un pedido se puede **compartir** (intent implícito) o abrir desde un **enlace externo** `pizzeria://pedido/{id}` (Intent Filter).

- **Stack:** Kotlin · Jetpack Compose · Material Theme 3 · MVVM · Gradle multimódulo · Robolectric / Compose UI Test.
- **Verificación:** ejecutada en un **emulador Android 15 (API 35)**, con capturas y salidas reales de cada componente, más 121 pruebas automatizadas sin fallos y `lintDebug` sin errores.

## Capturas de pantalla

Capturas tomadas en un **emulador Android 15 (API 35, Pixel 6)** con la app instalada (`adb exec-out screencap`). Índice completo en [`docs/evidencias/`](docs/evidencias/README.md).

### Actividades principales y UI

| Pantalla principal | Formulario | Validación en tiempo real |
|:--:|:--:|:--:|
| ![Pantalla principal con el servicio activo](docs/evidencias/01_inicio_servicio_activo.png) | ![Formulario de pedido](docs/evidencias/03_pedidos_formulario.png) | ![Validación en tiempo real](docs/evidencias/04_pedidos_validacion_tiempo_real.png) |

| Pedido registrado | Listado (LazyColumn) | Repartidores |
|:--:|:--:|:--:|
| ![Pedido registrado](docs/evidencias/05_pedido_registrado.png) | ![Listado de pedidos](docs/evidencias/06_pedidos_listado_en_camino.png) | ![Repartidores](docs/evidencias/10_repartidores.png) |

| Clientes | Tema oscuro | Tablet (horizontal) |
|:--:|:--:|:--:|
| ![Clientes](docs/evidencias/11_clientes.png) | ![Tema oscuro](docs/evidencias/14_tema_oscuro.png) | ![Pedidos en tablet](docs/evidencias/16_tablet_pedidos.png) |

### Service y Broadcast Receiver en acción

| Service: "en camino" | Service: "ha llegado" | Receiver: alerta Wi-Fi |
|:--:|:--:|:--:|
| ![Notificación en camino](docs/evidencias/07_notificacion_servicio_en_camino.png) | ![Notificación llegó](docs/evidencias/08_notificacion_servicio_llego.png) | ![Alerta de Wi-Fi](docs/evidencias/09_alerta_receiver_wifi.png) |

### Intents y Content Provider

| Intent implícito (compartir) | Intent Filter (`pizzeria://pedido/3`) | Permiso de notificaciones |
|:--:|:--:|:--:|
| ![Selector de compartir](docs/evidencias/12_compartir_intent_implicito.png) | ![Detalle abierto desde enlace externo](docs/evidencias/13_enlace_externo_detalle.png) | ![Permiso](docs/evidencias/02_permiso_notificaciones.png) |

- **Content Provider:** [`docs/evidencias/content_provider_adb.txt`](docs/evidencias/content_provider_adb.txt) muestra las consultas reales. El sistema **rechaza** la lectura sin el permiso (`SecurityException`), con acceso devuelve los pedidos y `delete` falla por ser de solo lectura.
- **Receiver e Intent Filter:** [`docs/evidencias/logcat_y_enlace.txt`](docs/evidencias/logcat_y_enlace.txt) contiene el log del receiver al reconectar el Wi-Fi y el resultado de abrir el enlace externo.

## Cumplimiento de la pauta de evaluación (100 puntos)

| # | Criterio (100%) | Pts | Dónde se cumple |
|---|---|:-:|---|
| 1 | **Componentes Android completos** (Activity, Service, Content Provider, Broadcast Receiver) con requisitos y configuraciones completas | 25 | 5 Activities; Service en primer plano (`dataSync`, notificaciones, funciona en segundo plano); Provider con permiso propio `dangerous`, `UriMatcher`, MIME y solo lectura; Receiver con `IntentFilter` y alerta. Ver [Componentes de Android](#componentes-de-android). |
| 2 | **UI completa, responsiva y estética** con Material 3 en todas las pantallas | 25 | 5 pantallas Compose + Material 3 (tema claro/oscuro, `TopAppBar`, `Card`, `Snackbar`, `LazyColumn`, `LazyVerticalGrid`), validación en tiempo real, dos columnas en tablet. Capturas 01–16 (teléfono, tema oscuro y tablet). |
| 3 | **Todos los Intents** (explícitos e implícitos) integrando actividades y apps externas | 20 | Explícitos entre Activities; implícito `ACTION_SEND` (texto) y exportación CSV con `FileProvider`; Intent Filter `pizzeria://`. Capturas 12–13 y `docs/evidencias/logcat_y_enlace.txt`. |
| 4 | **Pruebas exhaustivas** de funcionamiento, integración y adaptabilidad de la UI | 20 | Pruebas manuales en emulador de cada componente (capturas y logs) y 121 pruebas automatizadas: unitarias, de integración entre componentes y de UI en 5 tamaños de pantalla + tema oscuro. Ver [Pruebas](#pruebas). |
| 5 | **Proyecto funcional con código documentado, estructura organizada y evidencias visuales** | 10 | KDoc en el código, módulos `app/ui/datos/utilidades`, este README, `docs/` (SDD) y `docs/evidencias/`. |

## Requisitos

- Android Studio Koala Feature Drop (2024.1.2) o superior o JDK 17+ con el Android SDK (`compileSdk 35`)
- Dispositivo o emulador con Android 8.0 (API 26) o superior
- Gradle: se usa el wrapper (`./gradlew`)

## Ejecución

```bash
./gradlew :app:assembleDebug        # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:installDebug         # instala en el emulador/dispositivo conectado
./gradlew test :app:testDebugUnitTest   # 121 pruebas automatizadas (JVM)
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

### 1. Prueba funcional en emulador (Android 15, API 35)

Se instaló el APK en un AVD Pixel 6 y se recorrió cada requisito. Las capturas y salidas están en `docs/evidencias/`:

| Componente / requisito | Cómo se probó | Resultado | Evidencia |
|---|---|---|---|
| Activities + intents explícitos | Navegación Principal → Pedidos / Clientes / Repartidores / Detalle | Correcto | 01, 03, 10, 11 |
| Formulario y validación | Cantidad `0` y dirección `ab`; luego datos válidos | Errores en tiempo real, botón deshabilitado; con datos válidos registra el pedido #3 | 04, 05 |
| Listado (`LazyColumn`) | Actualizar el estado de un pedido | Cambia el estado y muestra Snackbar | 06 |
| **Service** en segundo plano | Pedido a *En camino* y a *Entregado* | El sistema muestra "Tu pedido #… está en camino" y "ha llegado" | 07, 08 |
| **Broadcast Receiver** | `adb shell svc wifi disable` y luego `enable` | Alerta "Wi-Fi conectado: pedidos sincronizados" y log del receiver | 09, `logcat_y_enlace.txt` |
| **Content Provider** + permiso | `adb shell content query` sin y con permiso; `delete` | Sin permiso: `SecurityException`; con acceso: filas; `delete`: solo lectura | `content_provider_adb.txt` |
| Intent implícito | Botón compartir de un pedido | Selector del sistema con el texto del pedido | 12 |
| Intent Filter | `am start -a VIEW -d pizzeria://pedido/3` | Abre `PedidoDetalleActivity` con el pedido #3 | 13, `logcat_y_enlace.txt` |
| Adaptabilidad | Tema oscuro (`cmd uimode night yes`) y pantalla 2560×1600 a 320 dpi (`wm size`/`wm density`) | Tema oscuro correcto; en tablet formulario y listado en dos columnas | 14, 15, 16 |

### 2. Pruebas automatizadas: 121, 0 fallos

Se ejecutan en la JVM; los componentes de Android con **Robolectric** y la UI con **Compose UI Test**.

| Módulo | Clase | Pruebas | Qué verifica |
|---|---|---|---|
| utilidades | `ValidacionesTest`, `FormatoTest`, `ConectividadTest` | 13 | Regex/rangos, formato, regla de transición a Wi-Fi |
| datos | `PizzeriaRepositorioTest` | 18 | Ciclo de estados, repartidores, cancelación, eventos, concurrencia |
| datos | `CompartirTest` | 4 | Enlace `pizzeria://`, texto y CSV |
| ui | `PizzeriaViewModelTest` | 8 | Estado, mensajes y errores del ViewModel |
| app | `ComponentesManifestTest` | 11 | Cada componente declarado y configurado (exported, permisos, tipo de servicio, intent filter) |
| app | `SeguimientoPedidosServiceTest` | 8 | Service: primer plano, notificación "en camino"/"llegó", sin permiso, detención |
| app | `PedidosProviderTest` | 9 | Consultas por `ContentResolver`, MIME, solo lectura, observadores |
| app | `ConectividadReceiverTest` | 7 | Alerta al conectarse a Wi-Fi, sin repetición, filtro, broadcast |
| app | `NavegacionIntentsTest` | 14 | Intents explícitos, implícitos (texto, CSV) y enlace externo, desde la UI |
| app | `PantallasUiTest` | 14 | Validación en tiempo real, actualizar/cancelar, clientes, repartidores |
| app | `AdaptabilidadUiTest` | 15 | Geometría en 5 tamaños de pantalla (teléfono, horizontal, tablet) y tema oscuro |

### Alcance y límites de la verificación

- La prueba funcional se hizo en un **emulador** (AVD Pixel 6, Android 15), no en un dispositivo físico. El selector de compartir y el teclado se ven en inglés porque el emulador usa ese idioma de sistema; los textos de la app están en español.
- La consulta al Content Provider con acceso se hizo con `adb root` (el emulador es una imagen de desarrollo); el rechazo sin permiso se comprobó con el usuario `shell`, que no tiene el permiso.
- No hay pruebas instrumentadas (`androidTest`): la verificación en emulador fue manual y las pruebas automatizadas corren en la JVM.
- Los datos están **en memoria** y se reinician al cerrar la app (igual que en S2).

## Reproducir la prueba en emulador

```bash
sdkmanager "emulator" "system-images;android-35;google_apis;x86_64"
avdmanager create avd -n pizzeria_api35 -k "system-images;android-35;google_apis;x86_64" -d pixel_6
emulator -avd pizzeria_api35 &          # requiere aceleración KVM en Linux
./gradlew :app:installDebug
adb exec-out screencap -p > captura.png
```

## Documentación SDD

`docs/tecnicas.md` (intake de guías, instrucciones y pauta) · `docs/metodologia.md` (marco de trabajo) · `docs/sdd.md` (requerimientos, criterios y trazabilidad).
