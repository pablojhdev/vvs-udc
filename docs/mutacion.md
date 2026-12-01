# Análisis de mutación (PITest)

**Criterio rúbrica:** calidad de las pruebas — incorporar la herramienta y derivar pruebas o issues de los hallazgos.

## Herramienta

| Campo | Valor |
|-------|-------|
| Plugin | `pitest-maven` + `pitest-junit5-plugin` |
| Umbral | `mutationThreshold` = **90** |
| Objetivos | todas las clases del backend con lógica propia: entidades, `*ServiceImpl` (incluido `FileServiceImpl`), controladores, `Mapper`, `Item`, `NotFoundException` y `SecurityConfiguration` (`pom.xml`). Queda fuera `Application` (arranque), que se prueba con el contexto de Spring |
| Informe HTML | `target/pit-reports/index.html` |

## Cómo regenerar

```bash
mvn clean test-compile org.pitest:pitest-maven:mutationCoverage
start target/pit-reports/index.html
```

## Evidencia

![Resumen PITest](capturas/pitest-index.png)

## Resultados

| Métrica | Valor |
|---------|-------|
| Line coverage (clases mutadas) | 424/425 (**99 %**) |
| Mutation score | **99 %** (157/159) — supera el umbral 90 % |
| Test strength | 99 % |
| Mutantes vivos | 2 (equivalentes) |

Las pruebas `@Tag("bug")` se excluyen (`excludedGroups`): PITest exige que la suite esté en verde antes de mutar. La única línea sin cubrir es el constructor implícito de `Mapper`. Para `SecurityConfiguration` se incluye también `SecurityConfigurationIntegrationTest`, porque `configure(HttpSecurity)` solo se puede ejercitar con la cadena de filtros de Spring Security (MockMvc).

## Pruebas derivadas de los hallazgos

Al ampliar PITest a los controladores la puntuación bajó al **88 %**: sobrevivían 16 mutantes. Los controladores podían devolver `""` en lugar del nombre de vista sin que ninguna prueba lo notase, y en `CategoryController.updateCategory` no se comprobaba ni el `setId` de la rama con errores ni la delegación en el servicio. Se añadieron las pruebas que faltaban (commit `test(controller): matar los mutantes supervivientes de PITest en los controladores`). Donde la plantilla no existe (frontend, fuera de alcance) solo se exige que se devuelva un nombre de vista.

## Mutantes vivos

Ambos `ConditionalsBoundaryMutator` (`<` → `<=`):

- `AuthorServiceImpl.findPaginated` — `if (size < startItem)`
- `BookServiceImpl.findPaginated` — `if (size < startItem)`

Cuando `size == startItem`, el `else` hace `subList(startItem, startItem)` y también devuelve lista vacía: son **mutantes equivalentes**. No se fuerza un test artificial ni se baja el umbral.

## Acción derivada

Documentado en la issue [#16](https://github.com/pablojhdev/vvs-udc/issues/16) (mutante equivalente).
