# Matriz de adopción

Los enlaces abren capturas del juego con el JAR beta. La navegación se comprobó en los nueve módulos. Una vista visible acredita ese estado concreto, sin implicar prueba de todas las combinaciones del inspector.

| Módulo | Evidencia y alcance |
|---|---|
| [01 Componentes](screenshots/01.png) | Catálogo, selección e inspector. Casos adicionales de distribución y ciclo de vida en JUnit. |
| [02 Gráficos](screenshots/02.png) | Composición gráfica avanzada con Art. |
| [03 Tipografía](screenshots/03.png) | Muestras de tipografía. Cobertura de caracteres según fuente. |
| [04 Animación](screenshots/04.png) | Vista animada con [medición de composición](PERFORMANCE.md). |
| [05 Temas](screenshots/05.png) | Identidad de pantalla. El [consumidor](screenshots/consumer.png) define su propio tema. |
| [06 Inventario](screenshots/06.png) | Previsualización. Ver debajo para operaciones nativas. |
| [07 Visor 3D](screenshots/07.png) | [Equipo](screenshots/default.png) y [contraste](screenshots/contrast.png) con rotación detenida. Solo cambia el fondo. |
| [08 HUD](screenshots/08.png) | Vista de Studio y [dos HUD simultáneos](screenshots/overlays.png) en mundo. |
| [09 Rendimiento](screenshots/09.png) | Panel de diagnóstico. Para comparar versiones usar las series del [informe](PERFORMANCE.md). |

## Integración en mundo

- [Ayuda inicial](screenshots/tooltip.png) y [tras usar la rueda](screenshots/scroll.png) con botas encantadas, descripción larga y atributos. [Transporte de pila](screenshots/cursor.png) con el ratón. El reparto múltiple usa la cifra nativa.
- [Máquina compartida](screenshots/shared.png) y estado final en [cliente A](screenshots/concurrent.png) y [cliente B](screenshots/peer.png). [Recuento del servidor](metrics/stock.txt).
- [Recetas](../COOKBOOK.md) compiladas en el proyecto consumidor. La pantalla F6, la máquina y el HUD F4 se probaron en juego. Las fábricas de Recipes tienen validación de compilación. No se certifica una integración productiva.
