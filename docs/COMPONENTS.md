# Componentes de 1.0.0

[Integración, capas y API nativa](INTEGRATION.md) · [Studio](phase-4/TEST_REPORT.md) · [Capacidades](phase-4/CAPABILITIES.md)

Todos se crean con fábricas de [Node](../src/main/java/com/mcsquad/ui/Node.java). Comparten geometría, estilo heredado y pintor reemplazable. [Ejemplo de personalización](API.md).

| Control | Fábrica | Comportamiento y alcance | Evidencia |
|---|---|---|---|
| Button | `button(text, action)` | Hover, pulsación, foco y acción por liberación, Enter o espacio | [Pulsado](phase-1/screenshots/pulsado-1920x1080-gui4.png) |
| IconButton | `iconButton(id, name, action)` | Icono cuadrado centrado y nombre disponible en caption. La brújula restablece el valor | [Reinicio](phase-1/screenshots/reinicio-960x720-gui3.png) |
| Label | `label(text)` o `label(supplier)` | Línea centrada, fuente y escala. Recorta cadenas largas | [Nombre vinculado](phase-1/screenshots/foco-1920x1080-gui3.png) |
| Panel | `panel(children...)` | Superficie y apilamiento. La raíz dibuja un paisaje por código | [Fondo](phase-1/screenshots/base-1920x1080-gui3.png) |
| Image | `image(id)` | Textura completa estirada al rectángulo. Usa caja cuadrada para la estrella | [Estrella](phase-1/screenshots/escala-1920x1080-gui4.png) |
| TextField | `textField(hint, changed)` | EditBox de una línea, límite de 256 unidades UTF-16. Al reemplazar el marco llama a `canvas.editor(node,theme)` para mantener la edición visible | [Foco](phase-1/screenshots/foco-1920x1080-gui3.png) |
| Card | `card(children...)` | Superficie temática independiente del panel. Admite filas o columnas en su interior | [Dos tarjetas](phase-1/screenshots/compacto-960x720-gui3.png) |
| ScrollView | `scrollView(gap, children...)` | Desplazamiento vertical con rueda. Altura flexible mínima de 24 por hijo sin altura explícita. Indicador visual, sin arrastre | [Último canal](phase-1/screenshots/limite-1920x1080-gui3.png) |
| ProgressBar | `progressBar(fraction)` | Proveedor de fracción entre 0 y 1. El valor numérico se muestra en un Label separado | [60 %](phase-1/screenshots/accion-1920x1080-gui3.png) |

El recorte y el área de interacción son rectangulares incluso en siluetas redondeadas. La tipografía interna del editor nativo sigue las métricas de Minecraft. Los controles propios no tienen todavía narración individual.

## Ampliación de Fase 2

Las nueve filas anteriores enlazan su validación histórica. El catálogo actual tiene 19 controles. Estas fábricas de `Node` se pueden utilizar en ambas rutas de dibujo. La [demo](../src/main/java/com/mcsquad/ui/client/Gallery.java) usa pintores propios sobre ArtScreen.

| Componente | API | Acción y evidencia |
|---|---|---|
| Dialog | `dialog(children...)` | Al añadirlo captura el ámbito de foco. Esc cierra la ventana dinámica y restaura el foco anterior. [Muestra](phase-2/screenshots/materiales.png) |
| Tabs | `tabs(names, onIndex)` | Botones con un índice seleccionado. El consumidor cambia el contenido. [Tres temas](phase-2/recordings/temas.mp4) |
| Dropdown | `dropdown(names, onIndex)` | Lista superpuesta, clic o flechas y cierre con Esc. [Menú](phase-2/alpha-2/screenshots/menu.png) |
| Toggle | `toggle(label, initial, onChange)` | Activa y detiene partículas. [Apagado](phase-2/screenshots/compacto-960x720-gui3.png) |
| Checkbox | `checkbox(label, initial, onChange)` | Selección binaria. Controla el halo y deshabilita el deslizador. [Desmarcado](phase-2/screenshots/deshabilitado.png) |
| Slider | `slider(initial, onChange)` | Clic y arrastre limitado a 0–1, flechas en pasos de 0,05. [Arrastre](phase-2/screenshots/deslizador.png) |
| Tooltip | `tooltip(owner, text)` | Visible con foco o puntero sobre el dueño. Se ancla al control y se limita a la ventana. [Ayuda](phase-2/alpha-2/screenshots/tooltip.png) |
| Toast | `toast(text)` | Mensaje insertable. El anfitrión determina duración, salida y retirada. [Confirmación](phase-2/alpha-2/screenshots/aviso.png) |
| CircularProgress | `circularProgress(supplier)` | Arco proporcional, pintado por segmentos en el extractor básico y vectorial en Art. [Anillo](phase-2/screenshots/medieval.png) |
| ImageButton | `imageButton(id, name, action)` | Control de imagen con foco y activación. La demo usa un emblema de 256². [Emblema](phase-2/screenshots/futurista.png) |

Los pintores consultan `hovered()`, `pressed()`, `focused()`, `selected()` y `disabled()`. Un ancestro deshabilitado bloquea la interacción. Los tres estados de la acción están documentados en [las pruebas](phase-2/TEST_REPORT.md). Para modificar las opciones de Tabs o Dropdown crea otro grupo en lugar de alterar sus botones internos por separado.

En alpha.2, ScrollView admite una [ventana de filas de altura fija](API.md#superficies-retenidas-y-listas-largas). El editor Art usa la métrica de la fuente para [selección](phase-2/alpha-2/screenshots/seleccion.png) y [cursor](phase-2/alpha-2/screenshots/cursor.png). El desplegable expone un pintor de menú y la altura de opción. Los avisos simultáneos se apilan de abajo hacia arriba a partir del anclaje elegido.

## Guía de selección de 1.0.0

Para catálogos extensos usa virtualList con filas de altura fija. En inventarios emplea SlotSkin para la geometría, Details para cantidades o texto y el menú nativo para transferencias. Usa Hud con nodos pasivos o con capas si necesitas ritmos distintos. Usa Viewport en composición para preservar objetos, equipo y materiales nativos. Los ejemplos están en [recetas](COOKBOOK.md). Los 19 controles del catálogo y estos adaptadores se versionan según [compatibilidad](COMPATIBILITY.md).
## Instrumentación y estados de proceso (1.1)

Para fichas con espaciado editorial y acciones retirables, consulta las [recetas de composición 1.2](COOKBOOK.md#recetas-12). El anfitrión conserva el foco y el renderer nativo.

`Dial` dibuja una escala circular o semicircular en `Art`. La aguja es opcional; el relleno del arco, las divisiones y las zonas representan el mismo rango. Usa `Style` para colores distintos o dibuja otra forma y tipografía con `fraction`, `angle` y `zones`.

`Stages` presenta etapas horizontales o verticales con estado, icono, etiqueta y progreso opcional. El pintor personalizado recibe cada caja recortada y el estado explícito. Para una transición suave, el consumidor interpola el progreso visible; no modifica el estado de la receta.

Los dos componentes son pasivos. Para interacción, añade un control con foco y narración en el anfitrión. Véase la [receta compilada](COOKBOOK.md#recetas-11).
