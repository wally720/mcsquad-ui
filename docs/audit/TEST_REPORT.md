# Pruebas y limitaciones

## Entorno y procedencia

Auditoría del 12 de diciembre de 2026. Java 25.0.2 instalado en el área temporal de QA. Cliente Minecraft Java 26.4 en X11 virtual y Vulkan por software (Mesa 25.0.7, llvmpipe). OpenGL falló al elegir un visual GLX. El primer intento Vulkan detectó llvmpipe pero omitió el dispositivo CPU. La opción JVM `-Drenderpearl.vulkan.allowcpudevice=true`, comprobada en el binario 26.4, permitió arrancar. Resolución base 1920 × 1080, idioma es_mx y GUI 3. Los PNG proceden de ventanas del juego o del framebuffer nativo mediante Screenshot.grab. Los archivos originales se conservan en screenshots/ y se incorporan al HTML en WebP sin pérdida.

| Perfil | NeoForge | Archivos verificados |
|---|---|---|
| base | 26.4.0.0-beta | Market 1.4.0, AWP 1.2.0, Café de Origen 1.5.0 y Skins 1.0.0 |
| mcsquad | 26.4.0.21-beta | MCSquad 3.22.1 (Phone, Watch, Teleport) |
| GameTestServer | 26.4.0.0-beta | Market 1.4.0 compilado desde el commit de inventario |

El perfil conjunto falló por la restricción exacta de Skins a 26.4.0.0-beta. Se usaron dos perfiles para respetarla. Se ejecutaron JAR de rama o release en mundos locales desechables. Los fallos de autenticación de Mojang hicieron que las pruebas se limitaran al juego local y a datos sintéticos. No se habilitaron Modonomicon, Simple Voice Chat ni Curios en la matriz visual.

## Resultados funcionales

Market se compiló con Gradle 9.2.1, Java 25, `build runGameTestServer`. La conexión directa para el wrapper falló y el proxy permitió resolver el wrapper y las dependencias, sin cambios de proyecto. El GameTestServer informó **157 de 157 pruebas requeridas aprobadas** y cierre normal. Se excluyeron fixtures de moneda MCSquad con el proveedor ausente. El JAR del build coincide byte a byte con el archivo de release capturado en el cliente.

| Artefacto | SHA-256 |
|---|---|
| Market | `0f1b214e72cf97c628915ec92ae495a1950aa5aae2380d7c5d22fca6d52c3f65` |
| Café | `9569b089980d08467f47eb4d3259876a62a23186f5d8e543ffee68561c53e922` |
| MCSquad | `18afa0d2940d802871fe99c2c27beb0fa37dbf519480d7a0fa9c3be8fed16760` |
| AWP | `3bda9bf490c16f2c07a62ef096fe16df8dcc55ece355ac72b900459c071ebcdf` |
| Skins | `5404b65758a36d41b5349ca4e8a4fb5156ff29c3083da716c42481a8fba005af` |

## Cobertura y lectura del resultado

La clasificación se aplica únicamente a los estados descritos e inspeccionados en VISUAL_AUDIT.md. Las filas P del inventario enumeran las vistas o variantes sin evidencia suficiente. Quedan separadas la prueba funcional del servidor y la revisión artística. Los tiempos de un dispositivo Vulkan por software no permiten inferir rendimiento con GPU discreta.

## Recorridos observados

| Recorrido | Evidencia y alcance |
|---|---|
| Market | Siembra de 32 manzanas en una máquina local y oferta de 1 esmeralda por unidad. La vista de comprador mostró la tarjeta y tooltip, y la compra dejó 31 unidades disponibles, 7 esmeraldas de saldo y el mensaje de éxito. Se abrieron administración, personal, almacén, recaudación, estadísticas y mesa de ensamblaje. |
| Armors & Weapons | Códice abierto por su ítem en mundo local. Se comprobó el diario vacío y el primer descubrimiento de casco carmesí en supervivencia, ficha bloqueada y descubierta, pestañas, preview y tooltip. Colección a 1920 × 1080 y 1280 × 800 en GUI 3; catálogo a 1920 × 1080 en GUI 3 y GUI 4. |
| Skins | Entrada desde título y pausa, biblioteca vacía y con dos skins de Minecraft cargadas desde un JSON local de prueba, selección, renombrado y confirmación de borrado. Comparación GUI 3/4. Examinar mostró la respuesta de selector nativo no disponible; importación por diálogo y verificación en cuenta quedan pendientes. |
| Café | Clic derecho en las máquinas. Para el molino se usó clic derecho agachado. Se observaron molino, filtro, espresso y paila en reposo o sin insumos. Quedan ciclos cargados, estados de error y prueba de foco. |
| Teleport | Creación, edición y activación de una baliza en servidor integrado, estados de su panel local, listas con y sin datos, detalle y confirmación de viaje. Operación realizada con 50 monedas de cobre de prueba y saldo final de 14. Se observó un fotograma de la transición. Quedan retiro, invalidación y viaje entre dimensiones. |
| SalvamePhone | Controles reales del teléfono en un mundo local, más capturas de desarrollo con los modelos BASICO, PRO y DUO. El capturador usa directamente pantallas productivas del cliente Minecraft con texto, saldos, contactos de prueba y fotos sintéticas como datos de entrada. La galería entregada contiene los fotogramas de Minecraft, y el flujo por fixture de UI carece de verificación de red para cada estado. |
| Impresora y cámara | Impresora abierta en juego y estados con foto elegida, impresión y resultado. El visor PRO se capturó a zoom 4× en varios fotogramas, junto con miniatura y destello. La captura tomó una imagen del mundo y el log registró la foto local. |

El capturador original de Phone junto a todo el source set de pruebas falló en arranque por `ICuriosItemHandler`. Un filtro local limitó el source set a las clases del capturador. El recorrido desde título falló en `PantallaTelefono.montar` con `Components not bound yet`. Una copia temporal del capturador arrancó después de cargar un mundo local para enlazar esos componentes, sin modificar las fuentes de producción. La preparación de marcos de ese capturador también registró `ArrayIndexOutOfBoundsException` en `CapturasDeFotos.montarEscena` al indexar el fixture de posiciones; el cliente cerró con éxito y el capturador de fotos contó 39 PNG y cero fallos propios, aunque dos excepciones del servidor quedaron fuera de ese contador. La evidencia retenida se evaluó por su contenido visible.

## Superficies bloqueadas o pendientes

- **SalvameWatch.** Requiere el reloj equipado por Curios. El JAR declara `[17.0.1,18)`; el perfil aislado con Curios 18.0.0-beta+26.4 fue rechazado por el cargador. La versión 17.0.1 que fija el proyecto es un artefacto de 26.3. Quedan pendientes la esfera, el launcher, los avisos y sus apps. [Artefactos Curios para 26.4](https://modrinth.com/mod/curios/versions?g=26.4)
- **McSquadHeroes.** La rama inspeccionada es 26.3. `runClient` y `compileJava --no-configuration-cache` se bloquearon en las restricciones de FreeType de NeoForm y FML, `3.4.3-mojang-2.15.0` frente a `3.4.3`. Sus interfaces y capas siguen pendientes.
- **Create y Multiworld.** La adaptación Create analizada es 26.3 y el fork cuyo nombre menciona 26.4 todavía declara 1.21.1. El plan de Multiworld tampoco constituye un binario 26.4. Las superficies de Create están inventariadas por fuente. Queda pendiente una matriz de ejecución de sus ramas.
- **Integraciones y estados.** Modonomicon, Simple Voice Chat, llamadas entre clientes, sincronización de skins con cuentas y escenarios multijugador completos siguen pendientes. También quedan pruebas sistemáticas de teclado, narración, sonido, rendimiento, relación ultrapanorámica y accesibilidad. OpenAL no pudo abrir un dispositivo de audio en QA. El inventario lista las rutas pendientes de forma individual.

El corredor social focal de Instacraft en GUI 2 abrió un mundo integrado de prueba y se detuvo en la aserción «UUID guardado y desconocido recibidos por red». Se conserva como fallo del recorrido de QA, sin atribuir una causa de producción. Dejó pendiente la comprobación conjunta de actividad, comentarios, solicitudes bancarias y perfiles.

Café de Origen ejecutó `runGameTestServer` sobre la rama auditada, con NeoForge 26.4.0.0-beta. El servidor informó **211 de 211 pruebas requeridas aprobadas** y se cerró normalmente. Esto cubre, entre otros, los contratos de espresso, molienda, filtrado y paila, además de mecánicas sin UI.

El corredor visual de Instacraft sin conexión terminó con **36 PNG validados** a 1920 × 1080 y GUI 4, doce estados por modelo. Cubre feed, datos disponibles u ocultos, detalle, comentarios, selector, edición y permiso de ubicación. El corredor de Pedidos en servidor integrado registró siete PNG a GUI 2, entre ellos publicación, comentario, perfil, selección de contacto para el cierre y confirmación administrativa. Se detuvo buscando «Pedido para cancelar». Quedaron pendientes ese paso y los tres casos de avisos. Los dos corredores usan una pantalla anfitriona de QA que delega extracción e interacción a la interfaz real del teléfono. En Pedidos se evalúan sus controles y contenido, dado que ese anfitrión omite el fondo de la carcasa en la captura.

Los clientes y servidores de esta auditoría se cerraron. Las comprobaciones Git de los checkouts auditados no mostraron cambios en archivos productivos.

## Verificación de entrega

Se comprobaron los PNG originales, sus dimensiones, su correspondencia con las entradas de evidencia y su inclusión en el informe. El HTML contiene el inventario filtrable, una vista ampliada de cada captura y las conclusiones técnicas. La prueba en Chromium usa un servidor efímero de loopback, ya que la política del navegador Cloud bloquea el esquema file://. Los recursos visuales del HTML vienen incorporados y las referencias de fuente enlazan a la revisión correspondiente.

El resumen de comprobación de PNG fue `198 {(1920, 1080): 197, (1280, 800): 1} dbc5ca9d80fd4cbfb23417c41fb577fc9ee60221f90c08787c17acda1bc0a2ca`. La suma SHA-256 corresponde a la concatenación de líneas `<sha256>  <ruta relativa>` ordenadas por ruta.
