# 0.3.0-alpha.4 · Revisión V01–V07

Minecraft 26.4 con NeoForge 26.4.0.0-beta, Java 25, Gradle 9.2.1 y MCSquad 3.22.0. Servidor dedicado local y cliente de nube sobre X11 y Vulkan llvmpipe. Las capturas proceden del juego. Se usó un perfil QA con el consumidor independiente y la biblioteca instalados como JAR. Sin acceso al PC del usuario. Fase 3 pendiente de aprobación.

**59 pruebas aprobadas** (51 anteriores y ocho nuevas), sin omisiones, errores ni fallos. Las 22 capturas proceden del JAR con SHA-256 `b987be9dcbd6207fa8d73e1916836807d7235db59e79671e42d4bf5ec4c12ebf`. Se compararon las copias de cliente, servidor, artifacts y Maven. La prueba de transferencia conservó las 32 manzanas en los cinco controles.

## V01 · Luz de modelo

[ModelPass](../../../src/main/java/com/mcsquad/ui/client/ModelPass.java) registra un pase PictureInPicture de NeoForge. El estado de la entidad se dibuja en una textura transparente con el esquema difuso ENTITY_IN_UI o ITEMS_3D. La luz empaquetada se mantiene en 0xf000f0 durante esta comparación y el ángulo del avatar está pausado. Tras el pase se restablece ENTITY_IN_UI. El control Luz ya no llama a exposure.

| Luz de inventario | Segunda orientación |
|---|---|
| ![Frontal](screenshots/frontal.png) | ![Lateral](screenshots/lateral.png) |

En la captura del JAR definitivo cambiaron 165 320 píxeles dentro de la región del modelo de 590 × 655 desde (620, 200). En la banda de fondo de 140 × 600 desde (440, 190) cambiaron cero. La comparación excluye el botón del inspector que cambia de estado.

El pipeline ofrece orientaciones predefinidas. No hay aquí edición libre de vectores, sombras proyectadas ni garantía de que un material emisivo o un shader externo responda al cambio. La exposición sigue disponible por compatibilidad como atenuación de toda la composición.

## V02 · Área superior del visor

El fondo del escenario pintaba una cuadrícula de puntos también en el visor. Se retiró allí, manteniendo las guías de los demás laboratorios. También se limpian nameTag y nameTagAttachment del estado temporal, las sombras del mundo y el contorno. No se modifica la entidad real. La captura previa permite identificar los puntos del fondo. No se pudo atribuir cada artefacto reportado a una etiqueta. Se comprueba una franja sobre el casco y se revisaron [skin](screenshots/skin.png), [modelo propio](screenshots/prism.png) y [entidad](screenshots/entity.png). [Referencia de alpha.3](../alpha-3/screenshots/fixed.png).

## V03–V05 · Presentación de inventario

| Tema | Cantidades | Tooltip Art | Geometría de resaltado |
|---|---|---|---|
| Brisa | [Insignia redondeada](screenshots/plain1.png) | [Sans](screenshots/tooltip1.png) | [Esquinas suaves](screenshots/rim1.png) |
| El relicario | [Marco](screenshots/plain2.png) | [OTF](screenshots/tooltip2.png) | [Contorno](screenshots/rim2.png) |
| Núcleo | [Insignia técnica](screenshots/plain3.png) | [Mono](screenshots/tooltip3.png) | [Chaflán](screenshots/rim3.png) |

El nuevo contrato Details permite sustituir el cuadro y la pintura de la ayuda, y el dibujo de las cantidades. Studio muestra una versión abreviada del título y subtítulo. El pintor puede usar todas las líneas recibidas. El renderizado nativo sigue disponible para información especial de otros mods. El icono, durabilidad, enfriamiento y decoradores siguen la ruta del juego. El resaltado evita el sprite rectangular superpuesto y usa la forma de SlotSkin. El área de interacción conserva los límites de SlotWidget. Las cantidades del objeto arrastrado fuera de un slot siguen a cargo del juego.

[Máquina inicial](screenshots/machine.png) · [Mayús-clic](screenshots/shift.png) · [Retorno](screenshots/return.png) · [Recuentos del servidor](qa/stock.txt). Las decisiones de inserción, transferencia y sincronización permanecen en el menú. Esta pasada funcional cubre un cliente conectado a un servidor dedicado.

## V06–V07 · Escala y márgenes

StudioFit escala las muestras de catálogo según el menor factor de la ventana lógica, hasta 2×, y limita su ancho al espacio central. El botón pasa de 141 × 24 unidades en 1080p a 282 × 48 en 4K con GUI 3. En formato compacto se reduce el margen exterior y se suprime la numeración lateral cuando la columna tiene menos de 85 unidades. Se mantiene el texto del módulo. [960 × 720](screenshots/960x720.png) · [1920 × 1080](screenshots/1920x1080.png) · [2560 × 1440](screenshots/2560x1440.png) · [3840 × 2160](screenshots/3840x2160.png). El cambio se limita a Studio, sin alterar las medidas de otros mods.

## Reproducción

Activar Studio, F7, Visor 3D, Equipo, pausar y alternar Luz con el cursor fuera de la vista. Para el catálogo, cambiar el tamaño de la ventana con GUI 3. Para los inventarios, colocar manzanas en la última casilla de la barra rápida del perfil QA. F8 y Escape recorren los tres diseños. Probar también el [consumidor Maven](../../INTEGRATION.md).

```sh
./gradlew --max-workers=2 -I docs/phase-3/alpha-4/qa/binary.gradle test --rerun-tasks
./gradlew -p examples/consumer clean build -PuiRepo=file://$PWD/maven/
python3 docs/phase-3/alpha-4/qa/verify.py
(cd artifacts && sha256sum -c SHA256SUMS)
```

Las regresiones visuales leen los PNG del repositorio. El script de JUnit sitúa el JAR de distribución primero y excluye las clases principales sueltas. Las pruebas de capturas verifican regiones específicas, sin automatizar por sí mismas una nueva sesión del juego.

## Límites

Quedan pendientes para certificación de producción la validación con GPU física y la prueba del HUD de dos horas. Ambas quedaron expresamente fuera de esta entrega. Se conservaron el lote de partículas, la transferencia por franjas y la recuperación de densidad de alpha.3. La [comparación de rendimiento anterior](../alpha-3/PERFORMANCE.md) corresponde a aquellas versiones. No se atribuyen sus tiempos a alpha.4.
