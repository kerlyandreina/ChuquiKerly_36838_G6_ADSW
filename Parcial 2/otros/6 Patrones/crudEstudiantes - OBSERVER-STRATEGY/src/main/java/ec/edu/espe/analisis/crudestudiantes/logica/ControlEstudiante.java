package ec.edu.espe.analisis.crudestudiantes.logica;
import ec.edu.espe.analisis.crudestudiantes.modelo.Estudiante;
import java.util.*;
public final class ControlEstudiante {
    private final Map<String, Estudiante> estudiantes = new LinkedHashMap<>();
    private final List<ObservadorEstudiantes> observadores = new ArrayList<>();
    public void suscribir(ObservadorEstudiantes observador) { observadores.add(Objects.requireNonNull(observador)); }
    public void desuscribir(ObservadorEstudiantes observador) { observadores.remove(observador); }
    private void notificar() { for (ObservadorEstudiantes o : List.copyOf(observadores)) o.estudiantesActualizados(); }
    public void agregar(Estudiante e) {
        if (estudiantes.containsKey(e.getId())) throw new IllegalArgumentException("Ya existe un estudiante con ese ID.");
        estudiantes.put(e.getId(), e); notificar();
    }
    public void actualizar(Estudiante e) {
        if (!estudiantes.containsKey(e.getId())) throw new IllegalArgumentException("No existe un estudiante con ese ID.");
        estudiantes.put(e.getId(), e); notificar();
    }
    public void eliminar(String id) {
        if (id == null || estudiantes.remove(id.trim()) == null) throw new IllegalArgumentException("No existe un estudiante con ese ID.");
        notificar();
    }
    public List<Estudiante> listar() { return List.copyOf(estudiantes.values()); }
    public List<Estudiante> reporte(EstrategiaReporte estrategia) { return estudiantes.values().stream().filter(estrategia::incluir).toList(); }
}
