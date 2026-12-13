# Fase 5.4 · Publicación estable de MCSquad UI 1.0.0

La revisión independiente de [RC.1](rc1/RESULTS.md) fue favorable. La base aprobada es `72046c8943cc284fd9a98da4e2a7f4f60fbe297c`. Se mantiene la matriz Minecraft 26.4, NeoForge 26.4.0.0-beta, Java 25 y Gradle 9.2.1.

## Distribución

[Release estable](https://github.com/wally720/mcsquad-ui/releases/tag/v1.0.0) · [JAR](../artifacts/mcsquad-ui-1.0.0.jar) · [SHA256SUMS](../artifacts/SHA256SUMS) · [Maven](../maven/com/mcsquad/mcsquad-ui/1.0.0/)

SHA-256 del JAR `472a2b0e7ba9c23c81763ce8a17136ceab14aea3feccaa19d1cce64d7882c703`.

GitHub respondió HTTP 401 al subir adjuntos a uploads.github.com. La distribución oficial utiliza los archivos de la etiqueta v1.0.0. Los enlaces de la release apuntan directamente a esos archivos. Sigue la [guía de integración](INTEGRATION.md) para resolver `com.mcsquad:mcsquad-ui:1.0.0`.

## Verificación

| Operación | Resultado |
|---|---|
| `./gradlew clean build publish` | Compilación limpia y publicación Maven local. 72 pruebas, cero fallos, errores u omisiones. |
| Pruebas contra el JAR de artifacts | Las mismas 72 pruebas superadas. Se excluyó la salida principal del classpath. |
| `./gradlew -p examples/consumer clean build` | Consumidor independiente compilado desde el repositorio Maven local. |
| Integridad | JAR de build, artifacts y Maven idénticos. Sumas de JAR, POM y módulo verificadas. |

La primera ejecución heredó una pantalla X11 cerrada. Al retirar DISPLAY se repitió la compilación limpia sin modificar las pruebas. Gradle advierte sobre compatibilidad futura con Gradle 10. Se conserva el wrapper 9.2.1.

Para reproducir la prueba binaria desde la raíz en Linux, adapta únicamente la ruta del script histórico en una copia temporal.

```sh
sed 's/1.0.0-rc.1/1.0.0/' docs/rc1/binary.gradle > /tmp/mcsquad-1.0.0.gradle
./gradlew test -I /tmp/mcsquad-1.0.0.gradle --rerun-tasks
(cd artifacts && sha256sum -c SHA256SUMS)
```

## Comparación con la candidata

[Comparación de Git](https://github.com/wally720/mcsquad-ui/compare/v1.0.0-rc.1...v1.0.0). El árbol src, el wrapper y las fuentes Java del consumidor permanecen intactos. Cambian la versión de Gradle, la coordenada y el rango exacto del consumidor, los artefactos de distribución, sus metadatos y la documentación.

Los archivos ZIP de ambos JAR contienen las mismas 98 entradas en el mismo orden. Al comparar el contenido descomprimido, las 64 clases son idénticas byte a byte. Solo cambia el campo version de META-INF/neoforge.mods.toml, de 1.0.0-rc.1 a 1.0.0.

Los resultados de integración con Café de Origen corresponden a la fase 5.3. La fase 5.5 se realizará desde ese proyecto. No se ejecutaron campañas de rendimiento, pruebas de GPU física ni sesiones prolongadas en esta promoción. Véanse los [límites conocidos](LIMITATIONS.md).
