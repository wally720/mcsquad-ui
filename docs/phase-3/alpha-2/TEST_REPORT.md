# 0.3.0-alpha.2 · Fase 3 en revisión

**Sin aprobación de producción.** Minecraft 26.4, NeoForge 26.4.0.0-beta, Java 25, Gradle 9.2.1 y MCSquad 3.22.0. Dos clientes en perfiles aislados y servidor dedicado en loopback. X11, Vulkan Mesa llvmpipe LLVM 19.1.7, dos hilos de rasterización por cliente. Sin GPU física ni audio funcional. Los servicios remotos de Mojang no estaban disponibles. Las imágenes son capturas del cliente. Las [grabaciones](recordings) usan captura de escritorio a 12 fps y 1280 × 720, con fotogramas repetidos cuando el juego iba más lento.

Se probaron compilaciones sucesivas de esta alpha. La traza, la máquina concurrente y las series F8/F9 corresponden a la primera pasada. Después se retrasó la consulta de la época de recursos, se añadió artworkRevision, se ajustó el prisma y se corrigió el visor. El servidor mantuvo el código común durante la sesión. El visor tuvo una pasada adicional con el JAR de distribución. No se repitió toda la matriz con cada binario.

## R09 · Menús híbridos

NativeMenuScreen compone fondo, slots y decoración con Art. F8 conserva el menú de supervivencia activo y cambia de estilo al cerrar y volver a abrir. Brisa separa equipo y mochila en dos placas, El relicario usa marco ornamental y tipografía OTF, Núcleo utiliza retícula, geometría angular y monoespaciada. Los tres mantienen las posiciones de interacción del menú, objetos, cantidades y sincronización del juego. El ejemplo de máquina aporta otro MenuType con distribución propia. Los indicadores son demostrativos.

| Brisa | El relicario | Núcleo |
|---|---|---|
| ![](screenshots/inventory1.png) | ![](screenshots/inventory2.png) | ![](screenshots/inventory3.png) |
| ![](screenshots/hud1.png) | ![](screenshots/hud2.png) | ![](screenshots/hud3.png) |

## R10 · HUD

F9 alterna HUD en mundo. Placas retenidas en izquierda, centro y derecha, icono, aro animado independiente y aviso temporal. Al desactivar se liberan las capas. [Sesión F8/F9](recordings/styles.mp4). El HUD de árbol limita la textura a la raíz. El HUD por capas solo repinta el aro en régimen estable. Falta una prueba de horas en hardware físico.

## R11 · Coste observado

[CSV](metrics/client.csv) · [Resumen](metrics/summary.csv) · [Base alpha.1](../metrics/client.csv). Medianas a 1920 × 1080 GUI 3. Son series históricas con distinta carga concurrente, cambios de panel, pausas de captura y tamaños de muestra diferentes. La comparación identifica tráfico de superficies y posibles regresiones. No permite atribuir causalidad ni predecir los FPS de una GPU física.

| Escenario | n antes / ahora | Bytes por intervalo antes / ahora | Intervalo ms antes / ahora |
|---|---:|---:|---:|
| Animación | 19 / 35 | 3 354 588 / 0 | 466,35 / 796,89 |
| HUD | 35 / 41 | 0 / 57 600 | 120,54 / 172,86 |
| Inventario | 178 / 26 | 0 / 10 404 | 141,60 / 199,36 |
| Estático | 52 / 17 | 0 / 0 | 419,54 / 627,29 |
| Visor | 58 / 58 | 0 / 0 | 402,00 / 489,60 |
| Monitor | 9 / 11 | 3 354 588 / 3 354 588 | 394,57 / 393,51 |

La [animación](screenshots/motion.png) reutiliza un atlas de partículas, el botón transformado y una leyenda. En 34/35 intervalos no hubo subida. Un cambio transfirió 8 567 208 bytes. La mediana de rasterización de Art bajó de 1,984 ms a 0 y la de envío de CPU de 0,333 ms a 0. **El intervalo empeoró**. Hay que medir el coste de las 65 composiciones y el backend por separado. En el catálogo, 11/17 intervalos sin subida y seis de 8 294 400 bytes durante navegación y edición. El monitor sigue repintando su panel. Los ceros de HUD e inventario anteriores reflejan la ruta nativa sin superficies Art. No se mide todo el tráfico de Minecraft.

El HUD usa 467,58 KiB nativos de mediana y el inventario 2575,16 KiB. El CSV estima la memoria GPU por píxeles, sin telemetría física. Layers reserva 256 MiB por propietario para tres copias de píxeles por capa. Omite capas excedentes y reintenta al siguiente cuadro. No cubre driver, cachés, picos de redimensionado ni garantiza recuperación de cualquier OutOfMemoryError. Se probó la aritmética de límites, sin forzar agotamiento real. [Diez cierres con cero superficies vivas y recarga F3+T](metrics/lifecycle.txt).

## R12 · Visor

[Prisma antes](screenshots/prism-before.png) y [encuadre corregido](screenshots/prism.png). [Skin original](screenshots/skin.png), [armadura y ambas manos](screenshots/armored.png). El modelo de objeto usa ITEM_MODEL, la armadura usa EQUIPPABLE y texturas propias sobre geometría humanoide. Se emplean entidades separadas del mundo. [Rotación y selección](recordings/validation.mp4) y [zoom](screenshots/zoom.png). El recorte usa scissor restaurado al salir. No se ha certificado compatibilidad con renderizadores de terceros.

La luz empaquetada por sí sola dejó la misma media RGB en el recorte central de 640 × 700 en (600,160) con rotación pausada. El ajuste de exposición de la caja completa redujo la media normalizada de 0,202157 a 0,127374. [Normal](screenshots/fixed.png) · [Atenuada](screenshots/low.png) · [Recorte con zoom máximo solicitado](screenshots/zoom4.png) · [Grabación](recordings/exposure.mp4). La atenuación incluye el fondo. No simula luces direccionales adicionales.

## R13 · Máquina y concurrencia

[Vídeo](recordings/machine.mp4) · [Inicio](screenshots/machine.png) · [Arrastre](screenshots/drag.png) · [Segundo cliente](screenshots/second.png) · [Transferencia](screenshots/transfer.png) · [Reconexión](screenshots/reconnect.png) · [Conteos del servidor](metrics/stock.txt).

1. Con dos jugadores conectados, entregar 24 manzanas y tres bloques de tierra a Test115 y 12 manzanas a Test116. Ejecutar ui_bench como cada jugador según [integración](../../INTEGRATION.md). La salida comienza con ocho manzanas. Ejecutar ui_count tras cada paso.
2. Intentos con tierra en entrada y salida sin cambio de stock. Arrastre de 24 entre tres entradas, ocho en cada una en ambos clientes.
3. Dos intentos concurrentes sobre la salida. Solo Test116 recibió las ocho en el cursor. Al unirlas a sus doce y usar Mayús-clic, el servidor contó 28, 8, 8 y 0. No se infiere que ambos paquetes llegaran en el mismo tick.
4. Cerrar Test116, volver a conectar y abrir la máquina. Se mantuvieron las 44 unidades. El stock dura hasta el cierre del servidor. Es una prueba de inventario, sin recetas ni persistencia en disco. No se ensayaron paquetes adulterados ni redes de alta latencia.

## R14 · Revisión visual

[Slider](screenshots/slider.png) con pomo y carril frente a [ProgressBar](screenshots/progress.png). Sombras ajustadas al tamaño de la tarjeta en [temas](screenshots/themes4.png). [GUI 4 sin aviso](screenshots/gui4.png), [960 × 720](screenshots/studio-960x720.png), [1080p](screenshots/studio-1920x1080.png), [1440p](screenshots/studio-2560x1440.png) y [4K](screenshots/studio-3840x2160.png). Serie de redimensionado con GUI solicitada 3, limitada por Minecraft a 2 en 960 × 720. El catálogo se mantiene dentro de la ventana. En 4K GUI 3 los controles ocupan una fracción pequeña del área. Se recomienda revisar tamaño físico y legibilidad en monitor real. La serie no cubre cada combinación de panel, resolución y escala.

## R15 · Integración

[Consumidor Maven](../../../examples/consumer) con [pantalla, tema, animación y visor](screenshots/consumer.png), [HUD](screenshots/consumer-hud.png) y menú registrado. Compilado por separado y ejecutado con la biblioteca en cliente y servidor. No requiere copiar clases del motor.

## Repetición

Desde la raíz con Java 25 ejecutar

```sh
./gradlew build publish
./gradlew -p examples/consumer clean build -PuiRepo=file://$PWD/maven/
python3 docs/phase-3/alpha-2/verify.py
python3 docs/phase-3/summarize.py docs/phase-3/alpha-2/metrics/client.csv
```

43 pruebas previas y seis nuevas de JUnit aprobadas. verify.py comprueba además la traza concurrente, transferencias y equivalencia Maven. Para repetir en GPU física, fijar mismo equipo, mundo, vista, resolución, escala y límite de FPS para ambas etiquetas. Activar Studio y métricas, estabilizar cada vista, recorrer catálogo, animación, visor, monitor, F8 y F9 y exportar con F10. Repetir sin grabador, separar cambios de vista de cuadros estables y medir p95, memoria de driver y tiempo de GPU. Repetir cierres, recarga, redimensionado y dos horas de HUD antes de considerar producción.
