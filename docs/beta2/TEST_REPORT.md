# 1.0.0-beta.2 · Revisión de rendimiento y contraste

Base 0b5e7d101f3947874cf4f562c1b8cfdf9f77301f. Fase 4 pendiente de revisión independiente.

[Resultados](RESULTS.md) · [Datos originales](raw/) · [Protocolo](PROTOCOL.md) · [Contraste antes y después](CONTRAST.md) · [Pruebas](tests.txt)

## Dictamen

Los incrementos originales de beta.1 frente a alpha.4 no se reprodujeron con cinco arranques por perfil y escenario. No se aisló una regresión atribuible al motor. Se conserva el pipeline y se registra la variabilidad de beta.2 como riesgo abierto. Los resultados tampoco demuestran equivalencia estadística.

| Mediana de los cinco p95 de cuadro en ms | Sin UI instalada | alpha.4 | beta.1 | beta.2 |
|---|---:|---:|---:|---:|
| Mundo sin Studio | 132,97 | 133,65 | 131,90 | 142,61 |
| HUD | — | 135,88 | 129,82 | 134,97 |
| HUD más animación | — | 412,78 | 408,41 | 419,90 |

35 arranques, 50 series, 10 000 cuadros después del calentamiento, sin eliminar picos. Servidor de prueba sin UI, clientes con MCSquad 3.22.0, Minecraft 26.4, NeoForge 26.4.0.0-beta y Java 25. El control comparte las dependencias del cliente. [Mundo de control](images/disabled-control.png) · [Studio desactivado](images/disabled-fix.png) · [HUD](images/hud-fix.png) · [Combinado](images/mixed-fix.png). La pantalla de Studio cubre visualmente el HUD en el combinado. La sonda confirma llamadas a ambos métodos en cada cuadro medido.

### Interpretación de los incrementos originales

Los valores de [beta.1](../phase-4/PERFORMANCE.md) procedían de una serie de 32 cuadros, con maxFps 10 en el perfil. Esa cadencia condiciona los intervalos cercanos a 100 ms. La nueva comparación usa 260 en todos los perfiles. No se comparan directamente las dos campañas. La variabilidad intrínseca de las ventanas pequeñas es considerable. En el segundo control, las ventanas de 32 cuadros dan p95 entre 106,37 y 196,57 ms dentro de la misma ejecución cuyo p95 global fue 133,58 ms. Es una explicación plausible de la inestabilidad del indicador anterior, sin identificar retrospectivamente la causa de cada cuadro.

Para controlar la variación temporal calculamos también el cambio porcentual de p95 dentro de cada ronda y después su mediana. Esta operación difiere de dividir las medianas de la tabla. En [pares de rondas](pairs.csv), beta.1 frente a alpha.4 presenta −1,45 % en HUD y +0,35 % sin Studio. No hay un aumento sostenido del 45,6 % ni del 21,4 %.

### Señales que permanecen abiertas

- **Studio desactivado.** Beta.2 supera a beta.1 en cuatro rondas, con mediana pareada +1,27 % y rango de −2,39 % a +18,22 %. Frente al control sube en tres rondas, mediana pareada +10,73 %. Ninguna muestra ejecutó los métodos sondeados de HUD o Studio. El p95 agregado de asignación del hilo es 149 312 B frente a 149 152 B del control. Hubo pausas de GC en la ventana de la segunda serie de beta.2, pero también se observaron valores altos en la tercera y quinta sin ellas. La mayor mediana de carga de beta.2 ocurrió en la ronda 1, con p95 131,27 ms. Ni GC ni carga media explican por sí solos las diferencias. No se descarta coste fuera del código instrumentado.
- **HUD.** Beta.2 frente a beta.1 da −0,87 % de mediana pareada de cuadro. El p95 agregado de pared de Hud.draw pasa de 0,878 a 1,194 ms y su CPU de 0,775 a 0,793 ms. De 17 llamadas de beta.2 de al menos 2 ms, ocho consumieron menos de la mitad de ese tiempo en CPU y una coincidió con un cuadro con GC. Solo dos de los 50 cuadros más lentos por ronda agrupados tuvieron llamadas de al menos 2 ms. No confundir tiempo de pared con trabajo de CPU.
- **Combinado.** Beta.2 frente a beta.1 registra +1,07 % pareado de cuadro. Hud.draw p95 agregado baja de 0,744 a 0,727 ms. En beta.1 hubo 12 llamadas de al menos 2 ms entre 1 000. Seis consumieron menos de la mitad del tiempo en CPU, diez mostraron un delta de rasterización superior a la mitad de su duración y ninguna coincidió con GC. El máximo de beta.1 en la ronda 2 fue 13,018 ms con 13,033 ms de CPU, 12,896 ms de rasterización y 0,052 ms de envío. Es un pico real de trabajo de pintura. En cambio, la ronda 1 incluye una llamada de 4,831 ms con 0,461 ms de CPU. Beta.2 tuvo nueve llamadas de al menos 2 ms y máximo 4,828 ms. No se puede atribuir esta bajada a una optimización. Los contadores de superficies son globales y el pico aislado no identifica una primitiva defectuosa.
- **Transferencias.** En ambos escenarios activos las tres versiones tienen mediana y p95 de 57 600 B, también máximo. Corresponde a la capa dinámica de 40 × 40 unidades a GUI 3 en RGBA. Los picos no implicaron una subida mayor. [Detalle de colas](tails.csv) · [Cuadros individuales](peaks.csv).

La revisión desde alpha.4 muestra que Studio reutiliza un tema al dibujar y Hud cierra capas en finally. La activación sigue condicionada por la propiedad de Studio. [Verificación binaria](qa/verify.py) compara las entradas descomprimidas entre ambas betas. Solo difieren el descriptor, Theme, su clase sintética y ArtDirection. Hud, Studio, Surface, Layers y la gestión nativa de inventarios conservan sus bytes. El ajuste de color se ejecuta en las ayudas del inventario. No se ha introducido una optimización especulativa.

## Validación de distribución

69 pruebas correctas, incluidas las 66 existentes y tres nuevas de contraste. Se repitieron con el [JAR al inicio del classpath](qa/binary.gradle) y sin las clases de main. El consumidor compiló contra Maven local. Se usó ese mismo artefacto en las sesiones del cliente. Las pruebas visuales cubren las ayudas de Brisa en dos tamaños. Se mantiene el reparto múltiple nativo sin interceptar sus cantidades. No se repitió la validación funcional completa de beta.1.

SHA-256 del JAR y su copia Maven

`90277302cfa4c064d0e9c2ef2b6aa13eab1ed6afb0800b9b84e5d9765c8b4059`

Desde la raíz con Gradle 9.2.1

```sh
./gradlew build publish
./gradlew -I docs/beta2/qa/binary.gradle test --rerun-tasks
./gradlew -p examples/consumer clean build -PuiRepo=file://$PWD/maven/
python3 docs/beta2/qa/verify.py
python3 docs/beta2/qa/analyze.py
```

## Límites

Vulkan llvmpipe en CPU con cuota de dos núcleos. No hay medida de ejecución física en GPU. Se varió el orden de versiones, sin aleatorizar el orden de escenas dentro de una JVM. Persisten efectos de calentamiento, planificación y carga compartida. La compilación y las pruebas de Gradle coincidieron con el arranque de los clientes beta de la primera ronda, fuera de sus ventanas de medición. Cinco arranques por perfil son insuficientes para excluir diferencias pequeñas. Quedan pendientes GPU física y dos horas de HUD para certificación de producción.
