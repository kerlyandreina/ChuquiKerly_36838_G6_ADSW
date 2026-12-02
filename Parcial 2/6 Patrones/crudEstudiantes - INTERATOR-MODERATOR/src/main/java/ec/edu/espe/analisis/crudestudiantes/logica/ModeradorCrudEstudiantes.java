package ec.edu.espe.analisis.crudestudiantes.logica;

import java.util.Objects;

/** Moderator concreto: delega las solicitudes de la vista al controlador. */
public final class ModeradorCrudEstudiantes implements ModeradorCrud {
    private final ControlEstudiante control;

    public ModeradorCrudEstudiantes(ControlEstudiante control) {
        this.control = Objects.requireNonNull(control, "El control no puede ser nulo.");
    }

    @Override
    public String agregarEstudiante(String id, String apellidos, String nombres, String email,
                                    double notaP1, double notaP2, double notaP3) {
        return control.agregarEstudiante(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    @Override
    public String actualizarEstudiante(String id, String apellidos, String nombres, String email,
                                       double notaP1, double notaP2, double notaP3) {
        return control.actualizarEstudiante(id, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    @Override
    public String eliminarEstudiante(String id) {
        return control.eliminarEstudiante(id);
    }

    @Override
    public Iterador crearIterador() {
        return control.crearIterador();
    }

    @Override
    public String generarSiguienteId() {
        return control.generarSiguienteId();
    }
}
