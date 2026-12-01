# Informe: CRUD académico con Command y State

## Propósito

El sistema registra estudiantes, calcula el promedio de tres parciales y presenta su resultado académico. El patrón **Command** encapsula la carga de ejemplos y la generación de reportes. El patrón **State**, que ya existía en el proyecto, continúa controlando si un estudiante puede actualizarse.

## Requisitos del registro

| Campo | Tipo | Regla aplicada |
|---|---|---|
| ID | Texto | Obligatorio, único y compuesto solo por letras y números. Se normaliza a mayúsculas para evitar duplicados como `ab12` y `AB12`. |
| Apellidos | Texto | Obligatorio. |
| Nombres | Texto | Obligatorio. |
| Email | Texto | Obligatorio y con formato válido, por ejemplo `ana.torres@example.com`. |
| Nota P1 | Decimal | Obligatoria; entre 0 y 20. |
| Nota P2 | Decimal | Obligatoria; entre 0 y 20. |
| Nota P3 | Decimal | Obligatoria; entre 0 y 20. |
| Promedio | Decimal | Calculado: `(Nota P1 + Nota P2 + Nota P3) / 3`; se redondea a dos decimales y no se puede editar. |
| Resultado | Texto | Calculado a partir del promedio: `Aprobado` si es mayor o igual a 14.00; de lo contrario, `No aprobado`. No se puede editar. |

El formulario actualiza el promedio y el resultado mientras se escriben las tres notas. El controlador repite las validaciones antes de guardar para que una solicitud directa tampoco pueda guardar datos inválidos.

### Regla del promedio y aprobación

El modelo suma las tres notas usando `BigDecimal`, divide entre tres y redondea con `HALF_UP` a dos decimales. Después compara **ese promedio redondeado** con 14.00. Por ejemplo, 14.00 aprueba; 13.99 no aprueba. Si una operación matemática produce 13.995, el promedio se presenta como 14.00 y por tanto aprueba según la regla del promedio visible.

| Estudiante de ejemplo | P1 | P2 | P3 | Promedio | Resultado |
|---|---:|---:|---:|---:|---|
| Ana Torres | 12 | 13 | 14 | 13.00 | No aprobado |
| David Mena | 14 | 14 | 14 | 14.00 | Aprobado |
| Camila Ruiz | 17 | 16 | 18 | 17.00 | Aprobado |
| Mateo León | 10 | 11 | 13 | 11.33 | No aprobado |

El botón **Cargar cuatro ejemplos** crea dos aprobados y dos no aprobados. Si uno de sus IDs ya existe, se genera una variante alfanumérica disponible.

## Patrón Command

Command representa una operación como un objeto que implementa `ejecutar()`. La ventana selecciona el comando según el botón, mientras el invocador lo ejecuta y el controlador lleva a cabo la operación.

| Clase | Rol | Función |
|---|---|---|
| `Comando` | Command | Contrato común con el método `ejecutar()`. |
| `ComandoCargarEjemplos` | Concrete Command | Solicita la carga de los cuatro registros académicos. |
| `ComandoReporteReprobados` | Concrete Command | Solicita un reporte con promedios menores de 14.00. |
| `ComandoReporteCalificaciones` | Concrete Command | Solicita la clasificación completa del grupo. |
| `InvocadorComandos` | Invoker | Conserva y ejecuta el comando asignado. |
| `VentanaCrudEstudiantes` | Cliente | Conecta los botones con comandos y presenta el resultado. |
| `ControlEstudiante` | Receiver | Carga los datos, valida notas y produce los reportes. |
| `MediadorCrud` / `MediadorCrudEstudiantes` | Mediator | Comunica los comandos y la presentación con el controlador. |

### Flujo de un reporte

1. Se pulsa **Reporte de no aprobados** o **Reporte de calificaciones**.
2. La ventana crea el comando correspondiente y lo asigna a `InvocadorComandos`.
3. El invocador llama `ejecutar()`.
4. El comando pide la operación al mediador.
5. El mediador delega en `ControlEstudiante`, que filtra usando `Estudiante.getPromedio()` y la regla `>= 14.00`.
6. El texto resultante aparece en un diálogo de solo lectura.

**Para explicarlo:** el comando representa qué operación se pidió; el invocador la ejecuta; el mediador conduce la solicitud; el controlador la realiza con los datos.

## Patrón State

`Estudiante` es el contexto porque conserva un `EstadoEstudiante` y delega la actualización en él. `EstadoActivo` acepta cambios de apellidos, nombres, email y notas; al cambiar una nota, el modelo vuelve a calcular promedio y resultado. `EstadoInactivo` rechaza la actualización. `ControlEstudiante.cambiarEstado` selecciona el estado concreto.

**Flujo:** `VentanaCrudEstudiantes` → `MediadorCrudEstudiantes` → `ControlEstudiante` → `Estudiante.actualizar(...)` → `EstadoActivo` o `EstadoInactivo`.

Command y State tienen trabajos distintos: Command empaqueta las acciones de carga y reporte; State define cómo se comporta una actualización según el estado actual del estudiante.

## Otros patrones conservados

- **Mediator:** concentra la comunicación entre la interfaz, los comandos y el controlador.
- **Iterator:** `ControlEstudiante` entrega un `IteradorEstudiante`; la ventana llena la tabla sin acceder directamente al mapa interno.

## Clases principales

- `modelo/Estudiante`: almacena el ID, apellidos, nombres, email y tres notas; calcula el promedio a dos decimales y deriva el resultado. También es el contexto de State.
- `modelo/EstadoEstudiante`, `EstadoActivo` y `EstadoInactivo`: definen las reglas de actualización según el estado.
- `logica/ControlEstudiante`: valida los campos, hace único el ID sin distinguir mayúsculas, carga ejemplos y genera reportes.
- `logica/MediadorCrud` y `MediadorCrudEstudiantes`: exponen y delegan las operaciones.
- `logica/comando/Comando`, `InvocadorComandos` y los tres comandos concretos: estructuran las solicitudes del patrón Command.
- `presentacion/VentanaCrudEstudiantes`: presenta los campos, calcula el promedio en vivo, permite las operaciones CRUD y muestra los reportes.
- `logica/Iterador` y `IteradorEstudiante`: permiten recorrer los registros para mostrarlos en la tabla.

## Validaciones

- El ID no admite espacios, signos ni símbolos; solo letras y números. La comparación de unicidad ignora mayúsculas y minúsculas.
- Apellidos, nombres y email no pueden quedar vacíos.
- El email debe tener usuario, `@` y dominio con extensión.
- Las tres notas son obligatorias, aceptan coma o punto decimal y deben estar entre 0 y 20, inclusive.
- Promedio y resultado son de solo lectura; nunca se reciben como valores editables al guardar.
- Solo se actualizan estudiantes activos. La edad y la regla de no eliminar menores se retiraron porque no pertenecen al esquema requerido.
- Los registros existen en memoria y se pierden al cerrar la aplicación.

## Capturas que debes agregar

Guarda las imágenes en una carpeta `capturas/` junto a este archivo y agrega sus enlaces Markdown. No hay capturas reales incrustadas todavía: tómales después de ejecutar la aplicación.

1. **Formulario y cuatro registros:** ejecuta `mvn compile exec:java`, pulsa **Cargar cuatro ejemplos** y captura la ventana con ID, apellidos, nombres, email, las tres notas, promedio, resultado y estado visibles. Nombre sugerido: `capturas/01-cuatro-estudiantes.png`.
2. **Reporte de no aprobados:** abre el reporte y captura a Ana Torres (13.00) y Mateo León (11.33). Confirma que David Mena con 14.00 no aparezca entre ellos. Nombre sugerido: `capturas/02-no-aprobados.png`.
3. **Reporte completo y límite:** captura las dos secciones y comprueba que David Mena, con promedio exactamente 14.00, aparezca como aprobado. Nombre sugerido: `capturas/03-reporte-general.png`.
4. **Validación de campos:** intenta registrar un ID con un símbolo (por ejemplo `AB-12`) o una nota fuera de 0–20; captura el mensaje de validación. También puedes mostrar el email inválido. Nombre sugerido: `capturas/04-validaciones.png`.
5. **State (opcional):** cambia un registro a inactivo, intenta actualizarlo y captura el rechazo. Nombre sugerido: `capturas/05-state-inactivo.png`.

Al terminar, revisa que las capturas correspondan a los valores y reglas que se describen aquí.

## Ejecución

Se requiere JDK 21 y Maven. Desde la carpeta del proyecto:

```powershell
mvn compile exec:java
```
