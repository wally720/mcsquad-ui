# Arquitectura del núcleo 0.1.0-alpha.1

La plataforma de referencia usa Minecraft 26.4, NeoForge 26.4.0.0-beta, Java 25 y Gradle 9.2.1. MCSquad 3.22.0 se usa para validar convivencia. La biblioteca puede arrancar sola.

## Flujo de una pantalla

1. El mod crea un árbol de [Node](../src/main/java/com/mcsquad/ui/Node.java) con hijos fijos y valores leídos mediante proveedores. Un nodo tiene un único padre. Las acciones pertenecen al consumidor.
2. [UiScreen](../src/main/java/com/mcsquad/ui/client/UiScreen.java) monta una [Scene](../src/main/java/com/mcsquad/ui/Scene.java) en el primer `init`. Al redimensionar se mantiene la instancia. El desmontaje ocurre en orden inverso al montaje y libera los editores.
3. [Layout](../src/main/java/com/mcsquad/ui/Layout.java) distribuye la caja lógica de la pantalla. Cada nodo conserva sus límites completos y la intersección visible con sus ancestros. Se recalcula en cada extracción y al desplazar. El coste de recorrer y posicionar es lineal en el tamaño del árbol.
4. La escena busca controles de delante hacia atrás en orden inverso de dibujo. La pulsación captura un único destino. La liberación solo lo activa sobre el mismo control. Tab recorre el orden de construcción y ajusta los ancestros desplazables. El teclado del campo se delega a `EditBox`.
5. Cada nodo resuelve su tema, abre un recorte rectangular, pinta y recorre sus hijos. Un bloque `finally` restaura el recorte. [MinecraftCanvas](../src/main/java/com/mcsquad/ui/client/MinecraftCanvas.java) traduce las llamadas a `GuiGraphicsExtractor` de 26.4. Las referencias a recursos son identificadores.

## Decisiones de reutilización

La [matriz histórica](audit/COMPONENT_MATRIX.md) y la [auditoría técnica](audit/TECHNICAL_AUDIT.md) motivaron estas adaptaciones.

| Origen | Aplicación en el núcleo |
|---|---|
| Instacraft, DisposicionDeInstacraft.Caja y Rejilla | Límites semiabiertos compartidos por dibujo y ratón. Intersección en ambos ejes y reparto del resto de píxeles en la rejilla. |
| Skins, SquadButton | Selección visual por estado, desacoplada de las texturas y el sonido del mod. |
| Market, NumericEditBox y Skins, SkinRenameScreen | Composición con EditBox sin borde. Los filtros comerciales quedan fuera. |
| Skins, SkinList | El caso de contenido mixto necesita hijos arbitrarios. ScrollView organiza una columna con recorte, sin depender de entradas de una lista seleccionable. |

El punto de entrada común solo declara el mod. El suscriptor de demostración está limitado a Dist.CLIENT y requiere una propiedad explícita. El núcleo desconoce mundos, inventarios y red. El servidor conserva la autoridad sobre cualquier operación de los consumidores.

## Alcance

Reemplazar la estructura exige crear otra escena y conservar explícitamente el estado deseado. El layout no calcula medidas intrínsecas de texto. Los fondos por franjas aumentan el número de comandos de dibujo. No se ha medido el coste en listas masivas. Véanse [API](API.md) y [validación](phase-1/TEST_REPORT.md).
