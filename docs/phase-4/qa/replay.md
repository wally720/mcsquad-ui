# Repetición de los ensayos

Usar un servidor de desarrollo en loopback, mundo plano, semilla 3322, dificultad pacífica y distancia de visión 2. Perfil recién iniciado por serie, cliente con MCSquad 3.22.0 y exactamente una versión de UI. Launcher de QA con Java 25, -Xmx1350M, -XX:ActiveProcessorCount=3, LP_NUM_THREADS=2 y backend Vulkan. Mantener X11 3840 × 2160, ventana 1920 × 1080, GUI 3, render 2 y simulación 5. Mismo servidor de comparación con alpha.4 para ambas versiones, sin consumidor y sin otro cliente conectado.

Compilar el agente externo desde este directorio. No incluirlo en el mod.

```sh
mkdir -p /tmp/ui-probe
javac -d /tmp/ui-probe Probe.java
echo 'Premain-Class: Probe' >/tmp/ui-manifest
jar cfm /tmp/ui-probe.jar /tmp/ui-manifest -C /tmp/ui-probe .
```

Añadir -javaagent:/tmp/ui-probe.jar a ambas JVM cliente. En el servidor teletransportar al jugador a 0 -60 0 con yaw y pitch cero, fijar mediodía y clima despejado y congelar la simulación. Esperar 10 s. Activar -Dmcsquad.ui.studio=true y -Dmcsquad.ui.metrics=true solo en las series de Studio.

1. Registrar primero alpha.4 y después beta.1. Medir mundo sin vista, F7 catálogo, Animación, Escape y F9 para HUD, finalmente F7 y Animación manteniendo HUD. Apartar el puntero. Esperar cuatro segundos por vista y registrar al menos 40 llamadas de la sonda del escenario. Exportar con F10 después de cada vista activa y conservar el CSV acumulado final. Hacer las capturas fuera de la ventana medida.
2. En orden inverso reiniciar sin las propiedades de desarrollo. Pulsar F7 y comprobar que sigue visible el mundo. Esperar tres segundos y registrar 12 s. Estos son los archivos disabled. Los archivos idle tienen Studio habilitado sin vista abierta.
3. Guardar en metrics las líneas QA_ de cada ventana como versión-escenario.txt. QA_runTick es una marca nanoTime al entrar en Window.updateFullscreenIfChanged, utilizada como referencia por fotograma. QA_heap es memoria ocupada de la JVM. QA_draw es la duración de Hud.draw y QA_compose la de StudioScreen.compose. Incluyen trabajo anidado y pausas. No sumarlos para estimar el tiempo GPU.
4. Ejecutar `python3 compare.py`. Usa los valores 5–36 de cada serie de la sonda y 13–44 del tramo CSV correspondiente para omitir transiciones. Las dos muestras son independientes, sin correlación por índice. El p95 es el rango superior de 32 observaciones. Comparar también las capturas de cada escenario. Los PNG de la validación funcional adicional se obtienen sin agente.
