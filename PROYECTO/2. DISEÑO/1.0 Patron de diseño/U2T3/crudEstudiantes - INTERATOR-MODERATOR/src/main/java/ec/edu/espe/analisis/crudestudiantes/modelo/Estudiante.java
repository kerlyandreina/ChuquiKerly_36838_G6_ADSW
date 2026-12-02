package ec.edu.espe.analisis.crudestudiantes.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Entidad que representa los datos académicos de un estudiante. */
public class Estudiante {
    private final String id;
    private String apellidos;
    private String nombres;
    private String email;
    private double notaP1;
    private double notaP2;
    private double notaP3;
    private BigDecimal promedio;
    private String resultado;

    public Estudiante(String id, String apellidos, String nombres, String email,
                      double notaP1, double notaP2, double notaP3) {
        this.id = id;
        this.apellidos = apellidos;
        this.nombres = nombres;
        this.email = email;
        this.notaP1 = notaP1;
        this.notaP2 = notaP2;
        this.notaP3 = notaP3;
        recalcular();
    }

    public void actualizar(String apellidos, String nombres, String email,
                           double notaP1, double notaP2, double notaP3) {
        this.apellidos = apellidos;
        this.nombres = nombres;
        this.email = email;
        this.notaP1 = notaP1;
        this.notaP2 = notaP2;
        this.notaP3 = notaP3;
        recalcular();
    }

    private void recalcular() {
        promedio = BigDecimal.valueOf((notaP1 + notaP2 + notaP3) / 3.0)
                .setScale(2, RoundingMode.HALF_UP);
        resultado = promedio.compareTo(BigDecimal.valueOf(14)) >= 0
                ? "Aprobado" : "No aprobado";
    }

    public String getId() { return id; }
    public String getApellidos() { return apellidos; }
    public String getNombres() { return nombres; }
    public String getEmail() { return email; }
    public double getNotaP1() { return notaP1; }
    public double getNotaP2() { return notaP2; }
    public double getNotaP3() { return notaP3; }
    public BigDecimal getPromedio() { return promedio; }
    public String getResultado() { return resultado; }

    @Override
    public String toString() {
        return "Estudiante [ID=" + id + ", Apellidos=" + apellidos
                + ", Nombres=" + nombres + ", Email=" + email
                + ", Promedio=" + promedio + ", Resultado=" + resultado + "]";
    }
}
