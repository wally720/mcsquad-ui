# MCSquad UI 1.2.0 · Validación de la promoción

Base de revisión: [`v1.2.0-rc.1`](https://github.com/wally720/mcsquad-ui/releases/tag/v1.2.0-rc.1), commit `f3961ce19872bdac25ea651af1f329b7402d3e59`. La validación de consumidores sustituye únicamente el JAR de UI. No recompila los mods ni modifica sus descriptores, diseños o código de producción.

## Binarios y plataforma

Minecraft 26.4, NeoForge 26.4.0.0-beta, Temurin 25.0.5 y Gradle 9.2.1. Se usó Windows con Vulkan y RTX 4060 Ti para las capturas. No se instalaron Modonomicon ni Curios.

| Binario | SHA-256 comprobado | Dependencia de UI |
|---|---|---|
| [MCSquad UI 1.2.0-rc.1](https://github.com/wally720/mcsquad-ui/releases/tag/v1.2.0-rc.1) | `8f6dfba08c072bd3a2637d76ffcb52c32e20c552f24eeffd71e2185e44c1235e` | — |
| [Café de Origen 1.6.0](https://github.com/wally720/cafedeorigen/releases/tag/v1.6.0-mc26.4) | `d23b48db56b13a75a8cef03ac1a46ae0abfe829a5ce69fbdba83f5e96bc5b5a0` | `[1.0.1,2.0.0)` |
| [AWP 1.3.0](https://github.com/wally720/mod-mcsquadAWP/releases/tag/v1.3.0) | `164ae60aec2176f98d4f138b787f0bf7b83ba6d6778121939aedafd8c934c9ab` | `[1.1.0,2.0.0)` |

UI y AWP se descargaron de GitHub Releases. La release de Café no adjunta un asset y su enlace directo devolvió 404; se usó la copia local de distribución, verificada byte a byte por coincidencia con el SHA-256 que publica esa release. Ambos descriptores exigen Minecraft `[26.4]` y NeoForge `[26.4.0.0-beta,)` en ambos lados. El cargador admitió RC.1 sin cambios ni versiones provisionales.

Las capturas se tomaron con controladores de QA separados, compilados contra los JAR publicados, sin sustituir ninguna clase de los consumidores. El dedicado de convivencia cargó únicamente los tres mods publicados.

## Resultados con la candidata

| Alcance | Resultado y evidencia |
|---|---|
| Café: cuatro máquinas | Sin regresión observada en los indicadores ni en el arte. [Espresso en extracción](release-1.2.0/espresso/brewing.png), [pausado](release-1.2.0/espresso/paused.png) y [servido en compacto](release-1.2.0/espresso/served.png); [molino](release-1.2.0/cafe/molienda.png), [paila](release-1.2.0/cafe/coccion.png) y [V60](release-1.2.0/cafe/goteo.png) con [servicio compacto](release-1.2.0/cafe/compacto.png). Se comprobaron selección de bebida, cambios de molienda, pausa, salida y retorno de recipientes. |
| Café: ayudas e inventario | Los [nueve tipos de tooltip](https://github.com/wally720/cafedeorigen/blob/v1.6.0-mc26.4/docs/fase-5.2/TOOLTIPS.md) se recorrieron en el molino, más latte, panela y guarapo con hielo. Las [24 capturas del taller](release-1.2.0/cafe/) se compararon con el control histórico de UI 1.0.1: [19 recortes idénticos y cinco con diferencias de solo un nivel RGB](release-1.2.0/cafe-comparison.csv). Se usaron ranuras del inventario, se cerró y reabrió el espresso y se conservó el modo seleccionado. |
| AWP: navegación | Apertura desde el objeto, foco con Tab, activación con Enter, clics, [paginación](release-1.2.0/awp/page-two.png), [filtro](release-1.2.0/awp/catalog-filter.png), [búsqueda escrita y corregida con Retroceso](release-1.2.0/awp/search-edited.png), selección, salida con Esc y reapertura. Se comprobó el regreso del foco desde el visor. |
| AWP: identidad visual | Se revisaron [atributos](release-1.2.0/awp/facts.png), [habilidad desplazada](release-1.2.0/awp/ability-scroll.png), [comparación](release-1.2.0/awp/compare.png), [visor Steve](release-1.2.0/awp/preview.png), [Alex con cambio de mano](release-1.2.0/awp/preview-alex-left.png) y [tooltip Crimson](release-1.2.0/awp/crimson-tooltip.png) contra la [referencia aprobada](https://github.com/wally720/mod-mcsquadAWP/tree/v1.3.0/design/arsenal_codex/fase-6.2/evidencia/capturas). Se conservaron el encuadre, la iluminación, las poses y el diseño. No se sustituyó código por las nuevas API. |
| Convivencia | Dedicado de producción y cliente con una sola UI. Conexión y recorrido consecutivo del Códice, [espresso](release-1.2.0/coexistence/coexist-cafe-reopen.png) y [Códice reabierto](release-1.2.0/coexistence/coexist-awp.png) en la misma sesión. Cierre del cliente y del servidor con `stop`; sin conflictos de registro, clases ni enlace de los tres binarios productivos. |

Las capturas de Café del taller son 1440 × 900 a escala 3 y 854 × 480 a escala 2 en compacto. En AWP se recorrieron 960 × 720, 1280 × 900 y 1440 × 900; el aviso de chat en algunas capturas es del servidor local sin autenticación, no del Códice.

### GameTests

- **Café: [211/211](release-1.2.0/cafe-gametests.xml)**, mismos identificadores que en la etiqueta oficial. Pasaron también `drying_chunk_unload_reload` y `breakingdropsonebatchnotinputsandoutput`, con [intermitencias históricas conocidas](rc1-1.1/RESULTS.md).
- **AWP: [53/53](release-1.2.0/awp-gametests.xml)**, incluidos los 52 de AWP y la comprobación base de Minecraft, con los mismos identificadores que en la etiqueta oficial.

Los primeros intentos con clases de pruebas precompiladas fallaron en firmas de Minecraft (`BlockEntity.saveWithoutMetadata` y `TagValueOutput.createWithContext`); el controlador visual precompilado de AWP tampoco coincidía con la firma de `SoundEventListener`. Se recompiló **solo** el código de pruebas de las etiquetas, sin cambiarlo y con los JAR productivos oficiales en el classpath. Las ejecuciones finales conservaron los hashes de los tres mods y no registraron fallos, errores ni omisiones.

## Promoción y verificación de la estable

[JAR](../artifacts/mcsquad-ui-1.2.0.jar) · [SHA-256](../artifacts/SHA256SUMS) · [Maven](../maven/com/mcsquad/mcsquad-ui/1.2.0/) · [Release](https://github.com/wally720/mcsquad-ui/releases/tag/v1.2.0)

- **SHA-256 de 1.2.0:** `96c52b7ded4bd9543c0447d38c74b7650c41eaaee8d044dd3aa414f373f98242`.
- Al igual que en [1.1.0](RELEASE-1.1.0.md), se comparó el contenido descomprimido de cada entrada. Se conservaron **117 entradas en el mismo orden**, las **83 clases** y todos los recursos funcionales byte a byte. Solo cambió `version="1.2.0-rc.1"` por `version="1.2.0"` en `META-INF/neoforge.mods.toml`.
- `gradlew.bat --offline clean build publish`: **91 pruebas** sin fallos, errores ni omisiones. La [ABI comprobada de RC.1](rc1-1.2/ABI.txt) se conserva porque las clases son idénticas.
- Se volvió a arrancar el dedicado y a conectar el cliente con **el JAR estable definitivo**. En Café se abrió el espresso, se desactivó y se comprobó el estado al [reabrirlo](release-1.2.0/stable/stable-cafe-reopen.png). También se abrieron [molino](release-1.2.0/stable/stable-grinder-compact.png) y [paila](release-1.2.0/stable/stable-pan-compact.png) en compacto. En AWP se buscó Frost Bow, se abrió y cerró su [visor](release-1.2.0/stable/stable-preview.png) y se revisó el [catálogo compacto](release-1.2.0/stable/stable-awp-compact.png). El dedicado cerró con `stop`.

No se encontraron bloqueantes. No se certificaron otros backends, mods opcionales ni combinaciones distintas; tampoco se repitieron las pruebas JUnit de AWP, los 264 GameTests sobre el JAR estable o las campañas de rendimiento. La ejecución completa de GameTests y la revisión visual amplia corresponden a la candidata funcionalmente equivalente.
