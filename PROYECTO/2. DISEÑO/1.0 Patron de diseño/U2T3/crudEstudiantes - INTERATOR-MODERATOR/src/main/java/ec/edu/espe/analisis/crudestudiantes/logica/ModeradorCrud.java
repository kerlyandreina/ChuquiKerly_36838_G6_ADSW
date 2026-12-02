package ec.edu.espe.analisis.crudestudiantes.logica;

/**
 * PATRÓN MODERATOR: contrato por el que la presentación solicita operaciones
 * del CRUD sin invocar directamente el controlador.
 */
public interface ModeradorCrud {
    String agregarEstudiante(String id, String apellidos, String nombres, String email,
                             double notaP1, double notaP2, double notaP3);

    String actualizarEstudiante(String id, String apellidos, String nombres, String email,
                                double notaP1, double notaP2, double notaP3);

    String eliminarEstudiante(String id);

    Iterador crearIterador();

    String generarSiguienteId();
}
