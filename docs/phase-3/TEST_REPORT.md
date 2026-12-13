# Fase 3 · UI Studio y API nativa

[Distribución](../../artifacts/mcsquad-ui-0.3.0-alpha.1.jar) · [Matriz y límites](CAPABILITIES.md) · [Integración](../INTEGRATION.md) · [Rendimiento](PERFORMANCE.md) · [JUnit](junit.xml) · [Ejecución](execution.txt)

Minecraft 26.4, NeoForge 26.4.0.0-beta, Java 25, Gradle 9.2.1, MCSquad 3.22.0. Linux, Xvfb y Vulkan Mesa llvmpipe por CPU. Cliente instalado con JAR, servidor local de desarrollo en loopback y mundo aislado. Se realizaron las pruebas el 12 y 13 de diciembre de 2026 UTC.

## Resultados

- Gradle local con cachés precargadas, `gradle --offline --max-workers=2 clean build publish` en una copia limpia de los fuentes, recursos y fixtures. 43 pruebas aprobadas, incluidas las 37 anteriores. El JAR de prueba y el reconstruido tienen SHA-256 `f462b64e4d8bb6ddac2a3ed9aa4fbe5d5109effb12af0e80ee9b282e22908665`.
- Proyecto Gradle independiente compilado contra el repositorio Maven de salida. El mod de ejemplo cargó junto a MCSquad UI y MCSquad 3.22.0. [Pantalla F6 en el cliente](screenshots/consumidor.png).
- [Galería](screenshots/componentes.png), [hover](screenshots/hover.png), [pulsado](screenshots/pressed.png), [foco](screenshots/focused.png), [selección](screenshots/selected.png), [desactivado](screenshots/disabled.png) y [buscador](screenshots/buscar.png).
- [Gráficos](screenshots/graficos.png), [TTF](screenshots/tipografia.png), [OTF](screenshots/otf.png), [animación](screenshots/animacion.png), [temas](screenshots/temas.png), [inventario](screenshots/inventario-panel.png), [HUD](screenshots/hud-panel.png) y [monitor](screenshots/rendimiento.png).
- [Visor del jugador equipado](screenshots/jugador.png), [entidad](screenshots/entidad.png), [bloque](screenshots/bloque.png) y [objeto](screenshots/objeto.png). La primera prueba falló al consultar el ID de la vaca separada del mundo. Se asignó un ID local a previsualizaciones nuevas y se repitió el recorrido. El modelo no se registra en el mundo.
- [HUD junto a la interfaz vanilla](screenshots/hud.png). Se activó y retiró con F9. Los vídeos [animación](recordings/animacion.mp4), [inventario](recordings/inventario.mp4) y [visor](recordings/visor.mp4) proceden de X11 y FFmpeg, 1280 × 720 a 12 fps de captura. La velocidad real del juego fue inferior.
- GUI 3 a 1080p y GUI 4 a [1080p](screenshots/gui4.png) (captura sustituida en alpha.2), [1440p](screenshots/2560x1440.png) y [4K](screenshots/3840x2160.png). Al reducir a [960 × 720](screenshots/960x720.png) el juego limita la escala a 3. [Regreso a 1080p](screenshots/1920x1080.png). Revisión visual manual y pruebas históricas sobre PNG. No hay comparación exhaustiva píxel a píxel.
- Secuencia de 60 reaperturas por teclado a 960 × 720 tras la validación de tamaños. Los 62 cierres de la sesión, incluidos los dos de 1080p, registraron cero superficies vivas. [Contadores de cierre](cycles.txt) y [pantalla posterior](screenshots/final.png).

## Conservación en servidor

Un cliente conectado al servidor dedicado de QA. Se consultaron Inventory, equipment.chest y el recuento de manzanas sin retirada mediante clear con límite cero. [Registro filtrado](inventory.txt). La primera corrida movió la pechera desde la barra rápida al torso y distribuyó 24 manzanas en tres pilas de ocho. Tras corregir el visor y reconectar se comprobó de nuevo el inventario.

En la segunda corrida se intercambió una pila mediante la tecla 3, se repartieron ocho manzanas en dos pilas de cuatro arrastrando, se trasladó una con Shift+clic y se movió la otra entre casillas. El servidor conservó 24 manzanas y una pechera equipada durante las comprobaciones, incluido el reinicio posterior. Aparece también carne podrida en la última consulta, ajena al conteo objetivo. [Estado inicial de la segunda corrida](screenshots/inventory.png) y [distribución final](screenshots/distribucion.png).

## Límites

Sin GPU física, servicios de autenticación remotos ni audio durante QA. Los controles se validaron en un perfil local. Las acciones de inventario comprobadas no prueban inmunidad universal a duplicaciones. Los límites por subsistema se enumeran en la [matriz](CAPABILITIES.md). Para revisar los registros almacenados ejecuta `python3 docs/phase-3/verify.py`.
