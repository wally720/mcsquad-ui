# Rendimiento y recursos

## Prueba de carga reproducible

`PhaseTwoTest.stressAndInvalidation` crea 5.000 etiquetas de altura 18 con separación 1 dentro de ScrollView, visor 120 × 100 y destino ARGB en memoria. Ejecuta tres bloques consecutivos medidos con System.nanoTime. [Registro JUnit](junit.xml).

| Operación | Duración total observada |
|---|---:|
| Primera distribución con 5.000 hijos | 4.746.161 ns |
| 10.000 solicitudes sin cambiar tamaño | 1.603.712 ns |
| Cambio de la última altura y 21 dibujos recortados | 201.018.968 ns |

El contador permaneció en 1 tras las 10.000 consultas y terminó en 2 después de la mutación y los dibujos. Los tiempos proceden de una sola ejecución de pruebas con el JIT y la carga del entorno, sin calentamiento controlado. El tercer bloque incluye el trabajo de texto de Java2D. No corresponde a 5.000 controles visibles en el juego.

## Coste y ciclo de vida

- Una consulta de layout limpio compara área y marca de invalidez. La redistribución completa y el índice de nodos al mutar recorren el árbol. El recorte evita pintar contenido oculto pero el hit test, el hover y la visita de hijos siguen recorriendo nodos. No hay virtualización.
- La ruta Art agrupa la composición visual en una textura por superficie. A 1920 × 1080 GUI 3 se rasterizan 2.073.600 píxeles. Una copia RGBA8 completa supone 8.294.400 bytes por subida. A GUI 4 el límite de 3× produce 1440 × 810. Son tamaños teóricos, no mediciones de bus.
- Se reutilizan imagen, reserva nativa y vista GPU entre fotogramas del mismo tamaño. Las fuentes, iconos, sombras y marcos se conservan. La modal congela y desenfoca una copia reducida. Las animaciones de la demo obligan a renovar la superficie. Persisten asignaciones de formas, métricas y cadenas. La copia píxel por píxel es un candidato para perfilado.
- Se observaron cambios de tamaño y cierre normal en ambos clientes. La revisión de código verifica los cierres de Surface y Graphics2D. No se hicieron pruebas prolongadas de fugas ni se midió memoria VRAM.

**Sin GPU física.** El cliente usó Vulkan por CPU con llvmpipe. No se publican FPS de producción ni comparaciones de rendimiento con SalvamePhone.
