package com.mcsquad.ui.client;

import static com.mcsquad.ui.Node.*;

import com.mcsquad.ui.*;

import java.util.*;

final class Catalog {
    static final String[] names =
            "Button IconButton Label Panel Image TextField Card ScrollView ProgressBar Dialog Tabs Dropdown Slider Toggle Checkbox ImageButton Tooltip Toast CircularProgress"
                    .split(" ");
    static final String[] examples = {
        "button(\"Abrir\", action)",
        "iconButton(id, \"Sol\", action)",
        "label(\"Hola\")",
        "panel(label(\"Panel\"))",
        "image(id)",
        "textField(\"Nombre\", s -> {})",
        "card(label(\"Tarjeta\"))",
        "virtualList(5000, 18, i -> label(\"Fila \" + i))",
        "progressBar(() -> .72)",
        "dialog(label(\"Hola\"))",
        "tabs(List.of(\"A\", \"B\"), i -> {})",
        "dropdown(List.of(\"A\", \"B\"), i -> {})",
        "slider(.5, v -> {})",
        "toggle(\"Luz\", true, v -> {})",
        "checkbox(\"Luz\", true, v -> {})",
        "imageButton(id, \"Sol\", action)",
        "tooltip(owner, \"Ayuda\")",
        "toast(\"Guardado\")",
        "circularProgress(() -> .72)"
    };

    static Node make(int i, Runnable action, java.util.function.DoubleSupplier value) {
        var options = List.of("Brisa", "Luna");
        return switch (i) {
            case 0 -> button("Activar", action);
            case 1 -> iconButton("sigil", "Sol", action);
            case 2 -> label("Hola, viajero");
            case 3 -> panel(label("Panel"));
            case 4 -> image("sigil");
            case 5 -> textField("Escribe aquí", v -> {});
            case 6 -> card(label("Tarjeta"));
            case 7 -> virtualList(5000, 18, j -> button("Fila " + j, action));
            case 8 -> progressBar(value);
            case 9 -> button("Abrir diálogo", action);
            case 10 -> tabs(options, j -> action.run());
            case 11 -> dropdown(options, j -> action.run());
            case 12 -> slider(.5, j -> action.run());
            case 13 -> toggle("Luz", true, j -> action.run());
            case 14 -> checkbox("Luz", true, j -> action.run());
            case 15 -> imageButton("sigil", "Sol", action);
            case 16 -> button("Pasa el ratón", action);
            case 17 -> button("Notificar", action);
            case 18 -> circularProgress(value);
            default -> throw new IllegalArgumentException();
        };
    }
}
