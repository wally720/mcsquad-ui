# Protocolo de réplica

## Matriz

Tres escenarios relacionados con los hallazgos. Cada ronda ejecuta primero el bloque sin Studio y luego el bloque activo, omitiendo el control en este último. Cada perfil arranca en una JVM nueva, secuencialmente. La unidad de repetición es el arranque. En el bloque activo se miden primero HUD y luego HUD con animación, dentro de la misma JVM. Esto fija la secuencia de calentamiento para las tres versiones. No se deben tratar los 1 000 cuadros de un perfil como 1 000 arranques independientes.

| Perfil | Cliente |
|---|---|
| control | Minecraft y NeoForge con MCSquad, sin MCSquad UI |
| alpha | Lo anterior con 0.3.0-alpha.4 |
| beta | Lo anterior con 1.0.0-beta.1 |
| fix | Lo anterior con 1.0.0-beta.2 |

| Ronda | Orden |
|---|---|
| 1 | control, alpha, beta, fix |
| 2 | fix, beta, alpha, control |
| 3 | beta, control, fix, alpha |
| 4 | alpha, fix, control, beta |
| 5 | control, fix, alpha, beta |

El control mide el mundo sin biblioteca. No existe un HUD de Studio ni una composición de Studio sin la biblioteca. Para esos dos escenarios el comparador funcional es alpha.4. MCSquad 3.22.0 permanece en todos los perfiles. No cargar el consumidor. Servidor de laboratorio en loopback sin MCSquad UI, mundo plano, semilla 3322, distancia de visión 2, dificultad pacífica.

## Preparación y captura

1. Minecraft 26.4, NeoForge 26.4.0.0-beta, Java 25, Linux, Xvfb 3840 × 2160. Vulkan Mesa llvmpipe por CPU con LP_NUM_THREADS=2. Cliente con -Xmx1350M y -XX:ActiveProcessorCount=3. Ventana 1920 × 1080, GUI 3, distancia de render 2, simulación 5, VSync desactivado. Restaurar el mismo options.txt antes de cada arranque. Usar maxFps 260 en lugar del 10 registrado en el perfil de la comparación anterior. El límite anterior afecta la distribución alrededor de 100 ms. Comparar versiones dentro de esta campaña.
2. Desde qa ejecutar `bash agent.sh /tmp/ui-probe`. Añadir a la JVM cliente `-javaagent:/tmp/ui-probe/probe.jar=/tmp/ui-probe/sampler.jar -Xlog:gc:file=/tmp/ui-gc:uptimemillis`. La sonda se carga fuera del mod. Ningún JAR distribuido contiene el agente. Añadir solo en el bloque activo `-Dmcsquad.ui.studio=true`. Mantener desactivada la salida adicional mcsquad.ui.metrics.
3. Tras cargar las secciones de mundo, teletransportar a 0 -60 0 con yaw y pitch cero. Fijar mediodía y clima despejado y congelar la simulación. Esperar 7 s. Sin Studio, pulsar F7 y esperar otros 3 s. Con Studio, pulsar F9 y esperar 5 s. En cada caso descartar después 45 filas ROW y conservar las 200 siguientes sin recortar extremos. Solo en el bloque activo, tras medir el HUD, pulsar F7, esperar 4 s, elegir Animación en (165,510), apartar el puntero y esperar 2 s. Volver a descartar 45 filas y conservar 200. Las capturas quedan fuera de la medición. Las pruebas de tooltips se hacen después de completar las ventanas.
4. Guardar el contenido de cada ROW sin prefijo bajo raw con cabecera como en los CSV. Conservar las líneas de pausa GC del proceso hasta el final de los escenarios. Ejecutar `python3 qa/analyze.py` desde esta carpeta. Verifica el número de muestras, la actividad esperada y la monotonía del reloj. No se descartan cuadros lentos ni cuadros con GC. El p95 es el elemento 190 de 200 ordenados. pairs.csv contiene la diferencia porcentual de p95 en la misma ronda respecto al denominador indicado. Los cuadros de un mismo arranque pueden estar correlacionados.

## Instrumentación

- [Probe](qa/Probe.java) añade llamadas al bytecode cargado en la JVM. [Sampler](qa/Sampler.java) agrupa las observaciones del hilo de render entre entradas sucesivas a Window.updateFullscreenIfChanged. frame_ns es ese intervalo de pared, no el tiempo de presentación física. La primera marca del proceso siempre queda fuera de muestra.
- uptime_ms usa el reloj de la JVM. load1 es la carga media del sistema a un minuto expuesta por Java, no el porcentaje de CPU del proceso. render_alloc_B es la diferencia de bytes asignados por el hilo según ThreadMXBean. Incluye Minecraft y sonda. draw_cpu_ns y draw_alloc_B acotan el trabajo del hilo dentro de Hud.draw. draw_ns y compose_ns miden pared para Hud.draw y StudioScreen.compose. Un cero en ausencia de llamada significa inactividad de ese método.
- En la salida de Hud.draw se leen contadores acumulativos de UI. raster_ns, copy_ns, submit_ns y upload_B son deltas entre esas lecturas. Incluyen otras superficies en el intervalo combinado y pueden incluir composición del cuadro anterior. No miden tráfico de Minecraft ni finalización en GPU. Sin HUD no se leen estos contadores. Sus ceros en disabled indican ausencia de medición de superficies, no una medición global de cero bytes.
- El solapamiento con pausas GC se estima por el tiempo final y la duración de cada pausa G1 registrada, con resolución de milisegundos en el reloj de la JVM. No demuestra que la pausa ocurriera dentro de Hud.draw. Los tiempos de CPU y pared tienen límites de instrumentación ligeramente distintos. Su diferencia puede incluir espera, planificación, pausas y coste de medición.

## Sensibilidad y picos

[windows.csv](windows.csv) recorre las 169 ventanas solapadas de 32 cuadros de cada serie para mostrar cómo varía el indicador anterior. El p95 sobre 32 depende del segundo valor más alto. Son ventanas descriptivas, sin valor de repeticiones adicionales. [tails.csv](tails.csv) distingue los 10 cuadros más lentos de cada serie y, por separado, llamadas de Hud.draw de al menos 2 ms. Se eligió ese umbral exploratorio al observar los primeros picos. Las categorías de tiempo de CPU, rasterización y envío se pueden superponer. [peaks.csv](peaks.csv) contiene las diez llamadas más lentas por serie. Los tiempos crudos están en nanosegundos salvo indicación distinta.

## Evidencia visual

Tras la medición, cerrar Studio y desactivar el HUD. En un perfil de supervivencia de prueba preparar botas de diamante en la segunda casilla rápida con Protección IV, Caída de pluma III y lore de diez líneas. Abrir F8 y colocar el ratón en (798,744). Capturar la ayuda y desplazar la rueda hacia abajo 14 pasos para mostrar atributos. Redimensionar a 960 × 720, mantener GUI 3 y pasar a (318,562). Restaurar la ventana y retirar las botas antes de la siguiente sesión. Las capturas compactas de beta.1 se repitieron en la segunda ronda porque el puntero de la primera quedó fuera del slot.
