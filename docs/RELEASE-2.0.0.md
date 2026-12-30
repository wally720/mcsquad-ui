# MCSquad UI 2.0.0

Usa `com.mcsquad:mcsquad-ui:2.0.0` en Minecraft 26.4.1 con Java 25. La compilación fija NeoForge 26.4.1.7-beta. El mínimo es 26.4.1.1-beta, sin máximo. El descriptor permite 26.4.2 y versiones posteriores, sin certificarlas. Consulta la [integración Maven](INTEGRATION.md).

## Cambio incompatible

`Studio.register` recibe `RegisterHudLayersEvent` en lugar de `RegisterGuiLayersEvent`. Un binario que enlaza directamente la firma anterior necesita adaptarse y recompilarse. Sigue la [guía de migración](COMPATIBILITY.md). No se modificaron las publicaciones 1.x.

## Artefacto y pruebas

- [JAR](../artifacts/mcsquad-ui-2.0.0.jar) · [Maven](../maven/com/mcsquad/mcsquad-ui/2.0.0/) · [Sumas](../artifacts/SHA256SUMS).
- SHA-256 del JAR: `8cc56a7bdc96403002876261b8cd10ac41cf2767f98d981c5b3a4a8192857d0c`.
- `./gradlew clean build publish` y `./gradlew -p examples/consumer clean build` con Java 25 y Gradle 9.2.1. El consumidor también compiló contra el directorio Maven de la distribución.
- 92 pruebas aprobadas sin omisiones en el proyecto y otras 92 por entorno contra el JAR exacto, sin clases de producción en el proyecto de prueba. Se comprobó el contrato histórico de 1.0.1 a 1.2.0 y se exigió exactamente la ruptura descrita entre 1.2.0 y 2.0.0.

## Pruebas en Minecraft 26.4.1

En NeoForge 26.4.1.7-beta y 26.4.1.1-beta se verificó la ruta del JAR cargado, la entrada a un mundo aislado, el HUD, la pantalla del consumidor con el modelo del jugador y el regreso al mundo sin pantalla ni HUD. El consumidor temporal accionó los componentes directamente, sin probar las teclas físicas. Ambos clientes cerraron correctamente. Vulkan registró un archivo externo de Epic Online Services no disponible; no impidió renderizar las escenas.

![HUD, pantalla y cierre en las dos versiones; originales de 1280 × 800, escala de interfaz 3](qa-2.0.0.png)

No se probaron versiones intermedias, mods externos ni versiones futuras. No se certifica rendimiento de producción.

En ambas versiones el servidor dedicado cargó el mismo JAR, llegó a `Done` con generación estándar y guardó el mundo al recibir `stop`.
