# Auditoría técnica

## Candidatos de extracción

| Hallazgo | Evidencia de código | Decisión y riesgo |
|---|---|---|
| Botones personalizados repiten estructura, extracción y estados | Market `MachineBuyerScreen.MarketButton`, `MachineAdminScreen.MarketButton`, `MachineStaffScreen.StaffButton`, `MachineStatisticsScreen.StatisticsButton`; Skins `SquadButton`; AWP `CodexButton`; Phone `BotonTelefono` | Conservar el contrato de Button, parametrizar pintor, icono, estados y sonido. Probar foco y narración en cada estilo. |
| Listas y cuadrículas resuelven el mismo problema con modelos distintos | Skins `SkinList`; Market `MachineBuyerScreen.ShopCard`; Phone `PanelDeInstacraft`, `DisposicionDeInstacraft`, `PanelDePedidos`; AWP `CodexClient.CatalogScreen` | Tomar como base la lista nativa de Skins y la geometría comprobable de Instacraft. Mantener la paginación comercial y del códice en cada aplicación. |
| Superficies, bordes y alfa tienen varias implementaciones | Phone `Pixeles`, `GeometriaRedondeadaFocused`, `EstiloDeTeleport`; AWP `CodexArt`; Skins `SquadButton`; Market botones locales | Extraer primitivos de recorte, color ARGB, relleno, borde, nueve segmentos y composición. Mantener texturas, radios y siluetas por vista. Evitar convertir geometría por píxel en comandos individuales cuando se repite. |
| Tres pipelines de previsualización distintos | Skins `SkinPreviewPictureRenderer` y `DynamicSkinTextures`; AWP `CodexArmor`, `CodexModel`, `CodexPreview`; Market `AssemblyPreview` | Compartir viewport, recorte, captura de gesto y estado de cámara. El renderer concreto conserva iluminación, atlas, escena y animación. Comparar coste con varias vistas simultáneas. |
| Los contenedores acoplan composición y slots | Market seis pantallas; Café cuatro; impresora de MCSquad; Heroes `MachineScreenParts` | Mantener `AbstractContainerMenu`, `AbstractContainerScreen`, sincronización y click de slots. Aplicar componentes a zonas sin slots y respetar tooltip, drag y orden de capas. |
| Navegación modal nativa y navegación manual conviven | Skins `LayeredConfirmScreen`, `SkinRenameScreen`; Phone `PantallaTelefono.Vista`, `PanelDeTeleport`; AWP `CatalogScreen` / `CodexPreview` | Adaptar pila nativa donde se necesite pantalla completa o modal. Resolver navegación dentro del dispositivo con estado local y restauración de foco/scroll. |
| Textos y entradas se ajustan por dominio | Market `NumericEditBox`; Phone `FiltroNumerico`, `Tipografia`, `EstiloDeInstacraft.Editor`; Skins `SkinRenameScreen` | Componer EditBox y validadores puros. Antes de extraer, cubrir selección, pegado, IME, longitudes, foco y anuncio de errores. |
| Las notificaciones tienen semánticas distintas | Skins `NoticeBoard`; MCSquad `AvisosBancarios`, `AvisosDeAppsSociales`, `HudDeAvisosDelReloj` y `HudDeLlamadas`; AWP `CodexClient` | Compartir colocación, cola y temporización. Mantener canales y reglas de prioridad en cada mod. Un mensaje que requiere respuesta no debe expirar como un toast. |
| Recursos dinámicos de usuario requieren ciclo de vida | Skins `OfficialSkinLoader`, `DynamicSkinTextures`; Phone `TexturasDeFotos`, `MiniaturasDeFotos`, `PresupuestoLru` | Aislar decodificación, alta/baja en hilo de render, deduplicación y presupuesto. La identidad de fotos y skins y sus flujos de persistencia quedan en su mod. |

## Foco, eventos, escalado y rendimiento

- La combinación de `Button` y `EditBox` con regiones dibujadas a mano requiere comprobar que el rectángulo interactivo coincida con el orden de extracción y el recorte. Probar Tab, Shift+Tab, flechas, Escape, click y scroll sobre controles anidados, además de foco al volver de un modal.
- Market y Café sitúan gráficos alrededor de contenedores y coordenadas de slots. Un cambio de layout requiere validar alineación, desplazamiento rápido de stacks, recetas, texto traducido y barra de inventario. Mantener la autoridad del servidor evita que un cambio de presentación altere precios, saldo o permisos.
- Phone y Watch usan tamaños lógicos internos y estilos de dispositivo. Los límites, transformaciones y puntero deben compartir una única conversión; probar BASICO, PRO y DUO, controles junto a esquinas recortadas y cambios de escala con una vista abierta.
- El coste de layout por cuadro, reordenación del catálogo, recomposición de listas, regiones de recorte anidadas, descargas y previews en GPU se considera riesgo estático. Medir asignaciones, latencia de apertura, número de widgets vivos, memoria de texturas y p95 de frame time con listas llenas; los tiempos bajo renderizado por software no son referencia de hardware de juego.
- Para migraciones de Minecraft, concentrar `GuiGraphicsExtractor`, tipos de entrada, `Identifier`, capas, render pipelines y recursos dinámicos en adaptadores de cliente. Heroes y los forks de Create abarcan generaciones distintas de APIs. Create incorpora su propia infraestructura de pantallas, widgets y Ponder/Flywheel según rama; sirve de referencia de interoperabilidad para el modpack.

## Libertad artística

| Familia | Preservar a nivel de recursos/renderer | Tecnología compartible |
|---|---|---|
| AWP | Páginas, portada, tipografías, sellos, sonidos, texturas de `gui/sprites/codex`, poses y equipo en 3D | Pestañas, lista, búsqueda, recorte, tooltip, selección y reloj de animación |
| SalvamePhone / Watch / Teleport | Carcasas y fondos, tipografías, iconos por app, haz y distorsión cuántica, máscara/esfera del reloj, sonidos y transparencia | Áreas clicables, listas, editores, diálogos, navegación y bandeja de avisos; efectos de mundo y esfera como extensiones |
| Skins | Iluminación, pose, fondos, destellos y jerarquía del selector; selector PNG nativo | Lista, diálogo, acciones y viewport con renderer específico |
| Market | Sprites de máquinas, tarjeta de oferta e iconografía comercial; preview de ensamblaje | Filtros, tarjetas, paginación, campos de importe y slots híbridos |
| Café / Heroes | Texturas y diagramas de cada máquina, pistas de energía y progreso; visor del traje específico | Marcos, barras vinculadas a datos y tooltips; inventario e integraciones externas híbridos |

## Riesgos confirmados en QA

- El selector de archivos de Skins ofrece un error visible si SDL carece de integración de diálogo. Este borde depende del sistema operativo y necesita una alternativa o un estado de recuperación en la vista anfitriona.
- La selección de versión NeoForge tiene consecuencias para la integración. Skins rechaza 26.4.0.21-beta con su metadato actual y MCSquad 3.22.1 exige esa línea. Curios 26.4 disponible queda fuera del rango del JAR MCSquad. Aislar adaptadores y verificar rangos desde los metadatos, además de compilar.
- Los capturadores del teléfono usan fixtures ligados a registros e índices internos. El fallo al abrir antes de enlazar componentes y el índice fuera de rango de la escena de marcos muestran dónde Studio necesita inicialización explícita, fixtures por identificadores y validación de capacidades.
