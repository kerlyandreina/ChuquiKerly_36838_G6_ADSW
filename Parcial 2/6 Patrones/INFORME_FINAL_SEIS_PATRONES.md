# Informe final: seis patrones de diseño en el CRUD de estudiantes

## 1. Introducción

El trabajo presenta tres versiones de una aplicación de escritorio para gestionar estudiantes y calificaciones. Cada versión ilustra una combinación de patrones de diseño mediante clases que colaboran para organizar las operaciones, el recorrido de datos, los estados, las notificaciones o los reportes.

Las aplicaciones están implementadas en Java con Swing y Maven. Utilizan tres paquetes principales: `presentacion` para la interfaz, `logica` para las operaciones y `modelo` para los estudiantes y sus datos. Sus registros se mantienen en memoria y se pierden al cerrar la aplicación.

## 2. Objetivos

**Objetivo general:** aplicar y explicar seis patrones de diseño en versiones de un CRUD de estudiantes.

**Objetivos específicos:**

- Identificar los participantes y las responsabilidades de Iterator, Mediator, State, Command, Observer y Strategy.
- Relacionar cada patrón con las clases y acciones concretas del sistema.
- Comparar las decisiones de diseño y las funciones de las tres versiones.
- Documentar los diagramas de clases y las reglas académicas para apoyar la elaboración y exposición del informe.

## 3. Alcance y versiones

| Proyecto | Patrones presentes en el código | Funcionalidad destacada |
|---|---|---|
| `crudEstudiantes - INTERATOR-MODERATOR` | Iterator y Mediator | Gestión de estudiantes y recorrido de la colección mediante un iterador. |
| `crudEstudiantes - COMMAND-STATE` | Iterator, Mediator, State y Command | Además del CRUD académico, controla la edición por estado y genera reportes mediante comandos. |
| `crudEstudiantes - OBSERVER-STRATEGY` | Observer y Strategy | Actualiza la tabla mediante notificaciones y selecciona el filtro de los reportes mediante estrategias. |

Las versiones son proyectos separados: los seis patrones están distribuidos entre ellos. En particular, la versión Command-State conserva también Iterator y Mediator; la versión Observer-Strategy no los incorpora como patrones propios.

## 4. Funcionalidad y reglas académicas

Los proyectos gestionan registros de estudiantes con identificador, apellidos, nombres, correo y tres notas. Las notas deben estar entre 0 y 20. El promedio se calcula con `(P1 + P2 + P3) / 3`, se redondea a dos decimales y no se introduce manualmente. El resultado es **Aprobado** cuando el promedio redondeado es mayor o igual a 14.00; en caso contrario, es **No aprobado**. Por ejemplo, las notas 14, 14 y 14 producen 14.00 y aprobación; 12, 13 y 14 producen 13.00 y no aprobación.

Las validaciones exactas no son idénticas entre versiones. En Iterator-Mediator el ID debe comenzar con L mayúscula y tener ocho dígitos; en Command-State es alfanumérico y se normaliza a mayúsculas; en Observer-Strategy es texto obligatorio y único, con distinción entre mayúsculas y minúsculas. En esta última, el correo se valida con usuario y dominio separados por `@`; las otras versiones requieren una extensión de dominio. Es importante ejecutar cada proyecto por separado al mostrar estas diferencias.

La versión Command-State muestra un reporte de no aprobados y uno general; Observer-Strategy ofrece reportes separados de aprobados y no aprobados y permite exportarlos a CSV. Exportar un reporte no convierte los registros en datos persistentes: la lista en memoria se pierde al cerrar.

## 5. Patrón Iterator

**Definición.** Iterator proporciona una manera de recorrer los elementos de una colección sin que el cliente tenga que conocer cómo se almacenan internamente.

**Aplicación.** En las versiones Iterator-Mediator y Command-State, `ControlEstudiante` conserva los estudiantes en un mapa y crea un `IteradorEstudiante`. El contrato `Iterador` ofrece `haySiguiente()` y `siguiente()`. La ventana pide el iterador a través del mediador y lo utiliza para llenar la tabla. El iterador trabaja sobre una copia de la colección obtenida al crearlo.

**Participantes:** `Iterador` (contrato), `IteradorEstudiante` (recorrido concreto), `ControlEstudiante` (creación del recorrido) y `VentanaCrudEstudiantes` (cliente).

**Ventaja y límite.** La vista no depende del tipo de mapa. La copia del recorrido no incorpora automáticamente estudiantes agregados después de crear el iterador; debe solicitarse otro recorrido.

**Diagrama:** [01_Iterator_Integrado.puml](diagramas/01_Iterator_Integrado.puml).

## 6. Patrón Mediator

**Definición.** Mediator centraliza la comunicación entre componentes para reducir sus dependencias directas.

**Aplicación.** En Iterator-Mediator y Command-State, la ventana utiliza el contrato `MediadorCrud`. La implementación `MediadorCrudEstudiantes` recibe las solicitudes y las delega a `ControlEstudiante`. En Command-State también canaliza las solicitudes de los comandos.

**Participantes:** `MediadorCrud` (contrato), `MediadorCrudEstudiantes` (mediador concreto), `VentanaCrudEstudiantes` y, en la segunda versión, los comandos (clientes), y `ControlEstudiante` (lógica delegada).

**Ejemplo.** Al registrar, la ventana envía los datos al mediador; este llama al controlador, que valida y almacena el estudiante. La ventana no accede directamente al mapa.

**Ventaja y límite.** Se centraliza la comunicación, aunque el mediador puede crecer si se concentran demasiadas responsabilidades en él.

**Diagrama:** [02_Mediator_Integrado.puml](diagramas/02_Mediator_Integrado.puml).

## 7. Patrón State

**Definición.** State permite que un objeto cambie su comportamiento según el estado que tiene en un momento dado.

**Aplicación.** En Command-State, `Estudiante` conserva un `EstadoEstudiante` y delega en él la actualización. `EstadoActivo` acepta cambios de datos y notas; `EstadoInactivo` rechaza la actualización. `ControlEstudiante.cambiarEstado` asigna el estado seleccionado.

**Participantes:** `Estudiante` (contexto), `EstadoEstudiante` (contrato), `EstadoActivo` y `EstadoInactivo` (estados concretos).

**Ejemplo.** Si se intenta editar un estudiante inactivo, se rechaza la operación; al cambiarlo a activo, el estado permite la actualización.

**Ventaja y límite.** Las reglas quedan separadas por estado, a cambio de introducir más clases. El estado activo o inactivo es distinto del resultado académico aprobado o no aprobado.

**Diagrama:** [03_State_Integrado.puml](diagramas/03_State_Integrado.puml).

## 8. Patrón Command

**Definición.** Command representa una solicitud como un objeto, separando el componente que pide una acción de los objetos que intervienen al ejecutarla.

**Aplicación.** En Command-State, `Comando` define `ejecutar()`. `ComandoCargarEjemplos`, `ComandoReporteReprobados` y `ComandoReporteCalificaciones` encapsulan las solicitudes. `InvocadorComandos` ejecuta el comando asignado; este usa el mediador para llegar al controlador, que realiza la operación.

**Participantes:** `Comando` (contrato), comandos concretos, `InvocadorComandos` (invocador), `VentanaCrudEstudiantes` (cliente), `MediadorCrud` (intermediario) y `ControlEstudiante` (receptor de la operación).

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
| Mediator | ¿Cómo canalizar solicitudes de la interfaz? | El mediador delega el registro al controlador. |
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

Los patrones separan responsabilidades distintas: Iterator organiza el recorrido, Mediator centraliza solicitudes, State controla una variación de comportamiento, Command encapsula acciones, Observer comunica cambios y Strategy intercambia criterios de selección. Su uso se observa en proyectos separados, con distintas decisiones de implementación y funcionalidades. Una mejora futura sería incorporar persistencia y pruebas automatizadas adicionales para las versiones que aún no las incluyan.

## 14. Fuentes del trabajo

Los documentos originales conservados junto a este informe son [Informe Iterator y Mediator](Informe_Iterator_Mediator.md), [Informe Command y State](Informe_Command_State.md) e [Informe Observer y Strategy](Informe_Observer_Strategy.md). Para ubicar archivos mencionados en ellos, toma como base la carpeta del proyecto correspondiente. El código fuente y los seis diagramas de `diagramas/` son las fuentes directas de la descripción técnica.

## 15. Código PlantUML de los seis diagramas

Los siguientes bloques reproducen los archivos `.puml` de la carpeta `diagramas/`. Se pueden copiar en una herramienta compatible con PlantUML para generar las imágenes.

### 01_Iterator_Integrado

```plantuml
@startuml
title Iterator en el registro de notas
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
skinparam classAttributeIconSize 0

package "Presentación" {
  class VentanaCrudEstudiantes {
    -refrescarTabla(): void
  }
}

package "Lógica" {
  interface MediadorCrud {
    +crearIterador(): Iterador
  }
  class MediadorCrudEstudiantes
  class ControlEstudiante {
    -estudiantes: Map<String, Estudiante>
    +crearIterador(): Iterador
  }
  interface Iterador {
    +haySiguiente(): boolean
    +siguiente(): Estudiante
  }
  class IteradorEstudiante {
    -estudiantes: List<Estudiante>
    -posicion: int
  }
}

package "Modelo" {
  class Estudiante {
    -id: String
    -apellidos: String
    -nombres: String
    -email: String
    -notaP1: double
    -notaP2: double
    -notaP3: double
    -promedio: BigDecimal
    -resultado: String
  }
}

VentanaCrudEstudiantes ..> MediadorCrud : solicita iterador
MediadorCrudEstudiantes ..|> MediadorCrud
MediadorCrudEstudiantes --> ControlEstudiante : delega
ControlEstudiante ..> IteradorEstudiante : crea
IteradorEstudiante ..|> Iterador
IteradorEstudiante --> Estudiante : entrega uno a uno
@enduml

```

### 02_Mediator_Integrado

```plantuml
@startuml
title Mediator en el registro de notas
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
skinparam classAttributeIconSize 0

package "Presentación" {
  class VentanaCrudEstudiantes {
    -registrarEstudiante(): void
    -actualizarEstudiante(): void
    -eliminarEstudiante(): void
  }
}

package "Lógica" {
  interface MediadorCrud {
    +agregarEstudiante(id: String, apellidos: String, nombres: String, email: String, notaP1: double, notaP2: double, notaP3: double): String
    +actualizarEstudiante(id: String, apellidos: String, nombres: String, email: String, notaP1: double, notaP2: double, notaP3: double): String
    +eliminarEstudiante(id: String): String
    +crearIterador(): Iterador
  }
  class MediadorCrudEstudiantes {
    -control: ControlEstudiante
  }
  class ControlEstudiante {
    -estudiantes: Map<String, Estudiante>
  }
}

package "Modelo" {
  class Estudiante {
    -id: String
    -apellidos: String
    -nombres: String
    -email: String
    -notaP1: double
    -notaP2: double
    -notaP3: double
    -promedio: BigDecimal
    -resultado: String
  }
}

VentanaCrudEstudiantes ..> MediadorCrud : envía solicitudes
MediadorCrudEstudiantes ..|> MediadorCrud
MediadorCrudEstudiantes --> ControlEstudiante : delega operaciones
ControlEstudiante *--> Estudiante : administra
@enduml

```

### 03_State_Integrado

```plantuml
@startuml
title State integrado en el CRUD de estudiantes
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName Arial

package "Logica" {
  class ControlEstudiante {
    +actualizarEstudiante(id: String, apellidos: String, nombres: String, email: String, notaP1: BigDecimal, notaP2: BigDecimal, notaP3: BigDecimal): String
    +cambiarEstado(id: String, opcion: int): String
  }
}

package "Modelo" {
  class Estudiante {
    -id: String
    -apellidos: String
    -nombres: String
    -email: String
    -notaP1: BigDecimal
    -notaP2: BigDecimal
    -notaP3: BigDecimal
    -promedio: BigDecimal
    -estado: EstadoEstudiante
    +actualizar(apellidos: String, nombres: String, email: String, notaP1: BigDecimal, notaP2: BigDecimal, notaP3: BigDecimal): String
    +getResultado(): String
    +cambiarEstado(estado: EstadoEstudiante): void
    +nombreEstado(): String
  }
  interface EstadoEstudiante {
    +actualizar(estudiante: Estudiante, apellidos: String, nombres: String, email: String, notaP1: BigDecimal, notaP2: BigDecimal, notaP3: BigDecimal): String
    +nombre(): String
  }
  class EstadoActivo {
    +actualizar(...): String
    +nombre(): String
  }
  class EstadoInactivo {
    +actualizar(...): String
    +nombre(): String
  }
}

ControlEstudiante --> Estudiante : solicita cambio / actualizacion
Estudiante o--> EstadoEstudiante : estado actual
EstadoActivo ..|> EstadoEstudiante
EstadoInactivo ..|> EstadoEstudiante
ControlEstudiante ..> EstadoActivo : selecciona
ControlEstudiante ..> EstadoInactivo : selecciona
@enduml

```

### 04_Command_Integrado

```plantuml
@startuml
title Command integrado en el CRUD de estudiantes
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName Arial

package "Presentacion" {
  class VentanaCrudEstudiantes <<Cliente>> {
    -InvocadorComandos invocador
    +cargarDatosEjemplo(): void
    +mostrarReporteReprobados(): void
    +mostrarReporteGeneral(): void
  }
}

package "Comandos" {
  interface Comando <<Command>> {
    +ejecutar(): String
  }
  class InvocadorComandos <<Invoker>> {
    -Comando comando
    +establecerComando(comando: Comando): void
    +ejecutarComando(): String
  }
  class ComandoCargarEjemplos <<Concrete Command>>
  class ComandoReporteReprobados <<Concrete Command>>
  class ComandoReporteCalificaciones <<Concrete Command>>
}

package "Logica" {
  interface MediadorCrud <<Mediator>> {
    +cargarEstudiantesEjemplo(): String
    +generarReporteReprobados(): String
    +generarReporteCalificaciones(): String
  }
  class MediadorCrudEstudiantes
  class ControlEstudiante <<Receiver>> {
    +cargarEstudiantesEjemplo(): String
    +generarReporteReprobados(): String
    +generarReporteCalificaciones(): String
  }
}

VentanaCrudEstudiantes --> InvocadorComandos : asigna y ejecuta
VentanaCrudEstudiantes ..> ComandoCargarEjemplos : crea
VentanaCrudEstudiantes ..> ComandoReporteReprobados : crea
VentanaCrudEstudiantes ..> ComandoReporteCalificaciones : crea
InvocadorComandos --> Comando : ejecuta
ComandoCargarEjemplos ..|> Comando
ComandoReporteReprobados ..|> Comando
ComandoReporteCalificaciones ..|> Comando
ComandoCargarEjemplos --> MediadorCrud
ComandoReporteReprobados --> MediadorCrud
ComandoReporteCalificaciones --> MediadorCrud
MediadorCrudEstudiantes ..|> MediadorCrud
MediadorCrudEstudiantes --> ControlEstudiante : delega
@enduml

```

### 05_Observer_Integrado

```plantuml
@startuml
title Observer integrado en el CRUD de estudiantes
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName Arial

package "Logica" {
  interface ObservadorEstudiantes {
    +estudiantesActualizados(): void
  }
  class ControlEstudiante {
    -observadores: List<ObservadorEstudiantes>
    +suscribir(observador: ObservadorEstudiantes): void
    +desuscribir(observador: ObservadorEstudiantes): void
    -notificar(): void
    +agregar(e: Estudiante): void
    +actualizar(e: Estudiante): void
    +eliminar(id: String): void
    +listar(): List<Estudiante>
  }
}
package "Presentacion" {
  class VentanaCrudEstudiantes {
    +estudiantesActualizados(): void
  }
}
package "Modelo" {
  class Estudiante
}
VentanaCrudEstudiantes ..|> ObservadorEstudiantes
ControlEstudiante o--> "0..*" ObservadorEstudiantes : notifica
VentanaCrudEstudiantes --> ControlEstudiante : se suscribe y consulta
ControlEstudiante --> "0..*" Estudiante : administra
note bottom of ControlEstudiante
  Tras agregar, actualizar o eliminar,
  notifica a los observadores.
end note
note bottom of VentanaCrudEstudiantes
  Al recibir el aviso consulta
  los registros y actualiza la tabla.
end note
@enduml

```

### 06_Strategy_Integrado

```plantuml
@startuml
title Strategy integrado en el CRUD de estudiantes
left to right direction
skinparam packageStyle rectangle
skinparam shadowing false
skinparam classAttributeIconSize 0
skinparam defaultFontName Arial

package "Logica" {
  interface EstrategiaReporte {
    +incluir(estudiante: Estudiante): boolean
  }
  class ReporteAprobados {
    +incluir(estudiante: Estudiante): boolean
  }
  class ReporteNoAprobados {
    +incluir(estudiante: Estudiante): boolean
  }
  class ControlEstudiante {
    +reporte(estrategia: EstrategiaReporte): List<Estudiante>
  }
}
package "Presentacion" {
  class VentanaCrudEstudiantes {
    -mostrarReporte(titulo: String, estrategia: EstrategiaReporte): void
  }
}
package "Modelo" {
  class Estudiante {
    +getPromedio(): BigDecimal
    +getResultado(): String
  }
}
ReporteAprobados ..|> EstrategiaReporte
ReporteNoAprobados ..|> EstrategiaReporte
VentanaCrudEstudiantes ..> ReporteAprobados : selecciona
VentanaCrudEstudiantes ..> ReporteNoAprobados : selecciona
VentanaCrudEstudiantes --> ControlEstudiante : solicita reporte
ControlEstudiante ..> EstrategiaReporte : aplica incluir()
EstrategiaReporte ..> Estudiante
ReporteAprobados ..> Estudiante : consulta resultado
ReporteNoAprobados ..> Estudiante : consulta resultado
note bottom of ControlEstudiante
  Recibe la estrategia como parametro;
  no la conserva como atributo.
end note
@enduml

```
