package ec.edu.espe.analisis.crudestudiantes.presentacion;

import ec.edu.espe.analisis.crudestudiantes.logica.*;
import ec.edu.espe.analisis.crudestudiantes.modelo.Estudiante;
import java.awt.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public final class VentanaCrudEstudiantes extends JFrame implements ObservadorEstudiantes {
    private final ControlEstudiante control;
    private final JTextField id = new JTextField(), apellidos = new JTextField(), nombres = new JTextField(), email = new JTextField();
    private final JTextField p1 = new JTextField(), p2 = new JTextField(), p3 = new JTextField();
    private final String[] columnas = {"ID", "Apellidos", "Nombres", "Email", "Parcial 1", "Parcial 2", "Parcial 3", "Promedio", "Resultado"};
    private final DefaultTableModel modelo = modeloTabla();
    private final JTable tabla = new JTable(modelo);
    private final JLabel mensaje = new JLabel("Registra un estudiante o selecciona una fila para editarla.");
    private String idSeleccionado;
    public VentanaCrudEstudiantes(ControlEstudiante control) {
        super("crudEstudiantes - Observer-Strategy");
        this.control = control;
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(1200, 700); setMinimumSize(new Dimension(850, 600)); setLocationRelativeTo(null);
        JPanel contenido = new JPanel(new BorderLayout(10, 10)); contenido.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20)); contenido.setBackground(new Color(244, 247, 251));
        JLabel titulo = new JLabel("Gestión académica de estudiantes"); titulo.setFont(new Font("SansSerif", Font.BOLD, 22)); titulo.setForeground(new Color(25, 54, 91));
        JPanel superior = new JPanel(new BorderLayout(0, 12)); superior.setOpaque(false); superior.add(titulo, BorderLayout.NORTH);
        JPanel formulario = new JPanel(new GridLayout(2, 4, 10, 10)); formulario.setOpaque(false);
        agregarCampo(formulario, "ID (ej. L00123456)", id); agregarCampo(formulario, "Apellidos", apellidos); agregarCampo(formulario, "Nombres", nombres); agregarCampo(formulario, "Correo electrónico", email);
        agregarCampo(formulario, "Nota parcial 1 (0–20)", p1); agregarCampo(formulario, "Nota parcial 2 (0–20)", p2); agregarCampo(formulario, "Nota parcial 3 (0–20)", p3);
        JLabel ayuda = new JLabel("Promedio y resultado automáticos"); formulario.add(ayuda); superior.add(formulario, BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)); acciones.setOpaque(false);
        acciones.add(boton("Registrar", new Color(28, 78, 145), () -> ejecutar(() -> { control.agregar(datos()); limpiar(); }, "Estudiante registrado.")));
        acciones.add(boton("Actualizar", new Color(20, 105, 75), () -> ejecutar(() -> { if (idSeleccionado == null || !idSeleccionado.equals(id.getText().trim())) throw new IllegalArgumentException("Selecciona un estudiante y conserva su ID para actualizarlo."); control.actualizar(datos()); limpiar(); }, "Estudiante actualizado.")));
        acciones.add(boton("Eliminar", new Color(153, 39, 43), () -> { if (idSeleccionado == null) { error("Selecciona un estudiante para eliminar."); return; } if (JOptionPane.showConfirmDialog(this, "¿Eliminar al estudiante " + idSeleccionado + "?", "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) ejecutar(() -> { control.eliminar(idSeleccionado); limpiar(); }, "Estudiante eliminado."); }));
        acciones.add(boton("Limpiar", new Color(70, 80, 96), this::limpiar));
        acciones.add(boton("Reporte aprobados", new Color(26, 95, 113), () -> mostrarReporte("Aprobados", new ReporteAprobados())));
        acciones.add(boton("Reporte no aprobados", new Color(108, 63, 122), () -> mostrarReporte("No aprobados", new ReporteNoAprobados())));
        superior.add(acciones, BorderLayout.SOUTH); contenido.add(superior, BorderLayout.NORTH);
        tabla.setRowHeight(30); tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); tabla.setAutoCreateRowSorter(true); tabla.setFillsViewportHeight(true);
        tabla.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) seleccionar(tabla.convertRowIndexToModel(tabla.getSelectedRow())); });
        contenido.add(new JScrollPane(tabla), BorderLayout.CENTER); mensaje.setForeground(new Color(35, 55, 75)); contenido.add(mensaje, BorderLayout.SOUTH); setContentPane(contenido);
        control.suscribir(this); estudiantesActualizados();
    }
    private DefaultTableModel modeloTabla() { return new DefaultTableModel(columnas, 0) { @Override public boolean isCellEditable(int row, int col) { return false; } }; }
    private void agregarCampo(JPanel panel, String etiqueta, JTextField campo) { JPanel caja = new JPanel(new BorderLayout(0, 4)); caja.setOpaque(false); JLabel l = new JLabel(etiqueta); l.setLabelFor(campo); caja.add(l, BorderLayout.NORTH); caja.add(campo, BorderLayout.CENTER); panel.add(caja); }
    private JButton boton(String texto, Color color, Runnable accion) { JButton b = new JButton(texto); b.setBackground(color); b.setForeground(Color.WHITE); b.setOpaque(true); b.setBorderPainted(false); b.setFocusPainted(true); b.setMargin(new Insets(9, 13, 9, 13)); b.addActionListener(e -> accion.run()); return b; }
    private Estudiante datos() { try { return new Estudiante(id.getText(), apellidos.getText(), nombres.getText(), email.getText(), numero(p1), numero(p2), numero(p3)); } catch (NumberFormatException ex) { throw new IllegalArgumentException("Ingresa las tres notas como números decimales."); } }
    private BigDecimal numero(JTextField campo) { return new BigDecimal(campo.getText().trim().replace(',', '.')); }
    private void ejecutar(Runnable accion, String exito) { try { accion.run(); mensaje.setText(exito); } catch (IllegalArgumentException ex) { error(ex.getMessage()); } }
    private void error(String texto) { mensaje.setText(texto); JOptionPane.showMessageDialog(this, texto, "Datos inválidos", JOptionPane.WARNING_MESSAGE); }
    private void limpiar() { tabla.clearSelection(); idSeleccionado = null; for (JTextField c : new JTextField[]{id, apellidos, nombres, email, p1, p2, p3}) c.setText(""); id.requestFocusInWindow(); }
    private void seleccionar(int fila) { idSeleccionado = modelo.getValueAt(fila, 0).toString(); JTextField[] campos = {id, apellidos, nombres, email, p1, p2, p3}; for (int i = 0; i < campos.length; i++) campos[i].setText(modelo.getValueAt(fila, i).toString()); }
    private Object[] fila(Estudiante e) { return new Object[]{e.getId(), e.getApellidos(), e.getNombres(), e.getEmail(), e.getNotaP1(), e.getNotaP2(), e.getNotaP3(), e.getPromedio(), e.getResultado()}; }
    @Override public void estudiantesActualizados() { modelo.setRowCount(0); for (Estudiante e : control.listar()) modelo.addRow(fila(e)); }
    private void mostrarReporte(String titulo, EstrategiaReporte estrategia) {
        List<Estudiante> datos = control.reporte(estrategia); DefaultTableModel m = modeloTabla(); for (Estudiante e : datos) m.addRow(fila(e));
        JDialog dialogo = new JDialog(this, "Reporte: " + titulo, true); dialogo.setLayout(new BorderLayout(8, 8));
        dialogo.add(new JLabel("  " + titulo + ": " + datos.size() + " estudiante(s)"), BorderLayout.NORTH); dialogo.add(new JScrollPane(new JTable(m)), BorderLayout.CENTER);
        JButton exportar = boton("Guardar reporte CSV", new Color(28, 78, 145), () -> guardarCsv(titulo, datos)); JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT)); pie.add(exportar); dialogo.add(pie, BorderLayout.SOUTH);
        dialogo.setSize(1000, 400); dialogo.setLocationRelativeTo(this); dialogo.setVisible(true);
    }
    private void guardarCsv(String titulo, List<Estudiante> datos) {
        JFileChooser selector = new JFileChooser(); selector.setSelectedFile(new java.io.File("reporte-" + (titulo.equals("Aprobados") ? "aprobados" : "no-aprobados") + ".csv"));
        if (selector.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File archivo = selector.getSelectedFile();
        if (archivo.exists() && JOptionPane.showConfirmDialog(this, "El archivo ya existe. ¿Deseas reemplazarlo?", "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        StringBuilder csv = new StringBuilder("\uFEFF"); agregarCsv(csv, columnas); for (Estudiante e : datos) agregarCsv(csv, fila(e));
        try { Files.writeString(archivo.toPath(), csv.toString(), StandardCharsets.UTF_8); JOptionPane.showMessageDialog(this, "Reporte guardado correctamente."); }
        catch (Exception ex) { error("No se pudo guardar el reporte: " + ex.getMessage()); }
    }
    private void agregarCsv(StringBuilder csv, Object[] valores) { for (int i = 0; i < valores.length; i++) { if (i > 0) csv.append(';'); csv.append('"').append(valores[i].toString().replace("\"", "\"\"")).append('"'); } csv.append("\r\n"); }
}
