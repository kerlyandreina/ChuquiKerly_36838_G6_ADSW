package ec.edu.espe.analisis.crudestudiantes.logica.comando;
import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;

import java.util.Objects;

/** PATRÓN COMMAND: transforma la acción del botón de carga en una solicitud ejecutable. */
public final class ComandoCargarEjemplos implements Comando {
    private final ControlEstudiante control;

    public ComandoCargarEjemplos(ControlEstudiante control) {
        this.control = Objects.requireNonNull(control);
    }

    @Override
    public String ejecutar() {
        return control.cargarEstudiantesEjemplo();
    }
}
