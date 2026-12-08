import ec.edu.espe.analisis.crudestudiantes.logica.*;
import ec.edu.espe.analisis.crudestudiantes.modelo.*;
import java.math.BigDecimal;

public class PruebaEstudiantes {
    static void comprobar(boolean condicion) { if (!condicion) throw new AssertionError(); }
    static void falla(Runnable accion) { try { accion.run(); throw new AssertionError("Se esperaba error"); } catch (IllegalArgumentException esperado) {} }
    static Estudiante alumno(String id, String n1, String n2, String n3) {
        return new Estudiante(id, "Pérez", "Ana", "ana@espe.edu.ec", new BigDecimal(n1), new BigDecimal(n2), new BigDecimal(n3));
    }
    public static void main(String[] args) {
        ControlEstudiante c = new ControlEstudiante(); int[] avisos = {0};
        c.suscribir(() -> avisos[0]++);
        c.agregar(alumno("L00123456", "14", "14", "14"));
        comprobar(avisos[0] == 1 && c.listar().get(0).getPromedio().toPlainString().equals("14.00"));
        falla(() -> c.agregar(alumno("L00123456", "1", "2", "3")));
        falla(() -> alumno("", "1", "2", "3"));
        falla(() -> new Estudiante("x", "", "Ana", "mal", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        falla(() -> new Estudiante("x", "A", "B", "mal", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO));
        falla(() -> alumno("x", "-1", "0", "20"));
        falla(() -> alumno("x", "0", "20.01", "20"));
        c.agregar(alumno("L2", "13.98", "14", "14"));
        comprobar(c.reporte(new ReporteAprobados()).size() == 1);
        comprobar(c.reporte(new ReporteNoAprobados()).size() == 1);
        c.actualizar(alumno("L2", "20", "20", "20"));
        comprobar(c.reporte(new ReporteAprobados()).size() == 2 && avisos[0] == 3);
        c.eliminar("L2"); comprobar(avisos[0] == 4 && c.listar().size() == 1);
        System.out.println("Pruebas correctas");
    }
}
