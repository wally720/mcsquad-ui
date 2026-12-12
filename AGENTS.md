# Trabajo en MCSquad UI

- Usa Java 25 y el wrapper Gradle 9.2.1. La matriz de referencia es Minecraft 26.4, NeoForge 26.4.0.0-beta y MCSquad 3.22.0.
- Conserva `docs/audit/` como registro de Fase 0. Documenta decisiones actuales fuera de esa carpeta.
- Mantén las clases de Minecraft cliente en `com.mcsquad.ui.client`. Evita referencias cliente en inicializadores comunes. El núcleo y sus pruebas de geometría deben ejecutarse sin abrir el juego.
- Modela la apariencia con temas y pintores. Mantén las operaciones de negocio, paquetes de red y activos específicos en los mods consumidores.
- Ejecuta `./gradlew clean build`. Para cambios visuales usa `./gradlew runClient` en un perfil de prueba y captura el resultado real, incluyendo un formato estrecho. Para cambios de carga arranca `./gradlew runServer` en un entorno local y cierra con `stop`.
- Guarda evidencias revisadas con resolución y escala efectiva. Excluye mundos, credenciales, identificadores privados, registros completos y JAR de terceros. Comprueba los enlaces y el informe de pruebas antes de publicar.
