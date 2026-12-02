package ec.edu.espe.analisis.crudestudiantes.presentacion;
import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;
import javax.swing.SwingUtilities;
public class Main {
    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new VentanaCrudEstudiantes(new ControlEstudiante()).setVisible(true)); }
}
