# Estrategia de migración

| Orden | Alcance | Camino | Complejidad / condición |
|---|---|---|---|
| 0 | Referencias por pantalla, estado, variante y escala | Captura y registro de navegación antes de cambios | Alta por volumen; resolver huecos en QA |
| 1 | AWP códice, portada y catálogo | Migración técnica de botones, pestañas, búsqueda, clipping y lista | Media-alta; fixtures de colección y descubrimiento reproducibles |
| 2 | Skins y componentes de catálogo Market | Migración técnica y refinamientos concretos respaldados por evidencia; diálogos, estados y densidad | Media; preservar previews e interacción nativa |
| 3 | Market administración/personal, Café, impresora, Heroes | Híbrido con slots, menús y validación nativos | Media-alta; pruebas de servidor, cambios de roles y drag/shift-click |
| 4 | SalvamePhone | Extraer primero controles repetidos de una app; ampliar después a navegación, editor, avisos y galería | Alta; variantes BASICO/PRO/DUO, scroll, voz y fixtures multijugador |
| 5 | Watch y Teleport | Híbrido; componentes para launcher y panel, esfera, HUD y FX con renderer específico | Alta; compatibilidad con equipo/Curios, audio, red y orden de capas |
| Posterior | Rediseños completos individuales | Abrir diseño sólo para vistas con clasificación C respaldada y aceptación artística | Variable; versionar los baselines de forma expresa |
| Externos | Create forks e integraciones JEI/Curios/voz | Mantener integración nativa y permitir composición de borde | Alta si cambia 26.4; evita convertirlos en dependencias fundacionales |

## Códice como piloto

La rama AWP analizada ya incluye el códice `arsenal_codex`. El piloto sería migrar la presentación de ese producto existente. Cuenta con portada, catálogos, colección, pestañas, búsquedas, avisos, fuentes, sonidos y Picture-in-Picture. Cubre lo suficiente para ejercitar la API sin comenzar por inventarios sincronizados. Primer corte en portada y grid, segundo en ficha y navegación. Mantener `CodexItem`, `CodexDiscovery`, progreso y paquetes en AWP y dejar `CodexArmor` / `CodexModel` como extensiones. Criterios de salida por corte: comparación aprobada por escala y con datos, camino de teclado, retorno de foco, apertura y cierre de vista previa y regresión de desbloqueo. Estimación inicial: media para primitivas, alta para toda la ficha y el preview.

Para cada cambio mantener el baseline del mismo commit, resolución, idioma, estado y escena. Aceptar las diferencias deliberadas de diseño mediante una revisión explícita y registrar las diferencias inesperadas como regresiones. Conservar una vía de retorno por pantalla mediante el host original durante el piloto.
