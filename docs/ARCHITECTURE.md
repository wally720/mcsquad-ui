# Arquitectura 0.3.0-alpha.1

[Integración, capas y API nativa](INTEGRATION.md) · [Studio](phase-3/TEST_REPORT.md) · [Capacidades](phase-3/CAPABILITIES.md)

La plataforma de referencia es Minecraft 26.4 con NeoForge 26.4.0.0-beta, Java 25 y Gradle 9.2.1. MCSquad 3.22.0 se incluye en las pruebas de convivencia, fuera de las dependencias de la biblioteca.

## Del evento al fotograma

1. [Node](../src/main/java/com/mcsquad/ui/Node.java) conserva los datos visuales y la relación padre-hijo. El consumidor añade o retira subárboles desde el hilo de interfaz, entre recorridos. Los proveedores de texto y progreso deben permanecer libres de efectos secundarios.
2. [Scene](../src/main/java/com/mcsquad/ui/Scene.java) mantiene el orden de dibujo y foco. Inserciones y retiradas reconstruyen el índice. Al retirar un nodo se desmontan primero sus descendientes y se descartan las capturas y el foco retirados. Los nodos conservados mantienen su identidad. Una ventana modal bloquea los controles inferiores. El desplegable se pinta al final.
3. [Layout](../src/main/java/com/mcsquad/ui/Layout.java) calcula cajas completas e intersecciones visibles semiabiertas. Un cambio geométrico invalida los ancestros. Con la misma ventana y la raíz limpia se omite el recorrido. Al faltar espacio se comprimen proporcionalmente los tamaños y se reserva una unidad por hijo mientras sea posible. Un contenedor desplazable puede exceder el alto.
4. [Theme](../src/main/java/com/mcsquad/ui/Theme.java) y pintores por nodo y tipo separan aspecto e interacción. El orden de resolución es pintor local, pintor del tema y dibujo base. [Motion](../src/main/java/com/mcsquad/ui/Motion.java) evalúa tiempo absoluto. El consumidor conserva el reloj y la política de movimiento.
5. [UiScreen](../src/main/java/com/mcsquad/ui/client/UiScreen.java) conecta teclado, ratón y EditBox. El editor recibe el valor antes de instalar el receptor. En el modo nativo Minecraft dibuja la edición. En el modo gráfico la vista presenta el valor mediante sus propias fuentes.

## Elección del pipeline

Se revisaron las fuentes parcheadas de `GuiGraphicsExtractor`, `OverlayTexture`, `SamplerCache`, `NativeImage` y `TextureManager` de la plataforma fijada. El extractor resuelve texto nativo, scissor, rectángulos y blits. Para contornos arbitrarios, fuentes vectoriales, máscaras y convolución se eligió Java2D del JDK. Evita introducir otra dependencia gráfica. El coste de la rasterización y transferencia se detalla en [rendimiento](phase-2/alpha-2/PERFORMANCE.md).

- [MinecraftCanvas](../src/main/java/com/mcsquad/ui/client/MinecraftCanvas.java) sigue disponible para el extractor directo. Las esquinas por franjas aplican alfa de cobertura en la frontera.
- [Art](../src/main/java/com/mcsquad/ui/Art.java) dibuja en ARGB con antialiasing de contornos y texto, composición SrcOver y transformaciones locales. [ArtScreen](../src/main/java/com/mcsquad/ui/client/ArtScreen.java) carga recursos mediante ResourceManager y mantiene cachés por pantalla. Se rasteriza a la escala GUI efectiva. El evento AddClientReloadListenersEvent registra un oyente que incrementa la generación al recargar. En la siguiente extracción se cierran superficies y se descartan las fuentes, imágenes y derivados anteriores.
- [Surface](../src/main/java/com/mcsquad/ui/client/Surface.java) mantiene BufferedImage, NativeImage, GpuTexture RGBA8 y su vista. Usa los flags de copia y muestreo empleados por OverlayTexture. En la beta actual un cambio de revisión vuelve a pintar la superficie. El encoder usa writeToTexture para transferirla entera o por franjas según el [criterio de envío](PERFORMANCE_GUIDE.md#transferencias). GuiGraphicsExtractor compone el blit. Un cambio de tamaño recrea las reservas. Al retirar la pantalla se cierran vista, textura e imagen nativa. El sampler pertenece al caché de Minecraft.
- La entrada común solo declara el mod. El suscriptor de demo se limita al cliente y requiere una propiedad. El servidor no instancia la superficie.

## Procedencia y límites

De la [matriz](audit/COMPONENT_MATRIX.md) y [auditoría técnica](audit/TECHNICAL_AUDIT.md) se conservan las cajas compartidas de Instacraft, la separación de estados de SquadButton y la composición con EditBox de Market y Skins. La lista de hijos mixtos tiene su propio recorte. Inventarios, red y lógica de negocio siguen en los consumidores. [Limitaciones](phase-2/alpha-2/TEST_REPORT.md#límites).

## Puente de inventario

[NativeMenuScreen](../src/main/java/com/mcsquad/ui/client/NativeMenuScreen.java) conserva el despacho de AbstractContainerScreen y sus SlotWidget. Cada acción optativa tiene un único Button, una Scene de raíz individual y una capa que pertenece al botón. El widget aporta navegación, narración y tooltip. La escena refleja el foco para pintar. [MenuLayout](../src/main/java/com/mcsquad/ui/MenuLayout.java) calcula los límites a partir de la posición que Minecraft resolvió durante init. El [contrato de inventario](API.md#inventarios-en-rc1) explica la secuencia de dibujo y cierre.
