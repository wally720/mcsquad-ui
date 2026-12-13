# Fase 5.3 · Validación de MCSquad UI 1.0.0-rc.1

13 de diciembre de 2026. Minecraft 26.4, NeoForge 26.4.0.0-beta, Corretto 25.0.5.1, Gradle 9.2.1 y ModDevGradle 2.0.150. Linux, Xvfb, SDL y Vulkan Mesa llvmpipe 25.0.7 por CPU.

## Distribución y contrato

El JAR de artifacts coincide byte a byte con el de Maven. SHA-256 `130b525b51b772a9e9cf1102a0f5de0a2d909618b1b5f05179587c73f54e61ce`.

| Comprobación | Resultado |
|---|---|
| `./gradlew clean build publish` | 72 pruebas superadas, incluida regresión visual, geometría, foco y desmontaje. |
| `./gradlew test -I docs/rc1/binary.gradle --rerun-tasks` | 72 superadas usando el JAR en lugar de la salida principal. StudioTest confirma Studio apagado por defecto. |
| `./gradlew -p examples/consumer clean build` | Compila el consumidor Maven independiente con MenuExample y los casos anteriores. |
| `javap -protected` sobre las clases de beta.2 | Se mantienen las firmas. Adiciones en Scene y NativeMenuScreen junto al nuevo MenuLayout. |

## Café de Origen

Copia aislada de experimental/espresso-ui en `8ee53963e35c3376589f575eeb0edb79cc978001`. Se consultaron LIMITACIONES de 5.1 y ESTABLE, README y PRUEBAS de 5.2. La adopción aprobada cubre cuatro interfaces, nueve tooltips y 45 capturas históricas. Para compilar se cambiaron únicamente el repositorio Maven local, las dos dependencias y el rango de versión del descriptor. No se publicaron cambios en Café.

El build, la guía y los recursos opcionales pasaron. El nuevo runGameTestServer cargó el JAR de rc.1 desde Maven y superó las 211 pruebas obligatorias. El conjunto test del consumidor no contiene pruebas JUnit.

### Interacción instrumentada

En otra copia desechable se añadió al molino un Node.button con contador local en la caja (65,34,45,18) y nombre y ayuda nativos. Se mantuvieron los tres Button anteriores. El perfil de cliente ejecutó la siguiente secuencia con un servidor integrado y la pantalla real.

1. Abrir a 800 × 540, escala 2. Recorrer con Tab hasta el nuevo botón. En 26.4 el KeyEvent sintético de Tab requiere código físico 43 y atajo 9. La primera simulación omitió el atajo y se corrigió en el laboratorio.
2. Pulsar Enter, repetir la tecla y desactivar el nodo antes de volver a pulsar. El contador quedó en 1. Reactivar, comprobar hover y ayuda, pulsar y soltar el botón izquierdo. Contador final 2.
3. Dividir una pila de ocho con clic derecho. Invocar el botón con cuatro objetos en el cursor. No se añadió ninguna acción. Arrastrar con el izquierdo sobre dos ranuras vacías y soltar. Se verificaron cantidades 4, 2 y 2, con cursor vacío.
4. Cambiar a 1440 × 900, escala 3, recargar recursos, esperar a que desaparezca la superposición y capturar la pantalla. El perfil terminó con PROBE PASS. La prueba cubre reconstrucción y cierre funcionales. No mide la memoria del controlador ni evalúa la locución con un lector de pantalla.

El perfil gráfico usó earlyWindowControl=false y -Drenderpearl.vulkan.allowcpudevice=true. El arranque predeterminado sin GLX ni GPU física no permite crear la ventana en este entorno. Los avisos de servicios en línea durante la prueba local no impidieron el recorrido.

### Comparación visual

runAssetReviewClient con perfil workshop completó dos mundos aislados, en inglés y en español. Cada recorrido guardó 24 capturas. Se comprobaron los callbacks de molienda, la actualización separada de progreso, combustible y pilas, las tazas devueltas, el suministro de agua y la bebida servida. Se abrieron sucesivamente los menús del molino, paila y V60.

Para comparar con la adopción se usaron exclusivamente las 24 capturas en español. En cada par con el mismo nombre en fase-5.2/despues se comparó RGB en un rectángulo central de 516 × 520 píxeles a 1440 × 900 (escala 3) y de 344 × 346 en compacto a 854 × 480 (escala 2). Se excluyó el mundo alrededor del panel.

* 23 regiones idénticas píxel a píxel, incluidas las doce vistas de ayudas y el modo compacto.
* En reduccion ambas vistas marcan 75 %. La nueva captura muestra el combustible ya consumido y la llama encendida. En la referencia aún se ve la unidad de combustible. El 1,275 % de los píxeles de la región difiere en más de 15 niveles en algún canal. La revisión visual confirma el cambio de estado de la paila. No se observó desplazamiento del diseño.

La comparación no equivale a identidad de fotogramas completos. Las evidencias del consumidor privado se conservan aparte del repositorio público.

### Servidor dedicado y dos clientes

Se ejecutaron runMultiplayerServer, runMultiplayerClientA y runMultiplayerClientB con el perfil de pruebas de Café, mundo nuevo, dos identidades locales autorizadas y servidor en 127.0.0.1. Ambos clientes confirmaron la configuración 137/23. El servidor emitió `COFFEE_MULTIPLAYER_SERVER PASS config grinder espresso negative reconnect panelera pour-over`.

Las comprobaciones incluyeron traslado rápido concurrente del molino y de espresso, operaciones inválidas y a distancia, pausa y reanudación, reconexión con conservación de resultados, progreso y combustible de la paila, dos jugadores y una tolva compitiendo por la salida, y apertura de V60. Se mantuvieron las cantidades esperadas en los casos probados. Esta pasada usa los controles originales de Café. La prueba del adaptador optativo se hizo por separado en el servidor integrado.

## Dictamen

Fase 5.3 completada y candidata apta para revisión independiente. No se detectaron bloqueos técnicos para proponer 1.0.0 tras esa revisión. La estable aún no se publica. Continúan los [límites conocidos](../LIMITATIONS.md), incluida la incertidumbre de rendimiento en hardware físico y sesiones prolongadas. No se realizaron nuevas campañas de rendimiento ni se amplió la matriz.
