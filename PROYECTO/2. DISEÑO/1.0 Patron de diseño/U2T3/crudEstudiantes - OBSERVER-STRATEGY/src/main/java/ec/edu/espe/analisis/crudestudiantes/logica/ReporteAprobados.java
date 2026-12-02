package ec.edu.espe.analisis.crudestudiantes.logica;
import ec.edu.espe.analisis.crudestudiantes.modelo.Estudiante;
public final class ReporteAprobados implements EstrategiaReporte {
    public boolean incluir(Estudiante estudiante) { return estudiante.getResultado().equals("Aprobado"); }
}
