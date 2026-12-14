# Migración desde 0.3.0-alpha.4

Base aprobada eeee2745a57709e0dcaadedce5a8c2ed64185540. Trabaja en una rama del consumidor. Conserva capturas de referencia por pantalla, escala y tema. Prueba primero un perfil aislado.

1. Fija la etiqueta Maven v1.0.0, cambia la dependencia Gradle y declara el mismo rango exacto en neoforge.mods.toml. Actualiza ambos lados en bloque. Elimina JAR duplicados del perfil QA.
2. Recompila antes de adaptar. No hace falta sustituir Node, Theme, UiScreen, ArtScreen ni el menú. Conserva texturas, pintores, sonidos, fuentes y métricas del mod. Reemplaza dependencias de clases internas por los contratos de [API](API.md).
3. Conserva Details existente o adopta las sobrecargas con líneas y desplazamiento. Activa customCursor solo si implementas carried. En visores usa backdrop antes de render para contraste. Mantén la exposición como decisión independiente.
4. Desplaza mutaciones estructurales al hilo propietario y limpia recursos en lifecycle. El cierre puede propagar la primera excepción de desmontaje tras intentar liberar los demás controles.
5. Compara capturas y trazas, foco, edición, objetos transportados, recarga y convivencia de HUD. Comprueba el recuento en servidor con dos clientes. No apruebes cambios visuales involuntarios.
6. Ante un fallo, restaura conjuntamente el consumidor anterior, el descriptor y la biblioteca alpha.4 en cliente y servidor. Esta entrega no introduce migraciones de mundo.

No se migró ningún mod productivo en esta fase.

## Desde beta.2

Actualiza etiqueta, dependencia y rango exacto del descriptor a `[1.0.0]` para el mod mcsquad_ui en ambos lados (la dependencia Gradle va sin corchetes). Puedes mantener los Button existentes. Para migrar uno elimina el widget y su pintor y registra un único addControl con el mismo callback. Conserva las comprobaciones de servidor.

## Desde 1.0.0-rc.1

Cambia la etiqueta a v1.0.0, la coordenada a `com.mcsquad:mcsquad-ui:1.0.0` y el rango exacto de mcsquad_ui a `[1.0.0]`. Actualiza cliente y servidor juntos. Las clases y la API son idénticas a las de la candidata aprobada.

## Desde 1.0.0

Actualiza a `com.mcsquad:mcsquad-ui:1.0.1` y cambia cualquier rango exacto del consumidor de `[1.0.0]` a `[1.0.1]`. Si tu mod declara también una dependencia de NeoForge, revisa su rango para que admita las versiones que deseas instalar.
## De 1.0.1 o RC.1 a 1.1.0

1. Cambia la coordenada Maven a `com.mcsquad:mcsquad-ui:1.1.0` y, si el descriptor fijaba la versión anterior, actualiza el rango a `[1.1.0]`. Mantén los dos JAR separados y verifica sus sumas.
2. Compila y prueba la interfaz existente antes de adoptar una API nueva. No hace falta cambiar `String`, `draw` completo, `Viewport` ni los constructores de `NativeMenuScreen`.
3. Adopta de a una capacidad. Elige `RichText` para conservar estilos nativos; `NativeControls` para mantener una `Screen`; un `dirty` explícito si conoces las dos huellas; y diales o etapas si los datos ya existen. Conserva rutas anteriores si el renderer o el tooltip específico ya son correctos.

Véase [integración](INTEGRATION.md#adaptar-11-en-una-pantalla-existente) y el [registro de consumidores](CONSUMERS.md).
## Probar 1.2.0-rc.1

Fija `com.mcsquad:mcsquad-ui:1.2.0-rc.1` y revisa cualquier restricción exacta del descriptor. No hace falta migrar código: conserva tus llamadas existentes y adopta las [tres operaciones](API.md#extensiones-de-12) donde sean útiles.
