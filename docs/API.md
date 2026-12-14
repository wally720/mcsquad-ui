# API de desarrollo

[Integración, capas y API nativa](INTEGRATION.md) · [Studio](phase-4/TEST_REPORT.md) · [Capacidades](phase-4/CAPABILITIES.md)

Añade el JAR estable 1.0.0 a las dependencias del entorno NeoForge del consumidor y carga el mod `mcsquad_ui` al ejecutar. Para un proyecto Gradle local puedes usar `implementation files('libs/mcsquad-ui-1.0.0.jar')`. Mantén la apertura de pantallas en el hilo cliente.

```java
import com.mcsquad.ui.*;
import com.mcsquad.ui.client.UiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import static com.mcsquad.ui.Node.*;

final class Example {
    private int percent;
    void open() {
        Node body = column(6,
            label(() -> percent + " %"),
            progressBar(() -> percent / 100.0).size(0, 6),
            button("Avanzar", () -> percent = Math.min(100, percent + 10))
        );
        Node root = panel(body).padding(10).size(190, 90);
        Minecraft.getInstance().gui.setScreen(
            new UiScreen(Component.literal("Ejemplo"), root, Theme.night()));
    }
}
```

## Medidas y eventos

Las coordenadas son unidades GUI. Minecraft aplica la escala de ventana. `size(w,h)` limita la caja al espacio disponible. Cero indica reparto flexible. En filas y columnas se descuentan márgenes, huecos y tamaños explícitos, y el resto se reparte entre hijos flexibles. Si falta espacio, la línea comprime los tamaños proporcionalmente y reserva espacio para cada hijo cuando cabe. Usa `scrollView` si deben seguir accesibles.

`margin(d)` reserva espacio exterior, `padding(d)` interior y `gap(d)` separa hermanos. `anchor(Anchor.END, Anchor.START)` alinea una caja de tamaño acotado arriba a la derecha. `grid(120,8,...)` elige el número de columnas según el ancho, con celdas de al menos 120 cuando cabe y separación de 8. Panel y Card superponen sus hijos.

Usa `lifecycle(enter,exit)` para vincular recursos a la escena. Los proveedores de texto y progreso deben leer estado sin mutarlo. `value(String)` actualiza el campo y notifica al cambiar. La escena mantiene foco, captura y scroll. Para otro anfitrión crea una `Scene`, llama a `layout` antes de la entrada, conecta `down`, `up`, `wheel`, `tab` y `activate`, luego `draw` y finalmente `close`. El anfitrión se responsabiliza de la edición de caracteres.

## Identidad visual

Cada mod puede construir un `Theme` inmutable y pasarlo por pantalla. Su mapa de texturas asocia claves locales como `home` con rutas como `mi_mod:textures/ui/home.png`. Las fuentes se resuelven mediante el identificador del recurso de Minecraft, por ejemplo `mi_mod:titular`. La alpha incluye una paleta de ejemplo. La escala tipográfica y el radio son métricas del tema. Los espacios se definen en la composición.

```java
Node title = label("Entrada").style(t -> t.typography("minecraft:uniform", 1.5f, t.accent()));
Node action = button("Abrir", this::open).paint((canvas, node, theme) -> {
    Box b = node.bounds();
    int color = node.pressed() ? theme.edge() : node.hovered() ? theme.highlight() : theme.accent();
    canvas.frame(b, 4, node.focused() ? theme.ink() : color, theme.panel());
    canvas.text(b, node.caption(), theme.font(), color, 1);
});
```

`style` transforma el tema heredado por un subárbol. `paint` reemplaza el dibujo local y tiene prioridad sobre `Theme.painters()` por tipo y el pintor predeterminado. Usa `theme.paint(canvas,node)` para delegar en el dibujo base. Los hijos se dibujan después. `Canvas` ofrece ARGB, degradado vertical, textura completa, texto centrado, recorte y formas con intervalos horizontales por línea. `MinecraftCanvas.graphics()` permite una extensión nativa desde el adaptador cliente. Consulta la [demo completa](../src/main/java/com/mcsquad/ui/client/Gallery.java).

## Árbol mutable y controles

```java
Node list = scrollView(4);
Node entry = button("Activar", () -> {}).size(0, 20);
list.add(entry);
entry.caption("Activo").selected(true);
entry.disabled(true);
list.remove(entry);
```

Actualiza en el hilo cliente entre recorridos. `children` expone una vista de solo lectura. Un nodo no admite dos padres ni ciclos. Mantener la instancia conserva edición, foco y selección al insertar hermanos. `invalidate()` marca la raíz para recalcular cuando cambia una medida externa. `layoutPasses()` permite comprobarlo. `Scene.drag`, `step` y `escape` completan la entrada de ratón y teclado. Los cambios geométricos por API invalidan automáticamente. Usa `Scene.close()` si gestionas el anfitrión.

## Superficie avanzada

Usa `new ArtScreen(title, root, theme)` desde `com.mcsquad.ui.client` para renderizar con fuentes físicas. `minecraft:default` se resuelve a DejaVu Sans en este modo. Para una fuente propia, coloca un archivo en `assets/mi_mod/font/titulo.ttf` y pasa `mi_mod:font/titulo.ttf`. En UiScreen la fuente se indica mediante el identificador de fuente registrado por Minecraft. Conserva las licencias de los recursos.

```java
Node banner = panel().paint((canvas, n, theme) -> {
    if (!(canvas instanceof Art a)) {
        theme.paint(canvas, n);
        return;
    }
    Box b = n.bounds().inset(2);
    var outline = Art.corners(b, 12, 1, 12, 1);
    a.paint(outline, Art.linear(b.x(), b.y(), b.right(), b.bottom(),
                                theme.panel(), theme.card()));
    a.stroke(outline, theme.effects().border(), theme.accent());
    a.type(b.inset(4), "¡Señal recibida!", new Art.Type(
        a.font(theme.font()), 13, .03f, 2, Node.Anchor.CENTER,
        Node.Anchor.CENTER, true, true), theme.ink());
});
```

- `Art.Type` fija fuente, tamaño, espaciado relativo, interlineado, alineación, salto de línea y ajuste. `measure`, `lines` y `shorten` son públicos. `Art.load` acepta streams de fuentes compatibles con Font.createFont.
- `Art.circle`, `ellipse`, `arc`, `corners` y cualquier `java.awt.Shape` aceptan relleno o contorno. Los ángulos de arco van en grados. `layer(x,y,scale,radians,opacity,draw)` usa radianes, escala uniforme y alfa por primitiva. Solo afecta al dibujo.
- `image` y `nine` permiten elegir bilineal o vecino más próximo. `nine` recibe bordes de origen y destino. `mask`, `blur`, `shadow` y `backdrop` operan en píxeles de imagen. Reutiliza los resultados mientras el contenido permanezca estable. El desenfoque de fondo solo lee la superficie propia.
- `Motion(start,seconds,curve).at(now)` entrega una fracción basada en segundos. Usa `Motion.mix`, `color` y `particles` para animar propiedades. Para la salida conserva el nodo hasta que termine la transición. [Ejemplo funcional](../src/main/java/com/mcsquad/ui/client/Gallery.java).

## Superficies retenidas y listas largas

`ArtScreen` consulta `scene.revision(x,y)` antes de dibujar. El texto y el progreso suministrados por funciones deben ser puros. Si un pintor depende de datos externos que el árbol no observa, llama a `node.invalidate()` al cambiarlos. Una animación independiente puede usar `layer(surface,g,bounds,revision,paint)` en una subclase de ArtScreen. El pintor recibe coordenadas globales. La superficie solo se actualiza si cambia su tamaño físico o su revisión. Incluye la posición en la revisión si afecta al contenido. Cierra las superficies propias en `resetResources()` y llama a la implementación padre.

```java
Node list = Node.virtualList(100_000, 20, i ->
    Node.label("Entrada " + i).size(0, 20)
).size(180, 120);
Node action = Node.button("Abrir", this::open)
    .transform(new Pose(12, 0, 1.1, Math.PI / 12));
```

La lista materializa filas de altura fija, sin huecos. Guarda la selección persistente y los datos fuera de la fábrica. Al salir de la ventana se desmonta la fila y se libera su foco. Tab recorre las filas montadas. Usa la rueda para cambiar la ventana.

`Pose` aplica traslación, escala positiva uniforme y giro sobre el centro. `local` y `screen` convierten puntos. `layeredTransform` reserva la invalidación para el propietario de una capa animada independiente. No lo uses si el nodo se pinta en la superficie estática. Las operaciones directas sobre Graphics2D siguen siendo decorativas.

`dropdown(...).paint(...).menu(19, (canvas, owner, theme, bounds, hover) -> { ... })` permite dibujar el control cerrado y el menú completo con pintores distintos. El último argumento vale −1 fuera de las opciones. El índice elegido se obtiene con `owner.index()`. Consulta [Gallery](../src/main/java/com/mcsquad/ui/client/Gallery.java) para el ejemplo con tres temas.

## Composición híbrida en 1.0.0

| Propietario | Punto de extensión | Invalidación |
|---|---|---|
| ArtScreen | compose(g), llama primero a super | La escena calcula su revisión. |
| NativeMenuScreen | background(Art, Box, Theme), SlotSkin y decorate(g, panel) | Fondo retenido. Los slots siguen actividad y puntero. Sobrescribe artworkRevision() para datos externos, tema o contenido de pilas si condicionan el dibujo. |
| Hud(Node) | draw(g, theme) | Revisión de escena y tema. La superficie cubre la caja raíz, incluye margen interno para sombras. |
| Hud(Overlay) | (layers, g, screen) | Elige still para placas y animate para pulsos. Recalcula anclas desde screen. |

Cada propietario abre y cierra la composición. Para un propietario externo conserva un único `Layers`, llama a `frame(() -> ...)` por extracción y a `close()` al salir. En cada composición usa nombres únicos estables. Ejemplo dentro de un Overlay con un anclaje superior derecho

```java
Hud badge = new Hud((layers, g, screen) -> {
    Box b = new Box(screen.right() - 106, 8, 98, 24);
    layers.still("badge", g, b, a -> a.round(b, 8, 0xce233459));
    Box led = new Box(b.x()+6, b.y()+8, 8, 8);
    layers.animate("led", g, led, 12, a ->
        a.round(led, 4, (System.nanoTime()/500000000L & 1) == 0 ? 0xffafffee : 0xff357979));
});
```

animate admite 1–240 intervalos por segundo. Para cambios discretos usa draw con una revisión ligada al valor. Al cambiar la caja o la escala se vuelve a pintar. No coloques acciones de juego en pintores retenidos. La recarga descarta fuentes, imágenes y superficies. El presupuesto cubre buffers de píxeles estimados por propietario. Consulta limited() y reduce efectos opcionales si se alcanza.

### Exposición del visor

Viewport.render utiliza un pase PictureInPicture registrado en NeoForge. El último parámetro booleano selecciona ENTITY_IN_UI (false) o ITEMS_3D (true). Ambos afectan las normales del modelo antes de componer su textura transparente. packedLight se aplica al estado de la entidad. Los materiales emisivos o con luz fija pueden ignorarlo. La llamada independiente view.exposure(g, factor) sigue disponible para atenuar toda la caja, incluido el fondo. El control Luz de Studio solo selecciona el pase de luz.

### Presupuesto y tráfico de texturas

La densidad solicitada sigue la escala GUI. Layers conserva un octavo de los píxeles disponibles como margen para capas posteriores y, si hace falta, reduce proporcionalmente la textura de la capa actual. El área lógica y el hit testing permanecen estables. La densidad se recalcula al cambiar el presupuesto, la secuencia o las dimensiones. Evita presupuestos que no permitan al menos una representación legible. Con menos de 12 bytes disponibles ni siquiera cabe un píxel en las tres copias. En ese caso se muestra un aviso nativo en el área y se reintenta al siguiente cuadro. El atlas auxiliar puede quedar desactivado. El presupuesto no es un límite de memoria del proceso.

La rasterización abarca toda la superficie invalidada. Solo las superficies retenidas con carga previa válida y al menos 65 536 píxeles físicos admiten envíos por franjas de hasta 64 filas. El resto se transfiere completo. Consulta las [reglas de transferencia](PERFORMANCE_GUIDE.md#transferencias).

### Decoración de inventarios

Sobrescribe `details()` en NativeMenuScreen con una instancia de `NativeMenuScreen.Details`. El valor predeterminado null conserva cantidades y tooltips nativos. El contrato permite elegir el área con tooltipBox, pintar con tooltip y dibujar la cantidad mediante quantity. El pintor recibe coordenadas GUI absolutas. Declara un cuadro que incluya los márgenes de sombras. Los datos dinámicos externos requieren actualizar artworkRevision. En el ejemplo [ArtDirection](../src/main/java/com/mcsquad/ui/client/ArtDirection.java) se usan fuentes TTF y OTF, iconografía y distintas geometrías.

SlotSkin controla también el resaltado y recibe el estado de puntero, foco de teclado o selección de reparto. El contorno visual y la región rectangular de interacción son independientes. Conserva la navegación y las operaciones nativas. El texto de la cantidad incluye la previsualización de reparto. Para mostrar ayuda con un objeto en el cursor se respeta la política nativa. Los componentes de tooltip no textuales requieren dibujo propio o mantener la ruta nativa.

## Contrato público de 1.0.0

La superficie soportada comprende Node y sus fábricas, Scene, Box, Pose, Responsive, Canvas, Art, TextRows, Motion, Theme, UiScreen, ArtScreen, MenuLayout, NativeMenuScreen, Hud, Viewport y los métodos públicos de composición de Layers. Respeta sus contratos de propiedad y los [límites de compatibilidad](COMPATIBILITY.md). MCSquadUI es el punto de entrada de NeoForge. Pixels, Surface, ModelPass, Resources, MinecraftCanvas, Studio, Demo, Profiler y las clases de laboratorio o métricas son detalles de implementación aunque el cargador o un adaptador requieran visibilidad Java pública. No dependas de los nombres de las teclas, campos de Studio o rutas de pruebas en código productivo.

### Propiedad

Una escena y su árbol pertenecen a un hilo de UI. La biblioteca rechaza cambios de estructura y layout desde otro hilo. Otros setters y proveedores requieren la misma disciplina. Recibe datos de red en el manejador apropiado y aplica una instantánea con Minecraft.execute en cliente. Nunca compartas objetos mutables de representación entre servidor y cliente. Los callbacks de montaje y desmontaje deben ser breves y no modificar el árbol durante el recorrido. Si falla el montaje se libera lo ya montado y se propaga el error. Al cerrar se intenta liberar también a los hermanos si un callback lanza RuntimeException.

### Ayuda extensa y cantidad flotante

Details.tooltipBox admite una sobrecarga con las líneas completas de Minecraft. Reserva una altura acotada al viewport. Details.tooltipPage recibe la fila inicial y devuelve el máximo desplazamiento, en filas, después de pintar. TextRows.wrap(font, context, text, width) conserva saltos de línea y parte palabras largas por anchura. Usa el contexto de art.g y el mismo tamaño de fuente que al pintar. El desplazamiento se reinicia al cambiar de slot o de contenido. Los gestos nativos del slot tienen prioridad sobre la rueda. El método tooltip original sigue siendo la ruta predeterminada.

Para activar la cantidad del cursor implementa juntos customCursor (true) y carried. El cuadro es local de 18 × 18 y se mueve con la pose del extractor. No cambies el ItemStack. La clave incorpora tipo, componentes, cantidad y artworkRevision. La interpolación de teclado y el reparto con más de un slot se delegan al juego para conservar el remanente exacto. Mantén la ruta nativa para tooltips no textuales que no puedas representar.

### Contraste y recursos

Usa Viewport.backdrop(art, box, centerARGB, edgeARGB) dentro de una capa retenida antes del pase de entidad. Invalida al cambiar la paleta. No modifica la iluminación ni el mundo. Layers conserva hasta 32 fuentes y 32 imágenes por propietario con expulsión por uso reciente. Es un límite de entradas independiente del presupuesto de píxeles. Recursos inválidos provocan un error con el identificador. Valida paquetes antes de distribuir.

### Color de texto en ayudas de inventario

En Details.tooltipPage puedes conservar los colores de Minecraft o adaptarlos antes de llamar a Art.type. Para un fondo liso pasa el mismo color en ambos extremos.

```java
var inherited = component.getStyle().getColor();
int text = inherited == null ? theme.ink()
        : Theme.tooltipColor(inherited.getValue(), theme.ink(), theme.panel(), theme.panel());
```

La función devuelve ARGB opaco. Conserva el RGB si alcanza 4,5 a 1 frente a ambos extremos y queda en el mismo lado del intervalo de luminancias. Si falla, mezcla hacia la tinta en pasos de 1/32. El último recurso es la tinta del tema. Elige una tinta legible en todo el fondo. Para texturas, transparencias o degradados no monótonos valida el resultado compuesto. Studio usa el estilo de cada línea y ajusta también el pie de página. El reparto múltiple de objetos mantiene el contador nativo.

## Inventarios en 1.0.0

En UiScreen y ArtScreen, Scene controla el árbol, el foco y la captura. Un inventario tiene un único dueño de entrada, AbstractContainerScreen. Registra el menú en común y la pantalla en cliente. El servidor valida cada operación. Consulta el [ejemplo compilable](../examples/consumer/src/main/java/demo/MenuExample.java).

### Geometría

El constructor original delega en Margins.DEFAULT (izquierda 7, arriba 19, derecha 7, abajo 7). El nuevo acepta MenuLayout.Margins no negativos tras SlotSkin. Tras super.init(), menuLayout() devuelve una instantánea en unidades GUI con intervalos semiabiertos. Recalcula tras cambios de escala o tamaño.

* menu() es la caja nativa. Su esquina superior izquierda es el origen local. at(x,y,w,h) devuelve una Box absoluta. Un icono empieza en at(slot.x,slot.y,16,16) y SlotSkin recibe un marco de 18 centrado en él.
* panel() incluye márgenes. visible() recorta ese panel a la ventana. available() es la zona de la ventana una vez descontados los márgenes. Usa sus dimensiones para elegir variantes. El recorte no desplaza ranuras ni escala la interacción. Para márgenes pequeños ajusta el título en background.
* Las capas reciben cajas absolutas salvo el cursor local descrito arriba. El fondo precede a los marcos, decorate, widgets nativos con pilas y controles, afterItems y la ayuda personalizada. Minecraft gestiona la extracción del cursor y las ayudas nativas.

### Entrada y recursos

Tras super.init() crea un Node nuevo por addControl(node, area, name, help). Usa button, iconButton, imageButton, checkbox o toggle sin transformaciones ni tamaño propio. El rectángulo absoluto debe estar dentro del menú y separado de todas las ranuras y controles. Reserva también el espacio de los Button convencionales. name es el Component narrable y help admite null. El Button devuelto permite actualizar el mensaje narrado y la visibilidad. Para estados conmutables incluye el valor en el mensaje actualizado.

Minecraft asigna foco mediante tabulador y navegación direccional. Scene.focusControl refleja ese foco en la raíz individual. El hover depende del puntero. La activación sigue la pulsación nativa y omite repeticiones de selección. Evita reenviar eventos a Scene o enviar la acción también al soltar. Usa node.disabled(true) para deshabilitar el control. Con una pila en el cursor se suspenden las acciones del adaptador. El inventario conserva clic, arrastre, división y traslado rápido. Los campos y gestos continuos pertenecen a las interfaces libres.

La pantalla posee las escenas y capas de sus controles y las cierra al reinicializar o salir. Llama siempre a super.init() y super.removed(). Conserva el estado fuera del widget durante la reconstrucción. El consumidor es dueño de los recursos que abre en sus callbacks. No retengas Art ni GuiGraphicsExtractor entre fotogramas. Layers.frame descarta entradas omitidas y atiende recargas. Dentro de decorate usa layers directamente, sin anidar frame. Asigna claves estables y revisiones independientes para progreso y estado. SlotWidget ya lee las pilas sincronizadas. Si el fondo o SlotSkin depende de ellas, incluye sus cambios en artworkRevision(). Una revisión repinta la capa completa.
## Extensiones de 1.1

Las adiciones compatibles de la candidata se describen en [API 1.2](#extensiones-de-12).

| API | Contrato |
|---|---|
| `RichText.wrap(Font, Component, int)` | Mide y ajusta en píxeles lógicos usando la fuente nativa. `Layout` permite dibujar o solicitar tooltip; vuelve a medir al cambiar texto, idioma, fuente o anchura. |
| `NativeControls` | Convierte un nodo de acción nuevo en un `Button`. Regístralo una vez en el anfitrión. No despaches el evento también a `Scene`. Cierra el puente al reconstruir o retirar sus widgets. |
| `Layers.draw(id, g, area, revision, dirty, painter)` | `dirty` usa las mismas coordenadas que `area`. La revisión debe cambiar para aplicar la región. `null` solicita repintado completo. La primera composición y los cambios de geometría, densidad o recursos reconstruyen por completo. |
| `Dial` | Rango real, graduaciones, zonas, arco y aguja optativa. Los ángulos se miden en grados antihorarios desde la derecha. `angle` y `fraction` sirven para pintores propios. |
| `Stages` | El consumidor entrega estados y progreso general e individual, sin inferir transiciones. Eje y pintor configurables. Los iconos son identificadores de recursos; una cadena vacía omite el icono. |
| `Viewport.Transform`, `renderState`, `compose` | Transforma la posición y orientación del modelo, o entrega un estado propio a su renderer registrado. `render` acepta una modificación de la pose del estado extraído, no de la entidad. El estado debe permanecer intacto hasta que se renderice el fotograma. |
| `NativeMenuScreen.LayeredSlotSkin` | Separación optativa de base y resaltado; el realce se acota a su ranura. Los pintores `SlotSkin` existentes conservan su composición completa. |

Alterna comandos del extractor y `Layers` dentro de la composición existente. Si el orden depende de elementos que se solapan, separa los grupos con `g.nextStratum()`; no presupongas orden solo a partir del orden de llamada. Usa el tooltip diferido al final para mantenerlo sobre los widgets y el modelo.
## Extensiones de 1.2

| API cliente | Contrato |
|---|---|
| `boolean NativeControls.removeControl(Button)` | Retira el botón de este puente y libera su `Scene` y sus `Layers`. Devuelve `false` si es ajeno o ya se retiró. El botón queda inerte antes de liberar; si el desmontaje falla, propaga el fallo sin reinsertarlo. Puede llamarse desde la acción. No toca el foco ni las listas de la pantalla. |
| `RichText.wrap(Font, Component, int maxWidth, int lineHeight)` y variante `List<? extends Component>` | Ambos tamaños deben ser positivos. `Layout.lineHeight()` devuelve el interlineado efectivo; `height()` mide una celda por línea, incluso vacía, y `draw()` usa el mismo paso. Las firmas anteriores conservan `font.lineHeight`; los tooltips conservan su espaciado nativo. |
| `GuiEntityRenderState Viewport.entityRenderState(EntityRenderState, Transform, @Nullable ScreenRectangle)` | Construye el estado exacto del PiP nativo con la caja y el zoom del visor. Copia traslación, rotación y cámara si existe; retiene el estado de entidad sin modificar su pose ni luz. Mantén ese estado sin cambios hasta renderizar el fotograma. |

Para secuencias de foco, recorte y composición, consulta las [recetas compilables](COOKBOOK.md#recetas-12).
