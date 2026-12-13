# Guía de rendimiento para consumidores

## Elegir la unidad de dibujo

| Situación | Ruta recomendada | Qué verificar |
|---|---|---|
| Panel estable | ArtScreen y escena retenida | Tras la carga, cero envíos si no cambian foco, textos, escala ni recursos. |
| Pulso de 28 × 28 | Layers.animate con frecuencia acotada | A GUI 3 son 28 224 bytes por actualización RGBA. El intervalo real depende de los cuadros disponibles. |
| Icono que se desplaza | Retener coordenadas locales y trasladar la pose del extractor | Restaurar la pose incluso si falla el pintor. Para controles interactivos sincronizar con Node.layeredTransform. |
| Lista de miles de filas | virtualList con proveedor por índice | Contar nodos montados y medir el coste de crear filas durante scroll. |
| Modelo 3D | Viewport y fondo en capas independientes | El pase de entidad se ejecuta aunque Art no suba píxeles. |
| HUD simultáneos | Un Hud por propietario y ancla | Verificar que no compitan por el mismo espacio y liberar cada instancia al salir. |

## Presupuesto

La reserva de una capa representa tres copias RGBA. Una caja de 640 × 360 a GUI 3 necesita 24 883 200 bytes. Layers reserva por defecto 256 MiB por propietario y conserva margen para capas sucesivas. Suma las instancias, incluyendo el primer plano del menú. La reserva no limita la memoria total, texturas de Minecraft, fuentes, imágenes decodificadas o buffers del driver. Revisa limited() y ajusta capas o densidad. Mantén identificadores de recursos acotados para evitar expulsiones continuas.

## Transferencias

[Surface](../src/main/java/com/mcsquad/ui/client/Surface.java) conserva la textura si la revisión sigue vigente. Cuando se invalida, Art vuelve a rasterizar la superficie completa del pintor. La optimización parcial afecta al envío al dispositivo.

- Sin una carga previa válida se transfiere la superficie completa. Ocurre al crearla, redimensionarla, recargar recursos o reintentar después de un error de carga.
- Por debajo de 65 536 píxeles físicos se transfiere toda la superficie invalidada, incluso si los píxeles resultan idénticos.
- Desde 65 536 píxeles inclusive y con una carga válida, Pixels.changed compara el búfer por franjas de ancho completo y hasta 64 filas. Se envían solo las franjas con diferencias. Un único píxel puede activar una franja entera. Si cambian todas se envía el total en varias llamadas.

Usa revisiones de contenido, evita relojes como revisión global y agrupa partículas que comparten atlas. Un reloj sí es apropiado para calcular una pose o un valor animado.

## Medir antes de adoptar

1. Fija JAR, mods, perfil, distancia, cámara, escala, opciones gráficas y carga de fondo. Separa inicio, estado estable y cambios de pantalla.
2. Activa Studio solo en desarrollo. F10 guarda studio.csv en el directorio de trabajo, hasta 10 000 registros. Para métricas de depuración añade -Dmcsquad.ui.metrics=true. En vistas combinadas los deltas son globales y se deben atribuir a la composición completa.
3. Revisa mediana, p95, memoria y superficies. Una transferencia de cero bytes no equivale a tiempo de GPU cero. Consulta la [comparación](beta2/RESULTS.md) y el [método reproducible](beta2/PROTOCOL.md).
4. Prueba redimensionado, F3+T, apertura, cierre y reconexión. La expectativa de cero superficies al salir solo aplica si no hay otros propietarios visibles. Las pruebas de GPU física y sesiones prolongadas del HUD quedan como seguimiento opcional. No se realizaron para 1.0.0.
