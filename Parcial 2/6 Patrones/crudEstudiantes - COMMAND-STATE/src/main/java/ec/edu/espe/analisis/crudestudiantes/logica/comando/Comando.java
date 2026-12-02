package ec.edu.espe.analisis.crudestudiantes.logica.comando;
import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;

/** PATRÓN COMMAND: contrato común para ejecutar una solicitud desde la interfaz. */
public interface Comando {
    String ejecutar();
}
