# API de desarrollo

Añade el JAR de la alpha a las dependencias del entorno NeoForge del consumidor y carga el mod `mcsquad_ui` al ejecutar. Para un proyecto Gradle local puedes usar `implementation files('libs/mcsquad-ui-0.1.0-alpha.1.jar')`. Mantén la apertura de pantallas en el hilo cliente.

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

Las coordenadas son unidades GUI. Minecraft aplica la escala de ventana. `size(w,h)` limita la caja al espacio disponible. Cero indica reparto flexible. En filas y columnas se descuentan márgenes, huecos y tamaños explícitos, y el resto se reparte entre hijos flexibles. Los tamaños fijos excesivos pueden agotar el espacio de los últimos hijos. Usa `scrollView` si deben seguir accesibles.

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

`style` transforma el tema heredado por un subárbol. `paint` reemplaza el dibujo local y tiene prioridad sobre `Theme.painters()` por tipo y el pintor predeterminado. Usa `theme.paint(canvas,node)` para delegar en el dibujo base. Los hijos se dibujan después. `Canvas` ofrece ARGB, degradado vertical, textura completa, texto centrado, recorte y formas con intervalos horizontales por línea. `MinecraftCanvas.graphics()` permite una extensión nativa desde el adaptador cliente. Consulta la [demo completa](../src/main/java/com/mcsquad/ui/client/Demo.java).
