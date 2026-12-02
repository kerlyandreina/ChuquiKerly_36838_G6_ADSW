package ec.edu.espe.analisis.crudestudiantes.logica.comando;
import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;

import java.util.Objects;

/** PATRÓN COMMAND: encapsula la solicitud de clasificar a todo el grupo. */
public final class ComandoReporteCalificaciones implements Comando {
    private final ControlEstudiante control;

    public ComandoReporteCalificaciones(ControlEstudiante control) {
        this.control = Objects.requireNonNull(control);
    }

    @Override
    public String ejecutar() {
        return control.generarReporteCalificaciones();
    }
}
