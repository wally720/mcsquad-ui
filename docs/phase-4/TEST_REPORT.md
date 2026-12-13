# Fase 4 · Validación de 1.0.0-beta.1

Base aprobada eeee2745a57709e0dcaadedce5a8c2ed64185540. Pendiente de revisión independiente. [Auditoría](AUDIT.md) · [Matriz de capacidades y capturas](CAPABILITIES.md) · [Comparación de rendimiento](PERFORMANCE.md).

Minecraft 26.4, NeoForge 26.4.0.0-beta, Java 25, Gradle 9.2.1, MCSquad 3.22.0. Entorno Linux aislado, Xvfb y Vulkan llvmpipe Mesa 25.0.7. Las capturas son ventanas del cliente real. SHA-256 común a cliente A, cliente B, servidor, Maven y distribución

`7836565463f0b87173c3a947674d9bca214a99d1e3cbec798d9c9a90d2aebff0`

## Pruebas reproducibles

Desde la raíz, con el JDK completo y la distribución verificada

```sh
./gradlew build publish
./gradlew -I docs/phase-4/qa/binary.gradle test --rerun-tasks
./gradlew -p examples/consumer clean build -PuiRepo=file://$PWD/maven/
python3 docs/phase-4/qa/compare.py
python3 docs/phase-4/qa/verify.py
```

Se ejecutaron las tareas con Gradle 9.2.1 instalado y dependencias locales en caché. [66 pruebas](metrics/tests.txt) sin fallos ni omisiones tanto en la compilación como con el binario al principio del classpath y sin salida de main. Se conservaron 59 y se añadieron siete para montaje fallido, limpieza tras excepciones, acceso concurrente al árbol, texto largo, pares sustitutos y caché acotada. El verificador comprueba metadatos, licencias, integridad, resultados XML, conservación de objetos, presencia de capturas y tamaño de muestras. No evalúa calidad artística.

El consumidor Gradle independiente compiló con Maven local. Para repetir con el repositorio remoto usar [integración](../INTEGRATION.md). El JAR de la biblioteca excluye consumidor, sonda y JUnit. Con Studio desactivado por defecto, F7 dejó visible el [mundo](screenshots/beta-disabled.png). Para las pruebas funcionales se activaron mcsquad.ui.studio y mcsquad.ui.metrics en el cliente. No se cargó el agente del ensayo de rendimiento en estas pruebas.

## Servidor dedicado y dos clientes

Instalar la biblioteca, MCSquad y el consumidor en los tres perfiles. Activar studio.consumer.qa solo en un servidor de laboratorio local. Preparar 24 y 12 manzanas en las primeras casillas rápidas y las ocho unidades de salida de la máquina recién iniciada. Abrir ui_bench con ambos jugadores. Enviar Mayús + clic casi simultáneo sobre la salida y luego sobre la primera casilla rápida. Ejecutar ui_count antes de abrir, tras abrir y después de cada par de acciones.

El [servidor](metrics/stock.txt) registró 44 unidades en cada corte. La salida pasó de 8 a 0, el primer cliente pasó de 24 a 32 y el segundo mantuvo 12. Los dos transfirieron a la entrada, que terminó con 44. No quedaron objetos en los cursores. El segundo cliente volvió a conectarse para las pruebas de escala. Es una carrera local concreta, sin simulación de latencia WAN.

## Escalas y recarga

Con GUI solicitada 3 se redimensionó el catálogo a [4K](screenshots/3840x2160.png), [1440p](screenshots/2560x1440.png), [960 × 720](screenshots/960x720.png) y [1080p](screenshots/1920x1080.png). Con GUI solicitada 4 se verificaron [1080p](screenshots/gui4.png), [800 × 540](screenshots/gui2.png) y [640 × 400](screenshots/gui1.png). Minecraft limita la escala efectiva al espacio disponible. Se comprobó la [recarga F3 + T](screenshots/reloading.png) y el [retorno al catálogo](screenshots/reload.png) con Studio abierto.

## Límites

La validación en GPU física y las dos horas de HUD quedan pendientes para certificación de producción por exclusión expresa. Los avisos de audio y conectividad con servicios externos del entorno de QA dejan fuera sonido y autenticación pública. Las capturas cubren estados seleccionados, sin probar cada módulo en cada tamaño. Sigue abierto el aumento de p95 del HUD en software. Ver [límites de integración](../LIMITATIONS.md).

Los [contadores de cierre y recarga](metrics/lifecycle.txt) muestran cero superficies activas en los tres cierres registrados. Esto no descarta fugas fuera de ese contador.
