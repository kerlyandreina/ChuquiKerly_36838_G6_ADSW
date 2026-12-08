package ec.edu.espe.analisis.crudestudiantes.logica;

import ec.edu.espe.analisis.crudestudiantes.modelo.EstadoActivo;
import ec.edu.espe.analisis.crudestudiantes.modelo.EstadoInactivo;
import ec.edu.espe.analisis.crudestudiantes.modelo.Estudiante;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Casos de uso y validaciones académicas; conserva los estudiantes durante la ejecución. */
public class ControlEstudiante {
    private static final Pattern ID_ALFANUMERICO = Pattern.compile("[A-Za-z0-9]+");
    private static final Pattern EMAIL_VALIDO = Pattern.compile(
            "^[A-Za-z0-9]+(?:[._%+-][A-Za-z0-9]+)*@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z]{2,}$");
    private static final BigDecimal NOTA_MINIMA = BigDecimal.ZERO;
    private static final BigDecimal NOTA_MAXIMA = new BigDecimal("20");

    // La clave normalizada hace que E1001 y e1001 representen el mismo ID único.
    private final Map<String, Estudiante> estudiantes = new LinkedHashMap<>();

    public String agregarEstudiante(String id, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        if (!validarDatos(id, apellidos, nombres, email, notaP1, notaP2, notaP3)) {
            return mensajeDatosInvalidos();
        }
        String idNormalizado = normalizarId(id);
        if (estudiantes.containsKey(idNormalizado)) {
            return "Error: ya existe un estudiante con el ID " + idNormalizado + ".";
        }

        estudiantes.put(idNormalizado, new Estudiante(idNormalizado, apellidos.trim(), nombres.trim(),
                email.trim(), notaP1, notaP2, notaP3));
        return "Agregado exitosamente: " + nombres.trim() + " " + apellidos.trim();
    }

    public String actualizarEstudiante(String id, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        if (!validarId(id)) {
            return mensajeIdInvalido();
        }
        String idNormalizado = normalizarId(id);
        Estudiante estudiante = estudiantes.get(idNormalizado);
        if (estudiante == null) {
            return "Error: no existe un estudiante con el ID " + idNormalizado + ".";
        }
        if (!validarDatos(id, apellidos, nombres, email, notaP1, notaP2, notaP3)) {
            return mensajeDatosInvalidos();
        }

        // STATE decide si el registro activo acepta o el inactivo rechaza la edición.
        return estudiante.actualizar(apellidos.trim(), nombres.trim(), email.trim(), notaP1, notaP2, notaP3);
    }

    /** Los datos de muestra prueban el límite exacto: un promedio de 14.00 aprueba. */
    public String cargarEstudiantesEjemplo() {
        String[][] ejemplos = {
            {"E1001", "Torres", "Ana", "ana.torres@example.com", "12", "13", "14"},
            {"E1002", "Mena", "David", "david.mena@example.com", "14", "14", "14"},
            {"E1003", "Ruiz", "Camila", "camila.ruiz@example.com", "17", "16", "18"},
            {"E1004", "León", "Mateo", "mateo.leon@example.com", "10", "11", "13"}
        };
        for (String[] ejemplo : ejemplos) {
            String id = ejemplo[0];
            int sufijo = 1;
            while (estudiantes.containsKey(normalizarId(id))) {
                id = ejemplo[0] + "A" + sufijo++;
            }
            agregarEstudiante(id, ejemplo[1], ejemplo[2], ejemplo[3],
                    new BigDecimal(ejemplo[4]), new BigDecimal(ejemplo[5]), new BigDecimal(ejemplo[6]));
        }
        return "Se cargaron cuatro estudiantes: dos aprobados y dos no aprobados.";
    }

    /** Receiver del comando de reporte: incluye solo promedios menores de 14. */
    public String generarReporteReprobados() {
        StringBuilder reporte = new StringBuilder("REPORTE DE ESTUDIANTES NO APROBADOS\n")
                .append("Regla: promedio >= 14.00 aprueba; promedio < 14.00 no aprueba.\n\n");
        List<Estudiante> noAprobados = filtrarPorResultado(false);
        if (noAprobados.isEmpty()) {
            reporte.append("No hay estudiantes no aprobados.");
        } else {
            agregarEstudiantesAlReporte(reporte, noAprobados);
        }
        return reporte.toString();
    }

    /** Receiver del comando general: presenta ambas categorías calculadas desde el promedio. */
    public String generarReporteCalificaciones() {
        StringBuilder reporte = new StringBuilder("REPORTE GENERAL DE CALIFICACIONES\n")
                .append("Regla: promedio >= 14.00 aprueba; promedio < 14.00 no aprueba.\n\n");
        agregarSeccionReporte(reporte, "APROBADOS", true);
        reporte.append('\n');
        agregarSeccionReporte(reporte, "NO APROBADOS", false);
        return reporte.toString();
    }

    private void agregarSeccionReporte(StringBuilder reporte, String titulo, boolean aprobados) {
        List<Estudiante> clasificados = filtrarPorResultado(aprobados);
        reporte.append(titulo).append(": ").append(clasificados.size()).append('\n');
        if (clasificados.isEmpty()) {
            reporte.append("  Sin registros.\n");
        } else {
            agregarEstudiantesAlReporte(reporte, clasificados);
        }
    }

    private List<Estudiante> filtrarPorResultado(boolean aprobados) {
        List<Estudiante> resultado = new ArrayList<>();
        for (Estudiante estudiante : estudiantes.values()) {
            // Se usa el promedio ya redondeado para coincidir con el que ve la persona.
            boolean aprobado = estudiante.getPromedio().compareTo(Estudiante.PROMEDIO_APROBATORIO) >= 0;
            if (aprobado == aprobados) {
                resultado.add(estudiante);
            }
        }
        return resultado;
    }

    private void agregarEstudiantesAlReporte(StringBuilder reporte, List<Estudiante> registros) {
        for (Estudiante estudiante : registros) {
            reporte.append("ID ").append(estudiante.getId()).append(" | ")
                    .append(estudiante.getApellidos()).append(", ").append(estudiante.getNombres()).append('\n')
                    .append("  Email: ").append(estudiante.getEmail())
                    .append(" | P1: ").append(formatear(estudiante.getNotaP1()))
                    .append(" | P2: ").append(formatear(estudiante.getNotaP2()))
                    .append(" | P3: ").append(formatear(estudiante.getNotaP3())).append('\n')
                    .append("  Promedio: ").append(formatear(estudiante.getPromedio()))
                    .append(" | Resultado: ").append(estudiante.getResultado()).append("\n\n");
        }
    }

    public String cambiarEstado(String id, int opcion) {
        if (!validarId(id)) {
            return mensajeIdInvalido();
        }
        Estudiante estudiante = estudiantes.get(normalizarId(id));
        if (estudiante == null) {
            return "Error: no existe un estudiante con el ID " + normalizarId(id) + ".";
        }
        if (opcion == 1) {
            estudiante.cambiarEstado(new EstadoActivo());
        } else if (opcion == 2) {
            estudiante.cambiarEstado(new EstadoInactivo());
        } else {
            return "Error: estado no válido.";
        }
        return "Estado actualizado: " + estudiante.nombreEstado() + ".";
    }

    public String eliminarEstudiante(String id) {
        if (!validarId(id)) {
            return mensajeIdInvalido();
        }
        Estudiante estudiante = estudiantes.remove(normalizarId(id));
        if (estudiante == null) {
            return "Error: no existe un estudiante con el ID " + normalizarId(id) + ".";
        }
        return "Eliminado exitosamente: " + estudiante.getNombreCompleto()
                + " (ID " + estudiante.getId() + ").";
    }

    /** Devuelve una instantánea para que la presentación refresque la tabla. */
    public List<Estudiante> listarEstudiantes() {
        return List.copyOf(estudiantes.values());
    }

    private boolean validarDatos(String id, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        return validarId(id)
                && apellidos != null && !apellidos.isBlank()
                && nombres != null && !nombres.isBlank()
                && email != null && EMAIL_VALIDO.matcher(email.trim()).matches()
                && notaValida(notaP1) && notaValida(notaP2) && notaValida(notaP3);
    }

    private boolean validarId(String id) {
        return id != null && ID_ALFANUMERICO.matcher(id.trim()).matches();
    }

    private boolean notaValida(BigDecimal nota) {
        return nota != null && nota.compareTo(NOTA_MINIMA) >= 0 && nota.compareTo(NOTA_MAXIMA) <= 0;
    }

    private String normalizarId(String id) {
        return id == null ? "" : id.trim().toUpperCase(Locale.ROOT);
    }

    private String mensajeDatosInvalidos() {
        return "Error: ID alfanumérico obligatorio; apellidos, nombres y email son obligatorios; "
                + "email válido y notas obligatorias de 0 a 20.";
    }

    private String mensajeIdInvalido() {
        return "Error: el ID es obligatorio y solo admite letras y números.";
    }

    private String formatear(BigDecimal numero) {
        return numero.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }
}
