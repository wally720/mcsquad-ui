# Compatibilidad y distribución

## 2.0.0 · Migración desde 1.x

La biblioteca y el consumidor compilan con NeoForge `26.4.1.7-beta`. El descriptor admite NeoForge `[26.4.1.1-beta,)` y Minecraft `[26.4.1,)` en ambos lados. Los rangos incluyen 26.4.2 y posteriores sin máximo; no garantizan compatibilidad binaria con versiones futuras. Los JAR publicados conservan sus rangos originales.

Actualiza la dependencia a `com.mcsquad:mcsquad-ui:2.0.0` y la restricción de tu descriptor. Si enlazabas `Studio.register(RegisterGuiLayersEvent)`, esa firma ya no existe: NeoForge usa `RegisterHudLayersEvent`. Registra tu propio HUD con ese evento, sin depender de Studio. Para pantallas de menú utiliza `DependentDeferredRegister.createMenuScreens`. Recompila y prueba tu mod en el juego. Para Minecraft 26.4 conserva la [versión 1.2.0](RELEASE-1.2.0.md).

## Historial

| Elemento | Política de 1.0.1 |
|---|---|
| Coordenada fija | com.mcsquad:mcsquad-ui:1.0.1 |
| Minecraft | 26.4 exacta |
| NeoForge | 26.4.0.0-beta como mínimo, sin límite superior declarado |
| Java y Gradle | JDK 25 con java.desktop. Wrapper 9.2.1 y ModDevGradle 2.0.150 para construir. |
| Ambos lados | Instala el JAR en cliente y servidor si el consumidor lo requiere. Mantén el registro de menús común. |
| MCSquad 3.22.0 | Referencia de convivencia, sin dependencia declarada de ejecución. |
| Desarrollo | JUnit Jupiter 5.11.4 para pruebas. Studio desactivado por defecto. Sin SpruceUI, Yumi Foundation ni agente QA en el JAR. |

Fija una etiqueta inmutable y comprueba el SHA-256 antes de adoptar. Cada cambio incompatible debe documentarse con alternativa y pasos de migración. En la serie estable 1.x, usa parche para correcciones compatibles, menor para adiciones compatibles y mayor para romper el contrato público descrito en [API](API.md). La compatibilidad de plataforma se decide por separado. Una versión nueva de Minecraft o NeoForge requiere rama de prueba, revisión de firmas, compilación del consumidor, servidor dedicado, trazas y regresiones visuales antes de ampliar rangos. No uses selectores dinámicos ni sobrescribas una publicación.

## Licencias

El descriptor declara All Rights Reserved. La disponibilidad pública del código no concede una licencia general de redistribución. Los TTF DejaVu conservan el aviso Bitstream Vera y el OTF Latin Modern conserva GUST Font License 1.0 con referencia LPPL. En el JAR figuran META-INF/licenses/LICENSE.txt y META-INF/licenses/GUST-FONT-LICENSE.TXT. Los originales viven en [font](../src/main/resources/assets/mcsquad_ui/font). Se distribuyen recursos de ejemplo propios y referencias por identificador al juego. No se incluyen binarios de Minecraft, NeoForge ni MCSquad. Antes de redistribuir revisa los derechos de todo activo añadido por el consumidor y las condiciones de las fuentes.

La condición beta de NeoForge no determina el ciclo de versiones de MCSquad UI. 1.0.0 mantiene el constructor y las extensiones de beta.2. Conserva Button y SlotWidget nativos. Minecraft sigue fijado en 26.4.

Desde 1.0.1, el rango NeoForge es `[26.4.0.0-beta,)` en ambos lados. El cargador acepta esa versión y las posteriores según su comparador de versiones. La compilación de referencia sigue usando 26.4.0.0-beta. El rango abierto no certifica cambios de API en futuras versiones.
## Estable 1.2.0

La coordenada fija es `com.mcsquad:mcsquad-ui:1.2.0`. Conserva Minecraft `[26.4]`, NeoForge `[26.4.0.0-beta,)` con compilación en el mínimo, Java 25 y el wrapper 9.2.1. Los consumidores que fijan exactamente la versión anterior deben actualizar esa restricción; no es un cambio de firma ni requiere migrar código.
