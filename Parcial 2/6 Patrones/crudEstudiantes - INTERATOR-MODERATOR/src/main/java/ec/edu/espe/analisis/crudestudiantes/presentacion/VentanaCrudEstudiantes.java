package ec.edu.espe.analisis.crudestudiantes.presentacion;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import ec.edu.espe.analisis.crudestudiantes.logica.Iterador;
import ec.edu.espe.analisis.crudestudiantes.logica.ModeradorCrud;
import ec.edu.espe.analisis.crudestudiantes.modelo.Estudiante;

/** Ventana Swing para operar el CRUD de estudiantes mediante el Moderator. */
public final class VentanaCrudEstudiantes extends JFrame {
    private static final Color AZUL = new Color(35, 77, 130);
    private static final Color FONDO = new Color(244, 247, 251);
    private static final Color TEXTO = new Color(37, 48, 63);
    private static final Color SECUNDARIO = new Color(101, 116, 137);
    private static final String[][] DATOS_DEMO = {
        {"L00384606", "Torres", "Ana", "ana.torres@espe.edu.ec", "16", "15.5", "17"},
        {"L00384607", "Mena", "David", "david.mena@espe.edu.ec", "12", "13", "14"},
        {"L00384608", "Ruiz", "Camila", "camila.ruiz@espe.edu.ec", "18", "17", "19"}
    };

    private final ModeradorCrud moderador;
    private final JTextField campoId = new JTextField("");
    private final JTextField campoApellidos = new JTextField();
    private final JTextField campoNombres = new JTextField();
    private final JTextField campoEmail = new JTextField();
    private final JTextField campoNotaP1 = new JTextField();
    private final JTextField campoNotaP2 = new JTextField();
    private final JTextField campoNotaP3 = new JTextField();
    private final JTextField campoPromedio = new JTextField();
    private final JTextField campoResultado = new JTextField();
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"ID", "APELLIDOS", "NOMBRES", "EMAIL", "P1", "P2", "P3", "PROMEDIO", "RESULTADO"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);
    private final JLabel mensaje = new JLabel("Registra un estudiante o carga los datos de ejemplo.");
    private final JLabel etiquetaVacia = new JLabel("Aún no hay estudiantes registrados.", SwingConstants.CENTER);
    private final JButton botonEjemplos = crearBotonGrande("Cargar datos de ejemplo", new Color(233, 239, 247), AZUL);
    private boolean ejemplosCargados;
    private String filtroResultado = "TODOS";

    public VentanaCrudEstudiantes(ModeradorCrud moderador) {
        super("crudEstudiantes Interator-Moderator");
        this.moderador = moderador;
        configurarVentana();
        construirInterfaz();
        conectarEventos();
        refrescarTabla();
    }

    private void configurarVentana() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 760));
        setSize(1380, 860);
        setLocationRelativeTo(null);
        getContentPane().setBackground(FONDO);
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout(0, 0));
        add(crearCabecera(), BorderLayout.NORTH);

        JPanel contenido = new JPanel(new BorderLayout(0, 16));
        contenido.setBackground(FONDO);
        contenido.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        contenido.add(crearPanelFormulario(), BorderLayout.NORTH);
        contenido.add(crearPanelListado(), BorderLayout.CENTER);

        add(contenido, BorderLayout.CENTER);
        add(crearPie(), BorderLayout.SOUTH);
    }

    private JPanel crearCabecera() {
        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(AZUL);
        cabecera.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 4));
        titulos.setOpaque(false);
        JLabel titulo = new JLabel("crudEstudiantes Interator-Moderator");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        JLabel subtitulo = new JLabel("Registro académico · operaciones CRUD");
        subtitulo.setForeground(new Color(219, 230, 245));
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titulos.add(titulo);
        titulos.add(subtitulo);

        JLabel sesion = new JLabel("SESIÓN LOCAL", SwingConstants.CENTER);
        sesion.setOpaque(true);
        sesion.setBackground(new Color(51, 96, 151));
        sesion.setForeground(Color.WHITE);
        sesion.setFont(new Font("Segoe UI", Font.BOLD, 11));
        sesion.setBorder(BorderFactory.createEmptyBorder(9, 13, 9, 13));
        cabecera.add(titulos, BorderLayout.CENTER);
        cabecera.add(sesion, BorderLayout.EAST);
        return cabecera;
    }

    private JPanel crearPanelFormulario() {
        JPanel tarjeta = crearTarjeta();
        tarjeta.setLayout(new BorderLayout(0, 14));

        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 3));
        titulos.setOpaque(false);
        JLabel titulo = new JLabel("Datos del estudiante");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titulo.setForeground(TEXTO);
        JLabel ayuda = new JLabel("Completa los campos para registrar o actualizar un registro.");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(SECUNDARIO);
        titulos.add(titulo);
        titulos.add(ayuda);

        JPanel campos = new JPanel(new GridLayout(2, 4, 14, 12));
        campos.setOpaque(false);
        campos.add(crearCampo("ID(ej L00384606)", campoId));
        campos.add(crearCampo("Apellidos", campoApellidos));
        campos.add(crearCampo("Nombres", campoNombres));
        campos.add(crearCampo("Email", campoEmail));
        campos.add(crearCampo("Nota P1 (0-20)", campoNotaP1));
        campos.add(crearCampo("Nota P2 (0-20)", campoNotaP2));
        campos.add(crearCampo("Nota P3 (0-20)", campoNotaP3));

        JPanel calculados = new JPanel(new GridLayout(1, 2, 10, 0));
        calculados.setOpaque(false);
        campoPromedio.setEditable(false);
        campoResultado.setEditable(false);
        campoPromedio.setBackground(new Color(248, 250, 253));
        campoResultado.setBackground(new Color(248, 250, 253));
        calculados.add(crearCampo("Promedio", campoPromedio));
        calculados.add(crearCampo("Resultado", campoResultado));
        campos.add(calculados);

        JPanel acciones = new JPanel(new GridLayout(2, 4, 10, 8));
        acciones.setOpaque(false);
        JButton registrar = crearBotonGrande("Registrar", new Color(206, 226, 255), new Color(20, 68, 130));
        JButton actualizar = crearBotonGrande("Actualizar", new Color(204, 236, 218), new Color(22, 101, 74));
        JButton eliminar = crearBotonGrande("Eliminar", new Color(255, 210, 210), new Color(145, 43, 43));
        JButton limpiar = crearBotonGrande("Limpiar", new Color(241, 244, 248), new Color(55, 65, 81));
        JButton aprobados = crearBotonGrande("Reporte aprobados", new Color(208, 243, 220), new Color(21, 94, 57));
        JButton noAprobados = crearBotonGrande("Reporte no aprobados", new Color(255, 218, 218), new Color(153, 27, 27));
        JButton todos = crearBotonGrande("Ver todos", new Color(220, 235, 248), new Color(36, 80, 125));
        acciones.add(registrar);
        acciones.add(actualizar);
        acciones.add(eliminar);
        acciones.add(limpiar);
        acciones.add(botonEjemplos);
        acciones.add(aprobados);
        acciones.add(noAprobados);
        acciones.add(todos);

        JPanel inferior = new JPanel(new BorderLayout(10, 0));
        inferior.setOpaque(false);
        inferior.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        inferior.add(acciones, BorderLayout.CENTER);

        registrar.addActionListener(evento -> registrarEstudiante());
        actualizar.addActionListener(evento -> actualizarEstudiante());
        eliminar.addActionListener(evento -> eliminarEstudiante());
        limpiar.addActionListener(evento -> limpiarFormulario());
        aprobados.addActionListener(evento -> mostrarReporte("Aprobado"));
        noAprobados.addActionListener(evento -> mostrarReporte("No aprobado"));
        todos.addActionListener(evento -> mostrarReporte("TODOS"));

        tarjeta.add(titulos, BorderLayout.NORTH);
        tarjeta.add(campos, BorderLayout.CENTER);
        tarjeta.add(inferior, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel crearPanelListado() {
        JPanel tarjeta = crearTarjeta();
        tarjeta.setLayout(new BorderLayout(0, 12));

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        JLabel titulo = new JLabel("Estudiantes registrados");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titulo.setForeground(TEXTO);
        JLabel nota = new JLabel("Selecciona una fila para cargar sus datos en el formulario.");
        nota.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        nota.setForeground(SECUNDARIO);
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(nota, BorderLayout.SOUTH);

        tabla.setRowHeight(38);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabla.setForeground(TEXTO);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setShowVerticalLines(true);
        tabla.setGridColor(new Color(231, 236, 243));
        tabla.setFillsViewportHeight(true);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabla.setSelectionBackground(new Color(218, 232, 250));
        tabla.setSelectionForeground(TEXTO);

        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tabla.getTableHeader().setBackground(new Color(237, 242, 249));
        tabla.getTableHeader().setForeground(SECUNDARIO);
        tabla.getTableHeader().setPreferredSize(new Dimension(100, 36));
        int[] anchos = {90, 160, 140, 230, 70, 70, 70, 105, 115};
        for (int columna = 0; columna < anchos.length; columna++) {
            tabla.getColumnModel().getColumn(columna).setPreferredWidth(anchos[columna]);
            tabla.getColumnModel().getColumn(columna).setMinWidth(anchos[columna]);
        }

        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        desplazamiento.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        etiquetaVacia.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        etiquetaVacia.setForeground(SECUNDARIO);
        etiquetaVacia.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        tarjeta.add(encabezado, BorderLayout.NORTH);
        tarjeta.add(desplazamiento, BorderLayout.CENTER);
        tarjeta.add(etiquetaVacia, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel crearPie() {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setBackground(Color.WHITE);
        pie.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(12, 28, 12, 28)));
        mensaje.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mensaje.setForeground(SECUNDARIO);
        JLabel persistencia = new JLabel("Los registros solo se conservan durante esta ejecución.");
        persistencia.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        persistencia.setForeground(SECUNDARIO);
        pie.add(mensaje, BorderLayout.WEST);
        pie.add(persistencia, BorderLayout.EAST);
        return pie;
    }

    private JPanel crearCampo(String etiqueta, JTextField campo) {
        JPanel contenedor = new JPanel(new BorderLayout(0, 6));
        contenedor.setOpaque(false);
        JLabel texto = new JLabel(etiqueta);
        texto.setFont(new Font("Segoe UI", Font.BOLD, 12));
        texto.setForeground(TEXTO);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setForeground(TEXTO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(214, 222, 233)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        contenedor.add(texto, BorderLayout.NORTH);
        contenedor.add(campo, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearTarjeta() {
        JPanel tarjeta = new JPanel();
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(228, 233, 240)),
                BorderFactory.createEmptyBorder(17, 19, 17, 19)));
        return tarjeta;
    }

    private static JButton crearBotonGrande(String texto, Color fondo, Color colorTexto) {
        JButton boton = new JButton(texto);
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        boton.setForeground(colorTexto);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setMargin(new Insets(10, 14, 10, 14));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(145, 158, 178), 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return boton;
    }

    private void conectarEventos() {
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                cargarFormularioDesdeSeleccion();
            }
        });
        botonEjemplos.addActionListener(evento -> cargarDatosEjemplo());
    }

    private void registrarEstudiante() {
        DatosFormulario datos = leerDatosFormulario();
        if (datos == null) return;
        String resultado = moderador.agregarEstudiante(datos.id, datos.apellidos, datos.nombres,
                datos.email, datos.notaP1, datos.notaP2, datos.notaP3);
        mostrarResultado(resultado);
        if (resultado.startsWith("Agregado")) {
            refrescarTabla();
            limpiarFormulario();
            campoId.setText(moderador.generarSiguienteId());
        }
    }

    private void actualizarEstudiante() {
        DatosFormulario datos = leerDatosFormulario();
        if (datos == null) return;
        String resultado = moderador.actualizarEstudiante(datos.id, datos.apellidos, datos.nombres,
                datos.email, datos.notaP1, datos.notaP2, datos.notaP3);
        mostrarResultado(resultado);
        if (resultado.startsWith("Actualizado")) {
            refrescarTabla();
        }
    }

    private void eliminarEstudiante() {
        String id = campoId.getText().trim();
        if (id.isEmpty()) {
            mostrarResultado("Error: El ID es obligatorio para eliminar un registro.");
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Deseas eliminar al estudiante con ID " + id + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) return;

        String resultado = moderador.eliminarEstudiante(id);
        mostrarResultado(resultado);
        if (resultado.startsWith("Eliminado")) {
            refrescarTabla();
            limpiarFormulario();
        }
    }

    private void cargarDatosEjemplo() {
        int agregados = 0;
        for (String[] estudiante : DATOS_DEMO) {
            String resultado = moderador.agregarEstudiante(estudiante[0], estudiante[1], estudiante[2],
                    estudiante[3], Double.parseDouble(estudiante[4]), Double.parseDouble(estudiante[5]),
                    Double.parseDouble(estudiante[6]));
            if (resultado.startsWith("Agregado")) agregados++;
        }
        ejemplosCargados = true;
        botonEjemplos.setEnabled(false);
        filtroResultado = "TODOS";
        refrescarTabla();
        mostrarResultado("Datos de ejemplo cargados: " + agregados + " estudiante(s).");
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        int mostrados = 0;
        Iterador iterador = moderador.crearIterador();
        while (iterador.haySiguiente()) {
            Estudiante estudiante = iterador.siguiente();
            if (!"TODOS".equals(filtroResultado)
                    && !filtroResultado.equals(estudiante.getResultado())) {
                continue;
            }
            modeloTabla.addRow(new Object[]{
                estudiante.getId(), estudiante.getApellidos(), estudiante.getNombres(),
                estudiante.getEmail(), estudiante.getNotaP1(), estudiante.getNotaP2(),
                estudiante.getNotaP3(), estudiante.getPromedio(), estudiante.getResultado()
            });
            mostrados++;
        }
        etiquetaVacia.setVisible(mostrados == 0);
        if (mostrados == 0 && "Aprobado".equals(filtroResultado)) {
            etiquetaVacia.setText("No hay estudiantes aprobados.");
        } else if (mostrados == 0 && "No aprobado".equals(filtroResultado)) {
            etiquetaVacia.setText("No hay estudiantes no aprobados.");
        } else {
            etiquetaVacia.setText("Aún no hay estudiantes registrados.");
        }
        if (!ejemplosCargados) botonEjemplos.setEnabled(true);
    }

    private void cargarFormularioDesdeSeleccion() {
        int filaSeleccionada = tabla.getSelectedRow();
        if (filaSeleccionada < 0) return;
        int filaModelo = tabla.convertRowIndexToModel(filaSeleccionada);
        campoId.setText(valorTabla(filaModelo, 0));
        campoApellidos.setText(valorTabla(filaModelo, 1));
        campoNombres.setText(valorTabla(filaModelo, 2));
        campoEmail.setText(valorTabla(filaModelo, 3));
        campoNotaP1.setText(valorTabla(filaModelo, 4));
        campoNotaP2.setText(valorTabla(filaModelo, 5));
        campoNotaP3.setText(valorTabla(filaModelo, 6));
        campoPromedio.setText(valorTabla(filaModelo, 7));
        campoResultado.setText(valorTabla(filaModelo, 8));
    }

    private String valorTabla(int fila, int columna) {
        Object valor = modeloTabla.getValueAt(fila, columna);
        return valor == null ? "" : valor.toString();
    }

    private DatosFormulario leerDatosFormulario() {
        Double notaP1 = decimal(campoNotaP1.getText(), "Nota P1");
        if (notaP1 == null) return null;
        Double notaP2 = decimal(campoNotaP2.getText(), "Nota P2");
        if (notaP2 == null) return null;
        Double notaP3 = decimal(campoNotaP3.getText(), "Nota P3");
        if (notaP3 == null) return null;

        return new DatosFormulario(campoId.getText(), campoApellidos.getText(), campoNombres.getText(),
                campoEmail.getText(), notaP1, notaP2, notaP3);
    }

    private Double decimal(String valor, String campo) {
        try {
            return Double.valueOf(valor.trim().replace(',', '.'));
        } catch (NumberFormatException error) {
            mostrarResultado("Error: " + campo + " debe ser un número decimal válido.");
            return null;
        }
    }

    private void limpiarFormulario() {
        campoId.setText(moderador.generarSiguienteId());
        campoApellidos.setText("");
        campoNombres.setText("");
        campoEmail.setText("");
        campoNotaP1.setText("");
        campoNotaP2.setText("");
        campoNotaP3.setText("");
        campoPromedio.setText("");
        campoResultado.setText("");
        tabla.clearSelection();
    }

    private void mostrarResultado(String resultado) {
        mensaje.setText(resultado);
        mensaje.setForeground(resultado.startsWith("Error") ? new Color(174, 55, 55) : SECUNDARIO);
    }

    private void mostrarReporte(String filtro) {
        filtroResultado = filtro;
        refrescarTabla();
        if ("TODOS".equals(filtro)) {
            mostrarResultado("Reporte: mostrando todos los estudiantes.");
        } else if ("Aprobado".equals(filtro)) {
            mostrarResultado("Reporte de aprobados: estudiantes con promedio mayor o igual a 14.");
        } else {
            mostrarResultado("Reporte de no aprobados: estudiantes con promedio menor a 14.");
        }
    }

    private record DatosFormulario(String id, String apellidos, String nombres, String email,
                                   double notaP1, double notaP2, double notaP3) {
    }
}
