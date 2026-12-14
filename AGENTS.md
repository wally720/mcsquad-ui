# Guía para Codex · MCSquad UI 1.x

La estable 1.1.0 conserva las clases y los recursos funcionales de su candidata. Consulta el [informe de promoción](docs/RELEASE-1.1.0.md) antes de reutilizar su evidencia. AWP 1.3.0 cerró la fase 6. Para adoptar la candidata 1.2 consulta las [recetas](docs/COOKBOOK.md#recetas-12): retira widgets entre recorridos, conserva el estilo nativo y usa el PiP nativo cuando no necesites el pase de luz de UI.

1. Identifica el lado de ejecución. Registra MenuType y reglas en código común. Mantén pantallas, teclas, fuentes, modelos y HUD en clases cliente. Usa Java 25, Gradle 9.2.1 y la matriz de [compatibilidad](docs/COMPATIBILITY.md).
2. Lee [integración](docs/INTEGRATION.md) y elige una [receta compilada](docs/COOKBOOK.md). Para widgets nativos usa UiScreen. Para arte suavizado usa ArtScreen. Para contenedores usa NativeMenuScreen. Para elementos pasivos usa Hud. No copies Surface, ModelPass, Studio ni menús de demostración en el consumidor.
3. Crea un árbol nuevo por propietario. Actualiza en el hilo cliente entre recorridos. Para cambios externos llama a invalidate. Mantén claves de capa estables y animaciones acotadas. Cierra cada HUD al quitarlo y al desconectar. No envíes paquetes ni modifiques pilas desde un pintor.
4. Elige identidad por mod con Theme, Node.style y paint. Conserva fuentes y licencias propias. Para cambiar el contraste del visor usa Viewport.backdrop. Para luz usa el pase del modelo. Revisa [límites](docs/LIMITATIONS.md) antes de ofrecer una capacidad.
5. Para cambiar la biblioteca ejecuta `./gradlew build publish` y `./gradlew -p examples/consumer clean build`. Antes de publicar prueba el JAR exacto como indica [QA](docs/RELEASE-1.0.0.md). Verifica hashes, enlaces, lado dedicado y resolución Maven por etiqueta. No sustituyas una versión publicada.
6. Los consumidores no necesitan Studio ni el agente de medición. Activa Studio solo en perfiles aislados. Mantén studio.consumer.qa fuera de producción. Revisa [presupuesto y medición](docs/PERFORMANCE_GUIDE.md) antes de optimizar. La revisión de RC.1 fue favorable. Conserva el contrato público de 1.x.
7. Para inventarios consulta [MenuExample](examples/consumer/src/main/java/demo/MenuExample.java) y el [contrato](docs/API.md#inventarios-en-100). Reserva zonas sin ranuras, crea controles tras super.init() y conserva una sola vía de acción. Compara con los resultados de Café de Origen en [5.3](docs/rc1/RESULTS.md).
8. Para 1.1 consulta las [recetas](docs/COOKBOOK.md#recetas-11) y el [registro](docs/CONSUMERS.md). En pantallas libres, registra cada widget una sola vez y conserva el renderer del consumidor. Usa texto nativo para estilos y glifos del juego. Cuando invalides una región, incluye la huella anterior y nueva y el margen de efectos; ante dudas repinta la capa.

## Notas históricas por fase

# Trabajo en MCSquad UI

- Usa Java 25 y el wrapper Gradle 9.2.1. La matriz de referencia es Minecraft 26.4, NeoForge 26.4.0.0-beta y MCSquad 3.22.0.
- Conserva `docs/audit/` como registro de Fase 0. Documenta decisiones actuales fuera de esa carpeta.
- Mantén las clases de Minecraft cliente en `com.mcsquad.ui.client`. Evita referencias cliente en inicializadores comunes. El núcleo y sus pruebas de geometría deben ejecutarse sin abrir el juego.
- Modela la apariencia con temas y pintores. Mantén las operaciones de negocio, paquetes de red y activos específicos en los mods consumidores.
- Ejecuta `./gradlew clean build`. Para cambios visuales usa `./gradlew runClient` en un perfil de prueba y captura el resultado real, incluyendo un formato estrecho. Para cambios de carga arranca `./gradlew runServer` en un entorno local y cierra con `stop`.
- Guarda evidencias revisadas con resolución y escala efectiva. Excluye mundos, credenciales, identificadores privados, registros completos y JAR de terceros. Comprueba los enlaces y el informe de pruebas antes de publicar.

## Fase 2 · 0.2.0-alpha.1

- Mantén `docs/phase-1/` y `docs/audit/` como históricos. Conserva los JAR anteriores en `artifacts/` y comprueba `sha256sum -c SHA256SUMS` desde ese directorio.
- Usa `UiScreen` para el extractor nativo y `ArtScreen` para capas Java2D. Las clases con RenderSystem, GpuTexture y el gestor de recursos pertenecen a `client`. Cierra recursos al redimensionar y salir. No cierres los samplers compartidos.
- Muta hijos entre recorridos. Comprueba foco, captura, invalidación y limpieza del editor al retirar nodos. Al cambiar la entrada prueba clic y escritura en una sola secuencia. Conserva la licencia de las fuentes.
- Verifica el botón normal, hover y pulsado en la misma región. `VisualRegressionTest` lee PNG reales de Fase 2. Si cambian coordenadas de referencia documenta la nueva región.
- Distingue mediciones de CPU, trazas del cliente, pruebas sin juego y evaluación visual. Identifica GPU, backend, escala efectiva y JAR probado. Evita prometer rendimiento de producción a partir de llvmpipe.

## Fase 3 · 0.3.0-alpha.4

- Studio es opcional. Conserva el acceso de desarrollo por propiedad y las suscripciones restringidas al cliente. Prueba F7–F10 en un mundo aislado.
- Mantén el identificador de versión en Gradle. Ejecuta publish para el Maven local y comprueba el consumidor con un build independiente.
- Verifica el JAR, la etiqueta, la distribución Maven y las trazas. Conserva las comprobaciones de inventario en el servidor y separa buffers nativos de estimaciones gráficas.
- Consulta docs/API.md y docs/INTEGRATION.md. Usa NativeMenuScreen con SlotSkin y artworkRevision para menús, Hud con Overlay para arte anclado y Viewport.render para modelos. Mantén la autoridad en el menú del servidor.
- Prefiere still y animate en superficies pequeñas. Evita relojes como revisión de una pantalla completa. Prueba limited(), recarga, salida y cambio de escala. Libera HUD también en desconexión.
- Repite la prueba con dos clientes aislados y el consumidor Maven. Nunca actives studio.consumer.qa en producción. Conserva las evidencias de docs/phase-3/alpha-2 y diferencia resultados de software y GPU física.
- Para alpha.3 ejecuta las pruebas contra el JAR con el script de docs/phase-3/alpha-3/qa. Compara medianas y p95 bajo condiciones equivalentes. Separa coste de extracción, rasterización, envío y tiempo de fotograma. No interpretes exposure como una luz de escena. Comprueba la recuperación de densidad con el mismo diseño y conserva las tres identidades.
- Para alpha.4 usa docs/phase-3/alpha-4/qa/binary.gradle con el JAR de artifacts. Revisa los PNG de referencia si cambia el encuadre. Compara el mismo modelo pausado y el mismo fondo. Conserva SlotWidget y la autoridad del menú. La GPU física y la prueba de dos horas quedan para certificación de producción.
