package ec.edu.espe.analisis.crudestudiantes.modelo;

import java.math.BigDecimal;

/** Estado concreto del PATRÓN STATE que permite modificar nombre y edad. */
public class EstadoActivo implements EstadoEstudiante {
    @Override
    public String actualizar(Estudiante estudiante, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        estudiante.actualizarDatos(apellidos, nombres, email, notaP1, notaP2, notaP3);
        return "Actualizado exitosamente: ID " + estudiante.getId() + ".";
    }

    @Override
    public String nombre() {
        return "Activo";
    }
}
