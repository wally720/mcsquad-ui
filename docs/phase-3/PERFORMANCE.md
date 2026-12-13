# Performance Lab

[CSV exportado dentro del juego](metrics/client.csv) · [Resumen calculado](metrics/summary.csv) · [Script de análisis](summarize.py)

Cliente 26.4, NeoForge 26.4.0.0-beta, MCSquad 3.22.0 y consumidor de ejemplo, 1920 × 1080, GUI 3. Render Vulkan sobre Mesa llvmpipe por CPU. Se recorrieron las pantallas en un mundo multijugador local y se grabaron vídeos durante parte de la sesión. Las muestras incluyen transiciones y eventos. No se controló la carga del servidor ni la del codificador. Las escenas nativas y las pantallas con fondo desenfocado tienen costes distintos.

| Escenario | Muestras | FPS del cliente | Intervalo mediano / p95, ms | Raster, ms | Envío CPU, ms | Bytes de textura |
|---|---:|---:|---:|---:|---:|---:|
| Estático | 52 | 2 | 419,54 / 596,80 | 0 | 0 | 0 |
| Animado | 19 | 2 | 466,35 / 720,37 | 1,984 | 0,333 | 3.354.588 |
| Inventario | 178 | 7 | 141,60 / 192,76 | 0 | 0 | 0 |
| HUD | 35 | 8 | 120,54 / 168,66 | 0 | 0 | 0 |
| Visor | 58 | 2 | 402,00 / 570,52 | 0 | 0 | 0 |
| Monitor | 9 | 2 | 394,57 / 530,40 | 1,138 | 0,227 | 3.354.588 |

Las columnas salvo p95 y recuento son medianas. FPS procede de Minecraft. El intervalo mide tiempo entre muestras del mismo escenario, no presentación ni ejecución de comandos GPU. El monitor muestra medias acumuladas y exporta hasta 10.000 filas. El diagnóstico se dibuja a sí mismo y añade trabajo. Las pausas entre aperturas del mismo escenario pueden contaminar el intervalo. La sonda registra los contadores propios de Surface, así que cero bytes en inventario no significa que el juego no use GPU. La animación actualiza el área de demostración en lugar de los 8.294.400 bytes de la ventana. Es un área mayor que el anillo de alpha.2 y la carga es diferente.

El CSV separa heap ocupado de la JVM, capacidad de píxeles sobre NativeImage y estimación de textura RGBA sin alineación. Las dos últimas cifras coinciden por construcción. Ninguna representa memoria nativa total ni VRAM medida. El escenario animado mantuvo dos superficies y una mediana de 11.375,965 KiB de píxeles nativos frente a 8.100 KiB en estático.

## Repetición en GPU física

1. En Linux X11 con xdotool y Python 3, usa una instalación de QA con el JAR etiquetado y `-Dmcsquad.ui.studio=true`. Comprueba dispositivo y backend en el log, resolución de ventana 1920 × 1080 y GUI 3. Desactiva tutoriales. Inicia una sesión nueva en supervivencia local, sin pantallas abiertas ni HUD de Studio. Espera a que se estabilice la carga.
2. Desde otra terminal ejecuta `STUDIO_CSV=/ruta/absoluta/al/directorio-de-trabajo/studio.csv SECONDS_PER_SCENE=60 bash docs/phase-3/benchmark.sh`. El script necesita una única ventana visible del cliente y toma el foco. Recorre escenarios, exporta con F10 y resume el CSV. Guarda cada corrida por separado, pues F10 sobrescribe el archivo. La exportación requiere un directorio escribible.
3. Repite tres veces sin grabar vídeo. Registra GPU, controlador, VSync, límite de FPS, JDK y carga del mundo. Conserva tiempos por escenario y reporta dispersión. Para duración real de GPU o VRAM utiliza además la herramienta de perfilado del fabricante.

En este entorno se ejecutaron los pasos de navegación con xdotool, F10 y el analizador sobre la captura. La automatización unificada para hardware físico queda preparada, sin una corrida certificada en GPU discreta.
