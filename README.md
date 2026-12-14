# S3_App_Mobil_I — Aplicando Android UI

Actividad sumativa individual · Semana 8 · Desarrollo de Aplicaciones Móviles I (PMY2201)

App Android de gestión de una **pizzería** (pedidos, clientes y repartidores) construida con **Kotlin, Jetpack Compose y Material Theme 3**. Completa la aplicación de S1/S2 con los cuatro componentes fundamentales de Android (**Activity, Service, Content Provider, Broadcast Receiver**) y Intents explícitos, implícitos e Intent Filter.

## Requisitos

- Android Studio Koala Feature Drop (2024.1.2) o superior o JDK 17+ con el Android SDK (`compileSdk 35`)
- Dispositivo o emulador con Android 8.0 (API 26) o superior
- Gradle: se usa el wrapper (`./gradlew`)

## Ejecución

```bash
./gradlew :app:assembleDebug        # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:installDebug         # instala en el emulador/dispositivo conectado
./gradlew test :app:testDebugUnitTest   # 131 pruebas (JVM, sin emulador)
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

**131 pruebas automatizadas, 0 fallos.** Se ejecutan en la JVM (sin emulador); los componentes de Android se prueban con **Robolectric** y la UI con **Compose UI Test**.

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
| app | `CapturasEvidenciaTest` | 10 | Renderiza las pantallas y genera las capturas |

Regenerar las capturas: `./gradlew -Pevidencias :app:testDebugUnitTest --tests '*CapturasEvidenciaTest'`.

### Alcance y límites de la verificación

- **No se probó en un emulador ni en un dispositivo físico** (no hay emulador disponible en el entorno de desarrollo). Lo anterior se verificó con Robolectric: reproduce el comportamiento del framework, pero no es idéntico a un dispositivo.
- Las **capturas** en `docs/evidencias/` son renderizados de la UI real con Robolectric (gráficos nativos), no capturas de un emulador. Las **notificaciones** y el selector de "Compartir" del sistema no aparecen en ellas; se verifican por sus intents y por el contenido de las notificaciones en las pruebas. Para la entrega conviene añadir capturas reales siguiendo la sección anterior.
- El rechazo del Content Provider por falta de permiso depende del sistema operativo (en las pruebas la app se lee a sí misma): está verificado que el permiso se declara y se exige en el manifest, no el rechazo en ejecución.
- Los datos están **en memoria**: se reinician al cerrar la app (igual que S2).

## Documentación SDD

`docs/tecnicas.md` (intake de guías, instrucciones y pauta) · `docs/metodologia.md` (marco de trabajo) · `docs/sdd.md` (requerimientos, criterios y trazabilidad).
