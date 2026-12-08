package ec.edu.espe.analisis.crudestudiantes.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Estudiante {
    private final String id, apellidos, nombres, email;
    private final BigDecimal notaP1, notaP2, notaP3, promedio;
    public Estudiante(String id, String apellidos, String nombres, String email, BigDecimal p1, BigDecimal p2, BigDecimal p3) {
        this.id = requerido(id, "ID");
        this.apellidos = requerido(apellidos, "Apellidos");
        this.nombres = requerido(nombres, "Nombres");
        this.email = requerido(email, "Email");
        if (!this.email.matches("^[^\\s@]+@[^\\s@]+$")) throw new IllegalArgumentException("Ingrese un correo válido, por ejemplo usuario@dominio.");
        this.notaP1 = nota(p1); this.notaP2 = nota(p2); this.notaP3 = nota(p3);
        this.promedio = p1.add(p2).add(p3).divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
    }
    private static String requerido(String valor, String campo) {
        if (valor == null || valor.isBlank()) throw new IllegalArgumentException(campo + " es obligatorio.");
        return valor.trim();
    }
    private static BigDecimal nota(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0 || valor.compareTo(BigDecimal.valueOf(20)) > 0)
            throw new IllegalArgumentException("Cada nota debe estar entre 0 y 20.");
        return valor;
    }
    public String getId() { return id; }
    public String getApellidos() { return apellidos; }
    public String getNombres() { return nombres; }
    public String getEmail() { return email; }
    public BigDecimal getNotaP1() { return notaP1; }
    public BigDecimal getNotaP2() { return notaP2; }
    public BigDecimal getNotaP3() { return notaP3; }
    public BigDecimal getPromedio() { return promedio; }
    public String getResultado() { return promedio.compareTo(BigDecimal.valueOf(14)) >= 0 ? "Aprobado" : "No aprobado"; }
}

