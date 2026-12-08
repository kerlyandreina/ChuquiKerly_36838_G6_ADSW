# Informe: CRUD de estudiantes con Observer y Strategy

## Objetivo y cambios

Se adaptó la aplicación para registrar y administrar información académica. El ID es texto obligatorio y único (por ejemplo, `L00123456`). Se requieren apellidos, nombres, correo con formato `usuario@dominio` y tres notas decimales entre 0 y 20. El promedio se calcula automáticamente sumando las notas y dividiendo entre tres; se redondea a dos decimales. El resultado es **Aprobado** cuando ese promedio es al menos 14 y **No aprobado** en caso contrario. El usuario no edita el promedio ni el resultado.

La interfaz permite registrar, seleccionar, actualizar y eliminar estudiantes. El ID identifica al estudiante y no se cambia durante la actualización. Hay dos reportes, uno para aprobados y otro para no aprobados, con opción de guardar los resultados en CSV. Se cambiaron los botones a colores oscuros con texto blanco para mejorar su contraste. Los datos permanecen en memoria solo mientras el programa está abierto; el CSV es un reporte exportado, no una base de datos.

## Patrón Observer

Observer permite que varios observadores reciban una notificación cuando cambia un objeto observado. Aquí, `ControlEstudiante` mantiene la lista de observadores mediante `suscribir` y `desuscribir`, y les notifica al agregar, actualizar o eliminar. `ObservadorEstudiantes` define el contrato y `VentanaCrudEstudiantes` lo implementa: al recibir el aviso actualiza la tabla. Así, el control no necesita conocer los detalles de la ventana.

Archivos: `logica/ObservadorEstudiantes.java`, `logica/ControlEstudiante.java` y `presentacion/VentanaCrudEstudiantes.java`, dentro de `src/main/java/ec/edu/espe/analisis/crudestudiantes/`.

## Patrón Strategy

Strategy permite intercambiar un comportamiento mediante un contrato común. Aquí, `EstrategiaReporte` define qué estudiante se incluye en un reporte. `ReporteAprobados` y `ReporteNoAprobados` son estrategias concretas. La ventana selecciona una de ellas según el botón y `ControlEstudiante.reporte` aplica la estrategia a los registros. Si se necesita otro tipo de reporte, se puede añadir otra estrategia sin cambiar el filtrado general.

Archivos: `logica/EstrategiaReporte.java`, `logica/ReporteAprobados.java`, `logica/ReporteNoAprobados.java`, `logica/ControlEstudiante.java` y `presentacion/VentanaCrudEstudiantes.java`.

## Verificación

La prueba `src/test/java/PruebaEstudiantes.java` cubre ID duplicado, campos obligatorios, correo inválido, límites de notas, promedio, clasificación, reportes y notificaciones tras cambios. Para ejecutarla sin Maven, compila los fuentes y la prueba en una carpeta de salida y ejecuta `PruebaEstudiantes`.
