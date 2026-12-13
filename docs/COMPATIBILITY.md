# Compatibilidad y distribución

| Elemento | Política de 1.0.0-rc.1 |
|---|---|
| Coordenada fija | com.mcsquad:mcsquad-ui:1.0.0-rc.1 |
| Minecraft | 26.4 exacta |
| NeoForge | 26.4.0.0-beta exacta |
| Java y Gradle | JDK 25 con java.desktop. Wrapper 9.2.1 y ModDevGradle 2.0.150 para construir. |
| Ambos lados | Instala el JAR en cliente y servidor si el consumidor lo requiere. Mantén el registro de menús común. |
| MCSquad 3.22.0 | Referencia de convivencia, sin dependencia declarada de ejecución. |
| Desarrollo | JUnit Jupiter 5.11.4 para pruebas. Studio desactivado por defecto. Sin SpruceUI, Yumi Foundation ni agente QA en el JAR. |

Fija una etiqueta inmutable y comprueba el SHA-256 antes de adoptar. Durante las pruebas de candidatas pueden existir incompatibilidades entre preversiones. Cada cambio incompatible debe documentarse con alternativa y pasos de migración. Al estabilizar 1.x, usa parche para correcciones compatibles, menor para adiciones compatibles y mayor para romper el contrato público descrito en [API](API.md). La compatibilidad de plataforma se decide por separado. Una versión nueva de Minecraft o NeoForge requiere rama de prueba, revisión de firmas, compilación del consumidor, servidor dedicado, trazas y regresiones visuales antes de ampliar rangos. No uses selectores dinámicos ni sobrescribas una publicación.

## Licencias

El descriptor declara All Rights Reserved. La disponibilidad pública del código no concede una licencia general de redistribución. Los TTF DejaVu conservan el aviso Bitstream Vera y el OTF Latin Modern conserva GUST Font License 1.0 con referencia LPPL. En el JAR figuran META-INF/licenses/LICENSE.txt y META-INF/licenses/GUST-FONT-LICENSE.TXT. Los originales viven en [font](../src/main/resources/assets/mcsquad_ui/font). Se distribuyen recursos de ejemplo propios y referencias por identificador al juego. No se incluyen binarios de Minecraft, NeoForge ni MCSquad. Antes de redistribuir revisa los derechos de todo activo añadido por el consumidor y las condiciones de las fuentes.

La condición beta de NeoForge no determina el ciclo de versiones de MCSquad UI. rc.1 mantiene el constructor y las extensiones de beta.2. Conserva Button y SlotWidget nativos. No se amplían los rangos de plataforma.
