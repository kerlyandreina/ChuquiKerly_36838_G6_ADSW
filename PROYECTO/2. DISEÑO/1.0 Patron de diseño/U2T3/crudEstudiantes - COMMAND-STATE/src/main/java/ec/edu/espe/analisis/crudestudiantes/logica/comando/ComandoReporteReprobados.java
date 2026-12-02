package ec.edu.espe.analisis.crudestudiantes.logica.comando;
import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;

import java.util.Objects;

/** PATRÓN COMMAND: encapsula la solicitud de obtener únicamente los reprobados. */
public final class ComandoReporteReprobados implements Comando {
    private final ControlEstudiante control;

    public ComandoReporteReprobados(ControlEstudiante control) {
        this.control = Objects.requireNonNull(control);
    }

    @Override
    public String ejecutar() {
        return control.generarReporteReprobados();
    }
}
