# Integración de MCSquad UI 1.0.1

Usa Gradle 9.2.1, Java 25 y un proyecto NeoForge 26.4.0.0-beta para Minecraft 26.4. El [consumidor](../examples/consumer) es un proyecto Gradle separado. No requiere incluir el código fuente de la biblioteca.

## Dependencia Maven

```groovy
repositories {
    maven {
        url = uri("https://raw.githubusercontent.com/wally720/mcsquad-ui/v1.0.1/maven/")
        content { includeGroup 'com.mcsquad' }
    }
}
dependencies {
    implementation 'com.mcsquad:mcsquad-ui:1.0.1'
}
```

La etiqueta contiene un repositorio Maven estático para esa versión exacta. En desarrollo local, desde la raíz de este repositorio ejecuta lo siguiente.

```sh
./gradlew clean build publish
./gradlew -p examples/consumer clean build
./gradlew -p examples/consumer runClient
```

El primer comando publica en build/repository del proyecto. El consumidor usa ese directorio salvo que se pase `-PuiRepo=URL`. F6 abre el ejemplo desde el mundo. En distribución instala ambos mods y declara la dependencia del [descriptor de ejemplo](../examples/consumer/src/main/resources/META-INF/neoforge.mods.toml). No se empaqueta Minecraft ni MCSquad en el JAR. Mantén las referencias a pantallas, entidades de cliente y render en clases de cliente.

## Pintores y capas

El [ejemplo completo](../examples/consumer/src/main/java/demo/Example.java) compone un árbol retenido y un pulso de 28 × 28. Extiende ArtScreen y sobrescribe compose. Llama a super.compose(g) para la escena principal. Después puedes intercalar llamadas a layers.draw y al extractor nativo. Cada clave se usa una vez por extracción. Pasa la misma revisión mientras el contenido siga vigente. Cambia la revisión ante cambios externos, incluidos los temas del consumidor. La posición y la densidad también invalidan una capa. El pintor recibe coordenadas globales. Surface sube la capa entera cuando cambia, así que delimita las animaciones al área que ocupan.

```java
Node accent = Node.button("Probar", this::runDemo).paint((canvas, node, theme) -> {
    int fill = node.pressed() ? theme.edge() : theme.accent();
    canvas.frame(node.bounds(), 6, node.focused() ? theme.ink() : fill, fill);
    canvas.text(node.bounds(), node.caption(), theme.font(), theme.panel(), 1);
});
```

Usa Art para trazados vectoriales cuando el backend sea ArtScreen. Las fuentes y texturas se resuelven por identificador de recurso y se invalidan tras recarga. La reserva predeterminada de Layers es 256 MiB por pantalla. `layers.budget(bytes)` configura el techo estimado de las capas solicitadas por fotograma. `Layers.estimate(box, density)` presupone tres copias RGBA. La presión de memoria reduce la densidad de las capas afectadas y activa `limited()`. Las coordenadas lógicas no cambian. Se reevalúa el presupuesto en cada composición. Dimensiona el conjunto con antelación. Recursos auxiliares, driver y solapamiento transitorio del cambio de escena quedan fuera de esa cuenta. Una capa ausente se libera al finalizar la composición. Se liberan todas al cerrar o recargar.

## Inventario, visor y HUD

- [NativeMenuScreen](../src/main/java/com/mcsquad/ui/client/NativeMenuScreen.java) recibe el menú sincronizado del juego. Para un menú registrado, úsalo en la fábrica de pantalla de ese MenuType con el menú y el inventario que Minecraft entrega. El pintor de slot recibe coordenadas absolutas y hover. Conserva posiciones, widgets, cantidades, tooltip y eventos nativos. Nunca cambies el ItemStack desde ese pintor. El [laboratorio](../src/main/java/com/mcsquad/ui/client/Studio.java) abre el inventario de supervivencia solo si es el menú activo.
- [Viewport](../src/main/java/com/mcsquad/ui/client/Viewport.java) acepta caja, zoom en píxeles lógicos por unidad, yaw y pitch en radianes y fondo ARGB. Usa entity(g, player) para el avatar equipado. Para una entidad recién construida y separada del mundo llama a Viewport.preview una sola vez. Para objetos o bloques con forma de ítem usa item(g, stack) o conserva una ItemEntity de previsualización. render permite sustituir PlayerSkin y la luz empaquetada del estado. El renderer decide si respeta esa luz.
- [Hud](../src/main/java/com/mcsquad/ui/client/Hud.java) conserva una Scene para controles pasivos. Registra su draw en RegisterGuiLayersEvent con un nombre propio. Ancla el nodo raíz, por ejemplo con `anchor(END, START).margin(10)`. Llama a close cuando dejes de mostrarlo. Para notificaciones controla el tiempo de vida desde el propietario.
- [Responsive](../src/main/java/com/mcsquad/ui/Responsive.java) resuelve medidas lógicas. `fixed(180)` limita la caja al espacio disponible. `new Responsive(.2, 80, 160).resolve(width)` da un quinto del espacio con límites. `flow(width, 480, 6, children)` construye fila o columna en el punto de corte y `fit(area, 640, 360)` calcula el factor proporcional. Vuelve a resolver en init o al redimensionar. El layout no cambia la escala global del usuario.

## Validar el consumidor Aurora

[Example](../examples/consumer/src/main/java/demo/Example.java) instala el tema dawn y registra la pantalla con DeferredClientRegister.MenuScreen. F6 muestra ArtScreen, Viewport y un pulso a 15 Hz. F4 monta y desmonta el HUD. [Machine](../examples/consumer/src/main/java/demo/Machine.java) registra el MenuType común. Instala biblioteca y consumidor en ambos lados. Activa exclusivamente en el servidor de QA aislado `-Dstudio.consumer.qa=true`. Desde consola usa `execute as Test115 run ui_bench` con el nombre del jugador. `ui_count` escribe los cuatro recuentos y por jugador nombre, manzanas en inventario, manzanas en cursor y menú abierto. No expongas estos comandos de laboratorio en producción.

El servidor comparte tres entradas de manzanas y una salida precargada por sesión. El cliente construye un contenedor espejo. Mantén mayPlace, quickMoveStack y las reglas del dominio en el menú. El fondo recibe Art y puede combinar máscara, degradado y fuentes empaquetadas. En SlotSkin el Canvas real es Art. En decorate añade indicadores antes del pase nativo. Para ejemplos de anclaje, notificación y aro consulta [ArtDirection](../src/main/java/com/mcsquad/ui/client/ArtDirection.java). Usa los [contratos públicos](API.md) en tus mods.

## Beta.1

El [ejemplo Studio](../src/main/java/com/mcsquad/ui/client/Studio.java) reutiliza el mismo menú con un SlotSkin y un Details por tema. Elige la posición con tooltipBox y pinta el fondo, iconos y texto mediante Art. El ejemplo abrevia las líneas al título y un subtítulo de demostración. Para lore completo recorre las líneas recibidas y ajusta la altura. Usa afterItems para el visor y deja el tooltip en primer plano. Las coordenadas de la cantidad son las del slot e incluyen el margen de un punto. Los pintores no deben enviar paquetes ni cambiar pilas. Los detalles nativos se conservan si details devuelve null.

En un visor llama a `view.render(g, entity, skin, 0xf000f0, sideLight)` para alternar los dos esquemas nativos de luz. La biblioteca registra ModelPass solo en cliente. Mantén el área de recorte y evita dibujar etiquetas de mundo o guías del editor sobre el modelo.

## Lista de adopción

1. Usa la dependencia y el descriptor exactos de esta página. Comprueba el hash con [SHA256SUMS](../artifacts/SHA256SUMS). Para comprobar la etiqueta desde el consumidor ejecuta `./gradlew -p examples/consumer clean build -PuiRepo=https://raw.githubusercontent.com/wally720/mcsquad-ui/v1.0.1/maven/`.
2. Instala el mismo JAR de UI y el mod consumidor en la carpeta mods de los perfiles aislados. El consumidor no incorpora la biblioteca dentro de su JAR. El proyecto de ejemplo es de desarrollo, exclúyelo de producción.
3. Comprueba el registro del menú en dedicado antes de iniciar el cliente. Arranca el cliente sin propiedades para verificar que F7 no abre Studio. En desarrollo añade -Dmcsquad.ui.studio=true a la JVM cliente.
4. Valida un caso de [recetas](COOKBOOK.md), revisa [compatibilidad](COMPATIBILITY.md) y aplica la [migración](MIGRATION.md). Para texto largo y cantidades de cursor consulta [API](API.md).

## Distribución estable

El repositorio Maven está en la etiqueta v1.0.1. La carga de adjuntos a GitHub Releases devolvió HTTP 401. Usa los [archivos oficiales de la etiqueta](../maven/com/mcsquad/mcsquad-ui/1.0.1/) o el [JAR directo](https://raw.githubusercontent.com/wally720/mcsquad-ui/v1.0.1/artifacts/mcsquad-ui-1.0.1.jar). Para una instalación local, descarga la etiqueta y apunta uiRepo al directorio maven extraído.
## Adoptar 1.1 en una pantalla existente

Para compilar la candidata localmente, ejecuta `./gradlew clean build publish` y usa `com.mcsquad:mcsquad-ui:1.1.0-rc.1` desde `build/repository`. El ejemplo independiente ya fija dicha coordenada. No cambies las APIs existentes antes de probar el binario con tu mod.

Para resolver la publicación, cambia el repositorio de esa coordenada a `https://raw.githubusercontent.com/wally720/mcsquad-ui/v1.1.0-rc.1/maven/`. El ejemplo acepta esa URL con `-PuiRepo`. Mantén la estable y la candidata en perfiles distintos.

1. En `Screen.init`, registra los botones devueltos por `NativeControls` con `addRenderableWidget`. Mantén `EditBox` y el listado nativo bajo el mismo dueño de eventos. Cierra el puente antes de crear sus sustitutos y en `removed`.
2. En la extracción, usa `Layers.frame` para los planos rasterizados y llama al renderer original donde corresponda. Aísla el scissor con `try/finally`. Llama a `super.extractRenderState` para extraer los widgets nativos una vez.
3. Usa `RichText` para estilo nativo. No hace falta rasterizar la ficha, las ayudas de objetos ni el estado de Picture-in-Picture en Java2D.
4. Divide fondo e indicadores por revisión. Si cambia solo una región, declara su extensión completa, incluyendo contenido anterior, antialiasing y efectos. Para desenfoques globales o pintores que leen el fondo, conserva el repintado completo.

Para que una pestaña o tarjeta use tu renderer, pasa `NativeControls.Painter` en `addControl`. La devolución de llamada recibe el widget (`isFocused`, `isHovered`, `isActive`) y el nodo de presentación; no debe reenviar clics. Usa `Node.disabled` para sincronizar el estado con el pintor de biblioteca. Para conservar tu PiP, pasa a `Viewport.compose` una fábrica de tu estado registrado; usa el clip entregado y conserva la gestión de recursos en tu renderer. Usa `renderState` si el dispatcher de entidades de Minecraft ya puede presentar tu estado.

La [receta F5](COOKBOOK.md#recetas-11) muestra el ciclo de vida completo. Conserva `UiScreen` o `ArtScreen` si la biblioteca ya posee la entrada de toda la pantalla; usa `NativeMenuScreen` para contenedores sincronizados.
