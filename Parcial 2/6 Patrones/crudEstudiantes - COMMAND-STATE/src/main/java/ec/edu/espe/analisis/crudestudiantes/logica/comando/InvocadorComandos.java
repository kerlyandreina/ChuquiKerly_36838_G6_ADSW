package ec.edu.espe.analisis.crudestudiantes.logica.comando;
import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;

/** PATRÓN COMMAND: el invocador conserva la solicitud y la ejecuta cuando la vista lo pide. */
public final class InvocadorComandos {
    private Comando comando;

    public void establecerComando(Comando comando) {
        this.comando = comando;
    }

    public String ejecutarComando() {
        if (comando == null) {
            return "Error: primero se debe asignar un comando.";
        }
        return comando.ejecutar();
    }
}
