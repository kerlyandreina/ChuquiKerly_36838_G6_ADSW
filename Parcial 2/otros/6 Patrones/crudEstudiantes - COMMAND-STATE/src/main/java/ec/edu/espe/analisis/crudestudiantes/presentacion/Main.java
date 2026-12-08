package ec.edu.espe.analisis.crudestudiantes.presentacion;

import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    private Main() {
    }

    public static void main(String[] argumentos) {
        // Cada ejecución crea un control nuevo con la colección en memoria vacía.
        // La ventana usa el controlador directamente.
        ControlEstudiante control = new ControlEstudiante();

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception error) {
                // Si el sistema no ofrece un tema nativo, Swing usa el tema predeterminado.
            }
            new VentanaCrudEstudiantes(control).setVisible(true);
        });
    }
}
