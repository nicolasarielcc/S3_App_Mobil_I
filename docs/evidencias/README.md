# Evidencias — Aplicando Android UI

Capturas tomadas en un **emulador Android 15 (API 35, AVD Pixel 6)** con la app instalada, mediante `adb exec-out screencap`. Los registros de texto son la salida real de `adb`/`logcat` de esa misma sesión.

| Archivo | Muestra | Requisito |
|---|---|---|
| `01_inicio_servicio_activo.png` | Pantalla principal: logotipo (`Image`), resumen (`Text`), 3 `Button`, interruptor con el Service activo y "Última sincronización Wi-Fi" | UI · Service |
| `02_permiso_notificaciones.png` | Diálogo del sistema del permiso `POST_NOTIFICATIONS` (Android 13+) | Service |
| `03_pedidos_formulario.png` | Formulario de pedido (`OutlinedTextField`, selectores, botón confirmar) | UI |
| `04_pedidos_validacion_tiempo_real.png` | Validación en tiempo real: cantidad `0` y dirección `ab`, botón deshabilitado | UI |
| `05_pedido_registrado.png` | Pedido #3 registrado desde el formulario (Snackbar y listado actualizado) | UI |
| `06_pedidos_listado_en_camino.png` | `LazyColumn`: cliente, estado y botones Actualizar / Cancelar / Detalle | UI |
| `07_notificacion_servicio_en_camino.png` | Bandeja de notificaciones: "Tu pedido #2 está en camino" (Service) | Service |
| `08_notificacion_servicio_llego.png` | Bandeja de notificaciones: "Tu pedido #2 ha llegado" (Service) | Service |
| `09_alerta_receiver_wifi.png` | Alerta "Wi-Fi conectado: pedidos sincronizados" del Broadcast Receiver | Receiver |
| `10_repartidores.png` | Seguimiento de repartidores: en ruta / disponibles y pedidos en camino | Activity |
| `11_clientes.png` | Registro y listado de clientes | Activity · UI |
| `12_compartir_intent_implicito.png` | Selector de compartir del sistema con el texto del pedido (`ACTION_SEND`) | Intent implícito |
| `13_enlace_externo_detalle.png` | Detalle abierto desde `pizzeria://pedido/3` | Intent Filter |
| `14_tema_oscuro.png` | Tema oscuro Material 3 | UI |
| `15_tablet_inicio.png` | Pantalla principal con pantalla de tablet (2560×1600, 320 dpi): botones en fila | Adaptabilidad |
| `16_tablet_pedidos.png` | Pedidos en tablet: formulario y listado en dos columnas | Adaptabilidad |
| `content_provider_adb.txt` | Consultas al Content Provider: `SecurityException` sin permiso, filas con acceso, `delete` rechazado | Content Provider |
| `logcat_y_enlace.txt` | Log del Receiver tras apagar y encender el Wi-Fi, y resultado de lanzar el enlace externo | Receiver · Intent Filter |

## Cómo se obtuvieron

```bash
adb shell pm grant com.nicolasariel.pizzeria android.permission.POST_NOTIFICATIONS   # (o aceptar el diálogo)
adb shell svc wifi disable; sleep 4; adb shell svc wifi enable                       # Receiver
adb shell am start -W -a android.intent.action.VIEW -c android.intent.category.BROWSABLE -d "pizzeria://pedido/3"
adb shell cmd statusbar expand-notifications                                         # bandeja de notificaciones
adb shell cmd uimode night yes                                                       # tema oscuro
adb shell wm size 2560x1600; adb shell wm density 320                                # tablet (luego `wm size reset`)
adb exec-out screencap -p > captura.png
```

Notas: el idioma del sistema del emulador es inglés (selector de compartir, teclado y bandeja de notificaciones); los textos de la app están en español. La consulta al Provider con acceso se hizo con `adb root`, porque el usuario `shell` no tiene el permiso `LEER_PEDIDOS`.
