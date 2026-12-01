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
| Unidad | `service/impl/AuthorServiceImplPerformanceTest`, `BookServiceImplPerformanceTest`, `CategoryServiceImplPerformanceTest`, `PublisherServiceImplPerformanceTest`, `UserServiceImplPerformanceTest` |
| Integración | `integration/AuthorServiceIntegrationPerformanceTest`, `BookServiceIntegrationPerformanceTest`, `CategoryServiceIntegrationPerformanceTest`, `PublisherServiceIntegrationPerformanceTest`, `UserServiceIntegrationPerformanceTest` |

Las pruebas de unidad están en el mismo paquete que las demás pruebas de unidad de cada servicio (`service/impl`) y las de integración junto a las de integración (`integration`).

## Qué miden

Operaciones representativas (`findPaginated`, `findAll`, `findAll` + mapper, `loadUserByUsername`) con catálogos de distinto tamaño, a nivel de mock y contra H2. Category mide `findAllCategories` porque su servicio no pagina.

El assert no mira solo que el punto salga en el informe. Exige la media que calcula JETM. Como el proyecto no tiene requisitos de rendimiento, los umbrales son **requisitos supuestos** (RNF1 y RNF2 de [requisitos.md](requisitos.md)):

- unidad (memoria): media **&lt; 500 ms** (`JetmSupport.UNIDAD_MAX_MS`)
- integración (H2): media **&lt; 2000 ms** (`JetmSupport.INTEGRACION_MAX_MS`)

## Hallazgo derivado

`AuthorServiceImpl.findPaginated` llama a `findAll()` cuatro veces por página (`BookServiceImpl` guarda la lista en una variable). La prueba `AuthorServiceImplTest.Paginacion.findAllUnaSolaVez` lo detecta y falla (`@Tag("bug")`).

## Cómo regenerar

```bash
mvn test -Pperformance
```
