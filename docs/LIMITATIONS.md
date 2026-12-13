# Límites de 1.0.0-beta.2

- La beta está sujeta a revisión independiente. La certificación de producción requiere medir en GPU física y completar dos horas de HUD. No se ejecutaron en esta fase.
- El cliente de QA usa Vulkan por CPU. El heap incluye Minecraft y otros mods. La memoria nativa contabilizada corresponde a superficies de UI. Las cifras de VRAM son estimaciones. No hay medición de finalización de comandos en GPU.
- El motor usa java.desktop. Las fuentes necesitan glifos para los idiomas del consumidor. TextRows evita cortar pares UTF-16, sin garantizar segmentación de todos los grupos de grafemas. El tooltip de ejemplo toma texto y color por línea. Formato mixto en una misma línea, imágenes de bundles, componentes de terceros y estilos interactivos requieren pintor específico o tooltip nativo.
- El campo de texto es de una línea. No hay garantía de accesibilidad completa, narración por componente, soporte universal de IME ni equivalencia entre métricas de Java2D y Minecraft.
- El resaltado artístico puede seguir una silueta. El área de interacción nativa del inventario es rectangular. El objeto transportado conserva el contador nativo al navegar con teclado o distribuir en varios slots. La prioridad de la rueda nativa se conserva.
- El visor usa esquemas de luz predefinidos. El contraste del fondo no altera normales, shaders ni brillo del material. No se certifican renderizadores de terceros.
- Los presupuestos son por propietario y las cachés tienen límite de entradas. No se garantiza recuperación ante agotamiento del proceso. Las mutaciones deben ocurrir en el hilo cliente. No todos los setters comprueban el hilo automáticamente.
- El ejemplo de máquina comparte stock solo durante una sesión y expone comandos únicamente para QA local. Las pruebas funcionales no abarcan tráfico malicioso, persistencia ni todas las combinaciones de mods.
