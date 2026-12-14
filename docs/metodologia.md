# Metodología de trabajo — Aplicando Android UI

> Marco de trabajo heredado de las sesiones previas (S1/S2) y aplicado a la actividad sumativa de la Semana 8.
> Ciclo: **documentar → planificar → construir → probar → evidenciar → entregar**.

---

## 1. Metodología usada (heredada de sesiones previas)

Se aplica el flujo **Spec-Driven Development (SDD)** sobre el patrón *Targets → Pasos*:

**Targets**
1. **Entregable principal:** proyecto Android Studio funcional (Activity, Service, Content Provider, Broadcast Receiver, UI Compose + Material 3, Intents), con capturas, comprimido en ZIP/RAR.
2. **Presentación:** guión de presentación y presentación HTML/PPT (opcional; las instrucciones solo piden proyecto + capturas).

**Pasos**
1. **Construcción por etapas** — se parte de S1 (reglas de validación del dominio) y S2 (app Android multimódulo con Compose y ViewModel) como referencias, reutilizando el dominio ya construido (clientes, productos, pedidos).
2. **Iteración contra la pauta** — se evalúa la solución como profesor de ingeniería de software, comparando cada funcionalidad con la columna "Completamente Logrado (100%)" de los 5 criterios.
3. **Aplicación del feedback** — se incorporan fortalezas (se mantienen), aspectos a reforzar (se corrigen) y sugerencias (se documentan como mejora futura). *Ver sección 5.*
4. **Formato de entrega** — proyecto comprimido (RAR/ZIP) y repositorio Git.

---

## 2. Contexto de herramientas y métodos (consolidado de las guías)

| Concepto | Aplicación en la solución |
|---|---|
| MVVM + repositorio (S7) | `PizzeriaViewModel` expone estado; la UI Compose lo observa; `PizzeriaRepositorio` abstrae los datos. Se extiende a los nuevos flujos (pedido, repartidores). |
| SOLID / KISS / DRY (S7) | Una responsabilidad por clase (Service, Provider, Receiver y ViewModel separados); componentes de UI reutilizables (`Tarjeta`, `SelectorDesplegable`). |
| Jetpack Compose + Material 3 (S8) | `PizzeriaTema`, `Scaffold`, `TopAppBar`, `Card`, `Button`, `OutlinedTextField`, `Text`, `Image`, `LazyColumn`. |
| Layouts (S8) | `Column`, `Row`, `Box` (y `ConstraintLayout` si el diseño lo requiere). |
| Activity (S8) | Pantallas separadas (principal, pedidos, repartidores) con navegación por intents explícitos. |
| Service (S8) | Servicio de notificaciones de estado del pedido (foreground service + corrutinas). |
| Content Provider (S8) | Exportación de pedidos a otras apps con `UriMatcher` y permisos propios. |
| Broadcast Receiver (S8) | Alerta/sincronización al conectarse a Wi-Fi (registro dinámico + permiso de estado de red). |
| Intents (S8) | Explícitos (navegación), implícitos (`ACTION_SEND` para compartir pedido) e Intent Filter (`pizzeria://pedido/{id}`). |
| Validaciones (S1/S2) | `Validaciones` (Regex y rangos) en el formulario con retroalimentación en tiempo real. |

Herramientas: Android Studio, Kotlin, Jetpack Compose, Gradle (wrapper), JDK 17+/21, emulador Android, `adb`, JUnit.

---

## 3. Ejemplos de referencia (carpetas/proyectos de la sesión)

- **S1** (`S1/S1_App_Mobil_I`): dominio y validaciones en Kotlin/JVM; modelo de documentación `docs/{tecnicas,metodologia,sdd}.md`.
- **S2** (`S2/S2_App_Mobil_I`): app Android multimódulo (`app`, `ui`, `datos`, `utilidades`) — **base directa** de esta entrega.
- **Ejemplo del profesor** (`euc-duoc/duoc-movil1-PMY2201` → `ejemplo-login-simple`, commit "Intents (+Activity), Content Providers y Services (semana 8)"): patrón de referencia para la evaluación. Muestra: intent **explícito** con `putExtra`/`getIntExtra` (`ResumenSesionActivity`), intent **implícito** con `ACTION_SEND` + `Intent.createChooser`, **Content Provider** vía `FileProvider` (`grantUriPermissions`, `FLAG_GRANT_READ_URI_PERMISSION`, rutas en `res/xml`), y **Service en primer plano** (`startForegroundService`, `ServiceCompat.startForeground` con `FOREGROUND_SERVICE_TYPE_DATA_SYNC`, canal de notificación, `START_NOT_STICKY`, corrutinas con `SupervisorJob`) con README que documenta cómo probar cada pieza (incluido `adb shell pm grant … POST_NOTIFICATIONS` y Logcat). **No cubre Broadcast Receiver ni un Content Provider propio con `query`**: esas dos piezas se toman de la guía S8.
- **Trabajo de un compañero** (`CristianJTM/Exp1_S3_…`): corresponde a la actividad de Kotlin de consola (equivalente a nuestro S1), no a esta actividad Android. Se usó solo para contrastar el **dominio** (jerarquía `Usuario` → `Cliente`/`Repartidor`, estados `EN_PREPARACION → LISTO → EN_CAMINO`, asignación de repartidor por zona/distancia). No se copia código: se diseña el dominio propio de S2 y se cita como referencia comparada.
- **S3 / Exp. 3 – Sem. 7** (`PMY2201_Exp3_S7_Guia_aprendizaje_…patrones_arquitectonicos…`): MVC/MVP/MVVM, SOLID, KISS; ejercicio de inventario.
- **S3 / Exp. 3 – Sem. 8** (`PMY2201_Exp3_S8_GA_Aplicando_Android_UI…`): Compose, Intents, Activity, Service, Content Provider, Broadcast Receiver; caso de red social como referencia de implementación.

---

## 4. Flujo de trabajo recomendado (apunta a los RF del sdd.md)

1. **Preparación** — copiar la base S2 a `S3/S3_App_Mobil_I`, verificar que compila (`./gradlew :app:assembleDebug`) y crear `PizzeriaApp` con repositorio único (D2).
2. **RF2** — UI primero (permite probar el resto): pantalla principal (logo, resumen, botones), formulario de pedido con validación en tiempo real, listado con `LazyColumn` y acciones actualizar/cancelar → `ui/`.
3. **RF1 (Activity) + RF3 (explícitos)** — separar en Activities y conectar con intents explícitos → `app/…/*Activity.kt`, manifest.
4. **RF1 (Service)** — servicio de notificaciones con canal, permiso y foreground service → `app/…/servicio/`.
5. **RF1 (Content Provider)** — proveedor de pedidos con permisos → `app/…/proveedor/`.
6. **RF1 (Receiver)** — receiver de Wi-Fi con registro dinámico → `app/…/receptor/`.
7. **RF3 (implícito + filter)** — compartir pedido y abrir desde enlace externo.
8. **RF4** — pruebas unitarias e integración; verificación en emulador teléfono/tablet; captura de evidencias.
9. **RF5** — `README.md`, KDoc, `docs/evidencias/`, ZIP `S3_App_Mobil_I.zip` y repositorio.

**Regla de iteración (Paso 2):** al terminar cada RF, revisar la columna 100% de su criterio; si hay brecha, corregir antes de pasar al siguiente.

---

## 5. Registro de correcciones del profesor (Paso 3)

El estudiante **no cuenta con feedback del profesor** para S1 ni S2 (no hay comentarios que incorporar), por lo que este paso no genera cambios. Como criterio de calidad equivalente se aplicó la pauta de S3 (columna 100%) a cada RF (ver trazabilidad en `sdd.md`, sección 5).

| Sesión | Feedback recibido | Aplicación |
|---|---|---|
| S1 | Ninguno | — |
| S2 | Ninguno | — |

Mejoras detectadas por revisión propia al construir S3 (no provienen del profesor):

| Hallazgo | Aplicación |
|---|---|
| En S2 una operación nueva del ViewModel cancelaba la anterior, pudiendo perder un registro en curso. | `PizzeriaViewModel.lanzar()` ya no cancela operaciones; el indicador se apaga al terminar la última. |
| En S2 la validación de formularios solo se mostraba tras pulsar el botón. | Validación en tiempo real y botón deshabilitado hasta que los datos son válidos (RF2). |

---

## 6. Formato de entrega (Paso 4)

- Un solo archivo **RAR/ZIP** con todo el contenido (instrucciones, Paso 5): `S3_App_Mobil_I.zip` (nombre propuesto; las instrucciones no fijan nomenclatura).
- Contenido: proyecto Gradle completo (sin `build/`, `.gradle/`, `local.properties`), `README.md`, `docs/` (`tecnicas.md`, `metodologia.md`, `sdd.md`) y `docs/evidencias/` con las capturas.
- Repositorio Git (privado): `https://github.com/nicolasarielcc/S3_App_Mobil_I` (rama `main`). Si el profesor debe acceder, hay que invitarlo como colaborador o hacer el repositorio público.
- Portada/autoría: `{nombre/apellido}` _(pendiente: confirmar)_.
