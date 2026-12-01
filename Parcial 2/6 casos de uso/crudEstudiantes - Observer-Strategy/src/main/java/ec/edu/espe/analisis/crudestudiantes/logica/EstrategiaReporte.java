package ec.edu.espe.analisis.crudestudiantes.logica;
import ec.edu.espe.analisis.crudestudiantes.modelo.Estudiante;
@FunctionalInterface
public interface EstrategiaReporte { boolean incluir(Estudiante estudiante); }
