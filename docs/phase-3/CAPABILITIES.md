# Matriz de capacidades de 0.3.0-alpha.1

| Área | API y evidencia | Alcance pendiente |
|---|---|---|
| Component Gallery | [19 fábricas y ejemplos](../../src/main/java/com/mcsquad/ui/client/Catalog.java), navegación con flechas, [búsqueda por subcadena](screenshots/buscar.png), acción, tamaño, valor, selección y bloqueo. | Los estados dependen del tipo de control. Se comprobó el montaje de las 19 entradas con JUnit y una selección de interacciones en el juego. El campo muestra el primer resultado y conserva el último si no encuentra coincidencia. |
| Graphics Lab | [Geometría, AA, sombra, degradado, máscara, alfa, textura, halo y nine-slice](screenshots/graficos.png). El interruptor de textura alterna máscara y textura desenfocada. | El halo es radial. No se midió HDR. El laboratorio ilustra técnicas combinadas, sin editor de shaders. |
| Typography Lab | [DejaVu TTF](screenshots/tipografia.png), [Latin Modern Roman OTF](screenshots/otf.png), monoespaciada, estilo, tamaño, alineación y tracking. | Cubierta una muestra en español. No certifica otros alfabetos, IME o composición compleja. |
| Animation Lab | [Curvas, partículas y transformación](recordings/animacion.mp4), pausa, reinicio, duración y botón interactivo. | Interacción mediante rectángulo transformado. No se evalúa el alfa por píxel. |
| Theme Lab | [Comparativa](screenshots/temas.png), cambios de color, textura, halo, borde y fuente. Abrir tema carga la galería completa. | Variantes predefinidas en Studio. Los pintores de la API aceptan estilos propios. |
| Inventario | [NativeMenuScreen](../../src/main/java/com/mcsquad/ui/client/NativeMenuScreen.java), slots personalizables y [operaciones de supervivencia](inventory.txt). | Un jugador conectado a servidor dedicado. Sin estrés concurrente, pérdida de red, crafting ni menús de terceros. |
| Visor | [Viewport](../../src/main/java/com/mcsquad/ui/client/Viewport.java), rotación, zoom, fondo, modelo nativo con textura de jugador, armadura y objeto equipado. | Bloques mediante su ítem. Sin render arbitrario de BlockEntity. La sustitución de skin y luz está expuesta, sin prueba con textura remota ni verificación por renderer del efecto de la luz. |
| HUD | [Hud](../../src/main/java/com/mcsquad/ui/client/Hud.java) y [superposición](screenshots/hud.png) con anclaje, animación de progreso y mensaje temporal. | Widgets pasivos. No certifica colisiones de posición con todos los HUD de terceros. |
| Monitor | [Valores en juego](screenshots/rendimiento.png) y [CSV](metrics/client.csv). | Coste de envío por CPU, memoria gráfica estimada. |
| Capas | [Layers](../../src/main/java/com/mcsquad/ui/client/Layers.java), invalidación por revisión, límite, liberación y [ejemplo](screenshots/consumidor.png). | El presupuesto no incluye cachés de fuentes, imágenes auxiliares ni memoria interna de Minecraft. |
| Adaptación | [Responsive](../../src/main/java/com/mcsquad/ui/Responsive.java) y pruebas de tamaño fijo, relativo, límites, flujo alternativo y ajuste proporcional. | El consumidor decide los puntos de corte y el mínimo legible. |
| Distribución | [Integración Maven y ejemplo](../INTEGRATION.md). | Repositorio estático por etiqueta. Sin publicación en Maven Central. |

## Catálogo

Button, IconButton, Label, Panel, Image, TextField, Card, ScrollView, ProgressBar, Dialog, Tabs, Dropdown, Slider, Toggle, Checkbox, ImageButton, Tooltip, Toast y CircularProgress. Las variantes de Dialog, Tooltip y Toast se activan mediante un botón. [Guía de componentes](../COMPONENTS.md).

La fuente Latin Modern Roman 10 se incluye sin modificar bajo [GUST Font License](../../src/main/resources/assets/mcsquad_ui/font/GUST-FONT-LICENSE.TXT). Véase el [proyecto Latin Modern](https://ctan.org/pkg/lm).
