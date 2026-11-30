# Rendimiento JETM (no funcionales, caja blanca)

**Criterio rúbrica:** pruebas de sistema dinámicas no funcionales — a nivel de **unidad** e **integración**, nombre representativo y localización adecuada.

## Herramienta

| Campo | Valor |
|-------|-------|
| Dependencia | `jetm` |
| API | `EtmMonitor` / `EtmPoint` / `SimpleTextRenderer` |
| Ejecución | incluidas en `mvn test` |
| Evidencia | clases `*PerformanceTest` + salida de texto en consola al pasar los tests (JETM no genera HTML de informe en este proyecto) |

## Pruebas

| Nivel | Clases |
|-------|--------|
| Unidad | `quality/AuthorServiceImplPerformanceTest`, `BookServiceImplPerformanceTest`, `CategoryServiceImplPerformanceTest`, `PublisherServiceImplPerformanceTest`, `UserServiceImplPerformanceTest` |
| Integración | `integration/AuthorServiceIntegrationPerformanceTest`, `BookServiceIntegrationPerformanceTest`, `CategoryServiceIntegrationPerformanceTest`, `PublisherServiceIntegrationPerformanceTest`, `UserServiceIntegrationPerformanceTest` |

## Qué miden

Operaciones representativas (`findPaginated`, `findAll`, `findAll` + mapper, `loadUserByUsername`) con catálogos de distinto tamaño, a nivel de mock y contra H2. Category mide `findAllCategories` porque su servicio no pagina.

El assert no mira solo que el punto salga en el informe. Exige la media que calcula JETM:

- unidad (memoria): media **&lt; 500 ms** (`JetmSupport.UNIDAD_MAX_MS`)
- integración (H2): media **&lt; 2000 ms** (`JetmSupport.INTEGRACION_MAX_MS`)

## Cómo regenerar

```bash
mvn test -Pperformance
```
