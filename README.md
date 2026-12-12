# MCSquad UI

Biblioteca gráfica para los mods de MCSquad. La **Fase 1** entrega el núcleo **0.1.0-alpha.1** para desarrollo y revisión. Los principios son libertad artística, reutilización tecnológica y cero regresiones visuales como objetivo de migración.

![Observatorio dentro de Minecraft](docs/phase-1/screenshots/base-1920x1080-gui3.png)

## Probar el núcleo

Minecraft **26.4** · NeoForge **26.4.0.0-beta** · Java **25** · Gradle **9.2.1**. MCSquad **3.22.0** es la referencia de compatibilidad y no se requiere para arrancar. El núcleo utiliza las API nativas y no incorpora bibliotecas gráficas externas.

- [Descargar el JAR de desarrollo](https://raw.githubusercontent.com/wally720/mcsquad-ui/v0.1.0-alpha.1/artifacts/mcsquad-ui-0.1.0-alpha.1.jar)
- [Arquitectura](docs/ARCHITECTURE.md) · [API y ejemplo](docs/API.md) · [Nueve componentes](docs/COMPONENTS.md)
- [Pruebas, capturas y límites](docs/phase-1/TEST_REPORT.md) · [Hoja de ruta](docs/ROADMAP.md)

```sh
./gradlew clean build
./gradlew runClient
```

El JAR queda en `build/libs/`. En Windows utiliza `gradlew.bat`. El cliente de desarrollo abre **Observatorio** una vez al llegar al título. Con el JAR instalado en otro perfil de prueba, añade `-Dmcsquad.ui.demo=true` a la JVM para abrirlo. Sin esa propiedad la demo permanece inactiva. Prueba Cargar, la brújula, Tab, Mayús+Tab, el campo de texto y la rueda sobre los canales. Esc vuelve al título. Para comprobar el lado dedicado usa `./gradlew runServer` en un entorno local aislado.

Los temas y pintores permiten variar la identidad por mod y pantalla. La demo es un entorno mínimo de validación. No se han migrado pantallas productivas ni desarrollado UI Studio. La auditoría histórica permanece pendiente de revisión.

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
