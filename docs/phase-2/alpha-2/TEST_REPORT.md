# MCSquad UI · 0.2.0-alpha.2

12 de diciembre de 2026 · Minecraft 26.4 · NeoForge 26.4.0.0-beta · Java 25 · Gradle 9.2.1 · MCSquad 3.22.0

[Descargar JAR](../../../artifacts/mcsquad-ui-0.2.0-alpha.2.jar) · [Resultados de rendimiento](PERFORMANCE.md) · [JUnit](junit.xml) · [Extractos de ejecución](execution.txt) · [Comprobaciones sobre trazas](verify.py)

## Correcciones y alcance de las pruebas

| ID | Cambio | Evidencia |
|---|---|---|
| R01 | Scene compara el estado visible de los nodos, el foco, el hover, los proveedores y la revisión de layout. ArtScreen conserva la superficie. En la galería el fondo, la interfaz, el editor, el emblema y los mensajes se componen por separado. | Dos pruebas de revisión y 49 intervalos del [modal](screenshots/modal.png) sin rasterizar. En la demo animada estable cambia una sola textura de 210² a GUI 3. |
| R02 | Conversión ARGB a RGBA por filas hacia un IntBuffer reutilizado sobre NativeImage. Las partículas reutilizan un atlas. | Prueba de canales y alfa. [80 intervalos por versión](PERFORMANCE.md), 176.400 bytes frente a 8.294.400 por intervalo. |
| R03 | Pose comparte la transformación de nodo y su inversa entre pintura, clic, desplazamiento y arrastre. El emblema aplica escala y rotación. | Prueba de giro anidado, puntos interiores y exteriores, ida y vuelta. [Clic en movimiento](recordings/emblema.mp4). |
| R04 | Se elimina el tope de 3×. Se mantienen antialiasing y métricas fraccionarias. | Prueba de cobertura a 4×. [Brisa GUI 4](screenshots/moderna-gui4.png) y 313.600 bytes para 280² en [la traza](gui4.csv). |
| R05 | ScrollView virtual de altura fija. Conserva las filas comunes al mover la ventana y desmonta las que salen. | JUnit con un millón de filas, cinco o seis montadas, salto al centro y al final, retroceso y retirada de foco. No se cargó un millón de objetos dentro del juego. |
| R06 | Se conserva el extremo de selección de EditBox. TextLayout calcula el resaltado, el avance, el desplazamiento horizontal, el punto de inserción y el cursor independiente. | Prueba de píxeles y posiciones. Clic y escritura rápida de Aurelia, Ctrl+A y flechas en cliente. [Selección](screenshots/seleccion.png) y [cursor](screenshots/cursor.png). |
| R07 | Liberación de imagen nativa, textura y vista por superficie. Reemplazo al cambiar dimensiones. | Mil ciclos de escena en JUnit y [serie del cliente](memory.csv) con aperturas, cambios de tamaño y cierres reales. |
| R08 | Un listener de recarga de NeoForge cambia la generación de recursos. La extracción siguiente descarta las cachés, incluidas fuentes, emblemas, sombras y fondo congelado. | F3+T con el editor ya rellenado. [Estado posterior](screenshots/recarga.png). verify.py comprueba UI_RELOAD y la regeneración de cinco superficies seguida por una sola. Se recargaron los packs instalados, sin probar packs malformados. |

## Revisión visual en el cliente

| Brisa | El relicario | Núcleo / 07 |
|---|---|---|
| ![Moderna](screenshots/moderna.png) | ![Medieval](screenshots/medieval.png) | ![Futurista](screenshots/futurista.png) |

Los interruptores reservan un hueco entre el símbolo y el texto. El [menú](screenshots/menu.png) usa el pintor de la galería y permite cambiar fondo, trazado, texto, selección, hover y altura de fila. La ayuda se ancla al emblema en [GUI 3](screenshots/tooltip.png) y [GUI 4](screenshots/ayuda-gui4.png). Los avisos simultáneos se apilan con separación y la demo sustituye el anterior. [Aviso y ayuda juntos](screenshots/aviso.png), fotograma del segundo 5 de la grabación.

- [Transiciones entre temas, 12 s](recordings/temas.mp4) y [emblema, pulsación y aviso, 8 s](recordings/emblema.mp4). Captura X11 de la sesión real mediante FFmpeg a 12 fps con salida 1280 × 720. La cadencia de captura incluye fotogramas repetidos.
- Ventana a GUI 3 con [960 × 720](screenshots/960x720.png), [1920 × 1080](screenshots/1920x1080.png), [2560 × 1440](screenshots/2560x1440.png) y [3840 × 2160](screenshots/3840x2160.png). La composición compacta aproxima el emblema al paisaje. En 4K el panel de dimensiones lógicas fijas ocupa menos proporción de pantalla.
- En 1080p se comprobó también GUI 4. Las capturas corregidas de moderna-gui4 y tooltip sustituyen las referencias incorrectas en la galería anterior. La etiqueta v0.2.0-alpha.1 conserva los originales.

## Reproducción

Compilación limpia con Gradle 9.2.1 local y `gradle --offline --max-workers=2 clean build`. Pasaron las 28 pruebas anteriores y 9 nuevas, sin fallos ni omisiones. Las pruebas de regresión anteriores conservan sus PNG de referencia. [AlphaTwoTest](../../../src/test/java/com/mcsquad/ui/AlphaTwoTest.java) cubre el núcleo sin abrir el juego. Ejecutar `python3 docs/phase-2/alpha-2/verify.py` para comprobar las evidencias del cliente.

SHA-256 del JAR probado y de la compilación limpia, `f26135f9c9d6d4fb062b5302033e200b119e4db5d36f3c5d1d109eb5d8856a28`. El perfil local contiene este mod y MCSquad 3.22.0. Se usaron Vulkan por CPU, Xvfb, xdotool e ImageMagick. El servidor dedicado local con clases de desarrollo y MCSquad 3.22.0 completó runServer, list con cero usuarios y stop. No hubo conexión multijugador.

## Memoria y cierre

En otra sesión con `-Dmcsquad.ui.demo=true -Dmcsquad.ui.metrics=true -Dmcsquad.ui.demo.repeats=60` se alternaron 1280 × 800 y 1920 × 1080 antes de pulsar Escape. La ventana pequeña seleccionó GUI 3 y la grande GUI 4. Se muestrearon RSS del proceso en Linux y heap de G1 mediante jcmd GC.run y GC.heap_info cada diez ciclos, con la pantalla abierta. La recolección forzada sirve para comparar retención, no forma parte del benchmark de tiempos.

Se completaron 60 reaperturas con 60 cambios de tamaño. Los 61 cierres, incluido el final, registraron cero superficies vivas. Entre los ciclos 0 y 60 el heap posterior a GC pasó de 250.934 a 252.146 KiB y el RSS de 1.404.628 a 1.454.952 KiB. Entre los ciclos 40 y 60 el heap varió en 78 KiB. El contador cubre las vistas de textura propias. Esta serie corta no descarta fugas en el driver ni crecimiento de largo plazo. [Última pantalla](screenshots/final-gui4.png).

## Límites

- La transferencia es completa dentro de cada superficie modificada. Los cambios de panel, tema, menú o modal pueden costar mucho más que el emblema. El render genérico retiene una sola superficie salvo que el consumidor separe capas. El árbol visible se consulta en cada extracción.
- Las áreas interactivas son rectángulos locales transformados. Las máscaras alfa y deformaciones directas de Graphics2D no definen la interacción. El menú emergente se mantiene alineado con la pantalla. El recorte nativo depende del scissor de Minecraft.
- La ventana virtual requiere altura fija y estado persistente externo. El editor no certifica IME, composición bidireccional compleja ni narración. La revisión visual es manual y acotada a las capturas adjuntas.
- El entorno carece de GPU física. Quedan pendientes la latencia de ejecución real en GPU, la VRAM, el comportamiento en sesiones de horas y otros controladores. Los servicios remotos de Minecraft no estuvieron disponibles durante la QA local.
