# Límites de 1.0.0

## Criterios de publicación

Para 1.0.0 se exigieron la revisión favorable de RC.1, la equivalencia funcional de los JAR, compilación limpia, pruebas automatizadas, verificación SHA-256 y consumo independiente desde Maven. Consulta los [resultados](RELEASE-1.0.0.md).

## Limitaciones conocidas

- La medición en GPU física y las sesiones prolongadas de HUD no se realizaron en esta fase. Por decisión del responsable del proyecto, son seguimiento opcional y no condicionan la publicación estable.
- El cliente de QA usa Vulkan por CPU. El heap incluye Minecraft y otros mods. La memoria nativa contabilizada corresponde a superficies de UI. Las cifras de VRAM son estimaciones. No hay medición de finalización de comandos en GPU.
- El motor usa java.desktop. Las fuentes necesitan glifos para los idiomas del consumidor. TextRows evita cortar pares UTF-16, sin garantizar segmentación de todos los grupos de grafemas. El tooltip de ejemplo toma texto y color por línea. Formato mixto en una misma línea, imágenes de bundles, componentes de terceros y estilos interactivos requieren pintor específico o tooltip nativo.
- El campo de texto es de una línea. No hay garantía de accesibilidad completa, narración por componente, soporte universal de IME ni equivalencia entre métricas de Java2D y Minecraft.
- El resaltado artístico puede seguir una silueta. El área de interacción nativa del inventario es rectangular. El objeto transportado conserva el contador nativo al navegar con teclado o distribuir en varios slots. La prioridad de la rueda nativa se conserva.
- El visor usa esquemas de luz predefinidos. El contraste del fondo no altera normales, shaders ni brillo del material. No se certifican renderizadores de terceros.
- Los presupuestos son por propietario y las cachés tienen límite de entradas. No se garantiza recuperación ante agotamiento del proceso. Las mutaciones deben ocurrir en el hilo cliente. No todos los setters comprueban el hilo automáticamente.
- El ejemplo de máquina comparte stock solo durante una sesión y expone comandos únicamente para QA local. Las pruebas funcionales no abarcan tráfico malicioso, persistencia ni todas las combinaciones de mods.

## Alcance de 1.0.0

El adaptador cubre acciones discretas. Los editores, desplegables y deslizadores que requieren captura continua siguen en UiScreen o ArtScreen. La narración de un control integrado usa el nombre y la ayuda nativos proporcionados por el mod. No interpreta imágenes ni texto pintado. El consumidor debe reservar el espacio de cualquier Button propio y recrear sus controles cuando cambie la geometría. Los márgenes no amplían el área de clic del inventario.

Cada invalidación sigue afectando a la capa completa. El riesgo de rendimiento de beta.2 se conserva como seguimiento, sin bloqueo de la publicación estable ni nueva campaña en esta fase.
