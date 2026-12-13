# Ayudas del inventario Brisa

Capturas del cliente real en GUI 3. Abrir cada imagen para ver los píxeles originales.

| Estado | 1.0.0-beta.1 | 1.0.0-beta.2 |
|---|---|---|
| Nombre, encantamientos y descripción | ![Antes](images/tooltip-beta.png) | ![Después](images/tooltip-fix.png) |
| Atributos tras desplazar la rueda | ![Antes](images/attributes-beta.png) | ![Después](images/attributes-fix.png) |
| Ventana 960 × 720 | ![Antes](images/compact-beta.png) | ![Después](images/compact-fix.png) |

El nombre cian y los grises heredados de Minecraft perdían contraste sobre el fondo claro. [Theme.tooltipColor](../API.md#color-de-texto-en-ayudas-de-inventario) permite al pintor conservar el color legible o aproximarlo a su tinta. Studio aplica la adaptación por línea antes de distribuir el texto y también al pie. Se mantiene la paginación y la ruta nativa del reparto múltiple.

[TooltipContrastTest](../../src/test/java/com/mcsquad/ui/TooltipContrastTest.java) comprueba los 16 colores de chat y el acento sobre 101 posiciones de cada uno de los tres fondos. El mínimo de 4,5 a 1 se comprueba en los colores opacos de entrada. Los píxeles suavizados de los bordes de las letras mezclan texto y fondo. El ensayo no certifica cada píxel ni todas las combinaciones de temas de terceros.
