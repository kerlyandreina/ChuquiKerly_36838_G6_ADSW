package ec.edu.espe.analisis.crudestudiantes.presentacion;
import ec.edu.espe.analisis.crudestudiantes.logica.ControlEstudiante;
import ec.edu.espe.analisis.crudestudiantes.logica.comando.Comando;
import ec.edu.espe.analisis.crudestudiantes.logica.comando.ComandoCargarEjemplos;
import ec.edu.espe.analisis.crudestudiantes.logica.comando.ComandoReporteCalificaciones;
import ec.edu.espe.analisis.crudestudiantes.logica.comando.ComandoReporteReprobados;
import ec.edu.espe.analisis.crudestudiantes.logica.comando.InvocadorComandos;
import ec.edu.espe.analisis.crudestudiantes.modelo.Estudiante;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;

/** Ventana Swing: permite operar estudiantes y activa los comandos mediante su invocador. */
public final class VentanaCrudEstudiantes extends JFrame {
    private static final Color AZUL = new Color(35, 77, 130);
    private static final Color FONDO = new Color(244, 247, 251);
    private static final Color TEXTO = new Color(37, 48, 63);
    private static final Color SECUNDARIO = new Color(101, 116, 137);
    private static final Pattern ID_ALFANUMERICO = Pattern.compile("[A-Za-z0-9]+");

    private final ControlEstudiante control;
    private final InvocadorComandos invocador = new InvocadorComandos();
    private final JTextField campoId = new JTextField();
    private final JTextField campoApellidos = new JTextField();
    private final JTextField campoNombres = new JTextField();
    private final JTextField campoEmail = new JTextField();
    private final JTextField campoNotaP1 = new JTextField();
    private final JTextField campoNotaP2 = new JTextField();
    private final JTextField campoNotaP3 = new JTextField();
    private final JTextField campoPromedio = new JTextField();
    private final JTextField campoResultado = new JTextField();
    private final JComboBox<String> estadoDestino = new JComboBox<>(new String[]{"Activo", "Inactivo"});
    private final DefaultTableModel modeloTabla = new DefaultTableModel(
            new Object[]{"ID", "APELLIDOS", "NOMBRES", "EMAIL", "NOTA P1", "NOTA P2",
                "NOTA P3", "PROMEDIO", "RESULTADO", "ESTADO"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modeloTabla);
    private final JLabel mensaje = new JLabel("Registra un estudiante o carga cuatro ejemplos.");
    private final JLabel etiquetaVacia = new JLabel("Aún no hay estudiantes registrados.", SwingConstants.CENTER);
    private final JButton botonEjemplos = crearBoton("Cargar cuatro ejemplos", new Color(229, 237, 248), AZUL);
    private final JButton botonReporteReprobados = crearBoton(
            "Reporte de no aprobados", new Color(255, 241, 235), new Color(151, 66, 37));
    private final JButton botonReporteGeneral = crearBoton(
            "Reporte de calificaciones", new Color(232, 245, 239), new Color(38, 112, 82));
    private boolean ejemplosCargados;

    public VentanaCrudEstudiantes(ControlEstudiante control) {
        super("Gestión de estudiantes");
        this.control = Objects.requireNonNull(control, "El control no puede ser nulo.");
        configurarVentana();
        configurarCamposCalculados();
        construirInterfaz();
        conectarEventos();
        refrescarTabla();
    }

    private void configurarVentana() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 780));
        setSize(1320, 900);
        setLocationRelativeTo(null);
        getContentPane().setBackground(FONDO);
    }

    private void configurarCamposCalculados() {
        for (JTextField campo : new JTextField[]{campoPromedio, campoResultado}) {
            campo.setEditable(false);
            campo.setBackground(new Color(237, 242, 249));
            campo.setToolTipText("Valor calculado automáticamente; no se puede editar.");
        }
    }

    private void construirInterfaz() {
        setLayout(new BorderLayout());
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
        cabecera.setBorder(BorderFactory.createEmptyBorder(19, 28, 19, 28));

        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 4));
        titulos.setOpaque(false);
        JLabel titulo = new JLabel("Gestión de estudiantes");
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        JLabel subtitulo = new JLabel("Registro académico · promedio automático · aprobación desde 14.00");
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
        tarjeta.setLayout(new BorderLayout(0, 12));

        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 3));
        titulos.setOpaque(false);
        JLabel titulo = new JLabel("Datos del estudiante");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titulo.setForeground(TEXTO);
        JLabel ayuda = new JLabel("ID alfanumérico único · campos obligatorios · notas entre 0 y 20");
        ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ayuda.setForeground(SECUNDARIO);
        titulos.add(titulo);
        titulos.add(ayuda);

        JPanel campos = new JPanel(new GridLayout(3, 3, 12, 9));
        campos.setOpaque(false);
        campos.add(crearCampo("ID (letras y números)", campoId));
        campos.add(crearCampo("Apellidos *", campoApellidos));
        campos.add(crearCampo("Nombres *", campoNombres));
        campos.add(crearCampo("Email *", campoEmail));
        campos.add(crearCampo("Nota P1 * (0–20)", campoNotaP1));
        campos.add(crearCampo("Nota P2 * (0–20)", campoNotaP2));
        campos.add(crearCampo("Nota P3 * (0–20)", campoNotaP3));
        campos.add(crearCampo("Promedio · calculado", campoPromedio));
        campos.add(crearCampo("Resultado · calculado", campoResultado));

        JPanel acciones = new JPanel(new GridLayout(2, 3, 8, 8));
        acciones.setOpaque(false);
        JButton registrar = crearBoton("Registrar estudiante", AZUL, Color.WHITE);
        JButton actualizar = crearBoton("Actualizar estudiante", new Color(25, 108, 75), Color.WHITE);
        JButton eliminar = crearBoton("Eliminar estudiante", new Color(166, 60, 60), Color.WHITE);
        JButton limpiar = crearBoton("Limpiar formulario", new Color(238, 241, 246), TEXTO);
        JButton cambiarEstado = crearBoton("Aplicar estado", new Color(238, 241, 246), TEXTO);
        JPanel selectorEstado = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        selectorEstado.setOpaque(false);
        JLabel etiquetaEstado = new JLabel("Estado del registro:");
        etiquetaEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        etiquetaEstado.setForeground(SECUNDARIO);
        selectorEstado.add(etiquetaEstado);
        selectorEstado.add(estadoDestino);
        acciones.add(registrar);
        acciones.add(actualizar);
        acciones.add(eliminar);
        acciones.add(limpiar);
        acciones.add(selectorEstado);
        acciones.add(cambiarEstado);

        registrar.setToolTipText("Guarda un registro nuevo después de validar todos sus campos.");
        actualizar.setToolTipText("Actualiza el registro seleccionado si su estado es activo.");
        eliminar.setToolTipText("Elimina el registro indicado por el ID.");
        cambiarEstado.setToolTipText("Cambia el estado que controla si se permiten actualizaciones.");
        registrar.addActionListener(evento -> registrarEstudiante());
        actualizar.addActionListener(evento -> actualizarEstudiante());
        eliminar.addActionListener(evento -> eliminarEstudiante());
        cambiarEstado.addActionListener(evento -> cambiarEstado());
        limpiar.addActionListener(evento -> limpiarFormulario());

        tarjeta.add(titulos, BorderLayout.NORTH);
        tarjeta.add(campos, BorderLayout.CENTER);
        tarjeta.add(acciones, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel crearPanelListado() {
        JPanel tarjeta = crearTarjeta();
        tarjeta.setLayout(new BorderLayout(0, 10));

        JPanel encabezado = new JPanel(new BorderLayout(0, 8));
        encabezado.setOpaque(false);
        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 3));
        titulos.setOpaque(false);
        JLabel titulo = new JLabel("Estudiantes registrados");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titulo.setForeground(TEXTO);
        JLabel nota = new JLabel("Selecciona una fila para cargar sus datos en el formulario.");
        nota.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        nota.setForeground(SECUNDARIO);
        titulos.add(titulo);
        titulos.add(nota);

        JPanel accionesAcademicas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        accionesAcademicas.setOpaque(false);
        accionesAcademicas.add(botonEjemplos);
        accionesAcademicas.add(botonReporteReprobados);
        accionesAcademicas.add(botonReporteGeneral);
        botonEjemplos.setToolTipText("Agrega cuatro casos: dos aprobados y dos no aprobados.");
        botonReporteReprobados.setToolTipText("Lista solo promedios menores de 14.00.");
        botonReporteGeneral.setToolTipText("Muestra ambas categorías y las tres notas por estudiante.");
        encabezado.add(titulos, BorderLayout.NORTH);
        encabezado.add(accionesAcademicas, BorderLayout.SOUTH);

        tabla.setRowHeight(32);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabla.setForeground(TEXTO);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(231, 236, 243));
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tabla.getTableHeader().setBackground(new Color(237, 242, 249));
        tabla.getTableHeader().setForeground(SECUNDARIO);
        tabla.getTableHeader().setPreferredSize(new Dimension(100, 34));
        int[] anchos = {90, 145, 145, 220, 80, 80, 80, 95, 120, 95};
        for (int columna = 0; columna < anchos.length; columna++) {
            tabla.getColumnModel().getColumn(columna).setPreferredWidth(anchos[columna]);
        }

        JScrollPane desplazamiento = new JScrollPane(tabla);
        desplazamiento.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        etiquetaVacia.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        etiquetaVacia.setForeground(SECUNDARIO);
        etiquetaVacia.setBorder(BorderFactory.createEmptyBorder(7, 0, 0, 0));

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
                BorderFactory.createEmptyBorder(10, 28, 10, 28)));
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
        JPanel contenedor = new JPanel(new BorderLayout(0, 5));
        contenedor.setOpaque(false);
        JLabel texto = new JLabel(etiqueta);
        texto.setFont(new Font("Segoe UI", Font.BOLD, 12));
        texto.setForeground(TEXTO);
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        campo.setForeground(TEXTO);
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(214, 222, 233)),
                BorderFactory.createEmptyBorder(6, 9, 6, 9)));
        contenedor.add(texto, BorderLayout.NORTH);
        contenedor.add(campo, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearTarjeta() {
        JPanel tarjeta = new JPanel();
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(228, 233, 240)),
                BorderFactory.createEmptyBorder(14, 17, 14, 17)));
        return tarjeta;
    }

    private static JButton crearBoton(String texto, Color fondo, Color colorTexto) {
        JButton boton = new JButton(texto);
        // BasicButtonUI respeta fondo y texto configurados; Windows LAF los dejaba blancos sobre blanco.
        boton.setUI(new BasicButtonUI());
        boton.setOpaque(true);
        boton.setContentAreaFilled(true);
        boton.setBorderPainted(false);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        boton.setForeground(colorTexto);
        boton.setBackground(fondo);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setMargin(new Insets(8, 11, 8, 11));
        boton.setBorder(BorderFactory.createEmptyBorder(8, 11, 8, 11));
        return boton;
    }

    private void conectarEventos() {
        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                cargarFormularioDesdeSeleccion();
            }
        });
        botonEjemplos.addActionListener(evento -> cargarDatosEjemplo());
        botonReporteReprobados.addActionListener(evento -> mostrarReporteReprobados());
        botonReporteGeneral.addActionListener(evento -> mostrarReporteGeneral());
        conectarCalculoAutomatico();
    }

    /** El promedio y el resultado se actualizan al escribir, nunca mediante entrada manual. */
    private void conectarCalculoAutomatico() {
        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent evento) {
                actualizarPromedioFormulario();
            }

            @Override
            public void removeUpdate(DocumentEvent evento) {
                actualizarPromedioFormulario();
            }

            @Override
            public void changedUpdate(DocumentEvent evento) {
                actualizarPromedioFormulario();
            }
        };
        for (JTextField campo : new JTextField[]{campoNotaP1, campoNotaP2, campoNotaP3}) {
            campo.getDocument().addDocumentListener(listener);
        }
    }

    private void actualizarPromedioFormulario() {
        BigDecimal notaP1 = leerDecimalOpcional(campoNotaP1.getText());
        BigDecimal notaP2 = leerDecimalOpcional(campoNotaP2.getText());
        BigDecimal notaP3 = leerDecimalOpcional(campoNotaP3.getText());
        if (notaP1 == null || notaP2 == null || notaP3 == null) {
            campoPromedio.setText("");
            campoResultado.setText("");
            return;
        }
        BigDecimal promedio = Estudiante.calcularPromedio(notaP1, notaP2, notaP3);
        campoPromedio.setText(promedio.toPlainString());
        campoResultado.setText(Estudiante.resultadoPara(promedio));
    }

    private void registrarEstudiante() {
        String id = idValidado();
        BigDecimal[] notas = notasValidadas();
        if (id == null || notas == null) {
            return;
        }
        String resultado = control.agregarEstudiante(id, campoApellidos.getText(), campoNombres.getText(),
                campoEmail.getText(), notas[0], notas[1], notas[2]);
        mostrarResultado(resultado);
        if (resultado.startsWith("Agregado")) {
            refrescarTabla();
            limpiarFormulario();
        }
    }

    private void actualizarEstudiante() {
        String id = idValidado();
        BigDecimal[] notas = notasValidadas();
        if (id == null || notas == null) {
            return;
        }
        String resultado = control.actualizarEstudiante(id, campoApellidos.getText(), campoNombres.getText(),
                campoEmail.getText(), notas[0], notas[1], notas[2]);
        mostrarResultado(resultado);
        if (resultado.startsWith("Actualizado")) {
            refrescarTabla();
        }
    }

    private void eliminarEstudiante() {
        String id = idValidado();
        if (id == null) {
            return;
        }
        int respuesta = JOptionPane.showConfirmDialog(this,
                "¿Deseas eliminar al estudiante con ID " + id + "?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }
        String resultado = control.eliminarEstudiante(id);
        mostrarResultado(resultado);
        if (resultado.startsWith("Eliminado")) {
            refrescarTabla();
            limpiarFormulario();
        }
    }

    private void cambiarEstado() {
        String id = idValidado();
        if (id == null) {
            return;
        }
        int opcion = "Activo".equals(estadoDestino.getSelectedItem()) ? 1 : 2;
        String resultado = control.cambiarEstado(id, opcion);
        mostrarResultado(resultado);
        if (resultado.startsWith("Estado actualizado")) {
            refrescarTabla();
        }
    }

    private void cargarDatosEjemplo() {
        String resultado = ejecutarComando(new ComandoCargarEjemplos(control));
        ejemplosCargados = true;
        botonEjemplos.setEnabled(false);
        refrescarTabla();
        mostrarResultado(resultado);
    }

    private void mostrarReporteReprobados() {
        String reporte = ejecutarComando(new ComandoReporteReprobados(control));
        mostrarReporte("Reporte de estudiantes no aprobados", reporte);
        mostrarResultado("Reporte de no aprobados generado.");
    }

    private void mostrarReporteGeneral() {
        String reporte = ejecutarComando(new ComandoReporteCalificaciones(control));
        mostrarReporte("Reporte general de calificaciones", reporte);
        mostrarResultado("Reporte general generado.");
    }

    /** La ventana asigna la solicitud; el invocador delega en el comando concreto. */
    private String ejecutarComando(Comando comando) {
        invocador.establecerComando(comando);
        return invocador.ejecutarComando();
    }

    private void mostrarReporte(String titulo, String contenido) {
        JTextArea areaReporte = new JTextArea(contenido, 22, 68);
        areaReporte.setEditable(false);
        areaReporte.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        areaReporte.setMargin(new Insets(10, 12, 10, 12));
        areaReporte.setCaretPosition(0);
        JScrollPane desplazamiento = new JScrollPane(areaReporte);
        desplazamiento.setPreferredSize(new Dimension(700, 470));
        JOptionPane.showMessageDialog(this, desplazamiento, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    private void refrescarTabla() {
        modeloTabla.setRowCount(0);
        List<Estudiante> registros = control.listarEstudiantes();
        for (int indice = 0; indice < registros.size(); indice++) {
            Estudiante estudiante = registros.get(indice);
            modeloTabla.addRow(new Object[]{estudiante.getId(), estudiante.getApellidos(),
                estudiante.getNombres(), estudiante.getEmail(), formatear(estudiante.getNotaP1()),
                formatear(estudiante.getNotaP2()), formatear(estudiante.getNotaP3()),
                estudiante.getPromedio().toPlainString(), estudiante.getResultado(), estudiante.nombreEstado()});
        }
        etiquetaVacia.setVisible(modeloTabla.getRowCount() == 0);
        if (!ejemplosCargados) {
            botonEjemplos.setEnabled(true);
        }
    }

    private void cargarFormularioDesdeSeleccion() {
        int filaSeleccionada = tabla.getSelectedRow();
        if (filaSeleccionada < 0) {
            return;
        }
        int filaModelo = tabla.convertRowIndexToModel(filaSeleccionada);
        campoId.setText(modeloTabla.getValueAt(filaModelo, 0).toString());
        campoApellidos.setText(modeloTabla.getValueAt(filaModelo, 1).toString());
        campoNombres.setText(modeloTabla.getValueAt(filaModelo, 2).toString());
        campoEmail.setText(modeloTabla.getValueAt(filaModelo, 3).toString());
        campoNotaP1.setText(modeloTabla.getValueAt(filaModelo, 4).toString());
        campoNotaP2.setText(modeloTabla.getValueAt(filaModelo, 5).toString());
        campoNotaP3.setText(modeloTabla.getValueAt(filaModelo, 6).toString());
        estadoDestino.setSelectedItem(modeloTabla.getValueAt(filaModelo, 9).toString());
    }

    private String idValidado() {
        String id = campoId.getText().trim();
        if (!ID_ALFANUMERICO.matcher(id).matches()) {
            mostrarResultado("Error: el ID es obligatorio y solo admite letras y números.");
            return null;
        }
        return id;
    }

    private BigDecimal[] notasValidadas() {
        JTextField[] campos = {campoNotaP1, campoNotaP2, campoNotaP3};
        BigDecimal[] notas = new BigDecimal[campos.length];
        for (int indice = 0; indice < campos.length; indice++) {
            notas[indice] = leerDecimalOpcional(campos[indice].getText());
            if (notas[indice] == null) {
                mostrarResultado("Error: Nota P" + (indice + 1) + " es obligatoria y debe estar entre 0 y 20.");
                return null;
            }
        }
        return notas;
    }

    private BigDecimal leerDecimalOpcional(String valor) {
        try {
            String normalizado = valor.trim().replace(',', '.');
            if (normalizado.isEmpty()) {
                return null;
            }
            BigDecimal nota = new BigDecimal(normalizado);
            if (nota.compareTo(BigDecimal.ZERO) < 0 || nota.compareTo(new BigDecimal("20")) > 0) {
                return null;
            }
            return nota;
        } catch (NumberFormatException error) {
            return null;
        }
    }

    private String formatear(BigDecimal numero) {
        return numero.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private void limpiarFormulario() {
        campoId.setText("");
        campoApellidos.setText("");
        campoNombres.setText("");
        campoEmail.setText("");
        campoNotaP1.setText("");
        campoNotaP2.setText("");
        campoNotaP3.setText("");
        campoPromedio.setText("");
        campoResultado.setText("");
        estadoDestino.setSelectedIndex(0);
        tabla.clearSelection();
    }

    private void mostrarResultado(String resultado) {
        mensaje.setText(resultado);
        mensaje.setForeground(resultado.startsWith("Error") ? new Color(174, 55, 55) : SECUNDARIO);
    }
}
