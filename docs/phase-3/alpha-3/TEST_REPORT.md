# MCSquad UI 0.3.0-alpha.3

**La fase 3 sigue rechazada.** Sin aprobación para producción. Se mantiene Minecraft 26.4, NeoForge 26.4.0.0-beta, MCSquad 3.22.0, Java 25 y Gradle 9.2.1. No se modificaron otros mods.

[Comparativa con mediana y p95](PERFORMANCE.md) · [Métricas](metrics) · [Capturas reales](screenshots) · [Herramientas de prueba](qa)

## Binario y regresión

SHA-256 del JAR de distribución `c8608af901b3de8d208fef8c604db997f7bf6ba29a4af70b477fab8678a70f22`. Se comprobó la identidad del binario en los perfiles QA. 51 pruebas aprobadas, cero fallos, errores u omisiones. Las 49 anteriores se complementan con comprobaciones de borrado y reutilización de franjas y recuperación del presupuesto. El consumidor se compiló separadamente contra Maven. [Pantalla](screenshots/maven.png) y [HUD](screenshots/maven-hud.png). Para repetir desde la raíz

```sh
./gradlew --max-workers=2 -I docs/phase-3/alpha-3/qa/binary.gradle test --rerun-tasks
./gradlew -p examples/consumer clean build -PuiRepo=file://$PWD/maven/
```

El script sustituye la salida de clases del proyecto por el JAR en el classpath de ejecución de JUnit y comprueba ese orden. Las pruebas visuales y funcionales usaron el binario sin agente. La comparativa empleó además una sonda externa idéntica en las tres versiones.

## HUD · Interrupción por orden del usuario

La prueba prevista de dos horas se detuvo por indicación expresa del usuario. Desde el inicio del registro a las 02:56:59 UTC hasta las 03:39:31 UTC transcurrieron **42 min 32 s**. Quedaron 77 min 28 s sin cubrir. No se certifican dos horas de estabilidad.

[Inicio](screenshots/hud-start.png) · [Final](screenshots/hud-final.png) · [Controles cada cinco minutos](metrics/soak.csv) · [Últimos 10 000 intervalos](metrics/hud-end.csv). La notificación temporal elevó el inicio a tres superficies y 478 800 bytes nativos. Los controles posteriores registraron dos y 401 688 bytes. Los últimos 10 000 intervalos tuvieron la misma ocupación nativa, sin crecimiento observado. La mediana / p95 fue 109,05 / 251,87 ms de intervalo, 0,201 / 0,343 ms de rasterización, 57 600 / 57 600 bytes de subida y 322,72 / 391,80 MiB de heap JVM. La muestra final está limitada por el historial circular. No descarta fugas de larga duración ni mide memoria real del driver.

## Recuperación y presentación

Con `-Dmcsquad.ui.studio.budget=12582912` se probó el catálogo a 12 MiB, por debajo de los 24 883 200 bytes estimados para una sola placa 1080p a densidad completa. Se conservan el contenido y el área interactiva adaptando la resolución interna. [Catálogo](screenshots/reduced.png), [hover](screenshots/reduced-hover.png), [animación](screenshots/reduced-motion.png), [recuperación en ventana pequeña](screenshots/recovered.png), [retorno a 1080p](screenshots/reduced-again.png) y [traza](metrics/reduced.txt). Puede disminuir la nitidez. No se garantiza legibilidad con presupuestos arbitrariamente pequeños ni recuperación frente a agotamiento global de memoria. Un presupuesto restante inferior a un píxel de tres copias produce aviso nativo para las placas y puede impedir dibujar el atlas.

Diez cierres con cero superficies vivas y una [recarga](screenshots/reload.png) en la [traza](metrics/visual.txt). [960 × 720](screenshots/960x720.png), [1080p](screenshots/1920x1080.png), [1440p](screenshots/2560x1440.png), [4K](screenshots/3840x2160.png), [GUI 4](screenshots/gui4.png), [Slider](screenshots/slider.png) y [ProgressBar](screenshots/progress.png).

| Brisa | El relicario | Núcleo |
|---|---|---|
| ![](screenshots/menu1.png) | ![](screenshots/menu2.png) | ![](screenshots/menu3.png) |
| ![](screenshots/hud1.png) | ![](screenshots/hud2.png) | ![](screenshots/hud3.png) |

## Visor 3D

[Prisma](screenshots/prism.png), [skin](screenshots/skin.png), [equipo](screenshots/armor.png) y [zoom con recorte](screenshots/zoom.png). La iluminación nativa ENTITY_IN_UI y las coordenadas de luz empaquetada actúan durante el renderizado del modelo. Minecraft 26.4 fuerza brillo máximo al encolar el estado. Viewport restaura el valor pedido, pero su efecto depende del renderer. La prueba anterior con luz empaquetada aislada no obtuvo diferencia visual. El control de Studio también aplica exposición mediante una capa negra translúcida sobre toda la caja, incluido el fondo. Con el modelo pausado, el promedio normalizado de 640 × 700 en (600,160) pasa de [0,229178](screenshots/fixed.png) a [0,141935](screenshots/exposure.png). Esto acredita atenuación de la composición. No demuestra iluminación direccional configurable, sombras nuevas ni cambios en la luz del mundo.

## Inventario compartido

Dos clientes de prueba y servidor dedicado en loopback con el mismo binario. El primero conectó directamente. El segundo pasó por [un relé local](qa/latency.py) con retardo programado en ambas direcciones. Cada cifra indica el retardo de ida y vuelta añadido, sin incluir el tiempo base de procesamiento. No equivale a una medición de ping. No se introdujo pérdida de paquetes.

[Máquina](screenshots/bench.png), [arrastre](screenshots/drag.png) y [recuentos del servidor](metrics/stock.txt). Se inició con 24 y 12 manzanas en los jugadores y ocho en la salida. La tierra no cambió las pilas y el arrastre repartió 24 en tres entradas de ocho. Se lanzaron dos Mayús-clic simultáneos sobre la misma pila por condición. No se presupone llegada al mismo tick.

| Retardo añadido | Destino | Máquina después | Jugador directo | Jugador con relé | Total |
|---|---|---|---:|---:|---:|
| [0 ms](screenshots/latency-0.png) | Salida | 8, 8, 8, 0 | 8 | 12 | 44 |
| [100 ms](screenshots/latency-100.png) | Entrada central | 8, 0, 8, 0 | 16 | 12 | 44 |
| [300 ms](screenshots/latency-300.png) | Entrada derecha | 8, 0, 0, 0 | 24 | 12 | 44 |

El jugador directo recibió la pila una sola vez en cada disputa. El [segundo jugador](screenshots/peer.png) transfirió después sus 12 a la entrada izquierda con 300 ms añadidos. Quedaron 20 en la máquina y 24 en el primer inventario.

Tras desconectar el segundo cliente y volver a abrir el menú con 100 ms añadidos, el servidor confirmó las mismas 20 unidades en la máquina y 24 en el primer inventario.

## Límites

No hay GPU física. La comparación controlada no reprodujo la regresión histórica y los datos muestran menor coste de composición. Sigue pendiente validar en hardware real, repetir el ensayo completo de dos horas, probar latencia variable y pérdidas, y verificar la iluminación propia de cada renderizador. La validación cubre la matriz documentada, sin garantía universal de rendimiento, ausencia de fugas o inmunidad frente a duplicación.
