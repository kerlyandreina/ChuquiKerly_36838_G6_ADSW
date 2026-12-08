package ec.edu.espe.analisis.crudestudiantes.presentacion;

import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;
import ec.edu.espe.analisis.crudestudiantes.logica.ModeradorCrud;
import ec.edu.espe.analisis.crudestudiantes.logica.ModeradorCrudEstudiantes;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    private Main() {
    }

    public static void main(String[] argumentos) {
        // Cada ejecución crea un control nuevo con la colección en memoria vacía.
        // PATRÓN MODERATOR: la vista envía sus solicitudes al CRUD por este contrato.
        ModeradorCrud moderador = new ModeradorCrudEstudiantes(new ControlEstudiante());

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception error) {
                // Si el sistema no ofrece un tema nativo, Swing usa el tema predeterminado.
            }
            new VentanaCrudEstudiantes(moderador).setVisible(true);
        });
    }
}
