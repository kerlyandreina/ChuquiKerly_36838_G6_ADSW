# CRUD académico con Command, Mediator, State e Iterator

Aplicación Java Swing para registrar estudiantes con ID alfanumérico, apellidos, nombres, email y tres notas parciales. El promedio se calcula automáticamente con dos decimales y no se puede editar. Aprueba un promedio **mayor o igual a 14.00**; un promedio menor se marca como **No aprobado**. Los datos se conservan solo durante la ejecución.

## Ejecutar

Requiere JDK 21 y Maven. Desde esta carpeta:

    mvn compile exec:java

## Patrones aplicados

- **Mediator:** `VentanaCrudEstudiantes` envía las solicitudes mediante `MediadorCrud`. `MediadorCrudEstudiantes` las recibe y las delega a `ControlEstudiante`, que ejecuta las reglas del CRUD.
- **Command:** `Comando` define la ejecución; `ComandoCargarEjemplos`, `ComandoReporteReprobados` y `ComandoReporteCalificaciones` encapsulan las solicitudes de la interfaz. `InvocadorComandos` las ejecuta y `ControlEstudiante` realiza las operaciones.
- **State:** `Estudiante` conserva un `EstadoEstudiante`. `EstadoActivo` permite actualizar apellidos, nombres, email y notas; `EstadoInactivo` rechaza la actualización. `ControlEstudiante.cambiarEstado` selecciona el estado solicitado.
- **Iterator:** `ControlEstudiante.crearIterador` crea `IteradorEstudiante`. `VentanaCrudEstudiantes` recorre los resultados con `haySiguiente()` y `siguiente()` para llenar la tabla sin acceder al mapa que conserva los registros.

## Interfaz

La ventana presenta el formulario académico y una tabla seleccionable. El promedio y el resultado se calculan mientras se escriben las notas y son campos de solo lectura. El botón **Cargar cuatro ejemplos** agrega dos estudiantes aprobados y dos no aprobados. Los botones de reporte muestran los promedios menores de 14 o la clasificación completa. Seleccionar una fila copia sus datos al formulario.

## Reglas del CRUD

- El ID es obligatorio, único y admite letras y números; se compara sin distinguir mayúsculas.
- Apellidos, nombres y email son obligatorios; el email debe tener un formato válido.
- Las tres notas son obligatorias y deben estar entre 0 y 20.
- Promedio = (Nota P1 + Nota P2 + Nota P3) / 3, redondeado a dos decimales.
- Promedio >= 14.00: **Aprobado**. Promedio < 14.00: **No aprobado**.
- Solo se puede actualizar un estudiante activo.
- La colección conserva el orden de inserción y el iterador trabaja sobre una copia superficial de sus elementos.

## Diagramas

Los diagramas PlantUML de los patrones están en `diagramas/`:

- `01_Iterator_Integrado.puml`
- `02_Mediator_Integrado.puml`
- `03_State_Integrado.puml`
- `04_Command_Integrado.puml`

El informe explicativo y la guía para capturar la ejecución están en `Documento.md`.
