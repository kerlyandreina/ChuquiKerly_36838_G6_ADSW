import java.math.BigDecimal;
import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;
import ec.edu.espe.analisis.crudestudiantes.logica.comando.*;

public class PruebaCommandState {
    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
    public static void main(String[] args) {
        ControlEstudiante control = new ControlEstudiante();
        BigDecimal catorce = new BigDecimal("14");
        verificar(!control.agregarEstudiante("L123", "Pérez", "Ana", "ana@example.com", catorce, catorce, catorce).startsWith("Error"), "registro");
        verificar(control.listarEstudiantes().size() == 1, "lista");
        verificar(control.agregarEstudiante("l123", "Pérez", "Ana", "ana@example.com", catorce, catorce, catorce).startsWith("Error"), "ID duplicado");
        control.cambiarEstado("L123", 2);
        verificar(control.actualizarEstudiante("L123", "Pérez", "Eva", "ana@example.com", catorce, catorce, catorce).startsWith("Error"), "inactivo");
        control.cambiarEstado("L123", 1);
        verificar(!control.actualizarEstudiante("L123", "Pérez", "Eva", "ana@example.com", catorce, catorce, catorce).startsWith("Error"), "activo");
        InvocadorComandos invocador = new InvocadorComandos();
        invocador.establecerComando(new ComandoReporteCalificaciones(control));
        String reporte = invocador.ejecutarComando();
        verificar(reporte.contains("L123") && reporte.contains("14.00") && reporte.contains("APROBADOS"), "reporte");
        invocador.establecerComando(new ComandoCargarEjemplos(control));
        invocador.ejecutarComando();
        invocador.establecerComando(new ComandoReporteReprobados(control));
        verificar(invocador.ejecutarComando().contains("13.00"), "reporte no aprobados");
        control.eliminarEstudiante("L123");
        verificar(control.listarEstudiantes().size() == 4, "eliminación");
        System.out.println("Pruebas Command y State correctas");
    }
}
