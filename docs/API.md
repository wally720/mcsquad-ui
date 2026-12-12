# API de desarrollo

Añade el JAR de la alpha a las dependencias del entorno NeoForge del consumidor y carga el mod `mcsquad_ui` al ejecutar. Para un proyecto Gradle local puedes usar `implementation files('libs/mcsquad-ui-0.2.0-alpha.1.jar')`. Mantén la apertura de pantallas en el hilo cliente.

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
- `Surface.draw` omite la subida cuando coinciden tamaño y revisión. ArtScreen cambia de revisión en cada extracción por defecto. Una vista estática puede sobrescribir `revision()` e incrementarla al cambiar cualquier valor, hover, foco, tamaño o recurso. El consumidor que cree directamente una Surface debe cerrarla.
