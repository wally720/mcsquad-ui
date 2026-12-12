# Fase 2 · Pruebas de 0.2.0-alpha.1

> Corrección de evidencia. Las imágenes moderna-gui4.png y tooltip.png se sustituyeron con capturas verificadas de [alpha.2](alpha-2/TEST_REPORT.md). Los archivos de alpha.1 se conservan en su etiqueta histórica.

**28 pruebas JUnit aprobadas**, 0 fallos y 0 omitidas. El JAR de cliente y el resultado de la última compilación limpia tienen el mismo SHA-256. Se verificó convivencia con MCSquad 3.22.0. La validación artística se limita a las vistas de esta entrega.

[Resultados JUnit](junit.xml) · [Extractos de ejecución](execution.txt) · [Capacidades](CAPABILITIES.md) · [Rendimiento](PERFORMANCE.md) · [Límites](LIMITATIONS.md)

## Entorno y reproducción

- 12 de diciembre de 2026. Linux x86-64, Java 25, Gradle 9.2.1, Minecraft 26.4, NeoForge 26.4.0.0-beta. Compilación con `gradle --offline --max-workers=2 clean build` sobre la distribución local y cachés precargadas. Para un entorno nuevo usar `./gradlew clean build`.
- [JAR](../../artifacts/mcsquad-ui-0.2.0-alpha.1.jar) con SHA-256 `d6cbd310028f71da15d9ef0a94b451dc9f9d8104bd9a61f86b860eb09ab824db`. Se ejecutó el cliente instalado en un perfil de QA con este archivo y una copia de MCSquad 3.22.0. La propiedad `-Dmcsquad.ui.demo=true` abre la demo al cargar el título.
- Xvfb a 1920 × 1080, SDL X11, Mesa llvmpipe, Vulkan con `--graphicsBackend vulkan` y `-Drenderpearl.vulkan.allowcpudevice=true`. Las capturas proceden de la ventana del juego mediante ImageMagick. Se enviaron eventos X11 con xdotool. FFmpeg grabó el escritorio de prueba a 12 fps, con salida 1280 × 720. El audio y los servicios remotos de Minecraft no estaban disponibles.
- Servidor dedicado `runServer` con clases de desarrollo del mismo código, MCSquad 3.22.0, mundo local, interfaz 127.0.0.1 y puerto dinámico. Llegó a Done, respondió a `list` con cero jugadores y terminó con `stop`. Se cerraron los clientes y Xvfb. No se realizaron pruebas multijugador.
- Comprobación adicional de fuentes con `java -cp artifacts/mcsquad-ui-0.2.0-alpha.1.jar docs/phase-2/FontProbe.java archivo.otf`. La prueba [FontProbe](FontProbe.java) comprueba por código la cobertura del español. Latin Modern Roman OTF se probó en la JVM fuera del juego. Los tres archivos TTF incluidos sí se cargaron dentro de Minecraft.

## Galería comparativa

| Tema | 1920 × 1080, GUI 3 | 1920 × 1080, GUI 4 |
|---|---|---|
| Moderna | [Flor, máscara circular y ondas](screenshots/moderna.png) | [Ampliada](screenshots/moderna-gui4.png) |
| Medieval | [Cristal, torres y marco de nueve segmentos](screenshots/medieval.png) | [Ampliada](screenshots/medieval-gui4.png) |
| Futurista | [Retícula, anillos y esquinas biseladas](screenshots/futurista.png) | [Ampliada](screenshots/futurista-gui4.png) |

Se cambió el tamaño de la ventana de 1920 × 1080 a [960 × 720, GUI 3](screenshots/compacto-960x720-gui3.png) y [1280 × 720, GUI 3](screenshots/panoramica-1280x720-gui3.png). Se conservaron el tema, el nombre, la opción Eclipse, el progreso y el interruptor. En 320 × 240 unidades los controles caben con menos separación. En la vista más estrecha el rótulo de Partículas queda muy cerca del interruptor.

## Regresiones e interacción

1. El clic en el campo seguido de escritura rápida al arrancar la ruta gráfica reprodujo pérdida de entrada. [Antes](screenshots/antes-entrada.png) solo se ve la última a. Esta captura diagnóstica corresponde a una compilación previa a la corrección. La cola podía recibir teclas antes de activar la entrada SDL. Se prepara TextInputManager en pantallas con campos y se deja el enrutamiento en el editor enfocado. Tras un inicio nuevo, cambiar a Futurista y ejecutar `xdotool mousemove 1330 380 click 1 type --delay 15 Aurelia` en GUI 3 dejó [Aurelia completa](screenshots/primer-caracter.png). Se repitió en [GUI 4](screenshots/entrada-gui4.png) con el campo en 1490,332. La regresión SDL es una prueba real manual asistida. JUnit comprueba presencia, foco y conservación de valor.
2. Con la acción Vista previa en 1920 × 1080 GUI 3 se capturó [normal](screenshots/moderna.png), [hover](screenshots/hover.png) y [pulsada](screenshots/pulsado.png) manteniendo el botón izquierdo antes de liberar. El píxel interior (1200,703) cambia de RGB (105,82,206) a (199,145,145) y (222,221,242). VisualRegressionTest compara esa región puntual para excluir cambios de partículas.
3. Abrir Vista previa muestra [curvas, filtros, degradados y fondo desenfocado](screenshots/materiales.png). [Tipografía y caracteres españoles](screenshots/tipografia-gui4.png) con nombre conservado. Aceptar retira el diálogo, restaura foco y muestra un aviso temporal. [Toast en GUI 4](screenshots/toast.png) y [tooltip del emblema](screenshots/tooltip.png).
4. [Abrir menú](screenshots/desplegable.png), elegir Eclipse y [arrastrar el deslizador](screenshots/deslizador.png) cambia el arco. [Desmarcar Resplandor](screenshots/deshabilitado.png) quita el halo y deshabilita el control. La prueba de árbol dinámico cubre captura y foco tras añadir o retirar hijos.
5. Pruebas puras adicionales cubren alfa de contorno, radios independientes, capas, máscara, sombras, filtro, espaciado, texto, temas, interpolación temporal, desbordamiento e invalidación. La prueba de carga figura en [PERFORMANCE](PERFORMANCE.md).

## Vídeos reales

- [Cambios de tema y emblemas](recordings/temas.mp4) · 8 s, 96 fotogramas y 94 imágenes decodificadas distintas.
- [Confirmación y salida de la notificación](recordings/confirmacion.mp4) · 6 s, 72 fotogramas y 56 imágenes decodificadas distintas.

Los recuentos proceden de ffprobe y de los hashes de ffmpeg framemd5. La cadencia del archivo no mide los FPS de Minecraft.
