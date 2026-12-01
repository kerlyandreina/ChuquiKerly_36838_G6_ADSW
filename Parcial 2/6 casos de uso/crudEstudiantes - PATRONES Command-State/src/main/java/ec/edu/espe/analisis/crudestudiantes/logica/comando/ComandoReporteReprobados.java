package ec.edu.espe.analisis.crudestudiantes.logica.comando;

import ec.edu.espe.analisis.crudestudiantes.logica.MediadorCrud;
import java.util.Objects;

/** PATRÓN COMMAND: encapsula la solicitud de obtener únicamente los reprobados. */
public final class ComandoReporteReprobados implements Comando {
    private final MediadorCrud mediador;

    public ComandoReporteReprobados(MediadorCrud mediador) {
        this.mediador = Objects.requireNonNull(mediador);
    }

    @Override
    public String ejecutar() {
        return mediador.generarReporteReprobados();
    }
}
