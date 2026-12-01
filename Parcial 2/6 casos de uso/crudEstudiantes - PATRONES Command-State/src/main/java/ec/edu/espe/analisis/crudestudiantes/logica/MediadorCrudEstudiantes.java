package ec.edu.espe.analisis.crudestudiantes.logica;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * PATRÓN MEDIATOR (Concrete Mediator): centraliza las solicitudes de la vista
 * y las delega al controlador, donde se ejecutan las reglas del CRUD.
 */
public final class MediadorCrudEstudiantes implements MediadorCrud {
    private final ControlEstudiante control;

    public MediadorCrudEstudiantes(ControlEstudiante control) {
        this.control = Objects.requireNonNull(control, "El control no puede ser nulo.");
    }

    @Override
    public String agregarEstudiante(String id, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        return control.agregarEstudiante(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    @Override
    public String actualizarEstudiante(String id, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        return control.actualizarEstudiante(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    @Override
    public String cargarEstudiantesEjemplo() {
        return control.cargarEstudiantesEjemplo();
    }

    @Override
    public String generarReporteReprobados() {
        return control.generarReporteReprobados();
    }

    @Override
    public String generarReporteCalificaciones() {
        return control.generarReporteCalificaciones();
    }

    @Override
    public String eliminarEstudiante(String id) {
        return control.eliminarEstudiante(id);
    }

    @Override
    public String cambiarEstado(String id, int opcion) {
        return control.cambiarEstado(id, opcion);
    }

    @Override
    public Iterador crearIterador() {
        return control.crearIterador();
    }
}
