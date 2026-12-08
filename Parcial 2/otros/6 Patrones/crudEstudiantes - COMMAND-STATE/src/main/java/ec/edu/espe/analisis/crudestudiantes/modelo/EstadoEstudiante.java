package ec.edu.espe.analisis.crudestudiantes.modelo;

import java.math.BigDecimal;

/**
 * PATRÓN STATE: contrato de los comportamientos de actualización que varían
 * según el estado del estudiante.
 */
public interface EstadoEstudiante {
    String actualizar(Estudiante estudiante, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3);

    String nombre();
}
