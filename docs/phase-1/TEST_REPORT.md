# Validación de Fase 1 · 12 de diciembre de 2026

**Resultado** — Compilación limpia correcta, 14 pruebas unitarias aprobadas y carga conjunta con MCSquad 3.22.0 en cliente y servidor dedicado. Se comprobó una demo local, sin migrar pantallas existentes ni conectar a un servidor de producción.

| Elemento | Evidencia |
|---|---|
| Plataforma | Minecraft 26.4, NeoForge 26.4.0.0-beta, JDK 25, Gradle 9.2.1, Linux x86-64 |
| Artefacto | `mcsquad-ui-0.1.0-alpha.1.jar` |
| SHA-256 del JAR probado | `034fdfa3b3e8a86e22b35c62219639da534d0d1d04f27af39830c396da736c1d` |
| Registros | [Extractos de compilación, cliente y servidor](execution.txt) y XML de JUnit sin nombre de máquina |
| Núcleo | [10 pruebas](TEST-com.mcsquad.ui.CoreTest.xml) de geometría, ciclo de vida, foco, estado, captura, solapamiento, grid y scroll |
| Dibujo | [4 pruebas](TEST-com.mcsquad.ui.CanvasTest.xml) de herencia, precedencia, recorte ante excepciones, formas y controles ocultos |

## Reproducción y capturas

Se ejecutó `gradle --offline --max-workers=2 clean build` con la distribución 9.2.1 y las dependencias ya descargadas. En un perfil local con el cliente instalado se cargaron el JAR resultante y una copia del JAR MCSquad 3.22.0. Se activó `-Dmcsquad.ui.demo=true`. Las capturas PNG proceden de la ventana real de Minecraft en X11 con eventos de ratón y teclado enviados por xdotool. El fondo de estrellas y las montañas se dibujan dentro de Minecraft.

| Ventana y escala efectiva | Prueba y observación |
|---|---|
| [1920 × 1080, GUI 3](screenshots/base-1920x1080-gui3.png) | Estado inicial al 40 %. Se ven los nueve componentes, el degradado, transparencias, bordes, texturas de estrella y brújula, título escalado y porcentaje con fuente uniform. |
| [Acción](screenshots/accion-1920x1080-gui3.png) | Clic en Cargar y Enter aumentan el valor al 60 %. |
| [Edición y recorte](screenshots/foco-1920x1080-gui3.png) | Dos Tab llevan al campo. Escribir Aurora actualiza la etiqueta. Un paso de rueda deja filas parciales dentro del visor sin invadir el campo. |
| [Fin de lista](screenshots/limite-1920x1080-gui3.png) | Nueve pasos adicionales dejan 05–08 visibles y el indicador en el límite inferior. |
| [1920 × 1080, GUI 4](screenshots/escala-1920x1080-gui4.png) | Segundo arranque. El panel conserva sus dos tarjetas y márgenes en 480 × 270 unidades lógicas. |
| [Botón mantenido](screenshots/pulsado-1920x1080-gui4.png) | La superficie cambia antes de liberar. |
| [Mayús+Tab](screenshots/inverso-1920x1080-gui4.png) | Desde el campo se vuelve a la brújula. Se conservan el nombre y el valor. |
| [960 × 720, GUI 3](screenshots/compacto-960x720-gui3.png) | Redimensionado a 4:3. Minecraft limita la escala solicitada 4 a 3. En 320 × 240 unidades se mantienen las dos tarjetas, el texto, el foco y los canales finales. |
| [Reinicio](screenshots/reinicio-960x720-gui3.png) | El clic en la brújula lleva el progreso a cero, vacía el campo y recupera Polaris. |
| [1280 × 720, GUI 3](screenshots/amplia-1280x720-gui3.png) | Al volver a 16:9 se centra la pantalla y se conserva el estado. Esc devuelve al título. |

## Servidor dedicado y limitaciones

El primer servidor aislado alcanzó Done. Al cerrarlo por señal guardó el mundo y Gradle indicó salida 143. Se repitió `runServer` con entrada de consola, clases de desarrollo del núcleo y MCSquad 3.22.0 en el directorio de mods del perfil local. Se usó `server-ip=127.0.0.1` y puerto dinámico. El servidor alcanzó Done, respondió a `list` con cero jugadores y terminó mediante `stop` con BUILD SUCCESSFUL. Se comprobó la carga sin clases cliente en el lado común. No se probaron conexiones multijugador, protocolos ni operaciones de otros mods.

El intento inicial de runClient sin GPU física falló al descartar el dispositivo de CPU y no disponer de GLX. Se usó el cliente NeoForge instalado con `--graphicsBackend vulkan` y `-Drenderpearl.vulkan.allowcpudevice=true` sobre Mesa llvmpipe y Xvfb. Los servicios remotos de Minecraft y el audio no estaban disponibles. La prueba cubre gráficos locales, sin medición de rendimiento en GPU física ni validación de sonido.

Los resultados de fuentes corresponden a recursos incluidos en Minecraft. No se verificaron paquetes externos de fuentes, IME, portapapeles, lector de pantalla ni traducciones largas. El campo conserva el renderizado nativo del texto interior. El scroll es vertical y carece de virtualización y arrastre de barra. Las capturas cubren las resoluciones indicadas, sin garantía para otras proporciones ni equivalencia visual con interfaces productivas. Todos los procesos de juego de QA se cerraron.
