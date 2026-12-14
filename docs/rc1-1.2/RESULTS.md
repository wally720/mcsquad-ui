# MCSquad UI 1.2.0-rc.1 · Informe de revisión

Candidata compatible basada en `v1.1.0` (`86377fb`). Incorpora las tres mejoras del [informe de reutilización de AWP](https://github.com/wally720/mod-mcsquadAWP/blob/6239e82/design/arsenal_codex/fase-6.2/reutilizacion.md). No sustituye la versión estable ni cambia Café de Origen o AWP.

[JAR](../../artifacts/mcsquad-ui-1.2.0-rc.1.jar) · [SHA-256](../../artifacts/SHA256SUMS) · [Maven](../../maven/com/mcsquad/mcsquad-ui/1.2.0-rc.1/) · [Ejemplo](../COOKBOOK.md#recetas-12) · [Comparación ABI](ABI.txt)

**SHA-256 del JAR:** `8f6dfba08c072bd3a2637d76ffcb52c32e20c552f24eeffd71e2185e44c1235e`.

## Pruebas ejecutadas

Windows, Java 25.0.5 y Gradle 9.2.1. Minecraft `[26.4]`, NeoForge de compilación `26.4.0.0-beta` y de ejecución `[26.4.0.0-beta,)`. Studio y los comandos QA del consumidor no se habilitaron.

| Comprobación | Resultado |
|---|---|
| `gradlew.bat --offline clean build publish` | 91 pruebas aprobadas; sin fallos, errores ni omisiones. |
| `gradlew.bat --offline test -I docs/rc1-1.2/binary.gradle --rerun-tasks` | 91 pruebas aprobadas con el JAR archivado en lugar de las clases principales en el classpath de ejecución. |
| `gradlew.bat --offline -p examples/consumer clean build` | Ejemplo independiente compilado con Maven local y nuevamente con `-PuiRepo` apuntando al ZIP Maven extraído. El JAR Maven coincide con el archivado. |
| Dedicado de producción, `--nogui` | Arrancó, aceptó un cliente local y cerró mediante `stop`. Cargó la candidata y el consumidor como JAR separados, sin fallos de carga de clases cliente. El appender de depuración registró avisos no bloqueantes al sondear transportes Netty de Linux/macOS en Windows. |

Las pruebas nuevas comprueban retirada propia y ajena, repetición, reutilización, retirada desde la acción y fallo de desmontaje; altura, líneas vacías, estilo enriquecido y desplazamientos usados por `draw`; coordenadas, recorte, copia del encuadre, pose, luz y envoltorios de `ModelPass`.

## Compatibilidad binaria

`python docs/rc1-1.2/abi.py` aplica `javap -protected -s` a los JAR archivados. Compara declaraciones de clase, firmas visibles y descriptores JVM. Incluye también los tipos públicos de infraestructura que no forman parte del contrato soportado. La comparación no certifica equivalencia de comportamiento de todos los consumidores.

| Base estable | Tipos | Miembros | Declaraciones eliminadas o cambiadas |
|---|---:|---:|---:|
| `1.0.0` | 41 | 458 | 0 |
| `1.0.1` | 41 | 458 | 0 |
| `1.1.0` | 56 | 550 | 0 |

Con respecto a 1.1.0 se agregan cinco métodos públicos sin cambiar el descriptor de ninguno existente. El tooltip permanece en la ruta nativa y `renderState` conserva su pase de luz.

## Evidencia visual

Capturas directas del framebuffer con el JAR del ZIP Maven, Windows, Vulkan y RTX 4060 Ti. En **F5 → Archive** se observó la ficha enriquecida de dos líneas y el avatar PiP nativo. Se escribió `test`, se enfocó **Dismiss** con Tab y se activó con Enter. Solo desapareció ese botón; la pestaña y el texto permanecieron. Después de redimensionar, el editor siguió aceptando entrada (`testx`).

| Captura | Framebuffer / escala GUI |
|---|---|
| [Normal, antes de retirar](screenshots/normal-focused.png) y [después de retirar](screenshots/normal-removed.png) | 1438 × 900 / 3 |
| [Compacta, editor activo tras redimensionar](screenshots/compact.png) | 956 × 704 / 2 |

## Fuera del alcance

No se encontraron defectos bloqueantes en el alcance comprobado. No se repitieron campañas de rendimiento, no se certificaron otros backends y no se validaron los binarios de Café de Origen y AWP con la candidata. Esa validación es el siguiente paso antes de promover la estable.
