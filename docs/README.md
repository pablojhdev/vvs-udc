# Informes de calidad (práctica VVS)

Reflexión exigida por la rúbrica. Los requisitos de la práctica, el alcance (solo backend) y de dónde sale el comportamiento esperado de las pruebas están en [requisitos.md](requisitos.md). Los HTML/XML de las herramientas se regeneran en `target/` (no se versionan).

Capturas PNG solo donde el informe HTML es claro y útil: JaCoCo, PITest y Checkstyle (`capturas/`). SpotBugs, ArchUnit y JETM se documentan en texto (XML, reglas y clases de test); las issues de GitHub se enlazan desde el informe de SpotBugs.

| Informe | Criterio de la rúbrica | Regenerar |
|---------|------------------------|-----------|
| [requisitos.md](requisitos.md) | Todos (R1-R10): alcance, oráculo y requisitos supuestos | — |
| [cobertura.md](cobertura.md) | Análisis de cobertura | `mvn test` → `target/site/jacoco/index.html` |
| [mutacion.md](mutacion.md) | Calidad de las pruebas (mutación) | `mvn clean test-compile org.pitest:pitest-maven:mutationCoverage` → `target/pit-reports/index.html` |
| [spotbugs.md](spotbugs.md) | Unitarias estáticas funcionales | `mvn test` → `target/spotbugsXml.xml` |
| [checkstyle.md](checkstyle.md) | Unitarias estáticas no funcionales | `mvn test` → `target/site/checkstyle.html` |
| [arquitectura-archunit.md](arquitectura-archunit.md) | Integración estructurales (ArchUnit) | `mvn test` (`*ArchitectureTest`) |
| [rendimiento-jetm.md](rendimiento-jetm.md) | Sistema / no funcionales (JETM) | `mvn test` (`*PerformanceTest`) |

## Alcance

Todo el backend Java: entidades, servicios, `Mapper`, `Item`, `FileServiceImpl`, records de `vo`, `NotFoundException`, controladores (con el servicio simulado), configuración de seguridad y datos iniciales de `Application`. El frontend (plantillas Thymeleaf y JavaScript) queda fuera de alcance; ver [requisitos.md](requisitos.md).

## Comandos

```bash
mvn test
mvn test -Parchitecture
mvn test -Pperformance
mvn test -Pbugs
mvn clean test-compile org.pitest:pitest-maven:mutationCoverage
```

## Pruebas que destapan bugs (`@Tag("bug")`)

Cada bug abierto tiene una prueba que comprueba el comportamiento **correcto** y, por tanto, **falla** mientras el bug siga ahí. Llevan `@Tag("bug")` y la issue de GitHub enlaza el commit en el que se añade cada una.

- `mvn test` las excluye para que JaCoCo, PITest y el resto de informes se generen sobre una suite en verde.
- `mvn test -Pbugs` ejecuta solo esas pruebas: deben salir en rojo hasta que se corrija el código. Cuando se arregle un bug, se quita la etiqueta y la prueba pasa a formar parte de la suite normal.

