# Coste por fotograma en Minecraft 26.4

Dos ejecuciones del cliente instalado, una por versión. Mismo perfil de QA con MCSquad 3.22.0, Java 25, NeoForge 26.4.0.0-beta, Xvfb 3840 × 2160, ventana SDL X11 de 1920 × 1080, GUI 3, Vulkan Mesa 25.0.7 llvmpipe, dos hilos de render por software y cuota de dos CPU. El puntero queda fuera de los controles. Brisa mantiene las partículas, el halo y el emblema animado. Se omiten los 20 primeros intervalos y se comparan los siguientes 80, sin capturas ni grabación durante ese tramo.

| Medida | alpha.1 mediana | alpha.2 mediana | alpha.1 p95 | alpha.2 p95 |
|---|---:|---:|---:|---:|
| Intervalo entre extracciones, ms | 339,978 | 312,001 | 366,036 | 345,142 |
| Pintor y rasterización, ms | 44,346 | 1,434 | 54,611 | 2,321 |
| Conversión y copia, ms | 1,587 | 0,059 | 1,858 | 0,158 |
| Envío de textura por CPU, ms | 0,456 | 0,052 | 0,631 | 0,109 |
| Bytes de imagen enviados | 8.294.400 | 176.400 | 8.294.400 | 176.400 |
| Bytes asignados en el hilo | 199.552 | 115.116 | 203.088 | 122.352 |
| Heap ocupado global, bytes | 327.855.688 | 425.080.584 | 335.267.008 | 429.410.656 |
| Superficies vivas | 1 | 5 | 1 | 5 |
| Invalidaciones de superficie / rasterizaciones | 1 / 1 | 1 / 1 | 1 / 1 | 1 / 1 |

La mediana de rasterización bajó un 96,8 % y el volumen de imagen un 97,9 %. El intervalo de fotograma bajó un 8,2 %. El cliente completo sigue limitado por el render por software. El anillo ocupa 70 × 70 unidades, o 210 × 210 píxeles RGBA. Las partículas se componen con blits nativos de un atlas con dos radios y 32 niveles de opacidad. El barrido futurista usa fill. Mantener Java2D para trazados, máscaras, curvas, fuentes y sombras conserva el antialiasing y permite reutilizar esos resultados. Los blits adicionales tienen coste de composición. No hay una medición aislada de dos motores que dibujen toda la misma escena.

**Contrapartida de memoria.** En este tramo el heap global fue mayor en alpha.2. Incluye el juego, buffers temporales y basura pendiente. Las capas aumentan la reserva persistente. La primera transferencia de alpha.2 suma 12.312.216 bytes frente a 8.294.400 en alpha.1. Como estimación, conservar una copia Java, otra nativa y una textura de esos tamaños supone 35,2 frente a 23,7 MiB de datos sin contar alineación, driver, atlas externos ni imágenes auxiliares. Consulta la [serie tras GC](memory.csv) para ciclos de vida.

## Cómo interpretar las trazas

- [alpha.1](a1.csv) y [alpha.2](a2.csv) incluyen arranque, tramo comparable y, donde procede, interacciones posteriores. [GUI 4 y estrés](gui4.csv) corresponde a otra ejecución. Los tiempos están en nanosegundos. Cada fila informa del trabajo desde la entrada de la extracción anterior. Se usa el percentil por rango superior, posición 76 de 80.
- Para repetir la línea base, en una copia de la etiqueta v0.2.0-alpha.1 aplica [baseline.patch](baseline.patch) y copia [Metrics.java](../../../src/main/java/com/mcsquad/ui/client/Metrics.java) al mismo paquete. El parche añade cronómetros y contadores. Arranca cada JAR por separado con `-Dmcsquad.ui.demo=true -Dmcsquad.ui.metrics=true`. Recoge las líneas UI_SAMPLE retirando el prefijo y usando el encabezado de los CSV. Ejecuta `python3 verify.py` aquí para recalcular y comprobar las series publicadas.
- Se miden el callback de pintura, el empaquetado y la llamada a writeToGpuTexture. El envío incluye crear el encoder. Las asignaciones corresponden al hilo de render mediante ThreadMXBean, incluidos Minecraft y la sonda. Se contabiliza el contenido RGBA, sin sobrecostes del bus. No hay GPU física, medición de finalización asíncrona, VRAM real ni tiempos de presentación en el monitor. La comparación es descriptiva y el host compartido introduce variabilidad.
- En el modal estable, las muestras 148–196 de alpha.2 registran cero rasterizaciones, invalidaciones y bytes. Al abrirlo, la muestra 147 incluye la composición y el desenfoque. En F3+T se regeneran cinco superficies en la 225, y solo el emblema en la 226. El trabajo estático sigue incluyendo detección de cambios y composición de texturas.
