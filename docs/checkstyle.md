# Checkstyle (estático no funcional, caja blanca)

**Criterio rúbrica:** unitarias estáticas no funcionales — aplicar la técnica y derivar pruebas o issues.

## Herramienta

| Campo | Valor |
|-------|-------|
| Plugin | `maven-checkstyle-plugin` |
| Reglas | `google_checks.xml` |
| Alcance | `includes` en `pom.xml` (clases de la práctica + tests asociados) |
| Fallo del build | `failOnViolation=false` (informa sin tumbar) |
| Informe HTML | `target/site/checkstyle.html` |
| Informe XML | `target/checkstyle-result.xml` |

## Cómo regenerar

```bash
mvn test
start target/site/checkstyle.html
```

## Evidencia

![Informe Checkstyle](capturas/checkstyle-report.png)

## Resultados

- **7174** avisos en **96** de los **118** ficheros analizados; 0 errores (`target/checkstyle-result.xml`, última ejecución de `mvn test`). El alcance son las clases del backend y sus pruebas (`includes` del `pom.xml`).
- Reparto por regla: `FileTabCharacter` 3529 e `Indentation` 2871 (**89 %**: tabuladores e indentación, el estilo del código original que siguen también la mayoría de pruebas), `CustomImportOrder` 455, `LineLength` 232 y otros.
- `Book`, `BookServiceImpl` y sus pruebas no generan avisos: se reformatearon a Google Java Style al aplicar la herramienta.
- No son bugs funcionales: son **deuda de estilo**.

## Acción derivada

Documentado en la issue [#17](https://github.com/pablojhdev/vvs-udc/issues/17): alinear a Google Checks o relajar reglas en una tarea futura.
