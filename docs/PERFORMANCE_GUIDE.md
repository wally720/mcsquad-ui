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

La invalidación de un pintor vuelve a rasterizar su superficie. A partir de 65 536 píxeles, la comparación con el búfer nativo limita las subidas a franjas de 64 filas. La primera carga, la recarga y cambios de tamaño requieren una carga nueva. Usa revisiones de contenido, evita relojes como revisión global y agrupa partículas que comparten atlas. Un reloj sí es apropiado para calcular una pose o un valor animado.

## Medir antes de adoptar

1. Fija JAR, mods, perfil, distancia, cámara, escala, opciones gráficas y carga de fondo. Separa inicio, estado estable y cambios de pantalla.
2. Activa Studio solo en desarrollo. F10 guarda studio.csv en el directorio de trabajo, hasta 10 000 registros. Para métricas de depuración añade -Dmcsquad.ui.metrics=true. En vistas combinadas los deltas son globales y se deben atribuir a la composición completa.
3. Revisa mediana, p95, memoria y superficies. Una transferencia de cero bytes no equivale a tiempo de GPU cero. Consulta la [comparación](phase-4/PERFORMANCE.md) y el [método reproducible](phase-4/qa/replay.md).
4. Prueba redimensionado, F3+T, apertura, cierre y reconexión. La expectativa de cero superficies al salir solo aplica si no hay otros propietarios visibles. Para producción faltan GPU física y el ensayo prolongado del HUD.
