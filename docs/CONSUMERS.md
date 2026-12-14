# Registro de consumidores

Los resultados históricos describen los binarios que esos informes identifican, no certifican una recompilación ni la candidata 1.1.0. Los ejemplos de 1.1.0 reproducen necesidades de presentación; no cambian las mecánicas ni sustituyen el código de los mods.

| Consumidor | Evidencia de adopción | Qué aporta 1.1 |
|---|---|---|
| Café de Origen | [Límites del piloto](https://github.com/wally720/cafedeorigen/blob/8ee53963e35c3376589f575eeb0edb79cc978001/docs/fase-5.1/LIMITACIONES.md), [fase 5.2](https://github.com/wally720/cafedeorigen/blob/8ee53963e35c3376589f575eeb0edb79cc978001/docs/fase-5.2/README.md), [criterios para estable](https://github.com/wally720/cafedeorigen/blob/8ee53963e35c3376589f575eeb0edb79cc978001/docs/fase-5.2/ESTABLE.md), [5.3](rc1/RESULTS.md). | Dial graduado para espresso; etapas de cocción/reducción y preparación/filtrado/servicio; revisión independiente de ranuras y progreso; texto nativo para traducciones y estilos mixtos. |
| Armors & Weapons | [Alcance de la fase 6](https://github.com/wally720/mod-mcsquadAWP/blob/8b91d5e3e3629f881b9bdd4299ed425b8203973f/design/arsenal_codex/fase-6/README.md), [validación](https://github.com/wally720/mod-mcsquadAWP/blob/8b91d5e3e3629f881b9bdd4299ed425b8203973f/design/arsenal_codex/fase-6/validacion.md). | Controles discretos pintados junto a búsqueda nativa, texto de ficha, ayuda nativa, y composición con el visor y renderer originales. Una lista virtual no reemplaza al catálogo paginado. |

**Estado publicado:** [Café 1.6.0](https://github.com/wally720/cafedeorigen/releases/tag/v1.6.0-mc26.4) completa la fase 5.5 con UI 1.0.1. La adopción de AWP sigue siendo experimental; su [publicación 26.4](https://github.com/wally720/mod-mcsquadAWP/releases/tag/v1.2.0-mc26.4) es 1.2.0, no el candidato 1.3.0 de fase 6. Consulta los [ensayos de la candidata de UI](rc1-1.1/RESULTS.md) antes de adoptar nuevas APIs.

## Criterios para la siguiente adopción

La promoción de UI a 1.1.0 no cambia el estado de esos mods: Café 1.6.0 está publicado con UI 1.0.1; AWP 1.3.0 continúa en adopción experimental. Skins y Market aún no se han validado con esta versión. Los [resultados de RC.1](rc1-1.1/RESULTS.md) conservan las intermitencias de Café y no atribuyen una causa no demostrada.

- **Skins:** conservar selección, persistencia y estados de avatar en el mod. Probar encuadre y poses con el visor existente antes de cambiar de renderer.
- **Market:** conservar la edición, la paginación, el inventario y las operaciones en sus dueños nativos. Adoptar primero fichas traducidas y controles no superpuestos; comprobar foco, Esc, clic único y navegación con teclado.
- **Ambos:** verificar primero el JAR exacto sin migrar la interfaz. No ampliar la matriz de Minecraft ni usar las capturas de otros mods como certificación.
