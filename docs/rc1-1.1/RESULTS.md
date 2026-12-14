# MCSquad UI 1.1.0-rc.1 · Validación de la candidata

Compilada con Java 25.0.5 y Gradle 9.2.1 para Minecraft 26.4 y NeoForge 26.4.0.0-beta. Se conserva NeoForge `[26.4.0.0-beta,)` en el descriptor. La candidata no sustituye a la estable 1.0.1.

**SHA-256:** `56c7d7be9e2449186b1296bed6f4a11b05c849a9d66de56bb6e2bd812d19f65b`.

[JAR](../../artifacts/mcsquad-ui-1.1.0-rc.1.jar) · [Maven](../../maven/com/mcsquad/mcsquad-ui/1.1.0-rc.1/) · [Consumidores](../CONSUMERS.md) · [Límites](../LIMITATIONS.md#límites-residuales-en-11)

## Pruebas de la biblioteca

| Operación | Resultado |
|---|---|
| `./gradlew clean build publish` | 86 pruebas aprobadas; JAR y distribución Maven locales con el mismo binario. |
| `./gradlew test -I docs/rc1-1.1/binary.gradle --rerun-tasks` | Las mismas 86 pruebas aprobadas contra el JAR archivado, sin clases compiladas del módulo principal en el classpath de ejecución. |
| `./gradlew -p examples/consumer clean build` | Compilación independiente desde la coordenada Maven de la candidata. |
| Comparación binaria con 1.0.1 | Sin eliminación de descriptores públicos y protegidos ni cambios incompatibles de acceso y enlace en las clases de biblioteca verificadas. La comprobación no sustituye ensayos de integración ni verifica firmas genéricas. |

### Invalidación localizada

En la prueba instrumentada, un indicador de 2 × 2 unidades lógicas a densidad 2 actualizó 16 píxeles y envió 64 bytes en un solo rectángulo. La superficie completa era de 16 × 12 píxeles (768 bytes RGBA); el fondo estático no se volvió a pintar. Las pruebas comprueban recorte, transparencia residual, densidad reducida, región fuera del área, repintado completo tras error y reconstrucción por cambio de tamaño. El contador mide el raster CPU y los datos entregados al encoder, no el tiempo ni las copias internas de GPU.

## Consumidores sin migrar su código

En clones aislados solo se cambiaron las coordenadas Maven y, donde correspondía, el rango exacto del descriptor. Se verificó el SHA-256 de la candidata en compilación, ejecución y GameTests. No se publicaron cambios en los mods.

| Consumidor | Control con 1.0.1 | Candidata |
|---|---|---|
| [Café de Origen 1.6.0](https://github.com/wally720/cafedeorigen/tree/a8d2399fb4582a21a8ff7f021a1450b23103783a) | 211 GameTests | Compilación y 211 GameTests aprobados en la tercera ejecución inicial. Las primeras dos agotaron el plazo de `drying_chunk_unload_reload` esperando la descarga del chunk. En Vulkan, 24 recortes de los paneles de las cuatro máquinas coincidieron píxel a píxel con el control ([comparación](cafe-workshop-comparison.csv), [V60 compacto](screenshots/cafe-compact.png)). |
| [AWP fase 6](https://github.com/wally720/mod-mcsquadAWP/tree/8b91d5e3e3629f881b9bdd4299ed425b8203973f) | 51 JUnit y 53 GameTests | 51 JUnit y 53 GameTests aprobados. Catálogo, búsqueda, teclado, [visor original de Frost Bow](screenshots/awp-codex-preview.png), retorno de foco y redimensionado compacto en Vulkan. El aviso de chat de la captura pertenece al servidor local de QA. No se probó Curios. |

**Seguimiento de los GameTests de Café.** Se repitió la batería en mundos nuevos y sin otros clientes ni servidores concurrentes, en orden 1.0.1 → candidata → candidata → 1.0.1. La prueba de descarga pasó en las cuatro ejecuciones. Ambas de 1.0.1 y la segunda de la candidata pasaron 211/211; la primera de la candidata pasó 210/211 y falló `breakingdropsonebatchnotinputsandoutput` a los 205 ticks. No se modificaron plazos ni se omitieron pruebas. Los 87 archivos de clase principales y los 56 de GameTests de Café fueron idénticos entre binarios; el punto de entrada común de UI también. Café solo referencia UI en clase cliente. La concurrencia y la descarga asíncrona son explicaciones plausibles del primer fallo, no una causa demostrada. Quedan registrados ambos fallos intermitentes; no hay un defecto reproducido de UI en dedicado.

## Evidencia de cliente

Capturas del framebuffer en Windows, RTX 4060 Ti y Vulkan con el JAR Maven de la candidata. Un servidor dedicado local cargó el JAR y el ejemplo como mods separados. Se comprobó entrada al mundo, teclado, edición nativa y recarga de recursos en la pantalla del laboratorio. En un segundo arranque, sin la propiedad de Studio, **F7** no abrió el laboratorio y **F5** siguió abriendo el ejemplo.

| Vista | Framebuffer / GUI efectiva |
|---|---|
| [Aguja y etapas de panelera](screenshots/studio-panelera.png), [avance y etapas V60](screenshots/studio-v60.png) | 1440 × 900 / 3 |
| [Códice compacto y foco](screenshots/studio-codex-compact.png), [tooltip nativo](screenshots/studio-native-tooltip.png), [tooltip personalizado](screenshots/studio-custom-tooltip.png) | 958 × 712 / 2 |
| [Ejemplo Maven híbrido con búsqueda y PiP](screenshots/consumer-hybrid.png) | 958 × 712 / 2 |

Para reproducir, inicia el cliente de desarrollo y entra a un mundo aislado. Usa **F7 → Laboratorio 1.1**, cambia identidad y etapa, activa **Advance**, redimensiona y recarga con **F3+T**. En el proyecto consumidor, **F5** abre el ejemplo; usa **Tab**, **Enter** y el editor nativo. **F2** guarda capturas del framebuffer. No se realizó una campaña de rendimiento ni se certificó otro backend.

## Promoción

Si la revisión integral no identifica un defecto, promueve el mismo código sin modificar esta etiqueta. Cambia la versión y las coordenadas exactas a 1.1.0, reconstruye, comprueba que las clases y los recursos coincidan con la candidata salvo el descriptor de versión, y verifica el nuevo JAR y sus hashes antes de publicar. Si cambia código, no uses la evidencia de esta candidata para certificar esos cambios.
