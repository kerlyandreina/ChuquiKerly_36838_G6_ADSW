package ec.edu.espe.analisis.crudestudiantes.logica;

import java.util.LinkedHashMap;
import java.util.Map;

import ec.edu.espe.analisis.crudestudiantes.modelo.Estudiante;

/** Contiene los casos de uso y conserva los registros de notas en memoria. */
public class ControlEstudiante {
    private final Map<String, Estudiante> estudiantes = new LinkedHashMap<>();

    public String agregarEstudiante(String id, String apellidos, String nombres, String email,
                                    double notaP1, double notaP2, double notaP3) {
        String validacion = validarDatos(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
        if (validacion != null) return validacion;

        String idNormalizado = id.trim();
        if (estudiantes.containsKey(idNormalizado)) {
            return "Error: Ya existe un estudiante con el ID " + idNormalizado + ".";
        }

        Estudiante estudiante = new Estudiante(idNormalizado, apellidos.trim(), nombres.trim(), email.trim(),
                notaP1, notaP2, notaP3);
        estudiantes.put(idNormalizado, estudiante);
        return "Agregado exitosamente: " + estudiante.getApellidos() + " " + estudiante.getNombres() + ".";
    }

    public String actualizarEstudiante(String id, String apellidos, String nombres, String email,
                                       double notaP1, double notaP2, double notaP3) {
        String idNormalizado = id == null ? "" : id.trim();
        Estudiante estudiante = estudiantes.get(idNormalizado);
        if (estudiante == null) {
            return "Error: No existe un estudiante con el ID " + idNormalizado + ".";
        }
        String validacion = validarDatos(idNormalizado, apellidos, nombres, email, notaP1, notaP2, notaP3);
        if (validacion != null) return validacion;

        estudiante.actualizar(apellidos.trim(), nombres.trim(), email.trim(), notaP1, notaP2, notaP3);
        return "Actualizado exitosamente: " + estudiante.getApellidos() + " " + estudiante.getNombres() + ".";
    }

    public String eliminarEstudiante(String id) {
        String idNormalizado = id == null ? "" : id.trim();
        Estudiante estudiante = estudiantes.remove(idNormalizado);
        if (estudiante == null) {
            return "Error: No existe un estudiante con el ID " + idNormalizado + ".";
        }
        return "Eliminado exitosamente: " + estudiante.getApellidos() + " "
                + estudiante.getNombres() + " (ID " + idNormalizado + ").";
    }

    /** PATRÓN ITERATOR: crea un recorrido independiente de la colección interna. */
    public Iterador crearIterador() {
        return new IteradorEstudiante(estudiantes.values());
    }

    private String validarDatos(String id, String apellidos, String nombres, String email,
                                double notaP1, double notaP2, double notaP3) {
        if (id == null || id.isBlank()) return "Error: El ID es obligatorio.";
        if (!id.trim().matches("^L\\d{8}$")) {
            return "Error: El ID debe tener el formato L seguido de 8 dígitos, por ejemplo L00384606.";
        }
        if (apellidos == null || apellidos.isBlank()) return "Error: Los apellidos son obligatorios.";
        if (nombres == null || nombres.isBlank()) return "Error: Los nombres son obligatorios.";
        if (email == null || email.isBlank()) return "Error: El email es obligatorio.";
        if (!email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            return "Error: El email debe tener un formato válido, por ejemplo usuario@dominio.com.";
        }
        if (!notaValida(notaP1)) return "Error: La nota P1 debe estar entre 0 y 20.";
        if (!notaValida(notaP2)) return "Error: La nota P2 debe estar entre 0 y 20.";
        if (!notaValida(notaP3)) return "Error: La nota P3 debe estar entre 0 y 20.";
        return null;
    }

    private boolean notaValida(double nota) {
        return Double.isFinite(nota) && nota >= 0 && nota <= 20;
    }

    public String generarSiguienteId() {
        int siguiente = 384606;
        for (Estudiante estudiante : estudiantes.values()) {
            String id = estudiante.getId();
            if (id.matches("^L\\d{8}$")) {
                int numero = Integer.parseInt(id.substring(1));
                if (numero >= siguiente) siguiente = numero + 1;
            }
        }
        return String.format("L%08d", siguiente);
    }
}
