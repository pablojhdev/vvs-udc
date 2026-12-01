# Análisis de cobertura (JaCoCo)

**Criterio rúbrica:** análisis de cobertura — 100% o justificación de cobertura inferior.

## Herramienta

| Campo | Valor |
|-------|-------|
| Plugin | `jacoco-maven-plugin` (`pom.xml`) |
| Ejecución | fase `test` (`prepare-agent` + `report` + `check`) |
| Informe HTML | `target/site/jacoco/index.html` |
| CSV | `target/site/jacoco/jacoco.csv` |

### Gates automáticos (fallan el build)

- `Author` + `AuthorServiceImpl`: **100%** líneas y ramas
- `Book` + `BookServiceImpl`: **100%** líneas y ramas

## Cómo regenerar

```bash
mvn test
start target/site/jacoco/index.html
```

## Evidencia

![Resumen JaCoCo](capturas/jacoco-index.png)

## Qué tipo de cobertura mide JaCoCo

JaCoCo informa de cobertura de **instrucciones** (bytecode), **ramas** (cada salida de `if`/`switch`), **líneas**, **métodos** y complejidad ciclomática. **No** mide cobertura de condiciones (cada término de un `&&`/`||` por separado): una rama cubierta no garantiza que se hayan probado todas las combinaciones de sus condiciones.

## Resultados

Cobertura **global** del backend (`target/site/jacoco/jacoco.csv`, `mvn test`):

| Métrica | Cobertura |
|---------|-----------|
| Instrucciones | **99,6 %** |
| Ramas | **97,3 %** |
| Líneas | **99,3 %** |
| Métodos | **98,9 %** |

Todas las clases del backend están al 100 % de líneas salvo las tres de la tabla siguiente. Las pruebas `@Tag("bug")` no se ejecutan en `mvn test`, así que no cuentan en estas cifras.

## Justificación de la cobertura inferior al 100 %

| Clase | Qué no se cubre | Por qué |
|-------|-----------------|---------|
| `Mapper` | 1 línea (96,4 % instrucciones) | Es el **constructor implícito** de la clase: `Mapper` solo tiene métodos estáticos y no declara constructor privado, así que nunca se instancia. Cubrirlo exigiría un `new Mapper()` sin sentido. |
| `Application` | 2 líneas | El método `main`, que arranca Spring Boot. Las pruebas `@SpringBootTest` levantan el contexto sin pasar por `main`; el `CommandLineRunner` de datos iniciales sí se ejecuta y se verifica en `ApplicationTests.InitialCreate`. |
| `FileServiceImpl` | 1 de 5 ramas del `switch` (80 %) | El compilador genera una rama por defecto para el `switch` sobre el enum `Item` que no se puede alcanzar con los cuatro valores existentes. Las cuatro ramas reales están cubiertas. |

## Significado

El 100 % indica que **cada línea o rama se ejecutó al menos una vez**, no que no haya bugs: con cobertura casi completa siguen apareciendo los fallos de las pruebas `@Tag("bug")`. Por eso la cobertura se combina con particiones, fronteras, datos aleatorios (jqwik), mutación (PITest) y análisis estático (SpotBugs).
