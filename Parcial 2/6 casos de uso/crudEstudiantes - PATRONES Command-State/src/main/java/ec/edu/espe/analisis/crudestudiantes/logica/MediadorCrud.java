package ec.edu.espe.analisis.crudestudiantes.logica;

import java.math.BigDecimal;

/**
 * PATRÓN MEDIATOR: contrato por el que la presentación solicita operaciones
 * del CRUD sin invocar directamente el controlador.
 */
public interface MediadorCrud {
    String agregarEstudiante(String id, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3);

    String actualizarEstudiante(String id, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3);

    String cargarEstudiantesEjemplo();

    String generarReporteReprobados();

    String generarReporteCalificaciones();

    String eliminarEstudiante(String id);

    String cambiarEstado(String id, int opcion);

    Iterador crearIterador();
}
