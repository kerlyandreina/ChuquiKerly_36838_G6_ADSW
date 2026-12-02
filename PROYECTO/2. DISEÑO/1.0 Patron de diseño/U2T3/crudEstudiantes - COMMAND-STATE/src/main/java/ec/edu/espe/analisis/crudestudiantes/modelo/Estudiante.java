package ec.edu.espe.analisis.crudestudiantes.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Contexto de STATE y fuente única del promedio redondeado y del resultado académico. */
public class Estudiante {
    public static final BigDecimal PROMEDIO_APROBATORIO = new BigDecimal("14.00");

    private final String id;
    private String apellidos;
    private String nombres;
    private String email;
    private BigDecimal notaP1;
    private BigDecimal notaP2;
    private BigDecimal notaP3;
    private BigDecimal promedio;
    private EstadoEstudiante estado;

    public Estudiante(String id, String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        this.id = Objects.requireNonNull(id);
        this.apellidos = Objects.requireNonNull(apellidos);
        this.nombres = Objects.requireNonNull(nombres);
        this.email = Objects.requireNonNull(email);
        this.estado = new EstadoActivo();
        actualizarNotas(notaP1, notaP2, notaP3);
    }

    /** STATE decide si se actualizan todos los datos editables según el estado actual. */
    public String actualizar(String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        return estado.actualizar(this, apellidos, nombres, email, notaP1, notaP2, notaP3);
    }

    /** Cambiar la estrategia concreta cambia el comportamiento de la próxima actualización. */
    public void cambiarEstado(EstadoEstudiante estado) {
        this.estado = Objects.requireNonNull(estado, "El estado no puede ser nulo.");
    }

    public String nombreEstado() {
        return estado.nombre();
    }

    public String getId() {
        return id;
    }

    public String getApellidos() {
        return apellidos;
    }

    public String getNombres() {
        return nombres;
    }

    public String getNombreCompleto() {
        return nombres + " " + apellidos;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getNotaP1() {
        return notaP1;
    }

    public BigDecimal getNotaP2() {
        return notaP2;
    }

    public BigDecimal getNotaP3() {
        return notaP3;
    }

    /** El promedio siempre se calcula con dos decimales y redondeo HALF_UP. */
    public BigDecimal getPromedio() {
        return promedio;
    }

    /** El resultado se deriva del promedio calculado; no existe un setter para editarlo. */
    public String getResultado() {
        return resultadoPara(promedio);
    }

    /** Comparte el mismo cálculo entre la vista previa del formulario y el modelo guardado. */
    public static BigDecimal calcularPromedio(BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        return notaP1.add(notaP2).add(notaP3)
                .divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
    }

    public static String resultadoPara(BigDecimal promedio) {
        return promedio.compareTo(PROMEDIO_APROBATORIO) >= 0 ? "Aprobado" : "No aprobado";
    }

    /** Solo los estados del mismo paquete pueden cambiar los datos del contexto. */
    void actualizarDatos(String apellidos, String nombres, String email,
            BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        this.apellidos = apellidos;
        this.nombres = nombres;
        this.email = email;
        actualizarNotas(notaP1, notaP2, notaP3);
    }

    private void actualizarNotas(BigDecimal notaP1, BigDecimal notaP2, BigDecimal notaP3) {
        this.notaP1 = Objects.requireNonNull(notaP1);
        this.notaP2 = Objects.requireNonNull(notaP2);
        this.notaP3 = Objects.requireNonNull(notaP3);
        this.promedio = calcularPromedio(this.notaP1, this.notaP2, this.notaP3);
    }

    @Override
    public String toString() {
        return "Estudiante [ID=" + id + ", Apellidos=" + apellidos + ", Nombres=" + nombres
                + ", Email=" + email + ", NotaP1=" + notaP1 + ", NotaP2=" + notaP2
                + ", NotaP3=" + notaP3 + ", Promedio=" + promedio
                + ", Resultado=" + getResultado() + ", Estado=" + nombreEstado() + "]";
    }
}
