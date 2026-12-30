# MCSquad UI

## 2.0.0

Migración a Minecraft 26.4.1 y NeoForge 26.4.1.7-beta, con mínimo 26.4.1.1-beta y sin máximo. Cambia la firma pública de `Studio.register`. Consulta la [migración](docs/COMPATIBILITY.md) y las [pruebas](docs/RELEASE-2.0.0.md).

## 1.2.0

Promoción de la candidata 1.2.0-rc.1 sin cambios funcionales. Se comprobaron los binarios publicados de Café de Origen 1.6.0 y AWP 1.3.0. Consulta el [informe de validación y equivalencia](docs/RELEASE-1.2.0.md).

## 1.2.0-rc.1

- `NativeControls.removeControl` libera un botón del puente sin reconstruir los demás.
- `RichText.wrap` admite interlineado explícito para medir y dibujar fichas; no cambia los tooltips nativos.
- `Viewport.entityRenderState` construye el estado PiP nativo sin sustituir su renderer.

Las tres mejoras proceden de la [adopción de AWP](docs/CONSUMERS.md). Véanse las [recetas](docs/COOKBOOK.md#recetas-12) y el [informe de la candidata](docs/rc1-1.2/RESULTS.md).

## 1.1.0

Promoción de 1.1.0-rc.1 tras revisión favorable. Solo cambian la versión, las coordenadas, la distribución y la documentación. Véanse las [pruebas y la equivalencia](docs/RELEASE-1.1.0.md).

## 1.1.0-rc.1

- Puente de texto `Component` medido y ajustado con fuentes de Minecraft y ayudas nativas, sin cambiar las firmas `String`.
- Controles integrables en una `Screen` nativa y composición de Art, texto, widgets y Picture-in-Picture sin duplicar la entrada.
- Encuadre y estados del visor extensibles sin cambiar los valores predeterminados de 1.0.1.
- Regiones sucias en `Layers`, con recorte y transferencia parcial. Se mantiene el repintado completo.
- Diales graduados, procesos por etapas y ejemplos de taller y códice en Studio y en el consumidor Maven.

La candidata conserva Minecraft 26.4 exacta, NeoForge 26.4.0.0-beta como base, Java 25 y Gradle 9.2.1. Consulta la [migración](docs/MIGRATION.md) y los [consumidores](docs/CONSUMERS.md).

## 1.0.1

NeoForge 26.4.0.0-beta pasa a ser el mínimo admitido por el descriptor. Se conserva Minecraft 26.4 exacto y el código de 1.0.0.

## 1.0.0 estable · 13 de diciembre de 2026

Promoción de la candidata aprobada 72046c8. Se actualizan versión, metadatos de distribución y documentación. El motor, la API, los recursos y las dependencias se conservan.

Usa `com.mcsquad:mcsquad-ui:1.0.0` con Minecraft 26.4, NeoForge 26.4.0.0-beta y Java 25. La compilación utiliza Gradle 9.2.1.

[Distribución](maven/com/mcsquad/mcsquad-ui/1.0.0/) · [Migración](docs/MIGRATION.md) · [Validación y comparación](docs/RELEASE-1.0.0.md)

## MCSquad UI 1.0.0-rc.1

Revisión independiente favorable. Promovida a 1.0.0.

* NativeMenuScreen admite controles de acción opcionales con pintura de Scene, navegación, ayudas y narración de Button. El adaptador ignora la repetición de tecla y protege las áreas de ranuras.
* MenuLayout ofrece márgenes, panel visible, espacio disponible y conversión local. El constructor anterior conserva exactamente los márgenes de beta.2.
* El [contrato de API](docs/API.md), la [migración](docs/MIGRATION.md) y el [consumidor compilable](examples/consumer/src/main/java/demo/MenuExample.java) cubren la gestión de capas independientes y recursos.

Usa com.mcsquad:mcsquad-ui:1.0.0-rc.1 en ambos lados con Minecraft 26.4, NeoForge 26.4.0.0-beta y Java 25. Wrapper Gradle 9.2.1. Studio permanece desactivado salvo activación explícita. La etiqueta v1.0.0-rc.1 contiene el [repositorio Maven](maven/com/mcsquad/mcsquad-ui/1.0.0-rc.1/).

[Validación](docs/rc1/RESULTS.md) · [Limitaciones](docs/LIMITATIONS.md)
