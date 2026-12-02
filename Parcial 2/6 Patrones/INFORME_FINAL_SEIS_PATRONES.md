# Informe final: seis patrones de diseño en el CRUD de estudiantes

## 1. Introducción

El trabajo presenta tres versiones de una aplicación de escritorio para gestionar estudiantes y calificaciones. Cada versión ilustra una combinación de patrones de diseño mediante clases que colaboran para organizar las operaciones, el recorrido de datos, los estados, las notificaciones o los reportes.

Las aplicaciones están implementadas en Java con Swing y Maven. Utilizan tres paquetes principales: `presentacion` para la interfaz, `logica` para las operaciones y `modelo` para los estudiantes y sus datos. Sus registros se mantienen en memoria y se pierden al cerrar la aplicación.

## 2. Objetivos

**Objetivo general:** aplicar y explicar seis patrones de diseño en versiones de un CRUD de estudiantes.

**Objetivos específicos:**

- Identificar los participantes y las responsabilidades de Iterator, Moderator, State, Command, Observer y Strategy.
- Relacionar cada patrón con las clases y acciones concretas del sistema.
- Comparar las decisiones de diseño y las funciones de las tres versiones.
- Documentar los diagramas de clases y las reglas académicas para apoyar la elaboración y exposición del informe.

## 3. Alcance y versiones

| Proyecto | Patrones presentes en el código | Funcionalidad destacada |
|---|---|---|
| `crudEstudiantes - INTERATOR-MODERATOR` | Iterator y Moderator | Gestión de estudiantes y recorrido de la colección mediante un iterador. |
| `crudEstudiantes - COMMAND-STATE` | Command y State | Además del CRUD académico, controla la edición por estado y genera reportes mediante comandos. |
| `crudEstudiantes - OBSERVER-STRATEGY` | Observer y Strategy | Actualiza la tabla mediante notificaciones y selecciona el filtro de los reportes mediante estrategias. |

Las versiones son proyectos separados: Iterator y Moderator corresponden al primero, Command y State al segundo, y Observer y Strategy al tercero.

## 4. Funcionalidad y reglas académicas

Los proyectos gestionan registros de estudiantes con identificador, apellidos, nombres, correo y tres notas. Las notas deben estar entre 0 y 20. El promedio se calcula con `(P1 + P2 + P3) / 3`, se redondea a dos decimales y no se introduce manualmente. El resultado es **Aprobado** cuando el promedio redondeado es mayor o igual a 14.00; en caso contrario, es **No aprobado**. Por ejemplo, las notas 14, 14 y 14 producen 14.00 y aprobación; 12, 13 y 14 producen 13.00 y no aprobación.

Las validaciones exactas no son idénticas entre versiones. En Iterator-Moderator el ID debe comenzar con L mayúscula y tener ocho dígitos; en Command-State es alfanumérico y se normaliza a mayúsculas; en Observer-Strategy es texto obligatorio y único, con distinción entre mayúsculas y minúsculas. En esta última, el correo se valida con usuario y dominio separados por `@`; las otras versiones requieren una extensión de dominio. Es importante ejecutar cada proyecto por separado al mostrar estas diferencias.

La versión Command-State muestra un reporte de no aprobados y uno general; Observer-Strategy ofrece reportes separados de aprobados y no aprobados y permite exportarlos a CSV. Exportar un reporte no convierte los registros en datos persistentes: la lista en memoria se pierde al cerrar.

## 5. Patrón Iterator

**Definición.** Iterator proporciona una manera de recorrer los elementos de una colección sin que el cliente tenga que conocer cómo se almacenan internamente.

**Aplicación.** En la versión Iterator-Moderator, `ControlEstudiante` conserva los estudiantes en un mapa y crea un `IteradorEstudiante`. El contrato `Iterador` ofrece `haySiguiente()` y `siguiente()`. La ventana pide el iterador a través del moderador y lo utiliza para llenar la tabla. El iterador trabaja sobre una copia de la colección obtenida al crearlo.

**Participantes:** `Iterador` (contrato), `IteradorEstudiante` (recorrido concreto), `ControlEstudiante` (creación del recorrido) y `VentanaCrudEstudiantes` (cliente).

**Ventaja y límite.** La vista no depende del tipo de mapa. La copia del recorrido no incorpora automáticamente estudiantes agregados después de crear el iterador; debe solicitarse otro recorrido.

**Diagrama:** [01_Iterator_Integrado.puml](diagramas/01_Iterator_Integrado.puml).

## 6. Patrón Moderator

**Aplicación en este proyecto.** Se llama Moderator al componente que centraliza las solicitudes entre la interfaz y el controlador. La descripción y el diagrama siguientes reflejan las clases existentes y sus responsabilidades; el nombre se usa como convención de este trabajo.

**Aplicación.** En Iterator-Moderator, la ventana utiliza el contrato `ModeradorCrud`. La implementación `ModeradorCrudEstudiantes` recibe las solicitudes y las delega a `ControlEstudiante`.

**Participantes:** `ModeradorCrud` (contrato), `ModeradorCrudEstudiantes` (moderador concreto), `VentanaCrudEstudiantes` (cliente) y `ControlEstudiante` (lógica delegada).

**Ejemplo.** Al registrar, la ventana envía los datos al moderador; este llama al controlador, que valida y almacena el estudiante. La ventana no accede directamente al mapa.

**Ventaja y límite.** Se centraliza la comunicación, aunque el moderador puede crecer si se concentran demasiadas responsabilidades en él.

**Diagrama:** [02_Moderator_Integrado.puml](diagramas/02_Moderator_Integrado.puml).

## 7. Patrón State

**Definición.** State permite que un objeto cambie su comportamiento según el estado que tiene en un momento dado.

**Aplicación.** En Command-State, `Estudiante` conserva un `EstadoEstudiante` y delega en él la actualización. `EstadoActivo` acepta cambios de datos y notas; `EstadoInactivo` rechaza la actualización. `ControlEstudiante.cambiarEstado` asigna el estado seleccionado.

**Participantes:** `Estudiante` (contexto), `EstadoEstudiante` (contrato), `EstadoActivo` y `EstadoInactivo` (estados concretos).

**Ejemplo.** Si se intenta editar un estudiante inactivo, se rechaza la operación; al cambiarlo a activo, el estado permite la actualización.

**Ventaja y límite.** Las reglas quedan separadas por estado, a cambio de introducir más clases. El estado activo o inactivo es distinto del resultado académico aprobado o no aprobado.

**Diagrama:** [03_State_Integrado.puml](diagramas/03_State_Integrado.puml).

## 8. Patrón Command

**Definición.** Command representa una solicitud como un objeto, separando el componente que pide una acción de los objetos que intervienen al ejecutarla.

**Aplicación.** En Command-State, `Comando` define `ejecutar()`. `ComandoCargarEjemplos`, `ComandoReporteReprobados` y `ComandoReporteCalificaciones` encapsulan las solicitudes. `InvocadorComandos` ejecuta el comando asignado; este llama directamente al controlador, que realiza la operación.

**Participantes:** `Comando` (contrato), comandos concretos, `InvocadorComandos` (invocador), `VentanaCrudEstudiantes` (cliente) y `ControlEstudiante` (receptor de la operación).

**Ejemplo.** Al pulsar el botón del reporte de no aprobados, la ventana asigna el comando correspondiente al invocador; este llama a `ejecutar()` y el controlador genera el texto del reporte.

**Ventaja y límite.** Cada acción queda encapsulada y puede añadirse como comando; cada nueva acción puede requerir una clase adicional. La implementación no debe presentarse como un sistema de deshacer: estos comandos no implementan esa función.

**Diagrama:** [04_Command_Integrado.puml](diagramas/04_Command_Integrado.puml).

## 9. Patrón Observer

**Definición.** Observer permite que un objeto notifique a otros interesados cuando cambia, para que puedan actualizarse.

**Aplicación.** En Observer-Strategy, `ControlEstudiante` mantiene una lista de `ObservadorEstudiantes` y llama a `estudiantesActualizados()` tras agregar, actualizar o eliminar un registro. `VentanaCrudEstudiantes` implementa el contrato, se suscribe y, al recibir la notificación, consulta la lista para reconstruir la tabla.

**Participantes:** `ControlEstudiante` (sujeto observable), `ObservadorEstudiantes` (contrato) y `VentanaCrudEstudiantes` (observador concreto).

**Ejemplo.** Al registrar un estudiante válido, el controlador lo guarda y notifica; la ventana actualiza la tabla con la lista vigente.

**Ventaja y límite.** El controlador no necesita conocer los detalles visuales de la ventana. La notificación se realiza de manera síncrona y los observadores deben gestionar su suscripción adecuadamente.

**Diagrama:** [05_Observer_Integrado.puml](diagramas/05_Observer_Integrado.puml).

## 10. Patrón Strategy

**Definición.** Strategy permite elegir entre varias formas de realizar una tarea mediante un contrato común.

**Aplicación.** En Observer-Strategy, `EstrategiaReporte` define `incluir(Estudiante)`. `ReporteAprobados` y `ReporteNoAprobados` implementan el criterio correspondiente. La ventana crea y pasa la estrategia elegida a `ControlEstudiante.reporte`, que la aplica al filtrar los registros.

**Participantes:** `EstrategiaReporte` (contrato), `ReporteAprobados` y `ReporteNoAprobados` (estrategias concretas), `ControlEstudiante` (aplica la estrategia recibida) y `VentanaCrudEstudiantes` (selecciona la estrategia).

**Ejemplo.** Si se solicita el reporte de aprobados, se usa `ReporteAprobados`; para el otro reporte se pasa `ReporteNoAprobados`. La estrategia se recibe como parámetro, no se guarda como atributo del controlador.

**Ventaja y límite.** Se puede añadir un criterio nuevo sin reescribir el método general de filtrado; la interfaz debe conocer o recibir la estrategia que quiere utilizar.

**Diagrama:** [06_Strategy_Integrado.puml](diagramas/06_Strategy_Integrado.puml).

## 11. Comparación

| Patrón | Pregunta que resuelve en este trabajo | Ejemplo |
|---|---|---|
| Iterator | ¿Cómo recorrer los estudiantes sin exponer el mapa? | La ventana usa `haySiguiente()` y `siguiente()`. |
| Moderator | ¿Cómo canalizar solicitudes de la interfaz? | El moderador delega el registro al controlador. |
| State | ¿Cómo cambia la edición según el estado? | Un estudiante inactivo no puede actualizarse. |
| Command | ¿Cómo representar una acción solicitada? | Un comando solicita el reporte de no aprobados. |
| Observer | ¿Cómo enterarse de que cambió la lista? | El controlador avisa a la ventana. |
| Strategy | ¿Cómo cambiar el criterio de selección? | Se pasa el filtro de aprobados o el de no aprobados. |

## 12. Ejecución y comprobaciones sugeridas

Se requiere JDK 21 o superior y Maven. En una terminal situada en la carpeta del proyecto que se quiere ejecutar:

```powershell
mvn compile exec:java
```

Para una demostración, registrar estudiantes con notas válidas y verificar 14.00 frente a un promedio inferior; intentar ingresar un ID duplicado y notas fuera del intervalo; recorrer la tabla; probar los reportes; cambiar a inactivo en Command-State e intentar editar; y observar la actualización de la tabla y la exportación CSV en Observer-Strategy. Las capturas y resultados deben obtenerse durante la ejecución real: este informe no incorpora capturas ni afirma que estas comprobaciones se hayan ejecutado en esta reorganización.

## 13. Conclusiones

Los patrones separan responsabilidades distintas: Iterator organiza el recorrido, Moderator centraliza solicitudes, State controla una variación de comportamiento, Command encapsula acciones, Observer comunica cambios y Strategy intercambia criterios de selección. Su uso se observa en proyectos separados, con distintas decisiones de implementación y funcionalidades. Una mejora futura sería incorporar persistencia y pruebas automatizadas adicionales para las versiones que aún no las incluyan.

## 14. Fuentes del trabajo

Los documentos originales conservados junto a este informe son [Informe Iterator y Moderator](Informe_Iterator_Moderator.md), [Informe Command y State](Informe_Command_State.md) e [Informe Observer y Strategy](Informe_Observer_Strategy.md). Para ubicar archivos mencionados en ellos, toma como base la carpeta del proyecto correspondiente. El código fuente y los seis diagramas de `diagramas/` son las fuentes directas de la descripción técnica.

## 15. Código PlantUML de los seis diagramas

Los siguientes bloques reproducen los archivos `.puml` de la carpeta `diagramas/`. Se pueden copiar en una herramienta compatible con PlantUML para generar las imágenes.

### 01_Iterator_Integrado

```plantuml
@startuml
title Iterator - recorrido de estudiantes
left to right direction
skinparam shadowing false
skinparam classAttributeIconSize 0

class VentanaCrudEstudiantes <<Cliente>>
class ControlEstudiante <<Coleccion>> {
  +crearIterador(): Iterador
}
interface Iterador {
  +haySiguiente(): boolean
  +siguiente(): Estudiante
}
class IteradorEstudiante <<Iterador concreto>> {
  -estudiantes: List<Estudiante>
  -posicion: int
  +haySiguiente(): boolean
  +siguiente(): Estudiante
}
class Estudiante <<Elemento>>

VentanaCrudEstudiantes ..> Iterador : recorre
ControlEstudiante ..> IteradorEstudiante : crea
IteradorEstudiante ..|> Iterador
IteradorEstudiante --> "0..*" Estudiante : recorre
@enduml

```

### 02_Moderator_Integrado

```plantuml
@startuml
title Moderator - solicitudes del CRUD
left to right direction
skinparam shadowing false
skinparam classAttributeIconSize 0

class VentanaCrudEstudiantes <<Cliente>>
interface ModeradorCrud {
  +agregarEstudiante(...): String
  +actualizarEstudiante(...): String
  +eliminarEstudiante(id: String): String
}
class ModeradorCrudEstudiantes <<Moderator>> {
  -control: ControlEstudiante
  +agregarEstudiante(...): String
  +actualizarEstudiante(...): String
  +eliminarEstudiante(id: String): String
}
class ControlEstudiante <<Controlador>>

VentanaCrudEstudiantes --> ModeradorCrud : solicita operaciones
ModeradorCrudEstudiantes ..|> ModeradorCrud
ModeradorCrudEstudiantes --> ControlEstudiante : delega operaciones
@enduml

```

### 03_State_Integrado

```plantuml
@startuml
title State - estado del estudiante
left to right direction
skinparam shadowing false
skinparam classAttributeIconSize 0

class ControlEstudiante <<Cliente>> {
  +cambiarEstado(id: String, opcion: int): String
}
class Estudiante <<Contexto>> {
  -estado: EstadoEstudiante
  +actualizar(...): String
  +cambiarEstado(estado: EstadoEstudiante): void
  +nombreEstado(): String
}
interface EstadoEstudiante {
  +actualizar(...): String
  +nombre(): String
}
class EstadoActivo <<Estado concreto>> {
  +actualizar(...): String
  +nombre(): String
}
class EstadoInactivo <<Estado concreto>> {
  +actualizar(...): String
  +nombre(): String
}

ControlEstudiante --> Estudiante : cambia estado
ControlEstudiante ..> EstadoActivo : selecciona
ControlEstudiante ..> EstadoInactivo : selecciona
Estudiante o--> EstadoEstudiante : delega actualizacion
EstadoActivo ..|> EstadoEstudiante
EstadoInactivo ..|> EstadoEstudiante
@enduml

```

### 04_Command_Integrado

```plantuml
@startuml
title Command - acciones y reportes
left to right direction
skinparam shadowing false
skinparam classAttributeIconSize 0

class VentanaCrudEstudiantes <<Cliente>>
class InvocadorComandos <<Invocador>> {
  -comando: Comando
  +establecerComando(comando: Comando): void
  +ejecutarComando(): String
}
interface Comando {
  +ejecutar(): String
}
class ComandoCargarEjemplos <<Comando concreto>>
class ComandoReporteReprobados <<Comando concreto>>
class ComandoReporteCalificaciones <<Comando concreto>>
class ControlEstudiante <<Receptor>> {
  +cargarEstudiantesEjemplo(): String
  +generarReporteReprobados(): String
  +generarReporteCalificaciones(): String
}

VentanaCrudEstudiantes --> InvocadorComandos : asigna y ejecuta
VentanaCrudEstudiantes ..> ComandoCargarEjemplos : crea
VentanaCrudEstudiantes ..> ComandoReporteReprobados : crea
VentanaCrudEstudiantes ..> ComandoReporteCalificaciones : crea
InvocadorComandos --> Comando : ejecuta
ComandoCargarEjemplos ..|> Comando
ComandoReporteReprobados ..|> Comando
ComandoReporteCalificaciones ..|> Comando
ComandoCargarEjemplos --> ControlEstudiante : solicita carga
ComandoReporteReprobados --> ControlEstudiante : solicita reporte
ComandoReporteCalificaciones --> ControlEstudiante : solicita reporte
@enduml

```

### 05_Observer_Integrado

```plantuml
@startuml
title Observer - cambios en la lista de estudiantes
left to right direction
skinparam shadowing false
skinparam classAttributeIconSize 0

class ControlEstudiante <<Sujeto>> {
  -observadores: List<ObservadorEstudiantes>
  +suscribir(observador: ObservadorEstudiantes): void
  +desuscribir(observador: ObservadorEstudiantes): void
  -notificar(): void
  +listar(): List<Estudiante>
}
interface ObservadorEstudiantes {
  +estudiantesActualizados(): void
}
class VentanaCrudEstudiantes <<Observador concreto>> {
  +estudiantesActualizados(): void
}

ControlEstudiante o--> "0..*" ObservadorEstudiantes : notifica
VentanaCrudEstudiantes ..|> ObservadorEstudiantes
VentanaCrudEstudiantes --> ControlEstudiante : se suscribe y consulta
@enduml

```

### 06_Strategy_Integrado

```plantuml
@startuml
title Strategy - seleccion de reportes
left to right direction
skinparam shadowing false
skinparam classAttributeIconSize 0

class VentanaCrudEstudiantes <<Cliente>>
class ControlEstudiante <<Contexto>> {
  +reporte(estrategia: EstrategiaReporte): List<Estudiante>
}
interface EstrategiaReporte {
  +incluir(estudiante: Estudiante): boolean
}
class ReporteAprobados <<Estrategia concreta>> {
  +incluir(estudiante: Estudiante): boolean
}
class ReporteNoAprobados <<Estrategia concreta>> {
  +incluir(estudiante: Estudiante): boolean
}
class Estudiante {
  +getResultado(): String
}

VentanaCrudEstudiantes ..> ReporteAprobados : selecciona
VentanaCrudEstudiantes ..> ReporteNoAprobados : selecciona
VentanaCrudEstudiantes --> ControlEstudiante : solicita reporte
ControlEstudiante ..> EstrategiaReporte : aplica criterio recibido
ReporteAprobados ..|> EstrategiaReporte
ReporteNoAprobados ..|> EstrategiaReporte
EstrategiaReporte ..> Estudiante : recibe
ReporteAprobados ..> Estudiante : consulta resultado
ReporteNoAprobados ..> Estudiante : consulta resultado
@enduml

```
