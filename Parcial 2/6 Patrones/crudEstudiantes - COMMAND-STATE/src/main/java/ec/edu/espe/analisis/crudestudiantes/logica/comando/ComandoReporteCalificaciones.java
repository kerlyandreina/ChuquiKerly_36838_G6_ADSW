package ec.edu.espe.analisis.crudestudiantes.logica.comando;

import ec.edu.espe.analisis.crudestudiantes.logica.MediadorCrud;
import java.util.Objects;

/** PATRÓN COMMAND: encapsula la solicitud de clasificar a todo el grupo. */
public final class ComandoReporteCalificaciones implements Comando {
    private final MediadorCrud mediador;

    public ComandoReporteCalificaciones(MediadorCrud mediador) {
        this.mediador = Objects.requireNonNull(mediador);
    }

    @Override
    public String ejecutar() {
        return mediador.generarReporteCalificaciones();
    }
}
