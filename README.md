# MCSquad UI

MCSquad UI es el proyecto de una librería gráfica compartida para los mods del ecosistema MCSquad. Su plataforma objetivo es Minecraft 26.4 con NeoForge y Java 25. La propuesta parte de las API nativas del juego y de la infraestructura ya existente en los mods.

## Propósito

- **MCSquad UI** reunirá componentes, distribución, eventos y renderizado reutilizables.
- **MCSquad Design System** abarcará temas, estilos, texturas y recursos de identidad visual.
- **MCSquad UI Studio** servirá como catálogo interactivo y entorno de validación visual dentro de Minecraft.

Los principios del proyecto son libertad artística, reutilización tecnológica y cero regresiones visuales durante la migración. Cada mod podrá conservar su identidad y combinar componentes compartidos con interfaces nativas.

## Estado

La Fase 0 se entregó y está pendiente de revisión y aprobación. La auditoría incluye 301 entradas de inventario, 198 capturas de Minecraft incorporadas al informe y 91 clasificaciones visuales. El reporte de pruebas registra la cobertura pendiente. La arquitectura es preliminar y el desarrollo de la librería aún no ha empezado.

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
