# Evidencias — Aplicando Android UI

Capturas **renderizadas con Robolectric** (UI real de la app, no un emulador). Se regeneran con
`./gradlew -Pevidencias :app:testDebugUnitTest --tests '*CapturasEvidenciaTest' --tests '*EvidenciaComponentesTest'`.

| Archivo | Muestra | Requisito |
|---|---|---|
| `01_inicio_telefono.png` | Pantalla principal: logotipo (`Image`), resumen (`Text`), botones a Pedidos/Clientes/Repartidores, interruptor del Service (activo) | RF2 · RF1 Service |
| `02_pedidos_formulario_telefono.png` | Formulario de pedido (`OutlinedTextField`, selectores) y listado | RF2 |
| `03_pedidos_validacion_telefono.png` | Validación en tiempo real: cantidad fuera de rango y dirección inválida, botón deshabilitado | RF2 |
| `04_pedidos_listado_telefono.png` | `LazyColumn` de pedidos: cliente, estado, **Actualizar / Cancelar** (pedido en camino) | RF2 |
| `05_clientes_telefono.png` | Registro y listado de clientes | RF2 |
| `06_repartidores_telefono.png` | Seguimiento de repartidores: disponible / en ruta y entregas en camino | RF1 Activity |
| `07_detalle_enlace_externo_telefono.png` | Detalle abierto desde `pizzeria://pedido/2` (Intent Filter) | RF3 |
| `08_inicio_tablet.png` | Misma pantalla en tablet horizontal (botones en fila) | RF4 adaptabilidad |
| `09_pedidos_tablet.png` | Pedidos en dos columnas (formulario + listado) | RF4 adaptabilidad |
| `10_inicio_tema_oscuro.png` | Tema oscuro Material 3 | RF2 |
| `11_receiver_y_servicio_en_accion.png` | Tras el evento de conexión a Wi-Fi: "Última sincronización Wi-Fi" registrada por el Receiver y el interruptor del Service activo | RF1 Receiver · Service |
| `salida_componentes.txt` | Salida de la ejecución real de Receiver, Service, Content Provider e Intents (texto de notificaciones, filas del Provider, intent de compartir, deep link) | RF1 · RF3 |

## Evidencia del Service y del Broadcast Receiver

Las notificaciones del sistema no se pueden fotografiar con Robolectric, por lo que la evidencia es doble:

- **Visual:** `11_receiver_y_servicio_en_accion.png` (efecto visible en la app).
- **Textual:** `salida_componentes.txt`, generada por `EvidenciaComponentesTest` ejecutando los componentes reales: notificación permanente del Service, avisos "Tu pedido #2 está en camino" y "ha llegado", y la alerta "Wi-Fi conectado: pedidos sincronizados".

Además, `SeguimientoPedidosServiceTest` y `ConectividadReceiverTest` verifican esos mismos textos con aserciones.

> Las capturas de la bandeja de notificaciones de un emulador/dispositivo real no están incluidas porque el entorno de desarrollo no dispone de emulador; los pasos para obtenerlas están en el `README.md` principal.
