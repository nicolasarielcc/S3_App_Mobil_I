# Evidencias — Aplicando Android UI

Capturas **renderizadas con Robolectric** (UI real de la app, no un emulador). Se regeneran con
`./gradlew -Pevidencias :app:testDebugUnitTest --tests '*CapturasEvidenciaTest'`.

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

## Evidencia del Service y del Broadcast Receiver

Las notificaciones no se pueden capturar con Robolectric. Su comportamiento está verificado por pruebas que leen la notificación publicada:

- Service: `SeguimientoPedidosServiceTest.avisaCuandoElPedidoVaEnCaminoYCuandoLlega` (títulos "Tu pedido #N está en camino" / "ha llegado").
- Receiver: `ConectividadReceiverTest.alConectarseAWifiSincronizaPedidosYMuestraLaAlerta` (título "Wi-Fi conectado: pedidos sincronizados").

**Pendiente para la entrega:** agregar capturas reales de la barra de notificaciones del emulador/dispositivo (pasos en el `README.md`, sección "Cómo probar cada componente").
