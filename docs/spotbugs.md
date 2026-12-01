# SpotBugs (estático funcional, caja blanca)

**Criterio rúbrica:** unitarias estáticas funcionales — aplicar la técnica y derivar pruebas o issues.

## Herramienta

| Campo | Valor |
|-------|-------|
| Plugin | `spotbugs-maven-plugin` (fase `test`) |
| Filtro | `spotbugs-include.xml` |
| Informe | `target/spotbugsXml.xml` (también `target/spotbugs.xml`) |

SpotBugs en este proyecto **no genera un HTML de resumen legible** como JaCoCo o Checkstyle: la salida útil es el XML. La evidencia queda documentada aquí (tabla de hallazgos) y en las issues de GitHub.

## Cómo regenerar

```bash
mvn test
```

## Resultados: 15 hallazgos

Resumen del XML (`FindBugsSummary total_bugs='15'`, todos `priority_2`, categoría `MALICIOUS_CODE`). Tipos `EI_EXPOSE_REP` (devolver la colección interna) y `EI_EXPOSE_REP2` (guardar la referencia externa).

| Clase | Métodos | Tipo |
|-------|---------|------|
| Book | getAuthors, getCategories, getPublishers | EI_EXPOSE_REP |
| Book | setAuthors, setCategories, setPublishers | EI_EXPOSE_REP2 |
| Author | getBooks / setBooks | EI_EXPOSE_REP / REP2 |
| Category | getBooks / setBooks | EI_EXPOSE_REP / REP2 |
| Publisher | getBooks / setBooks | EI_EXPOSE_REP / REP2 |
| User | getRoles / setRoles / constructor | EI_EXPOSE_REP / REP2 |

Ejemplos de mensajes del informe: *“May expose internal representation by returning reference to mutable object”* / *“…by storing an externally mutable object”*.

## Pruebas derivadas

Cada hallazgo tiene una prueba que comprueba el comportamiento **correcto** y por tanto **falla** mientras el código no se corrija. Llevan `@Tag("bug")` y se ejecutan con `mvn test -Pbugs`:

| Clase | Pruebas (fallan) |
|-------|------------------|
| Book | `BookTest.ExposeRep.getAuthors/getCategories/getPublishers`, `BookTest.ExposeRep2.setAuthors/setCategories/setPublishers` |
| Author | `AuthorTest.SetInterno.getBooksNoExponeElSetInterno`, `setBooksNoRetieneElSetOriginal` |
| Category | `CategoryTest.getBooksNoExponeElSetInterno`, `setBooksGuardaUnaCopia`, `setBooksNoDependeDelSetOriginal` |
| Publisher | `PublisherTest.getBooksNoExponeElSetInterno`, `setBooksNoRetieneElSetOriginal` |
| User | `UserTest.constructorNoRetieneLaColeccionDeRoles`, `setRolesNoRetieneLaColeccionOriginal`, `getRolesNoExponeLaColeccionInterna` |

Las pruebas que no son de bug ya no exigen la misma instancia (`assertSame`) sino el mismo contenido (`assertEquals`), y las transiciones del set de libros de Author se hacen con `Book.addAuthors/removeAuthors` en lugar de mutar el set devuelto por el getter. Así ninguna prueba da por bueno el fallo.

**Cómo se corregiría:** `Book.addX/removeX` hoy sincronizan la relación escribiendo en `x.getBooks()`, es decir, dependen del fallo. La corrección pasa por que los getters devuelvan una vista no modificable (`Collections.unmodifiableSet`), los setters copien el set recibido y `Book` use métodos internos de la otra entidad para mantener la relación bidireccional.

## Análisis de todo el backend

Con el filtro desactivado SpotBugs informa de **26** avisos: los 15 anteriores y 11 `EI_EXPOSE_REP2` en los constructores de los controladores y de `FileServiceImpl`. Estos 11 son **falsos positivos**: los objetos que se guardan son servicios inyectados por Spring (singletons), no colecciones mutables del llamador. Por eso el filtro `spotbugs-include.xml` se limita a las clases de dominio y servicios.

## Issues derivadas

| Issue | Hallazgo |
|-------|----------|
| [#12](https://github.com/pablojhdev/vvs-udc/issues/12) | `Book#getAuthors` |
| [#13](https://github.com/pablojhdev/vvs-udc/issues/13) | `Book#getCategories` |
| [#48](https://github.com/pablojhdev/vvs-udc/issues/48) | `Book#getPublishers` |
| [#14](https://github.com/pablojhdev/vvs-udc/issues/14) | `Book#setAuthors` |
| [#49](https://github.com/pablojhdev/vvs-udc/issues/49) | `Book#setCategories` |
| [#50](https://github.com/pablojhdev/vvs-udc/issues/50) | `Book#setPublishers` |
| [#15](https://github.com/pablojhdev/vvs-udc/issues/15) | `Author#getBooks` |
| [#51](https://github.com/pablojhdev/vvs-udc/issues/51) | `Author#setBooks` |
| [#36](https://github.com/pablojhdev/vvs-udc/issues/36) | `Category#getBooks` |
| [#37](https://github.com/pablojhdev/vvs-udc/issues/37) | `Category#setBooks` |
| [#19](https://github.com/pablojhdev/vvs-udc/issues/19) | `Publisher#getBooks` |
| [#18](https://github.com/pablojhdev/vvs-udc/issues/18) | `Publisher#setBooks` |
| [#21](https://github.com/pablojhdev/vvs-udc/issues/21) | `User#getRoles` |
| [#20](https://github.com/pablojhdev/vvs-udc/issues/20) | constructor de `User` |
| [#52](https://github.com/pablojhdev/vvs-udc/issues/52) | `User#setRoles` |
