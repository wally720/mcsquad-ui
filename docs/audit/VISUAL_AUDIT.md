# Auditoría visual

A conserva el diseño observado. B requiere un refinamiento concreto. C requiere replantear la presentación. P indica evidencia insuficiente para la vista o el estado. Cada clasificación corresponde al estado capturado. Las comparaciones requieren igual escenario y recurso, con escala o resolución registrada.

Se consideran identidad, calidad artística, jerarquía y alineación, legibilidad, navegación, consistencia, respuesta a interacción, movimiento, adaptación y accesibilidad. Una captura estática permite valorar el cuadro observado. Movimiento, navegación de teclado, narración y adaptación múltiple requieren sus propias pruebas.

## Market

| Vista | Clase | Observación y evidencia |
|---|---|---|
| GuideBookItem | P | Pendiente. El perfil de Market se ejecutó sin la integración opcional Modonomicon.  |
| AssemblyTableScreen | B | Vista 3D clara, marco comercial y agrupación básica. La lista, los modificadores y las cantidades mantienen demasiada densidad junto al preview. Reservar anchura para nombres y diferenciar requisitos faltantes de controles. [Captura 1](screenshots/market/assembly-table-screen/ensamblaje-vacio-1920x1080-gui3.png) |
| AssemblyTableScreen · Vista del modelo | P | Pendiente de ejecución visual para esta vista o estado.  |
| AssemblyTableScreen · Selección de estilo | P | Pendiente de ejecución visual para esta vista o estado.  |
| MachineAdminScreen | B | Marco e iconografía comercial coherentes. Los números de oferta carecen de descripción y la fila de acciones tiene pesos visuales similares. Etiquetar la selección y separar edición de accesos de operación. [Captura 1](screenshots/market/machine-admin-screen/administracion-1920x1080-gui3.png) |
| MachineAdminScreen · Gestión de personal | P | Pendiente de ejecución visual para esta vista o estado.  |
| MachineAdminScreen · Edición de oferta | B | La miniatura permite reconocer la oferta elegida tras usar el objeto. El flujo cursor, Usar objeto y Guardar oferta queda implícito. Añadir instrucción junto al área editable y confirmación inline. [Captura 1](screenshots/market/machine-admin-screen-edicion-de-oferta/oferta-editada-1920x1080-gui3.png) |
| MachineBuyerScreen | P | Pendiente de ejecución visual para esta vista o estado.  |
| MachineBuyerScreen · Oferta vacía | B | Cabecera comercial e indicadores de moneda reconocibles. El panel vacío deja el mensaje aislado en una gran superficie. Añadir un estado vacío con jerarquía y espacio proporcional. [Captura 1](screenshots/market/machine-buyer-screen-oferta-vacia/comprador-vacio-1920x1080-gui3.png) |
| MachineBuyerScreen · Tarjetas con oferta | A | Tarjeta, selección, detalles, lotes y saldo forman una secuencia visual clara. La compra conserva el contexto y actualiza saldo, stock y mensaje. Conservar marcos, acentos e iconografía comercial. [Captura 1](screenshots/market/machine-buyer-screen-tarjetas-con-oferta/comprador-con-oferta-1920x1080-gui3.png) [Captura 2](screenshots/market/machine-buyer-screen-tarjetas-con-oferta/comprador-compra-1920x1080-gui3.png) |
| MachineBuyerScreen · Tooltip de producto | B | El tooltip aporta nombre y precio por lote. Sobre la única tarjeta tapa parte del contenido que está describiendo. Probar un anclaje alternativo y comprobar la misma información con teclado. [Captura 1](screenshots/market/machine-buyer-screen-tooltip-de-producto/comprador-tooltip-1920x1080-gui3.png) |
| MachineContentsScreen | P | Pendiente de ejecución visual para esta vista o estado.  |
| MachineContentsScreen · Almacenamiento | C | La cuadrícula de ranuras domina un panel de estilo y color ajenos al flujo comercial. Alinear con el marco Market y distinguir inventario, stock y acción de regreso. [Captura 1](screenshots/market/machine-contents-screen-almacenamiento/almacen-1920x1080-gui3.png) [Captura 2](screenshots/market/machine-contents-screen-almacenamiento/almacen-con-stock-1920x1080-gui3.png) |
| MachineContentsScreen · Recaudación | C | El panel replica casi toda la composición del almacén. El título es la señal principal para distinguir retirar ingresos de gestionar stock. Rediseñar la jerarquía y enfatizar el carácter de sólo extracción. [Captura 1](screenshots/market/machine-contents-screen-recaudacion/recaudacion-1920x1080-gui3.png) |
| MachineStaffScreen | B | El campo de alta y las acciones de rol tienen posiciones claras. El vacío se representa con filas sin contenido y el retorno usa un símbolo pequeño. Añadir un estado vacío explicativo y una etiqueta de retorno. [Captura 1](screenshots/market/machine-staff-screen/personal-1920x1080-gui3.png) |
| MachineStatisticsScreen | P | Pendiente de ejecución visual para esta vista o estado.  |
| MachineStatisticsScreen · Resumen | B | Pestañas y marco mantienen la familia Market. Todos los indicadores del resumen tienen tamaño similar y se acumulan en una columna densa. Separar totales, comisiones y moneda con grupos y columnas. [Captura 1](screenshots/market/machine-statistics-screen-resumen/estadisticas-1920x1080-gui3.png) |
| MachineStatisticsScreen · Productos | P | Pendiente de ejecución visual para esta vista o estado.  |
| MachineStatisticsScreen · Historial | P | Pendiente de ejecución visual para esta vista o estado.  |
| MarketMachines · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |

## Skins

| Vista | Clase | Observación y evidencia |
|---|---|---|
| LayeredConfirmScreen | C | La consecuencia se expresa en una sola línea y las dos opciones tienen la misma prominencia. Rediseñar con ancho de lectura, nombre de la skin y acción destructiva distinguible. [Captura 1](screenshots/skins/layered-confirm-screen/confirmar-eliminar-1920x1080-gui3.png) |
| MainMenuSkinWidget | A | El avatar, partículas y botón de marco dorado incorporan identidad al título sin cubrir sus controles principales. El tooltip identifica el acceso y da contexto al icono. [Captura 1](screenshots/skins/main-menu-skin-widget/titulo-tooltip-1920x1080-gui3.png) |
| MainMenuSkinWidget · Acceso desde pausa | B | El acceso en esquina preserva el menú nativo y el avatar con partículas aporta identidad. El rótulo sobre cielo claro pierde contraste y el botón depende del icono. Reforzar el rótulo y asegurar un nombre accesible. [Captura 1](screenshots/skins/main-menu-skin-widget-acceso-desde-pausa/pausa-1920x1080-gui3.png) [Captura 2](screenshots/skins/main-menu-skin-widget-acceso-desde-pausa/pausa-tooltip-1920x1080-gui4.png) |
| NativeFilePicker | P | Pendiente de ejecución visual para esta vista o estado.  |
| NoticeBoard | P | Pendiente de ejecución visual para esta vista o estado.  |
| SkinPreviewWidget | P | Pendiente de ejecución visual para esta vista o estado.  |
| SkinRenameScreen | C | La capa aísla el campo activo, pero la edición usa controles vanilla pequeños y queda disociada de la lista. Replantear el diálogo con jerarquía y estilo de Skins, conservando edición y foco nativos. [Captura 1](screenshots/skins/skin-rename-screen/renombrar-1920x1080-gui3.png) |
| SkinSelectionScreen | P | Pendiente de ejecución visual para esta vista o estado.  |
| SkinSelectionScreen · Estado vacío | B | El consejo ilustrado y el avatar crean identidad. Se ve el avatar duplicado del menú de fondo y los botones deshabilitados compiten por espacio. Aumentar opacidad donde cruza texto y acercar Examinar al mensaje vacío. En GUI 4, desde pausa, el botón Brazos trunca el estado y el avatar del selector queda reducido. [Captura 1](screenshots/skins/skin-selection-screen-estado-vacio/biblioteca-vacia-1920x1080-gui3.png) [Captura 2](screenshots/skins/skin-selection-screen-estado-vacio/biblioteca-vacia-1920x1080-gui4.png) |
| SkinSelectionScreen · Biblioteca con datos | B | La lista y el estado seleccionado se distinguen, y la selección activa aplicar, renombrar y borrar. Reducir la competencia del menú visible detrás y reforzar la relación entre fila y avatar. [Captura 1](screenshots/skins/skin-selection-screen-biblioteca-con-datos/biblioteca-con-datos-1920x1080-gui3.png) [Captura 2](screenshots/skins/skin-selection-screen-biblioteca-con-datos/biblioteca-seleccion-1920x1080-gui3.png) |
| SkinSelectionScreen · Avisos | P | Pendiente de ejecución visual para esta vista o estado.  |
| SkinSelectionScreen · Importación | B | Examinar devuelve un mensaje claro al faltar el selector del SO. El mensaje queda lejos del botón y reemplaza información de la biblioteca. Ubicar el error cerca del control y mantener visible el estado de biblioteca. [Captura 1](screenshots/skins/skin-selection-screen-importacion/importar-selector-indisponible-1920x1080-gui3.png) |

## Armors & Weapons

| Vista | Clase | Observación y evidencia |
|---|---|---|
| CatalogScreen | P | Pendiente de ejecución visual para esta vista o estado.  |
| CatalogScreen · Inicio | A | La tipografía editorial, los sellos y tarjetas por familia dan carácter al códice. Rango, progreso y diario vacío tienen roles diferenciados. Conservar paleta, imagen y ritmo. La notificación de tutorial nativa se superpone al extremo superior en el perfil de QA. Con una pieza descubierta, el diario y el progreso se actualizan y aparece un aviso vanilla de logro. [Captura 1](screenshots/awp/catalog-screen-inicio/codice-inicio-1920x1080-gui3.png) [Captura 2](screenshots/awp/catalog-screen-inicio/codice-hallazgo-1920x1080-gui3.png) |
| CatalogScreen · Catálogo | B | Filtros, búsqueda, siluetas y fichas forman una estructura clara. Hay nombres truncados en tarjetas y la paginación queda en controles muy pequeños. Añadir acceso al nombre completo y ampliar objetivos de navegación. En GUI 4 se mantienen las dos columnas; la silueta se reduce y el truncamiento aumenta en varias tarjetas. [Captura 1](screenshots/awp/catalog-screen-catalogo/codice-catalogo-1920x1080-gui3.png) [Captura 2](screenshots/awp/catalog-screen-catalogo/codice-catalogo-1920x1080-gui4.png) |
| CatalogScreen · Colección | B | Los sellos y rangos distinguen la colección del catálogo. A 1280 × 800 se reducen a dos columnas por panel, con menos hitos visibles y varias etiquetas partidas. Añadir una señal de continuidad del diario y revisar contraste de bloqueados. [Captura 1](screenshots/awp/catalog-screen-coleccion/codice-coleccion-1920x1080-gui3.png) [Captura 2](screenshots/awp/catalog-screen-coleccion/codice-coleccion-1280x800-gui3.png) |
| CatalogScreen · Ficha · Datos | B | La ficha bloqueada conserva silueta y aviso en un panel carmesí. Aumentar contraste del aviso y jerarquía de la pista de desbloqueo. Una ficha descubierta añade un modelo, métricas y detalle. La etiqueta de ranura se corta y debe admitir más espacio o tooltip de texto completo. [Captura 1](screenshots/awp/catalog-screen-ficha-datos/codigo-detalle-bloqueado-1920x1080-gui3.png) [Captura 2](screenshots/awp/catalog-screen-ficha-datos/codice-ficha-descubierta-1920x1080-gui3.png) |
| CatalogScreen · Ficha · Habilidad | B | La pestaña separa efecto del equipo de las métricas. El texto corrido queda denso en el panel inferior; destacar condición, efecto y enfriamiento. [Captura 1](screenshots/awp/catalog-screen-ficha-habilidad/codice-ficha-habilidad-1920x1080-gui3.png) |
| CatalogScreen · Ficha · Procedencia | B | La procedencia queda separada en una pestaña reconocible. Integrar mejor la pista de obtención y evitar que quede enterrada en un panel predominantemente vacío. [Captura 1](screenshots/awp/catalog-screen-ficha-procedencia/codice-ficha-procedencia-1920x1080-gui3.png) |
| CatalogScreen · Ficha · Comparación | B | La pestaña tiene un estado inicial explícito y acceso a referencia vanilla. Acercar la acción de elegir referencia al mensaje y distinguir qué se compara. [Captura 1](screenshots/awp/catalog-screen-ficha-comparacion/codice-ficha-comparacion-1920x1080-gui3.png) |
| CatalogScreen · Avisos de descubrimiento | P | Pendiente de ejecución visual para esta vista o estado.  |
| CodexPreview | A | El avatar ocupa el centro; fondo, borde y título mantienen el estilo de Crimson y los avatares de referencia tienen un selector separado. Mantener el renderer y la composición. [Captura 1](screenshots/awp/codex-preview/codice-preview-1920x1080-gui3.png) |
| CrimsonTooltip | B | El tooltip nativo muestra atributos y bonificación con contraste cromático. La descripción larga se acerca al borde inferior, y el nombre del efecto compite con los atributos. Estructurar los valores y condiciones en bloques breves. [Captura 1](screenshots/awp/crimson-tooltip/crimson-tooltip-1920x1080-gui3.png) |

## Café de Origen

| Vista | Clase | Observación y evidencia |
|---|---|---|
| EspressoMachineScreen | B | La fila de bebidas y la cuadrícula de ingredientes construyen una jerarquía operativa clara. El estado ON es pequeño y queda aislado debajo de la salida. Asociar energía a la cabecera y reforzar la etiqueta de selección por un indicador distinto del color. [Captura 1](screenshots/cafe-de-origen/espresso-machine-screen/espresso-vacio-1920x1080-gui3.png) |
| HandGrinderScreen | B | La selección de molienda por color es reconocible. Entrada y salida aparecen como huecos sin etiquetas junto a los botones. Añadir etiquetas y una indicación que funcione con paleta de alto contraste. [Captura 1](screenshots/cafe-de-origen/hand-grinder-screen/molino-vacio-1920x1080-gui3.png) |
| PaneleraScreen | C | El marco y las ranuras dan un aspecto de inventario genérico. La barra oscura y las dos filas transmiten poca diferencia entre insumo, combustible y resultado. Replantear como una secuencia del proceso y reforzar la salida. [Captura 1](screenshots/cafe-de-origen/panelera-screen/panelera-vacia-1920x1080-gui3.png) |
| PourOverScreen | B | El orden de ingredientes se entiende por las etiquetas. El texto operativo queda separado de la barra oscura y los slots. Integrar el estado con la barra y mostrar grados de preparación de forma explícita. [Captura 1](screenshots/cafe-de-origen/pour-over-screen/filtrado-vacio-1920x1080-gui3.png) |
| EspressoItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| GroundCoffeeItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| GuarapoItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| MilkBottleItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| MilkCoffeeItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| RoastedCoffeeBeansItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| SpecialCoffeeItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| TintoItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| WaterPitcherItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |

## SalvamePhone / Watch / Teleport

| Vista | Clase | Observación y evidencia |
|---|---|---|
| AvisosBancarios | P | Pendiente de ejecución visual para esta vista o estado.  |
| AvisosDeAppsSociales | P | Pendiente de ejecución visual para esta vista o estado.  |
| BadgeDelTelefonoCliente | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · MENU | B | Carcasa, iconos y widgets mantienen una metáfora coherente de teléfono. Los rótulos pequeños funcionan peor junto al fondo saturado y en iconos visualmente similares. Mejorar contraste y conservar formas y jerarquía. [Captura 1](screenshots/salvamephone/pantalla-telefono-menu/inicio-pro-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-menu/00-basico-menu-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-menu/21-pro-pro-menu-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-telefono-menu/46-duo-duo-menu-1920x1080-gui3.png) |
| PantallaTelefono · INSTACRAFT | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · EXPLORAR | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · PEDIDOS | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · TELEPORT | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · BANCO | B | El saldo tiene una jerarquía clara y los iconos distinguen las operaciones. El logo recibe más área que el bloque operativo y algunos rótulos son pequeños. Dar más tamaño a las etiquetas y acercar solicitudes a las operaciones. [Captura 1](screenshots/salvamephone/pantalla-telefono-banco/banco-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-banco/02-basico-banco-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-banco/22-pro-pro-banco-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-telefono-banco/51-duo-duo-banco-1920x1080-gui3.png) |
| PantallaTelefono · DEPOSITAR | B | La selección por moneda y el total muestran el cálculo. Agrupar denominaciones y explicar disponibilidad junto al control activo. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-depositar/03-basico-depositar-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-depositar/23-pro-pro-depositar-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-depositar/55-duo-duo-depositar-1920x1080-gui3.png) |
| PantallaTelefono · RETIRAR | B | El control de cantidades y el total permiten revisar el retiro. Dar prioridad al saldo utilizable y reforzar el contraste de cantidades bajas. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-retirar/04-basico-retirar-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-retirar/24-pro-pro-retirar-1920x1080-gui3.png) |
| PantallaTelefono · TRANSFERIR | B | Destino, cantidad y saldo restante siguen un orden entendible. Los límites de entrada y el botón inactivo presentan escaso contraste. Reforzar foco, pista de formato y motivo de deshabilitación. [Captura 1](screenshots/salvamephone/pantalla-telefono-transferir/transferir-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-transferir/05-basico-transferir-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-transferir/25-pro-pro-transferir-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-telefono-transferir/56-duo-duo-transferir-1920x1080-gui3.png) |
| PantallaTelefono · CONFIRMAR | B | Se distinguen detalles y acciones. Hacer que destinatario, total y comisión sean fáciles de comparar antes de confirmar. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-confirmar/06-basico-confirmar-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-confirmar/26-pro-pro-confirmar-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-confirmar/58-duo-duo-confirmar-1920x1080-gui3.png) |
| PantallaTelefono · ELEGIR_CONTACTO | B | El selector permite reasignar el destino sin perder la navegación de transferencia. Distinguir el estado seleccionado de las filas normales. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-elegir-contacto/57-duo-duo-elegir-contacto-1920x1080-gui3.png) |
| PantallaTelefono · HISTORIAL | B | La lista reúne movimientos. Reforzar el contraste de metadatos y alinear importes para lectura rápida. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-historial/07-basico-historial-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-historial/27-pro-pro-historial-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-historial/52-duo-duo-historial-1920x1080-gui3.png) |
| PantallaTelefono · SOLICITUDES | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · NUEVA_SOLICITUD | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · DETALLE_SOLICITUD | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · AGENDA | B | La fila Mi número queda visible y el estado vacío tiene una acción sugerida. El texto de ayuda y el enlace Inicio tienen contraste bajo. Hacer que añadir sea una acción textual además del signo +. [Captura 1](screenshots/salvamephone/pantalla-telefono-agenda/contactos-vacio-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-agenda/08-basico-agenda-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-agenda/28-pro-pro-agenda-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-telefono-agenda/49-duo-duo-agenda-1920x1080-gui3.png) |
| PantallaTelefono · CONTACTO | B | El contacto tiene acciones en una pantalla propia. Identificar las acciones menos frecuentes y separar la edición. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-contacto/09-basico-contacto-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-contacto/29-pro-pro-contacto-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-contacto/50-duo-duo-contacto-1920x1080-gui3.png) |
| PantallaTelefono · EDITAR_CONTACTO | B | El formulario usa entradas escalonadas. Dar más contraste a las cajas y diferenciar los estados de foco y de error. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-editar-contacto/10-basico-editar-contacto-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-editar-contacto/30-pro-pro-editar-contacto-1920x1080-gui3.png) |
| PantallaTelefono · MI_NUMERO | B | La gestión del número tiene una vista dedicada. Destacar el valor actual y explicar el efecto del cambio cerca de la acción. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-mi-numero/11-basico-mi-numero-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-mi-numero/31-pro-pro-mi-numero-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-mi-numero/54-duo-duo-mi-numero-1920x1080-gui3.png) |
| PantallaTelefono · CONFIRMAR_NUMERO | B | La alerta separa revisión y decisión. Hacer más evidente qué número se conserva al cancelar. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-confirmar-numero/12-basico-confirmar-numero-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-confirmar-numero/32-pro-pro-confirmar-numero-1920x1080-gui3.png) |
| PantallaTelefono · MENSAJES | B | El mensaje vacío indica cómo empezar. El gris sobre el degradado oscuro dificulta leer esa ayuda y crear depende del signo +. Dar una acción primaria con texto. [Captura 1](screenshots/salvamephone/pantalla-telefono-mensajes/mensajes-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-mensajes/13-basico-mensajes-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-mensajes/33-pro-pro-mensajes-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-telefono-mensajes/47-duo-duo-mensajes-1920x1080-gui3.png) |
| PantallaTelefono · LLAMADAS | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · ELEGIR_CONTACTO_LLAMADA | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaTelefono · NUEVO_MENSAJE | B | El selector permite buscar un destinatario. Dar una pista persistente sobre el formato de número o nombre aceptado. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-nuevo-mensaje/14-basico-nuevo-mensaje-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-nuevo-mensaje/34-pro-pro-nuevo-mensaje-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-nuevo-mensaje/53-duo-duo-nuevo-mensaje-1920x1080-gui3.png) |
| PantallaTelefono · CHAT | A | Burbujas diferenciadas, cabecera de identidad y compositor fijado conservan la metáfora de mensajería. Mantener alineación y tratamiento del fondo en cada carcasa. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-chat/15-basico-chat-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-chat/35-pro-pro-chat-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-chat/48-duo-duo-chat-1920x1080-gui3.png) |
| PantallaTelefono · GRUPOS | B | La entrada de invitaciones está jerarquizada. El estado vacío tiene poco contraste y la acción de crear está apartada. Añadir una acción dentro del estado vacío. [Captura 1](screenshots/salvamephone/pantalla-telefono-grupos/grupos-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-grupos/69-basico-grupos-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-grupos/76-pro-pro-grupos-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-telefono-grupos/80-duo-duo-grupos-1920x1080-gui3.png) |
| PantallaTelefono · NUEVO_GRUPO | B | Nombre y selección se distinguen. Hacer explícitas las razones de deshabilitación y el límite de miembros. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-nuevo-grupo/70-basico-nuevo-grupo-1920x1080-gui3.png) |
| PantallaTelefono · INVITACIONES | B | La lista concentra los pendientes. Destacar el estado de respuesta y separar las acciones de decisión. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-invitaciones/71-basico-invitaciones-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-invitaciones/79-pro-pro-invitaciones-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-invitaciones/83-duo-duo-invitaciones-1920x1080-gui3.png) |
| PantallaTelefono · CHAT_GRUPO | B | Las burbujas mantienen el estilo de Mensajes. La atribución de autor y hora tiene menos jerarquía; reforzar esa distinción entre participantes. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-chat-grupo/72-basico-chat-grupo-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-chat-grupo/77-pro-pro-chat-grupo-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-chat-grupo/81-duo-duo-chat-grupo-1920x1080-gui3.png) |
| PantallaTelefono · MIEMBROS | B | La lista permite reconocer identidad y roles. Mejorar lectura de permisos y separar las acciones administrativas. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-miembros/73-basico-miembros-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-miembros/78-pro-pro-miembros-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-miembros/82-duo-duo-miembros-1920x1080-gui3.png) |
| PantallaTelefono · INVITAR_GRUPO | B | El selector reutiliza el patrón de agenda. Hacer visibles los participantes ya invitados y el estado de envío. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-invitar-grupo/74-basico-invitar-grupo-1920x1080-gui3.png) |
| PantallaTelefono · CONFIRMAR_CIERRE | B | La confirmación expone una acción de grupo. Hacer más evidente el alcance y la diferencia entre cerrar y volver. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-confirmar-cierre/75-basico-confirmar-cierre-1920x1080-gui3.png) |
| PantallaTelefono · AJUSTES | B | La miniatura y el chevrón identifican el acceso de fondo. El nombre del estado Original es tenue. Reforzar contraste del valor actual conservando el patrón de fila. [Captura 1](screenshots/salvamephone/pantalla-telefono-ajustes/ajustes-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-ajustes/37-pro-pro-ajustes-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-ajustes/59-duo-duo-ajustes-1920x1080-gui3.png) |
| PantallaTelefono · FONDOS | B | Las miniaturas diferencian los fondos disponibles y bloqueados. Garantizar que bloqueo, nombre y selección se identifiquen sin depender del color. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-fondos/38-pro-pro-fondos-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-fondos/39-pro-pro-fondos-2-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-fondos/40-pro-pro-fondos-3-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-telefono-fondos/60-duo-duo-fondos-1920x1080-gui3.png) |
| PantallaTelefono · VER_FONDO | A | La imagen ocupa el área de vista previa y mantiene la identidad del dispositivo; conservar ese encuadre al compartir controles. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-ver-fondo/41-pro-pro-ver-buzo-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-ver-fondo/42-pro-pro-ver-libre-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-ver-fondo/43-pro-pro-ver-bloqueado-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-telefono-ver-fondo/61-duo-duo-ver-nubes-1920x1080-gui3.png) [Captura 5](screenshots/salvamephone/pantalla-telefono-ver-fondo/62-duo-duo-ver-libre-1920x1080-gui3.png) [Captura 6](screenshots/salvamephone/pantalla-telefono-ver-fondo/63-duo-duo-ver-bloqueado-1920x1080-gui3.png) |
| PantallaTelefono · GALERIA | B | En vacío queda visible cómo empezar con Cámara y existe acceso a carpeta. El texto central y la acción de carpeta tienen contraste bajo. Convertir el acceso de captura en acción directa y reforzar legibilidad. [Captura 1](screenshots/salvamephone/pantalla-telefono-galeria/galeria-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-galeria/17-basico-galeria-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-galeria/18-basico-galeria-vacia-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-telefono-galeria/44-pro-pro-galeria-1920x1080-gui3.png) [Captura 5](screenshots/salvamephone/pantalla-telefono-galeria/64-duo-duo-galeria-1920x1080-gui3.png) |
| PantallaTelefono · VER_FOTO | B | La foto domina el área del dispositivo. Aumentar claridad de acciones secundarias en imágenes con contraste variable. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-ver-foto/19-basico-ver-foto-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-ver-foto/45-pro-pro-ver-foto-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-ver-foto/65-duo-duo-ver-foto-1920x1080-gui3.png) |
| PantallaTelefono · CONFIRMAR_BORRAR_FOTO | B | La alerta interrumpe una acción destructiva. Dar prioridad al nombre o vista previa de la foto y diferenciar cancelar. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-confirmar-borrar-foto/20-basico-borrar-foto-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-confirmar-borrar-foto/66-duo-duo-borrar-foto-1920x1080-gui3.png) |
| PantallaTelefono · Enlace web | C | La confirmación de enlace usa el diálogo nativo a pantalla completa y corta la continuidad del dispositivo. Mantener las comprobaciones de apertura y dar al modal mayor continuidad visual. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-enlace-web/01-basico-web-1920x1080-gui3.png) |
| PantallaTelefono · Aviso bancario | B | El aviso aparece sobre la vista actual. La persistencia y el espacio asignado al mensaje largo deben verificarse con datos y zoom. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/pantalla-telefono-aviso-bancario/16-basico-aviso-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-telefono-aviso-bancario/36-pro-pro-aviso-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-telefono-aviso-bancario/68-duo-duo-aviso-1920x1080-gui3.png) |
| AlbumDeFotos | P | Pendiente de ejecución visual para esta vista o estado.  |
| ModoCamara | A | Marcas periféricas, indicador de zoom y confirmación pequeña dejan libre el encuadre. Se capturaron el visor a 4× y fotogramas alrededor del disparo. Conservar la información periférica y probar el destello con opciones de accesibilidad. [Captura 1](screenshots/salvamephone/modo-camara/mundo-camara-visor-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/modo-camara/mundo-camara-destello-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/modo-camara/mundo-camara-miniatura-1920x1080-gui3.png) |
| SelectorDeImagenes | P | Pendiente de ejecución visual para esta vista o estado.  |
| VisorDeFoto | B | La foto tiene prioridad visual a pantalla completa. Reforzar visibilidad de instrucciones de salida cuando la imagen usa colores similares a los controles. Muestra con datos de QA cargados en la interfaz real. [Captura 1](screenshots/salvamephone/visor-de-foto/67-basico-visor-foto-1920x1080-gui3.png) |
| PanelDeExplorar | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeExplorar · Feed | B | El marco verde y los filtros distinguen Explorar. Varias acciones se presentan sólo por icono y el estado sin resultados tiene contraste bajo. Añadir nombres y explicar qué filtro limita los resultados. [Captura 1](screenshots/salvamephone/panel-de-explorar-feed/explorar-1920x1080-gui3.png) |
| PanelDeExplorar · Ficha | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeExplorar · Comentarios | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeExplorar · Categoría | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeExplorar · Orden | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeExplorar · Avisos | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaDeImpresora | C | Los paneles grises de slots y fotos están unidos por proximidad. El estado vacío y los controles pequeños de paginación diluyen el flujo. Rediseñar el recorrido de foto a consumibles y resultado con una superficie unificada. La prueba con datos mostró selección, estado de impresión y mensaje de resultado. El progreso depende de una línea de texto de poco peso visual. [Captura 1](screenshots/salvamephone/pantalla-de-impresora/impresora-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/pantalla-de-impresora/fotos_07_impresora_menu-1920x1080-gui3.png) [Captura 3](screenshots/salvamephone/pantalla-de-impresora/fotos_08_impresora_foto_elegida-1920x1080-gui3.png) [Captura 4](screenshots/salvamephone/pantalla-de-impresora/fotos_09_impresora_imprimiendo-1920x1080-gui3.png) [Captura 5](screenshots/salvamephone/pantalla-de-impresora/fotos_10_impresora_terminada-1920x1080-gui3.png) |
| PanelDeInstacraft | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeInstacraft · FEED | B | Instacraft se distingue por su barra de acciones e iconografía. En el feed vacío el área útil queda poco informativa; nombrar los iconos y destacar la primera acción disponible. Las variantes con datos en GUI 4 muestran imágenes, reacciones y autor con jerarquía clara; parte de la descripción queda cerca del borde al pie. [Captura 1](screenshots/salvamephone/panel-de-instacraft-feed/instacraft-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/panel-de-instacraft-feed/basico-feed-foto-1920x1080-gui4.png) [Captura 3](screenshots/salvamephone/panel-de-instacraft-feed/basico-feed-texto-1920x1080-gui4.png) [Captura 4](screenshots/salvamephone/panel-de-instacraft-feed/duo-feed-foto-1920x1080-gui4.png) [Captura 5](screenshots/salvamephone/panel-de-instacraft-feed/duo-feed-texto-1920x1080-gui4.png) [Captura 6](screenshots/salvamephone/panel-de-instacraft-feed/pro-feed-foto-1920x1080-gui4.png) [Captura 7](screenshots/salvamephone/panel-de-instacraft-feed/pro-feed-texto-1920x1080-gui4.png) |
| PanelDeInstacraft · PERFIL | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeInstacraft · DETALLE | B | La imagen y los contadores ocupan el foco principal. Dar ancho al compositor y nombres visibles a los iconos de acción. Captura en el cliente real con datos de prueba. [Captura 1](screenshots/salvamephone/panel-de-instacraft-detalle/basico-detalle-foto-1920x1080-gui4.png) [Captura 2](screenshots/salvamephone/panel-de-instacraft-detalle/duo-detalle-foto-1920x1080-gui4.png) [Captura 3](screenshots/salvamephone/panel-de-instacraft-detalle/pro-detalle-foto-1920x1080-gui4.png) |
| PanelDeInstacraft · COMPONER | B | El editor tiene contador, vista previa y una acción primaria reconocible. Separar con más claridad la vista previa de la zona editable. Captura en el cliente real con datos de prueba. [Captura 1](screenshots/salvamephone/panel-de-instacraft-componer/basico-compositor-texto-1920x1080-gui4.png) [Captura 2](screenshots/salvamephone/panel-de-instacraft-componer/duo-compositor-texto-1920x1080-gui4.png) [Captura 3](screenshots/salvamephone/panel-de-instacraft-componer/pro-compositor-texto-1920x1080-gui4.png) |
| PanelDeInstacraft · FOTOS | B | La cuadrícula permite comparar miniaturas y paginar. El nombre de foto se trunca; ofrecer título completo o metadatos al enfocarla. Captura en el cliente real con datos de prueba. [Captura 1](screenshots/salvamephone/panel-de-instacraft-fotos/basico-selector-miniaturas-1920x1080-gui4.png) [Captura 2](screenshots/salvamephone/panel-de-instacraft-fotos/duo-selector-miniaturas-1920x1080-gui4.png) [Captura 3](screenshots/salvamephone/panel-de-instacraft-fotos/pro-selector-miniaturas-1920x1080-gui4.png) |
| PanelDeInstacraft · AVISOS | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeInstacraft · Datos de foto | A | La ficha distingue coordenadas, dimensión y autor con rótulos e iconos claros. Mantener jerarquía y estados explícitos sin datos. Captura en el cliente real con datos de prueba. [Captura 1](screenshots/salvamephone/panel-de-instacraft-datos-de-foto/basico-datos-abiertos-1920x1080-gui4.png) [Captura 2](screenshots/salvamephone/panel-de-instacraft-datos-de-foto/basico-datos-desconocidos-1920x1080-gui4.png) [Captura 3](screenshots/salvamephone/panel-de-instacraft-datos-de-foto/basico-datos-sin-ubicacion-1920x1080-gui4.png) [Captura 4](screenshots/salvamephone/panel-de-instacraft-datos-de-foto/duo-datos-abiertos-1920x1080-gui4.png) [Captura 5](screenshots/salvamephone/panel-de-instacraft-datos-de-foto/duo-datos-desconocidos-1920x1080-gui4.png) [Captura 6](screenshots/salvamephone/panel-de-instacraft-datos-de-foto/duo-datos-sin-ubicacion-1920x1080-gui4.png) [Captura 7](screenshots/salvamephone/panel-de-instacraft-datos-de-foto/pro-datos-abiertos-1920x1080-gui4.png) [Captura 8](screenshots/salvamephone/panel-de-instacraft-datos-de-foto/pro-datos-desconocidos-1920x1080-gui4.png) [Captura 9](screenshots/salvamephone/panel-de-instacraft-datos-de-foto/pro-datos-sin-ubicacion-1920x1080-gui4.png) |
| PanelDeInstacraft · Comentarios | B | Las cabezas y los nombres separan cada comentario. El compositor usa poco espacio y queda próximo al recorte; mejorar su pista y su zona táctil. Captura en el cliente real con datos de prueba. [Captura 1](screenshots/salvamephone/panel-de-instacraft-comentarios/basico-detalle-comentarios-1920x1080-gui4.png) [Captura 2](screenshots/salvamephone/panel-de-instacraft-comentarios/duo-detalle-comentarios-1920x1080-gui4.png) [Captura 3](screenshots/salvamephone/panel-de-instacraft-comentarios/pro-detalle-comentarios-1920x1080-gui4.png) |
| PanelDeInstacraft · Vista previa de publicación | B | La foto permanece visible al preparar la publicación. La descripción puede quedar recortada; reservar una línea estable para ubicación. Captura en el cliente real con datos de prueba. [Captura 1](screenshots/salvamephone/panel-de-instacraft-vista-previa-de-publicacion/basico-compositor-preview-1920x1080-gui4.png) [Captura 2](screenshots/salvamephone/panel-de-instacraft-vista-previa-de-publicacion/duo-compositor-preview-1920x1080-gui4.png) [Captura 3](screenshots/salvamephone/panel-de-instacraft-vista-previa-de-publicacion/pro-compositor-preview-1920x1080-gui4.png) |
| PanelDeInstacraft · Ubicación pública | B | La palanca cambia el estado de ubicación. Explicar el efecto de manera explícita junto al control y asegurar lectura con teclado. Captura en el cliente real con datos de prueba. [Captura 1](screenshots/salvamephone/panel-de-instacraft-ubicacion-publica/basico-compositor-ubicacion-off-1920x1080-gui4.png) [Captura 2](screenshots/salvamephone/panel-de-instacraft-ubicacion-publica/basico-compositor-ubicacion-on-1920x1080-gui4.png) [Captura 3](screenshots/salvamephone/panel-de-instacraft-ubicacion-publica/duo-compositor-ubicacion-off-1920x1080-gui4.png) [Captura 4](screenshots/salvamephone/panel-de-instacraft-ubicacion-publica/duo-compositor-ubicacion-on-1920x1080-gui4.png) [Captura 5](screenshots/salvamephone/panel-de-instacraft-ubicacion-publica/pro-compositor-ubicacion-off-1920x1080-gui4.png) [Captura 6](screenshots/salvamephone/panel-de-instacraft-ubicacion-publica/pro-compositor-ubicacion-on-1920x1080-gui4.png) |
| HudDeLlamadas | P | Pendiente de ejecución visual para esta vista o estado.  |
| IndicadorSobreLaCabeza | P | Pendiente de ejecución visual para esta vista o estado.  |
| TituloDeLlamada | P | Pendiente de ejecución visual para esta vista o estado.  |
| RenderDeMarco | A | Los marcos muestran textura de madera, encuadre y proporciones diferenciadas sobre una pared real. El contenido de prueba permite comparar orientación y encuadre. Mantener este renderer de mundo como extensión. [Captura 1](screenshots/salvamephone/render-de-marco/fotos_11_marcos_con_foto-1920x1080-gui3.png) [Captura 2](screenshots/salvamephone/render-de-marco/fotos_16_marco_8x4-1920x1080-gui3.png) |
| PantallaCierres | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaNavegador | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDePedidos | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDePedidos · FEED | B | Tarjeta, etiquetas de estado e iconografía separan Pedidos de otras apps. Dar más contraste al texto secundario y nombrar las acciones del encabezado. Ejecución en servidor integrado de QA. [Captura 1](screenshots/salvamephone/panel-de-pedidos-feed/basico-feed-1920x1080-gui2.png) |
| PanelDePedidos · PERFIL | B | Se distingue la reputación del usuario. Dar contexto al valor y jerarquizar acciones y pedidos asociados. Ejecución en servidor integrado de QA. [Captura 1](screenshots/salvamephone/panel-de-pedidos-perfil/basico-perfil-1920x1080-gui2.png) |
| PanelDePedidos · DETALLE | B | El detalle muestra pedido y conversación de seguimiento. Reforzar la separación entre el resumen comercial, el comentario y la entrada de texto. Ejecución en servidor integrado de QA. [Captura 1](screenshots/salvamephone/panel-de-pedidos-detalle/basico-comentario-1920x1080-gui2.png) |
| PanelDePedidos · NUEVO | B | En el editor se distinguen encargo y pago. Reforzar el objetivo primario y la ayuda de formato a escala pequeña. Ejecución en servidor integrado de QA. [Captura 1](screenshots/salvamephone/panel-de-pedidos-nuevo/basico-publicar-1920x1080-gui2.png) |
| PanelDePedidos · ADMIN | B | La confirmación administra una publicación concreta. Mantener visible el nombre y diferenciar el carácter de la acción administrativa. Ejecución en servidor integrado de QA. [Captura 1](screenshots/salvamephone/panel-de-pedidos-admin/basico-confirmar-admin-1920x1080-gui2.png) |
| PanelDePedidos · AVISOS | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDePedidos · Confirmar cierre | B | El confirmador comunica qué pedido se cierra y quién participa. Resaltar el efecto de confirmar y distinguir mejor cancelar. Ejecución en servidor integrado de QA. [Captura 1](screenshots/salvamephone/panel-de-pedidos-confirmar-cierre/basico-confirmar-cierre-1920x1080-gui2.png) |
| PanelDePedidos · Resultado de cierre | B | El estado completado da contexto al pedido tras la operación. Mantener un indicador persistente y legible, además del mensaje temporal. Ejecución en servidor integrado de QA. [Captura 1](screenshots/salvamephone/panel-de-pedidos-resultado-de-cierre/basico-completado-1920x1080-gui2.png) |
| PanelDePedidos · Abrir aviso | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDePedidos · Aviso retirado | P | Pendiente de ejecución visual para esta vista o estado.  |
| EditorDeRespuestaDelReloj | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| HudDeAvisosDelReloj | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| PantallaDelReloj | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| PantallaDelReloj · Launcher | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| PantallaDelReloj · Avisos | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| PantallaDelReloj · Banco | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| PantallaDelReloj · Mensajes | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| PantallaDelReloj · Estadísticas | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| PantallaDelReloj · Hora | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| PantallaDelReloj · Editor de respuesta | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| PantallaFisicaDelReloj | P | Pendiente. El rango de Curios declarado impidió arrancar el perfil del reloj con el artefacto disponible para 26.4.  |
| EstelasDeTeleport | P | Pendiente de ejecución visual para esta vista o estado.  |
| ImpactoCuantico | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeTeleport | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeTeleport · Inicio | A | Marco, motivos cuánticos, color acento y navegación por iconos componen una identidad diferenciada. El tooltip de Mis balizas confirma identificación en hover. Conservar marco e iconografía. [Captura 1](screenshots/teleport/panel-de-teleport-inicio/inicio-1920x1080-gui3.png) |
| PanelDeTeleport · Destinos | B | Pestaña, título y filtro se distinguen. El estado vacío queda bajo el campo de búsqueda con tamaño reducido. Separar ausencia real de resultados filtrados y mejorar lectura. [Captura 1](screenshots/teleport/panel-de-teleport-destinos/lista-destinos-1920x1080-gui3.png) [Captura 2](screenshots/teleport/panel-de-teleport-destinos/destinos-con-datos-1920x1080-gui3.png) |
| PanelDeTeleport · Favoritos | B | La estrella y el énfasis púrpura mantienen la orientación. El panel vacío puede explicar cómo añadir el primer favorito. [Captura 1](screenshots/teleport/panel-de-teleport-favoritos/favoritos-1920x1080-gui3.png) |
| PanelDeTeleport · Propios | B | La baliza se distingue en navegación y hay coherencia con destinos. Reforzar instrucciones para instalar o registrar una baliza cuando no hay datos. [Captura 1](screenshots/teleport/panel-de-teleport-propios/mis-balizas-1920x1080-gui3.png) |
| PanelDeTeleport · Detalle | B | Nombre, tipo, estado de baliza y coste siguen una jerarquía comprensible. El aviso de monedas se recorta y el botón inactivo no explica por sí solo el bloqueo. Reservar una zona de texto que admita múltiples líneas. [Captura 1](screenshots/teleport/panel-de-teleport-detalle/destino-detalle-1920x1080-gui3.png) |
| PanelDeTeleport · Local | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeTeleport · Invalidación | P | Pendiente de ejecución visual para esta vista o estado.  |
| PanelDeTeleport · Resultado | B | En el viaje local se observó cambio de saldo y un fotograma con estelas alrededor del avatar. Mantener la estética cuántica y prever reducción de movimiento; una captura no mide latencia ni duración del efecto. [Captura 1](screenshots/teleport/panel-de-teleport-resultado/viaje-resultado-1920x1080-gui3.png) |
| PanelDeTeleport · Confirmar viaje | A | Identifica destino, total, saldo y acciones en orden; cancelar y confirmar tienen pesos diferenciados dentro del estilo de Teleport. Conservar esa jerarquía. [Captura 1](screenshots/teleport/panel-de-teleport-confirmar-viaje/confirmar-viaje-1920x1080-gui3.png) |
| PanelDeTeleport · Confirmar retiro | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaDeBaliza | P | Pendiente de ejecución visual para esta vista o estado.  |
| PantallaDeBaliza · Activación | B | La cabecera, el coste y el estado inactivo sostienen la identidad de Teleport. El motivo que bloquea la activación aparece truncado. Reservar líneas completas para el aviso y vincularlo al botón. [Captura 1](screenshots/teleport/pantalla-de-baliza-activacion/baliza-inactiva-1920x1080-gui3.png) [Captura 2](screenshots/teleport/pantalla-de-baliza-activacion/baliza-lista-para-activar-1920x1080-gui3.png) |
| PantallaDeBaliza · Edición | B | Nombre, descripción y categoría tienen etiquetas y orden. El tooltip de categoría cubre el aviso amarillo. Reubicar el tooltip o el mensaje de estado y distinguir error de información. [Captura 1](screenshots/teleport/pantalla-de-baliza-edicion/baliza-edicion-1920x1080-gui3.png) |
| PantallaDeBaliza · Administración | A | Cabecera operativa, dos paneles de datos y confirmación verde forman un estado legible. Conserva la identidad cuántica de la app con una composición adaptada a pantalla completa. [Captura 1](screenshots/teleport/pantalla-de-baliza-administracion/baliza-accion-activacion-1920x1080-gui3.png) |
| RefraccionDeTeleport | P | Pendiente de ejecución visual para esta vista o estado.  |
| VorticeDeTeleport | P | Pendiente de ejecución visual para esta vista o estado.  |
| ItemDeImpresora · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| FotoItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| ModItems · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| SalvamephoneItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| MarcoDeFotosItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |
| PilaColocableItem · Tooltip de ítem | P | Pendiente de ejecución visual para esta vista o estado.  |

## McSquadHeroes

| Vista | Clase | Observación y evidencia |
|---|---|---|
| ConfiguratorOverlay | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| TransformFlashLayer | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| SuitVisorLayer | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| AdminResearchScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| AdminScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| AdminWirelessScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| BatteryBankScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| ChargingStationScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| CombustionGeneratorScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| CoreForgeScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| EquipmentStationScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| GeothermalGeneratorScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| MachineSidesScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| NetworkTerminalScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| PipeFilterScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| ProcessingMachineScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| ResearchLabScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| ResearchStationScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| SolarGeneratorScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| TachyonWorkbenchScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| WirelessScreen | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| BatteryBankBlockItem · Tooltip de ítem | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| MachineUpgradeItem · Tooltip de ítem | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |
| BlueprintItem · Tooltip de ítem | P | Pendiente. El cliente 26.3 se bloqueó al resolver las versiones de FreeType.  |

## Create (fork, base 1.21.1)

| Vista | Clase | Observación y evidencia |
|---|---|---|
| ComputerScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PojavWarningScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ElevatorContactScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RadialWrenchMenu | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| CardboardArmorStealthOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RemainingAirOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| BlueprintScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ClipboardScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| GoggleConfigScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PotatoCannonItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SymmetryWandScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RadialToolboxMenu | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ToolboxScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| WorldshaperScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SequencedGearshiftScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PackageItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| FactoryPanelScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| FactoryPanelSetItemScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| AttributeFilterScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| FilterScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PackageFilterScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PackagePortScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| LogisticallyLinkedBlockItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RedstoneRequesterBlockItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RedstoneRequesterScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| StockKeeperCategoryScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| StockKeeperRequestScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ShoppingListItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| TableClothBlockItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| DisplayLinkScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| LinkedControllerScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ThresholdSwitchScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicannonScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicEditScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicHotbarSlotOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicPromptScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ToolSelectionScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicTableScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ScheduleItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ScheduleScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| AssemblyScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| StationScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| TrackPlacementOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ValueSettingsScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ScreenOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| CreateMainMenuScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |

## Create (adaptación 26.3)

| Vista | Clase | Observación y evidencia |
|---|---|---|
| ComputerScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PojavWarningScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ElevatorContactScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RadialWrenchMenu | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| CardboardArmorStealthOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RemainingAirOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| BlueprintScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ClipboardBlockItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ClipboardScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| GoggleConfigScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PotatoCannonClient · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PotatoCannonItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SymmetryWandScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RadialToolboxMenu | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ToolboxScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| WorldshaperScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SequencedGearshiftScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PackageItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| FactoryPanelScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| FactoryPanelSetItemScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| AttributeFilterScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| FilterScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PackageFilterScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PackagePortScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| LogisticallyLinkedBlockItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RedstoneRequesterBlockItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| RedstoneRequesterScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| StockKeeperCategoryScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| StockKeeperRequestScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ShoppingListItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| TableClothBlockItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| DisplayLinkScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| LinkedControllerScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ThresholdSwitchScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicannonScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicEditScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicHotbarSlotOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicPromptScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| SchematicTableScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ScheduleItem · Tooltip de ítem | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ScheduleScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| AssemblyScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| StationScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| TrackPlacementOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ValueSettingsScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ScreenOverlay | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ExternalCreateAssetsWarningToast | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| CreateConfigScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| CreateMainMenuScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| BaseConfigScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| ConfigScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PonderTagIndexScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
| PonderTagScreen | P | Pendiente. Rama de referencia heredada; sin ejecución en este perfil.  |
