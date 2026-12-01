# ArchUnit (integración estructural, caja blanca)

**Criterio rúbrica:** pruebas de integración dinámicas estructurales — ficheros específicos, escenarios diversos, un aspecto por regla.

## Herramienta

| Campo | Valor |
|-------|-------|
| Dependencia | `archunit-junit5` |
| Clases | `src/test/java/.../quality/*ArchitectureTest.java` |
| Ejecución | incluidas en `mvn test` |
| Evidencia | código de las reglas + resultado Surefire en verde (no hay informe HTML propio) |

## Clases de prueba

- `AuthorArchitectureTest`
- `BookArchitectureTest`
- `CategoryArchitectureTest`
- `PublisherArchitectureTest`
- `UserArchitectureTest`
- `MapperArchitectureTest`
- `ControllerArchitectureTest`
- `FileServiceArchitectureTest`
- `SecurityArchitectureTest`

## Aspectos comprobados (un `@ArchTest` = un aspecto)

- La entidad vive en `..entity..`
- El `*ServiceImpl` vive en `..service.impl..`
- El `*ServiceImpl` implementa la interfaz del servicio
- El service depende del repository correspondiente
- La entidad **no** depende de service / controller / repository
- El service **no** depende de controllers

Controladores (`ControllerArchitectureTest`):

- Toda clase `*Controller` vive en `..controller..` y está anotada con `@Controller`
- Los controladores no acceden a los repositorios del proyecto
- Los controladores dependen de las interfaces de servicio, no de `..service.impl..`
- Ninguna otra capa (servicio, repositorio, entidad, util, vo) depende de los controladores
- Los controladores no dependen unos de otros

Exportación CSV (`FileServiceArchitectureTest`):

- `FileServiceImpl` vive en `..service.impl..`, implementa `FileService` y usa `Mapper`
- `FileServiceImpl` no accede a repositorios (usa los servicios)
- `Item` vive en `..constant..` y no depende de otras capas

Seguridad (`SecurityArchitectureTest`):

- `SecurityConfiguration` vive en `..securityconfig..` y está anotada con `@Configuration`
- Usa la interfaz `UserService`, no `..service.impl..`, y no accede a repositorios
- Ninguna otra capa depende de la configuración de seguridad

## Hallazgo

La regla `controllersDoNotUseSpringDataRepositoryApi` (`@ArchTag("bug")`, se ejecuta con `mvn test -Pbugs`) falla: `BookController.searchBook` anota su parámetro con `org.springframework.data.repository.query.Param`, la anotación de Spring Data para consultas JPQL, en lugar de `@RequestParam`. Funciona solo porque Spring enlaza el parámetro por su nombre.

Cada punto es un `@ArchTest`. Paquete e interfaz no van en la misma regla.

## Cómo regenerar

```bash
mvn test -Parchitecture
```
