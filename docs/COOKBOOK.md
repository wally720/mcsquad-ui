# Recetas compilables para Codex

El [proyecto independiente](../examples/consumer) resuelve la biblioteca publicada. Sus clases son la fuente compilable de estos ejemplos. Todos los métodos de pantalla se llaman en cliente y devuelven una instancia nueva. Desde un manejador de teclado que se ejecute en cliente se puede abrir una receta así

```java
Minecraft.getInstance().gui.setScreen(Recipes.phone(this::contacts, this::notes));
```

Ese fragmento de conexión presupone que el consumidor aporta ambos métodos. Las fábricas completas están en [Recipes.java](../examples/consumer/src/main/java/demo/Recipes.java). Para cada caso se indica el contrato del consumidor.

| Resultado | Ejemplo compilado | Adaptación |
|---|---|---|
| Pantalla convencional | Recipes.conventional | Proporciona Runnable de aceptación. UiScreen gestiona teclado y ratón. |
| Aplicación de móvil | Recipes.phone | Dos acciones abren secciones. El tema dawn define tipografía y colores. |
| Catálogo de equipamiento | Recipes.equipment | Pasa lista y callback por índice. Se copian las pilas al abrir. Mantén el identificador del dominio en tu modelo. |
| Editor de personaje | Recipes.character | Campo de nombre y deslizador de giro. Guarda mediante Consumer. El visor lee el jugador local, sin cambiarlo. |
| Lista virtualizada | Recipes.equipment | virtualList crea las filas visibles con altura 22. Un índice no identifica permanentemente un nodo. Guarda selección y texto fuera de las filas. |
| Máquina | [Machine](../examples/consumer/src/main/java/demo/Machine.java) y [Example.Keys.bind](../examples/consumer/src/main/java/demo/Example.java) | Registra el tipo común y la fábrica cliente por separado. Implementa reglas y persistencia solo en el servidor. |
| HUD | Example.Keys.register y logout | F4 alterna una tarjeta inferior derecha. Una instancia por propietario. El identificador de capa debe ser único. |
| Animación | Example.Screen.compose | F6 abre una pantalla con modelo y pulso local a 15 Hz. Cambia solo el área del pulso. |
| Identidades independientes | Example.Keys.dawn y Recipes.equipment | Combina un tema con OTF y otra paleta en pantallas distintas. No hay registro de tema global obligatorio. |

Para un aviso temporal añade Node.toast al panel de una pantalla y retíralo al vencer el plazo en tu código de cliente. Para un HUD de varias capas usa Hud.Overlay y omite el aviso en la siguiente composición. La biblioteca libera la capa omitida. Para atributos, encantamientos y texto extenso implementa Details.tooltipPage y conserva el orden de las líneas entregadas por Minecraft. Consulta [API](API.md) para paginación y arrastre.

Compila las recetas desde la raíz con `./gradlew publish` y luego `./gradlew -p examples/consumer clean build`. Solo F4, F6 y el menú de prueba están conectados a entradas del ejemplo. Las demás fábricas son ejemplos compilados sin atajos adicionales.

## Inventario adaptable

[MenuExample](../examples/consumer/src/main/java/demo/MenuExample.java) aplica Theme y SlotSkin, reserva espacio para un toggle y omite el control opcional si queda recortado. Art.Type pinta el estado. Las capas de estado y porcentaje cambian por separado, como en la paila de Café de Origen. La entrada y la salida siguen sincronizadas por Machine. En la fábrica de Example puedes devolver `new MenuExample(menu, inv, title, () -> 50)` y después sustituir el porcentaje de muestra por el dato sincronizado.
## Recetas 1.1

El [consumidor Maven](../examples/consumer/src/main/java/demo/HybridRecipe.java) abre con **F5** desde un mundo. **Workshop** usa un dial de aguja y una banda de etapas. **Archive** compone una ficha enriquecida con el avatar nativo. **Step** mueve el indicador sin invalidar la placa. **Tab** navega entre botones y el editor nativo. La ayuda del botón muestra el `Component` original.

En el cliente de desarrollo de la biblioteca, abre **F7 → Laboratorio 1.1**. Cambia **Identity** para comparar el taller de esmalte y el códice de cobre, **Panelera / V60** para cambiar las etapas y **Advance** para animar la aguja. Los valores y estados son datos de demostración, no temporizadores de recetas.

1. Para un dial estático usa `Dial.paint`; para animarlo calcula el valor con `Dial.interpolate` y una `Motion` acotada.
2. Para etapas usa `Stages.paint`. Pasa `OptionalDouble.empty()` cuando no exista progreso. Cambia el eje o el pintor para adaptar la presentación.
3. Para una ficha nativa usa `RichText.wrap`, luego `draw` o `tooltip`. Conserva la ruta original de tooltip de objetos si el contenido depende del motor o de otros mods.
4. Para integrar sin sustituir una pantalla existente, registra los controles nativos junto a sus widgets y llama a `Layers.frame` durante su extracción. Deja que el anfitrión decida el orden de dibujo.

## Recetas 1.2

El [ejemplo compilable](../examples/consumer/src/main/java/demo/HybridRecipe.java) (**F5**) muestra los tres cambios:

1. **Dismiss** solicita la retirada desde su acción. En `Screen.tick()`, fuera del recorrido de eventos, llama a `clearFocus()` si `getFocused() == button`, luego a `removeWidget(button)` y finalmente a `controls.removeControl(button)`. Si necesitas mantener la navegación, asigna el foco a un widget sobreviviente. No desmontes las listas desde la acción: el despacho de ratón aún puede asignar foco al botón al regresar del callback.
2. `RichText.wrap(font, card, width, 11)` mantiene los estilos y usa 11 píxeles lógicos entre líneas. Usa `layout.height()` para reservar espacio y `layout.draw(...)` dentro del scissor de la ficha.
3. **Archive** muestra el avatar con `view.compose(g, (v, clip) -> v.entityRenderState(state, transform, clip))`. El estado preparado conserva luz empaquetada y pose. Usa `view.transform(alturaDelModelo)` o tu propio encuadre.
