# crudEstudiantes Interator-Moderator

Aplicación de escritorio Java Swing para registrar estudiantes y sus notas. Los registros se conservan únicamente en memoria durante la ejecución.

## Ejecutar

Requiere JDK 21. Desde esta carpeta:

    mvn compile exec:java

## Patrones aplicados

- **Mediator:** `VentanaCrudEstudiantes` envía las operaciones mediante `MediadorCrud`; `MediadorCrudEstudiantes` delega al `ControlEstudiante`.
- **Iterator:** `ControlEstudiante.crearIterador` crea `IteradorEstudiante`; la vista recorre los estudiantes mediante `haySiguiente()` y `siguiente()` sin acceder al mapa interno.

## Campos

- ID: texto obligatorio y único.
- Apellidos y nombres: obligatorios.
- Email: obligatorio y con formato `usuario@dominio`.
- Nota P1, P2 y P3: obligatorias y dentro de `0-20`.
- Promedio: calculado automáticamente como `(P1 + P2 + P3) / 3`, redondeado a dos decimales y de solo lectura.
- Resultado: `Aprobado` desde promedio `14`; en caso contrario, `No aprobado`.

## Diagramas

Los diagramas PlantUML están en `diagramas/`:

- `01_Iterator_Integrado.puml`
- `02_Mediator_Integrado.puml`
