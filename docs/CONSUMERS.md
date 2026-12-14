# Registro de consumidores

Los resultados históricos describen los binarios que esos informes identifican; no certifican la candidata 1.2. Los ejemplos reproducen necesidades de presentación; no sustituyen el código de los mods.

| Consumidor | Evidencia de adopción | Qué aporta 1.1 |
|---|---|---|
| Café de Origen | [Límites del piloto](https://github.com/wally720/cafedeorigen/blob/8ee53963e35c3376589f575eeb0edb79cc978001/docs/fase-5.1/LIMITACIONES.md), [fase 5.2](https://github.com/wally720/cafedeorigen/blob/8ee53963e35c3376589f575eeb0edb79cc978001/docs/fase-5.2/README.md), [criterios para estable](https://github.com/wally720/cafedeorigen/blob/8ee53963e35c3376589f575eeb0edb79cc978001/docs/fase-5.2/ESTABLE.md), [5.3](rc1/RESULTS.md). | Dial graduado para espresso; etapas de cocción/reducción y preparación/filtrado/servicio; revisión independiente de ranuras y progreso; texto nativo para traducciones y estilos mixtos. |
| Armors & Weapons | [Alcance de la fase 6](https://github.com/wally720/mod-mcsquadAWP/blob/8b91d5e3e3629f881b9bdd4299ed425b8203973f/design/arsenal_codex/fase-6/README.md), [validación](https://github.com/wally720/mod-mcsquadAWP/blob/8b91d5e3e3629f881b9bdd4299ed425b8203973f/design/arsenal_codex/fase-6/validacion.md). | Controles discretos pintados junto a búsqueda nativa, texto de ficha, ayuda nativa, y composición con el visor y renderer originales. Una lista virtual no reemplaza al catálogo paginado. |

**Estado publicado:** [Café 1.6.0](https://github.com/wally720/cafedeorigen/releases/tag/v1.6.0-mc26.4) completa la fase 5.5 con UI 1.0.1. [AWP 1.3.0](https://github.com/wally720/mod-mcsquadAWP/releases/tag/v1.3.0) cierra la fase 6: compila con UI 1.1.0, declara `[1.1.0,2.0.0)` y [promueve `6239e82`](https://github.com/wally720/mod-mcsquadAWP/blob/v1.3.0/design/aceptacion-1.3.0.md) sin cambios funcionales ni artísticos.

El [informe de reutilización de AWP](https://github.com/wally720/mod-mcsquadAWP/blob/6239e82/design/arsenal_codex/fase-6.2/reutilizacion.md) fundamenta las adiciones de 1.2: retirada incremental sin cerrar el grupo, interlineado editorial de 11 píxeles lógicos y construcción del estado de entidad para el renderer nativo.

## Criterios para la siguiente adopción

Los binarios publicados de Café 1.6.0 y AWP 1.3.0 se validaron juntos con la candidata 1.2 y se realizó una prueba funcional focalizada con la estable definitiva. Consulte el [informe de promoción](RELEASE-1.2.0.md). Skins y Market no forman parte de esta entrega. Los [resultados de 1.1 RC.1](rc1-1.1/RESULTS.md) conservan las intermitencias de Café sin atribuir una causa no demostrada.

- **Skins:** conservar selección, persistencia y estados de avatar en el mod. Probar encuadre y poses con el visor existente antes de cambiar de renderer.
- **Market:** conservar la edición, la paginación, el inventario y las operaciones en sus dueños nativos. Adoptar primero fichas traducidas y controles no superpuestos; comprobar foco, Esc, clic único y navegación con teclado.
- **Ambos:** verificar primero el JAR exacto sin migrar la interfaz. No ampliar la matriz de Minecraft ni usar las capturas de otros mods como certificación.
