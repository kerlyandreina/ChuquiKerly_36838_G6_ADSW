# crudEstudiantes Interator-Moderator — Informe de patrones de diseño y arquitectura

## 1. Introducción

El proyecto implementa una aplicación de escritorio Java Swing para registrar y gestionar estudiantes y sus calificaciones. La solución separa la interfaz gráfica, las reglas de negocio y el modelo de datos, y aplica los patrones **Moderator** e **Iterator**.

Los registros se mantienen en memoria mediante un `LinkedHashMap`, por lo que se conservan durante la ejecución de la aplicación y se pierden al cerrarla.

## 2. Arquitectura utilizada

La arquitectura se organiza en tres paquetes principales:

- `presentacion`: contiene `VentanaCrudEstudiantes` y `Main`; administra la interfaz Swing y los eventos.
- `logica`: contiene el controlador CRUD, el moderador y el iterador.
- `modelo`: contiene la entidad `Estudiante` y el cálculo académico.

### 2.1 Responsabilidades

| Capa | Clase principal | Responsabilidad |
|---|---|---|
| Presentación | `VentanaCrudEstudiantes` | Capturar datos, mostrar mensajes y representar la colección en una tabla. |
| Moderador | `ModeradorCrudEstudiantes` | Centralizar la comunicación entre la vista y la lógica. |
| Lógica | `ControlEstudiante` | Ejecutar operaciones CRUD y validar datos. |
| Modelo | `Estudiante` | Representar los datos y recalcular promedio y resultado. |
| Recorrido | `IteradorEstudiante` | Recorrer una instantánea de los estudiantes registrados. |

## 3. Patrón Moderator

### 3.1 Propósito

Moderator reduce las dependencias directas entre los componentes colaboradores. En este proyecto, la ventana no utiliza ni conoce la colección interna administrada por `ControlEstudiante`; únicamente utiliza el contrato `ModeradorCrud`.

### 3.2 Elementos

- **Moderator:** `ModeradorCrud`.
- **Concrete Moderator:** `ModeradorCrudEstudiantes`.
- **Colleague:** `VentanaCrudEstudiantes`.
- **Receptor de operaciones:** `ControlEstudiante`.

### 3.3 Implementación

`VentanaCrudEstudiantes` recibe una instancia de `ModeradorCrud` en su constructor. Las acciones registrar, actualizar y eliminar llaman a métodos del moderador. `ModeradorCrudEstudiantes` delega cada solicitud al objeto `ControlEstudiante`:

```text
VentanaCrudEstudiantes
        -> ModeradorCrud
        -> ModeradorCrudEstudiantes
        -> ControlEstudiante
        -> Estudiante / LinkedHashMap
```

### 3.4 Ventajas obtenidas

- La vista no accede directamente a `LinkedHashMap`.
- Las reglas CRUD permanecen fuera de la interfaz gráfica.
- Cambiar la implementación de la lógica no obliga a modificar los botones o eventos.
- El sistema admite sustituir el control por otra implementación sin exponer la colección.

## 4. Patrón Iterator

### 4.1 Propósito

El patrón Iterator permite recorrer una colección sin exponer su estructura interna ni proporcionar la dependencia concreta de `LinkedHashMap` a la presentación.

### 4.2 Elementos

- **Iterator:** `Iterador`.
- **Concrete Iterator:** `IteradorEstudiante`.
- **Aggregate:** creación realizada por `ControlEstudiante`.
- **Collection concreta:** `Map<String, Estudiante>` administrado internamente por el controlador.
- **Cliente:** `VentanaCrudEstudiantes`.

### 4.3 Implementación

`ControlEstudiante.crearIterador()` obtiene los valores del mapa y crea `IteradorEstudiante`. Este último genera una lista inmutable mediante `List.copyOf(...)` y conserva la posición actual del recorrido.

La vista utiliza:

- `haySiguiente()` para comprobar si existen elementos.
- `siguiente()` para obtener el estudiante actual y avanzar.

```java
Iterador iterador = moderador.crearIterador();
while (iterador.haySiguiente()) {
    Estudiante estudiante = iterador.siguiente();
    // Agregar estudiante como fila de la tabla
}
```

### 4.4 Ventajas obtenidas

- Se evita que Swing conozca `LinkedHashMap`.
- El recorrido es independiente de la implementación de almacenamiento.
- La vista solo utiliza operaciones de recorrido.
- Los cambios posteriores en la colección no requieren alterar la forma de llenado de la tabla.

## 5. Entidad `Estudiante`

`Estudiante` representa los datos académicos registrados:

- `id`
- `apellidos`
- `nombres`
- `email`
- `notaP1`
- `notaP2`
- `notaP3`
- `promedio`
- `resultado`

El campo `promedio` se calcula automáticamente con:

```text
(notaP1 + notaP2 + notaP3) / 3
```

La entidad utiliza `BigDecimal` y `RoundingMode.HALF_UP` para redondear a dos decimales. El resultado se determina comparando el promedio con `14`:

- Promedio mayor o igual a `14`: `Aprobado`.
- Promedio menor que `14`: `No aprobado`.

El promedio y el resultado no tienen campos editables ni métodos de modificación pública. Se recalculan cuando se crea o actualiza el estudiante.

## 6. Reglas de negocio y validación

Las validaciones se ejecutan en `ControlEstudiante` antes de crear o modificar un registro.

- ID obligatorio y único.
- Apellidos obligatorios.
- Nombres obligatorios.
- Email obligatorio y con formato válido `usuario@dominio.extension`.
- Las tres notas deben ser finitas y encontrarse entre `0` y `20`.
- Los textos se normalizan eliminando espacios laterales.
- El promedio se redondea a dos decimales.

Los errores son específicos, por ejemplo:

- `Error: El ID es obligatorio.`
- `Error: Los apellidos son obligatorios.`
- `Error: El email debe tener un formato válido, por ejemplo usuario@dominio.com.`
- `Error: La nota P1 debe estar entre 0 y 20.`
- `Error: Ya existe un estudiante con el ID ...`

## 7. Flujo de registrar un estudiante

1. El usuario introduce los datos en `VentanaCrudEstudiantes`.
2. La vista convierte las notas a valores decimales.
3. La vista invoca `ModeradorCrud.agregarEstudiante(...)`.
4. `ModeradorCrudEstudiantes` delega la operación a `ControlEstudiante`.
5. `ControlEstudiante` valida los datos y verifica que el ID no exista.
6. Se crea `Estudiante`, que calcula promedio y resultado.
7. El estudiante se inserta en `LinkedHashMap`.
8. La vista solicita un nuevo iterador y actualiza la tabla.

## 8. Persistencia

Actualmente no existe persistencia en disco ni acceso a base de datos. `LinkedHashMap` funciona como repositorio temporal dentro del proceso Java.

Ventajas:

- Implementación sencilla.
- Conservación del orden de inserción.
- Ejecución rápida.

Limitación:

- Todos los registros se pierden al cerrar la aplicación.

Una futura incorporación de persistencia podría mantener el Moderator y el Iterator, sustituyendo o ampliando `ControlEstudiante` con una capa de repositorio sin modificar los componentes de presentación.

## 9. Interfaz gráfica

`VentanaCrudEstudiantes` utiliza Java Swing y ofrece:

- Formulario para los datos personales y las notas.
- Campos `Promedio` y `Resultado` en modo de solo lectura.
- Botones para registrar, actualizar, eliminar y limpiar.
- Botón para cargar datos de ejemplo.
- Tabla seleccionable que carga los datos en el formulario.
- Mensajes visuales de éxito y error.

La interfaz no ejecuta reglas académicas ni accede al mapa; delega las operaciones al moderador.

## 10. Exclusión del patrón State

El proyecto actual no incluye State. Los archivos y diagramas relacionados con `EstadoActivo`, `EstadoInactivo` y `EstadoEstudiante` fueron eliminados o reemplazados para que el diseño incluya exclusivamente los patrones solicitados: **Moderator** e **Iterator**.

## 11. Conclusión

La solución aplica una separación clara de responsabilidades:

- **Moderator** centraliza la comunicación CRUD entre la vista y la lógica.
- **Iterator** permite recorrer los registros sin exponer el mapa interno.
- **Modelo** calcula automáticamente los resultados académicos.
- **Controlador** administra los datos y aplica las validaciones.
- **Presentación** mantiene una interfaz desacoplada de la colección y de las reglas de negocio.

Esta estructura facilita la comprensión del sistema, reduce acoplamientos innecesarios y permite incorporar futuras mejoras como persistencia o pruebas unitarias.
