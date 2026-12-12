# Componentes de la alpha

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
