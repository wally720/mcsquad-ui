# Rendimiento de la fase 3

## Método

Se usaron los JAR de distribución alpha.1, alpha.2 y alpha.3 en el mismo perfil reiniciado de Minecraft 26.4, NeoForge 26.4.0.0-beta, MCSquad 3.22.0 y Java 25. Se restauraron las mismas opciones de cliente antes de cada inicio. X11 de 3840 × 2160, ventana de 1920 × 1080, GUI 3, Vulkan llvmpipe LLVM 19.1.7, LP_NUM_THREADS=2, ActiveProcessorCount=3, Xmx1350M y distancia de render de dos chunks. Sin GPU física. Los seis ensayos se hicieron con el cliente de resistencia del HUD y su servidor en segundo plano, en el mismo entorno de dos CPU. La carga del sistema, el GC y el calentamiento de cachés pueden variar.

Servidor dedicado de comparación en loopback, mundo plano con semilla 3322, dificultad pacífica y distancia de visión 2. Mismo servidor en todas las rondas con la biblioteca alpha.3 y MCSquad. Sin consumidor. Posición de jugador 0 -60 0, orientación 0 0, mediodía, clima despejado y simulación congelada. Orden de los clientes 3, 1, 2, 2, 1, 3 para equilibrar el orden temporal. La escala, opciones, posición, escenario y procedimiento se mantuvieron fijos. Las tres versiones conservan sus propias diferencias de dibujo.

1. Compilar [Probe.java](qa/Probe.java) con Java 25 en un directorio vacío, empaquetar las clases en un JAR con Premain-Class Probe. Añadir el mismo -javaagent a cada cliente, con -Dmcsquad.ui.studio=true y -Dmcsquad.ui.metrics=true. La sonda instrumentaliza en memoria la entrada y salida de los métodos medidos. El archivo JAR de la biblioteca permanece intacto. Los tiempos son de reloj en el hilo, incluidos posibles bloqueos. La escritura de la sonda y la instrumentación tienen coste.
2. Tras cargar el mundo y fijar la vista, esperar 12 s, abrir F7, esperar 6 s, seleccionar Animación y retirar el cursor. Esperar al menos 110 llamadas a compose incluyendo el catálogo. Usar F10 para guardar studio.csv, conservar las líneas QA_ de la salida y capturar la imagen después de medir. Reiniciar el cliente en cada ronda.
3. Ejecutar `python3 docs/phase-3/alpha-3/qa/stats.py`. En cada CSV se toman los intervalos animados 21–70. Para las sondas se toman 50 llamadas estables antes de las cinco últimas, una muestra independiente sin correlación por índice. Se agrupan 100 valores por versión. Percentil 95 por rango superior. [Datos originales](metrics) y [resumen por ronda y versión](metrics/summary.csv). En el CSV de resumen los sufijos _ns conservan el nombre de la columna de entrada, pero las duraciones se convierten a ms, el heap a MiB y los píxeles nativos a KiB.

## Mediana / p95

| Medición | alpha.1 | alpha.2 | alpha.3 |
|---|---:|---:|---:|
| Intervalo de fotograma, ms | 734,89 / 865,89 | 722,30 / 857,03 | 714,03 / 834,53 |
| Composición Studio, ms | 3,2105 / 13,6556 | 0,1925 / 0,7512 | 0,1019 / 0,6172 |
| Preparación de partículas, ms | integrada en Art | 0,1036 / 0,2966 | 0,0223 / 0,0513 |
| Generación de vértices del lote, ms | — | — | 0,0186 / 0,0338 |
| Rasterización Art, ms | 1,7718 / 13,1491 | 0 / 0 | 0 / 0 |
| Copia y comparación, ms | 1,1063 / 4,1363 | 0 / 0 | 0 / 0 |
| Envío de textura, ms | 0,2369 / 0,3607 | 0 / 0 | 0 / 0 |
| Bytes enviados por Art | 3 354 588 / 3 354 588 | 0 / 0 | 0 / 0 |
| Heap JVM, MiB | 291 / 298,5 | 285,16 / 292,19 | 283,88 / 290,51 |
| Píxeles nativos, KiB | 11 375,96 / 11 375,96 | 8 402,41 / 8 402,41 | 8 402,41 / 8 402,41 |

La composición incluye trabajo de Art y la preparación de elementos. Los tiempos se superponen. La generación de vértices del lote sucede durante otra etapa. El envío mide registro de comandos. No hay temporización física de GPU ni medida de VRAM. Los ceros indican ausencia de trabajo de esas superficies en los intervalos seleccionados.

## Interpretación

El intervalo mediano de alpha.3 fue un 2,84 % menor que en alpha.1 y el p95 un 3,62 % menor. La dispersión entre rondas aconseja cautela. Las medianas de las dos rondas fueron 762,29 y 713,39 ms en alpha.1, 706,94 y 750,33 en alpha.2, 728,59 y 700,06 en alpha.3. El resultado anterior de 796,89 frente a 466,35 ms procedía de series con distinta carga y tamaños de muestra. Aquí tampoco alpha.2 reproduce esa diferencia. No se puede identificar una causa única para aquel intervalo ni extrapolar una ganancia universal.

Alpha.2 enviaba 65 elementos de GUI, cada uno con su propia transformación y cálculo de límites. Alpha.3 entrega un único estado a NeoForge con posición, recorte y textura compartidos. Conserva las 65 partículas, 260 vértices y 32 niveles del atlas. Se redujo aproximadamente un 78 % la mediana del método de preparación. Parte del trabajo pasó a la construcción de vértices. El número de elementos de GUI no equivale a llamadas físicas de GPU. Un coste de décimas de milisegundo no explica por sí solo una diferencia de cientos de milisegundos.

## Invalidaciones excepcionales

En la [traza sin sonda](metrics/visual.txt), la carga inicial del catálogo ocupa 8 294 400 bytes. Los cambios de puntero de las muestras 6 y 9 transfieren 1 474 560 bytes cada uno, tres franjas de 64 filas a 1920 píxeles de ancho. Reducción del 82,22 % frente a reenviar la superficie. Se mantiene el repintado Java2D del pintor invalidado. Comparar píxeles cuesta CPU y un cambio disperso puede afectar a todas las franjas. La primera carga, recarga y redimensionado aún pueden transferir toda la textura. No se elimina contenido para reducir el coste.
