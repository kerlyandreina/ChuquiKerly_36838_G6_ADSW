package ec.edu.espe.analisis.crudestudiantes.modelo;

import java.math.BigDecimal;

/** Estado concreto del PATRÓN STATE que rechaza modificaciones del estudiante. */
public class EstadoInactivo implements EstadoEstudiante {
    @Override
    public String actualizar(Estudiante estudiante, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        return "Error: No se puede actualizar al estudiante porque está inactivo.";
    }

    @Override
    public String nombre() {
        return "Inactivo";
    }
}
