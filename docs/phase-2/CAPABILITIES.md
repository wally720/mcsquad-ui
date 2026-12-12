# Matriz de capacidades · Fase 2

**V** significa implementada y verificada en el contexto indicado. **P** significa parcialmente implementada o con validación parcial. **N** significa no soportada. **E** significa pendiente de comprobación. Las pruebas de JVM y del cliente se distinguen en [el informe](TEST_REPORT.md).

| Capacidad | Estado | Evidencia y alcance |
|---|---|---|
| Contornos con antialiasing real y radios por esquina | V | [Art](../../src/main/java/com/mcsquad/ui/Art.java), cobertura de alfa en JUnit y [muestra](screenshots/materiales.png) |
| Redondeo del extractor básico | P | Cobertura por fila en Canvas. La ruta con antialiasing completo es Art. |
| Círculo, elipse, arco, trazados libres y grosor | V | [Anillos y biseles](screenshots/futurista.png), [elipse](screenshots/materiales.png) y [torres](screenshots/medieval.png) |
| Traslación, escala y rotación visual | V | [Entrada del emblema](recordings/temas.mp4) y prueba layersAndBlur |
| Degradados lineales y radiales | V | [Muestra](screenshots/materiales.png) |
| Sombras internas y externas | V | JUnit shadowsRespectMask y composición de [tarjetas](screenshots/moderna.png) |
| Máscara alfa y composición de capas | V | [Flor recortada](screenshots/moderna.png), SrcIn y SrcOver. Alfa por primitiva. |
| Desenfoque gaussiano | V | [Modal con copia de la interfaz](screenshots/tipografia-gui4.png), convolución separable |
| Iluminación | P | [Halo activo](screenshots/deslizador.png) e [inactivo](screenshots/deshabilitado.png). Gradiente radial, sin cálculo físico. |
| Bloom HDR y desenfoque del mundo | N | La superficie solo recibe datos de su propia interfaz |
| Texturas e iconos de alta resolución | V | Emblemas de 256² generados por trazados en Insignia, [GUI 4](screenshots/futurista-gui4.png) |
| Nueve segmentos | V | [Marco medieval](screenshots/medieval-gui4.png) y prueba de conservación de esquinas |
| Filtro de imagen | V | Vecino y bilineal en [iconos contiguos](screenshots/materiales.png) y JUnit. El blit final de ArtScreen emplea lineal. |
| TTF y tipografía suavizada | V | DejaVu Sans, Serif y Sans Mono desde ResourceManager en las tres vistas |
| OTF | P | [Sonda de JVM](FontProbe.java) con Latin Modern Roman. Sin prueba en un pack del cliente. |
| Alineación horizontal y vertical, métricas, espaciado, interlineado, jerarquías | V | Art.Type y textLayout, [muestra](screenshots/tipografia-gui4.png) |
| Multilínea, ajuste y elipsis | V | Pruebas de medición, corte y salto en JUnit. Ajuste al ancho en [formato compacto](screenshots/compacto-960x720-gui3.png) |
| Español | V | [Texto real](screenshots/tipografia-gui4.png) y comprobación de glifos |
| Curvas, interpolaciones y reloj independiente de frames | V | Motion y timeNotFrames prueban resultados por instante. Sin garantía de fluidez. |
| Entrada, salida, posición, escala, rotación, opacidad, color y hover | V | [Confirmación](recordings/confirmacion.mp4) y [temas](recordings/temas.mp4) |
| Partículas reutilizables | V | Motion.particles en la demo y toggle [desactivado](screenshots/compacto-960x720-gui3.png) |
| Dialog, Tabs, Dropdown, Toggle, Checkbox, Slider, Tooltip, Toast, CircularProgress, ImageButton | V | [Catálogo por control](../COMPONENTS.md), interacción y capturas |
| Normal, hover, pulsado, foco, seleccionado y deshabilitado | V | [Secuencia de QA](TEST_REPORT.md) y VisualRegressionTest |
| Mutación y preservación de foco | V | dynamicTreeKeepsFieldAndFocus y modalRestoresFocus |
| Presión de espacio, invalidación y recorte | V | overflowReservesLast, stressAndInvalidation y pruebas históricas |
| Entrada rápida tras obtener foco | V | [Antes](screenshots/antes-entrada.png) y [después](screenshots/primer-caracter.png), dos escalas |
| Cierre de recursos y caché de superficie | P | Código de Surface y cierre normal. Sin ensayo prolongado de memoria. |
| Carga del servidor dedicado y MCSquad 3.22.0 | V | [Registro](execution.txt) |
| Rendimiento con GPU física y multijugador | E | [Condiciones de medición](PERFORMANCE.md) |
