# Requisitos de la práctica, alcance y oráculo de las pruebas

## 1. Qué se evalúa

La práctica se evalúa con la rúbrica de la asignatura. Cada criterio y lo que exige para la máxima nota:

| Id | Criterio | Qué se exige | Dónde está en el proyecto |
|----|----------|--------------|---------------------------|
| R1 | Unidad, dinámicas funcionales de caja negra (xUnit) | Un fichero `<Clase>Test` por unidad, en el mismo paquete; más de un caso por método público; datos por particiones equivalentes, valores frontera y aleatorios (jqwik); un assert por test; mocks cuando hay dependencias | `src/test/java/**/<paquete>/*Test.java`, `*Properties.java` (jqwik) |
| R2 | Unidad, estáticas funcionales de caja blanca (SpotBugs) | Aplicar la herramienta y derivar pruebas o issues de los hallazgos | [spotbugs.md](spotbugs.md) |
| R3 | Unidad, estáticas no funcionales de caja blanca (Checkstyle) | Aplicar la herramienta y derivar pruebas o issues de los hallazgos | [checkstyle.md](checkstyle.md) |
| R4 | Integración, dinámicas funcionales de caja negra | Ficheros específicos `*IntegrationTest`; varios casos con datos estructurados; un assert por escenario; todos los componentes que cooperan tienen pruebas | `src/test/java/**/integration/` |
| R5 | Integración, dinámicas estructurales de caja blanca (ArchUnit) | Ficheros específicos; varios escenarios; un assert por escenario; aspectos estructurales diversos | [arquitectura-archunit.md](arquitectura-archunit.md) |
| R6 | Sistema, dinámicas no funcionales de caja blanca (JETM) | Pruebas de rendimiento a nivel de unidad y de integración, con nombre representativo y en la clase adecuada | [rendimiento-jetm.md](rendimiento-jetm.md) |
| R7 | Análisis de cobertura | 100 % o cobertura inferior justificada | [cobertura.md](cobertura.md) |
| R8 | Calidad de las pruebas (mutación) | Incorporar PITest y derivar pruebas o issues de los hallazgos | [mutacion.md](mutacion.md) |
| R9 | Informe de discrepancias (issues) | Cada prueba que falla tiene su issue; una discrepancia por issue; la issue cita el commit de la prueba o la herramienta que la detecta | Issues de GitHub |
| R10 | Efectividad | Bugs encontrados en proporción al tamaño del proyecto | Pruebas `@Tag("bug")` + issues |

Herramientas usadas (clasificación según el enunciado):

| Herramienta | Tipo |
|-------------|------|
| JUnit 5 + Mockito | dinámica, caja negra, funcional |
| jqwik | dinámica, caja negra, funcional (datos aleatorios) |
| SpotBugs | estática, caja blanca, funcional |
| Checkstyle | estática, caja blanca, no funcional |
| ArchUnit | dinámica, caja blanca, estructural |
| JETM | dinámica, caja blanca, no funcional (rendimiento) |
| JaCoCo | cobertura de instrucciones, ramas, líneas y métodos |
| PITest | mutación de código |

## 2. Alcance

Se prueba **solo el backend Java**:

- `entity`, `service` / `service.impl`, `repository` (a través de integración), `util.Mapper`, `constant.Item`, `exception`, `vo`.
- `controller`: como clases Java, con el servicio simulado (Mockito). Se comprueba que delegan en el servicio, qué meten en el `Model` y las redirecciones.
- `securityconfig` y `Application`: el codificador de contraseñas, el proveedor de autenticación, las reglas de acceso (con MockMvc, solo redirecciones y estado de autenticación) y los datos iniciales.

Queda **fuera de alcance el frontend**: plantillas Thymeleaf, JavaScript de los formularios y comprobación de que una vista existe o se renderiza. Por eso las pruebas de controlador no validan nombres de vista contra las plantillas.

## 3. Oráculo: qué se considera correcto si no hay requisitos

El proyecto no tiene especificación escrita. El comportamiento esperado de cada prueba se toma, por este orden, de:

1. **Contratos del propio código**: firmas e interfaces de los servicios, `NotFoundException` cuando un id no existe, contrato de `Pageable`/`PageRequest` de Spring Data.
2. **Restricciones declaradas en las entidades JPA**: `nullable = false`, `unique = true`, `length`.
3. **Intención del proyecto original**: el commit upstream `f1e4a83` ("users are not allowed to add empty book/category/author") establece que los nombres vacíos no se admiten; la regla solo se implementó en el cliente.
4. **Buenas prácticas señaladas por las herramientas**: SpotBugs (no exponer ni retener colecciones mutables internas) y PITest.

Todas las unidades tienen pruebas con datos aleatorios (ficheros `*Properties.java`, jqwik) salvo `IndexController` y `Application`, cuyos métodos no reciben datos de entrada.

Una prueba que comprueba ese comportamiento y **falla** documenta un bug. Esas pruebas llevan `@Tag("bug")`, tienen su issue y se ejecutan con `mvn test -Pbugs` (ver [README](README.md)).

## 4. Requisitos no funcionales supuestos (JETM)

Al no existir requisitos de rendimiento, se fijan estos umbrales como supuestos de trabajo:

| Id | Nivel | Requisito supuesto |
|----|-------|--------------------|
| RNF1 | Unidad (repositorio simulado) | La media de una operación de servicio sobre catálogos de hasta 5000 elementos es menor de 500 ms |
| RNF2 | Integración (H2 en memoria) | La media de una operación de servicio contra la base de datos es menor de 2000 ms |
