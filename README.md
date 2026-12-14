# MCSquad UI

Biblioteca gráfica de MCSquad para Minecraft **26.4**, NeoForge desde **26.4.0.0-beta**, Java **25** y Gradle **9.2.1**. La versión estable **1.0.1** ofrece 19 componentes, árbol dinámico y dos rutas de dibujo. La fase 4 se probó con MCSquad **3.22.0** como referencia opcional.

[Descargar estable](https://raw.githubusercontent.com/wally720/mcsquad-ui/v1.0.1/artifacts/mcsquad-ui-1.0.1.jar) · [SHA-256](artifacts/SHA256SUMS) · [Pruebas y dictamen de 1.0.0](docs/RELEASE-1.0.0.md) · [Registro de consumidores](docs/CONSUMERS.md)

La línea 1.1 añade integración en pantallas nativas existentes, texto `Component`, visores extensibles, actualizaciones parciales y componentes de instrumentación. Consulta las [recetas 1.1](docs/COOKBOOK.md#recetas-11) y la [validación de la candidata](docs/rc1-1.1/RESULTS.md). 1.0.1 sigue siendo la versión estable.
**Fases 0–4 aprobadas. Adopción 5.1 y 5.2 aprobada técnica y artísticamente. Fase 5.3 aprobada tras revisión independiente. Fase 5.4 completada con la publicación estable de 1.0.0.** F8 abre sucesivamente Brisa, El relicario y Núcleo. F9 alterna la visibilidad y cambia el diseño en cada activación. [Capturas](docs/beta2/images) · [Comparaciones](docs/beta2/RESULTS.md)
[Guía para Codex](AGENTS.md) · [Recetas compilables](docs/COOKBOOK.md) · [Migración](docs/MIGRATION.md) · [Compatibilidad](docs/COMPATIBILITY.md) · [Matriz de beta.1](docs/phase-4/CAPABILITIES.md) · [Límites](docs/LIMITATIONS.md)

## UI Studio

[Integrar con Maven](docs/INTEGRATION.md) · [Consumidor independiente](examples/consumer) · [Laboratorios y pruebas](docs/beta2/TEST_REPORT.md) · [Rendimiento](docs/beta2/RESULTS.md)

Studio permanece apagado en el JAR distribuido. Actívalo con `-Dmcsquad.ui.studio=true` o usa la tarea runClient de desarrollo. En un mundo local pulsa **F7** para el catálogo, **F8** para inventario de supervivencia, **F9** para alternar HUD y **F10** para exportar studio.csv al directorio de trabajo. F7 requiere que no haya otra pantalla abierta.

| Componentes | Visor 3D |
|---|---|
| ![Studio](docs/phase-4/screenshots/01.png) | ![Equipo](docs/phase-4/screenshots/contrast.png) |

## Un árbol, tres identidades

| Moderna | Medieval | Futurista |
|---|---|---|
| ![Brisa](docs/phase-2/alpha-2/screenshots/moderna.png) | ![El relicario](docs/phase-2/alpha-2/screenshots/medieval.png) | ![Núcleo](docs/phase-2/alpha-2/screenshots/futurista.png) |

La demo cambia los trazados, materiales, fuentes y emblemas sin perder el estado de los controles. [Transiciones](docs/phase-2/alpha-2/recordings/temas.mp4) · [Emblema y aviso](docs/phase-2/alpha-2/recordings/emblema.mp4) · [Galería](docs/phase-2/alpha-2/screenshots)

## Probar la alpha

```sh
./gradlew clean build
./gradlew runClient
```

En Windows utiliza `gradlew.bat`. El JAR queda en `build/libs/`. Para abrir automáticamente la galería histórica añade `-Dmcsquad.ui.demo=true` a la JVM. La demostración se abre una vez al llegar al título. Sin la propiedad permanece inactiva.

Prueba el campo de nombre, las pestañas, el menú y el deslizador. Desmarca Resplandor para bloquear el deslizador. Vista previa abre el panel de materiales. Pulsa el emblema para mostrar una notificación. Tab y Mayús+Tab cambian el foco. Esc cierra el menú, el diálogo o la pantalla. Para comprobar el lado dedicado usa `./gradlew runServer` en un perfil de prueba aislado.

El extractor nativo sigue disponible. La ruta Art utiliza Java2D del JDK y una textura de Minecraft por superficie. El cliente de QA utilizó Vulkan por CPU. Revisa [rendimiento](docs/beta2/RESULTS.md) y [limitaciones](docs/LIMITATIONS.md) antes de integrar esta versión estable.

[Arquitectura](docs/ARCHITECTURE.md) · [API](docs/API.md) · [Componentes](docs/COMPONENTS.md) · [Hoja de ruta](docs/ROADMAP.md) · [Fase 1](docs/phase-1/TEST_REPORT.md)

Los principios son libertad artística, reutilización tecnológica y cero regresiones visuales como objetivo de migración. Las interfaces productivas permanecen intactas.

## Auditoría de la Fase 0

- [Resumen e índice de entregables](docs/audit/README.md)
- [Inventario de interfaces](docs/audit/INVENTORY.md)
- [Evaluación visual y capturas](docs/audit/VISUAL_AUDIT.md)
- [Auditoría técnica](docs/audit/TECHNICAL_AUDIT.md)
- [Matriz de componentes](docs/audit/COMPONENT_MATRIX.md)
- [Propuesta arquitectónica preliminar](docs/audit/ARCHITECTURE_PROPOSAL.md)
- [Plan de migración](docs/audit/MIGRATION_PLAN.md)
- [Pruebas y limitaciones](docs/audit/TEST_REPORT.md)
- [Capturas suplementarias de QA](docs/audit/screenshots/supplementary/README.md)
- [Informe HTML autocontenido](docs/audit/report.html)

El HTML se conserva íntegro mediante Git LFS. Descárgalo desde GitHub o recupéralo con `git lfs pull` y ábrelo en el navegador. Los enlaces de auditoría al código de repositorios privados requieren los permisos de origen.
