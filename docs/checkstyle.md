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

- **3963** avisos en **52** ficheros con avisos; 0 errores (`target/checkstyle-result.xml`, última ejecución de `mvn test`). La cifra cambia según los ficheros incluidos;.
- Reparto por regla: `FileTabCharacter` 1841 y `Indentation` 1700 (**89 %**: tabuladores e indentación del código original), `CustomImportOrder` 286, `LineLength` 95, Javadoc ausente 29 y otros 12.
- `Book`, `BookServiceImpl` y sus pruebas no generan avisos: se reformatearon a Google Java Style al aplicar la herramienta.
- No son bugs funcionales: son **deuda de estilo**.

## Acción derivada

Documentado en la issue [#17](https://github.com/pablojhdcoder/vvs-udc/issues/17): alinear a Google Checks o relajar reglas en una tarea futura. 