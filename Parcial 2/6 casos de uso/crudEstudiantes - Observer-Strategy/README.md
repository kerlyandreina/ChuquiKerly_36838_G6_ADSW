# crudEstudiantes - Observer-Strategy

Aplicación de escritorio Java Swing para administrar estudiantes y generar reportes de aprobados y no aprobados. Los registros se conservan **en memoria durante la ejecución** y se pierden al cerrar la aplicación; los reportes pueden guardarse como CSV.

## Ejecutar

Requiere JDK 21 o superior y Maven:

```sh
mvn compile exec:java
```

El programa abre con la lista vacía. Ingresa ID, apellidos, nombres, correo y tres notas entre 0 y 20; pulsa **Registrar**. Selecciona una fila para actualizar o eliminar. El ID identifica el registro y permanece igual al actualizar. Los botones de reportes muestran la lista correspondiente y permiten guardarla como CSV.

También se puede compilar sin Maven desde esta carpeta:

```powershell
New-Item -ItemType Directory -Force target/classes | Out-Null
javac -encoding UTF-8 -d target/classes (Get-ChildItem -Recurse src/main/java -Filter *.java).FullName
java -cp target/classes ec.edu.espe.analisis.crudestudiantes.presentacion.Main
```

Consulta [INFORME.md](INFORME.md) para las reglas y los patrones aplicados.
