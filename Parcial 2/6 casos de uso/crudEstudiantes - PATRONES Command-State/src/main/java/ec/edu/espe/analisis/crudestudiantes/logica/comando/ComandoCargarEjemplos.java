package ec.edu.espe.analisis.crudestudiantes.logica.comando;

import ec.edu.espe.analisis.crudestudiantes.logica.MediadorCrud;
import java.util.Objects;

/** PATRÓN COMMAND: transforma la acción del botón de carga en una solicitud ejecutable. */
public final class ComandoCargarEjemplos implements Comando {
    private final MediadorCrud mediador;

    public ComandoCargarEjemplos(MediadorCrud mediador) {
        this.mediador = Objects.requireNonNull(mediador);
    }

    @Override
    public String ejecutar() {
        return mediador.cargarEstudiantesEjemplo();
    }
}
