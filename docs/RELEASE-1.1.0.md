# MCSquad UI 1.1.0 · Promoción estable

Se promovió la candidata `v1.1.0-rc.1` (`09f9642`) tras la revisión favorable. No se modificaron fuentes del motor, API, pruebas ni código de los ejemplos.

[JAR](../artifacts/mcsquad-ui-1.1.0.jar) · [SHA-256](../artifacts/SHA256SUMS) · [Maven](../maven/com/mcsquad/mcsquad-ui/1.1.0/) · [Release](https://github.com/wally720/mcsquad-ui/releases/tag/v1.1.0)

| Verificación | Resultado |
|---|---|
| `./gradlew clean build publish` | 86 pruebas, sin fallos, errores ni omisiones. |
| JAR estable frente a RC.1 | 117 entradas en el mismo orden. Las 83 clases y todos los demás recursos son idénticos byte a byte salvo `META-INF/neoforge.mods.toml`, donde solo cambia `1.1.0-rc.1` por `1.1.0`. |
| `./gradlew -p examples/consumer clean build` | Compilación independiente con Maven local. Para resolver desde la etiqueta, usa `-PuiRepo=https://raw.githubusercontent.com/wally720/mcsquad-ui/v1.1.0/maven/`. |

**SHA-256 del JAR:** `29cbcec82546927c6ea9e02970e301e82af40e23d60a0d4b77a672be199e8222`.

La comparación inspecciona el contenido descomprimido de cada entrada, no los metadatos del contenedor ZIP. La [evidencia de RC.1](rc1-1.1/RESULTS.md) y los [límites residuales](LIMITATIONS.md#límites-residuales-en-11) se conservan, incluidos los fallos intermitentes de Café sin causa confirmada. No se repitieron las pruebas gráficas de los consumidores ni las mediciones de rendimiento para la promoción.
