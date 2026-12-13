# Coste en el entorno de QA

Comparación de 0.3.0-alpha.4 y 1.0.0-beta.1 en Minecraft real a 1920 × 1080 GUI 3 con Vulkan por CPU (llvmpipe). Una ejecución por versión y condición, 32 muestras por estadístico. [Procedimiento](qa/replay.md) · [Datos](metrics/) · [Cálculo](qa/compare.py).

El catálogo estático mantiene una mediana próxima a 379 ms por cuadro y la animación baja de 374,56 a 346,10 ms. Las ventanas centrales de ambas escenas no requieren transferencias en el percentil 95. El HUD activo tras el panel opaco de Studio se confirma por llamadas a draw y seis superficies en mixed. La [coexistencia visible](screenshots/overlays.png) se ensayó aparte.

El p95 del cuadro del HUD sube de 121,40 a 176,74 ms. El p95 del método de dibujo sube de 0,65 a 0,81 ms y la transferencia habitual sigue en 57 600 bytes. Con Studio desactivado también aumenta el p95 del cuadro, de 120,54 a 146,33 ms. Estas muestras cortas no aíslan la causa ni permiten descartar una regresión. Repetir con orden alterno y registrar pausas de GC y carga del host antes de fijar presupuestos de producción.

Disabled mide la instalación normal tras pulsar F7. Idle habilita Studio sin abrir vistas. En ambas faltan llamadas a los dos métodos sondeados. Sin control de Minecraft sin biblioteca no se puede asignar a la biblioteca un coste incremental exacto. Heap es ocupación global, sensible al GC. native_KiB contabiliza píxeles nativos de las superficies. submit mide envío desde CPU. Las sondas y los contadores tienen ventanas independientes. No sumar tiempos anidados ni extrapolar a GPU física.

## Mediana / p95

| Escena | Métrica | alpha.4 | beta.1 |
|---|---|---:|---:|
| disabled | frame_ms | 103.74 / 120.535 | 113.123 / 146.33 |
| disabled | heap_MiB | 254.281 / 255.781 | 299.25 / 301 |
| idle | frame_ms | 107.708 / 116.232 | 105.275 / 117.685 |
| idle | heap_MiB | 301.5 / 303 | 259.402 / 260.902 |
| static | frame_ms | 378.178 / 413.608 | 379.125 / 399.546 |
| static | heap_MiB | 276 / 280.033 | 295.402 / 299.659 |
| static | compose_ms | 0.03734 / 0.06481 | 0.03984 / 0.07208 |
| static | raster_ms | 0 / 0 | 0 / 0 |
| static | copy_ms | 0 / 0 | 0 / 0 |
| static | submit_ms | 0 / 0 | 0 / 0 |
| static | upload_B | 0 / 0 | 0 / 0 |
| static | surfaces | 1 / 1 | 1 / 1 |
| static | native_KiB | 8100 / 8100 | 8100 / 8100 |
| animated | frame_ms | 374.559 / 419.226 | 346.095 / 386.175 |
| animated | heap_MiB | 295 / 298.757 | 314.152 / 318.402 |
| animated | compose_ms | 0.10404 / 0.23355 | 0.09069 / 0.17334 |
| animated | raster_ms | 0 / 0 | 0 / 0 |
| animated | copy_ms | 0 / 0 | 0 / 0 |
| animated | submit_ms | 0 / 0 | 0 / 0 |
| animated | upload_B | 0 / 0 | 0 / 0 |
| animated | surfaces | 4 / 4 | 4 / 4 |
| animated | native_KiB | 8402.41 / 8402.41 | 8402.41 / 8402.41 |
| hud | frame_ms | 102.021 / 121.396 | 114.428 / 176.741 |
| hud | heap_MiB | 319.5 / 321.25 | 339.402 / 341.402 |
| hud | draw_ms | 0.4892 / 0.65189 | 0.53998 / 0.80768 |
| hud | raster_ms | 0.46637 / 0.82152 | 0.48122 / 0.61008 |
| hud | copy_ms | 0.02529 / 0.05424 | 0.0261 / 0.04591 |
| hud | submit_ms | 0.0513 / 0.07883 | 0.02931 / 0.08916 |
| hud | upload_B | 57600 / 57600 | 57600 / 57600 |
| hud | surfaces | 3 / 3 | 3 / 3 |
| hud | native_KiB | 467.578 / 467.578 | 467.578 / 467.578 |
| mixed | frame_ms | 365.47 / 423.366 | 359.796 / 415.249 |
| mixed | heap_MiB | 347.25 / 350.25 | 366.402 / 369.413 |
| mixed | compose_ms | 0.06751 / 0.12395 | 0.06513 / 0.10703 |
| mixed | draw_ms | 0.48247 / 0.94148 | 0.49586 / 3.8457 |
| mixed | raster_ms | 0.36961 / 0.64976 | 0.36682 / 1.21872 |
| mixed | copy_ms | 0.02154 / 0.02686 | 0.02026 / 0.02854 |
| mixed | submit_ms | 0.02111 / 0.03687 | 0.03087 / 0.0705 |
| mixed | upload_B | 57600 / 57600 | 57600 / 57600 |
| mixed | surfaces | 6 / 6 | 6 / 6 |
| mixed | native_KiB | 8794.69 / 8794.69 | 8794.69 / 8794.69 |
