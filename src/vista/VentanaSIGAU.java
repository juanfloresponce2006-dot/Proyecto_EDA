package vista;

import estructuras.ArregloDinamico;
import estructuras.ArregloFijo;
import modelo.Dependencia;
import modelo.Estudiante;
import modelo.PersonalAtencion;
import modelo.RegistroHistorial;
import modelo.Solicitud;
import modelo.Usuario;
import modelo.Ventanilla;
import pruebas.PruebasUnitariasSemana2;
import pruebas.PruebasUnitariasSemana3;
import servicios.BenchmarkSemana2;
import servicios.BenchmarkSemana3;
import servicios.GestorHistorial;
import servicios.GestorSolicitudes;
import servicios.GestorUsuarios;
import servicios.GestorVentanillas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Interfaz gráfica Swing desacoplada para el Sistema Inteligente de Gestión y
 * Optimización de Servicios de Atención Universitaria (SIGAU v2.0 — Semana 03).
 *
 * <p>Se integra con la capa {@code servicios} y el módulo {@code pruebas},
 * respetando la arquitectura en 4 capas (RNF-01), las reglas de negocio RN-01 a RN-06
 * y la prohibición de colecciones de {@code java.util} para los TAD del dominio (RN-05).</p>
 *
 * <p>En Semana 03 incorpora: búsqueda en {@code ListaSimple}, gestión de ventanillas
 * rotativas mediante {@code ListaCircular}, auditoría con navegación bidireccional
 * mediante {@code ListaDoble}, y ejecución de pruebas y benchmarks de Semanas 02 y 03.</p>
 *
 * @author Grupo 7 - EPN
 * @version 2.0
 */
public class VentanaSIGAU extends JFrame {

    // Paleta de colores base
    private static final Color COLOR_PRIMARIO = new Color(24, 58, 107);
    private static final Color COLOR_ACENTO = new Color(37, 99, 235);
    private static final Color COLOR_EXITO = new Color(22, 163, 74);
    private static final Color COLOR_ADVERTENCIA = new Color(217, 119, 6);
    private static final Color COLOR_PELIGRO = new Color(220, 38, 38);
    private static final Color COLOR_FONDO = new Color(244, 246, 250);
    private static final Color COLOR_BORDE = new Color(214, 220, 230);

    // Servicios del núcleo SIGAU
    private final GestorUsuarios gestorUsuarios;
    private final GestorSolicitudes gestorSolicitudes;
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // Etiquetas KPI del encabezado
    private JLabel lblKpiUsuarios;
    private JLabel lblKpiSolicitudes;
    private JLabel lblKpiPendientes;
    private JLabel lblKpiDependencias;

    // Componentes: Pestaña 1 - Portal Estudiante
    private JTextField txtEstIdUsuario;
    private JComboBox<Dependencia> cmbEstDependencia;
    private JTextField txtEstTramite;
    private JComboBox<String> cmbEstPrioridad;
    private JTextField txtEstBuscarSol;
    private JTextArea txtEstDetalleSol;
    private JTextField txtEstHistorialId;
    private DefaultTableModel modeloTablaHistorialEst;
    private JTable tablaHistorialEst;
    private JButton btnEstCancelarSol;
    private JLabel lblEstResumenHistorial;

    // Componentes: Pestaña 2 - Gestión de Solicitudes (Personal)
    private DefaultTableModel modeloTablaSolicitudes;
    private JTable tablaSolicitudes;
    private JTextField txtPerBuscarSol;
    private JComboBox<String> cmbPerMetodoBusqueda;
    private JLabel lblPerEstadoOperacion;
    private JLabel lblPerEstadoActual;
    private JComboBox<String> cmbPerNuevoEstado;
    private JButton btnCambiarEstado;
    private JComboBox<String> cmbPerNuevaPrioridad;
    private JButton btnCambiarPrioridad;
    private JButton btnPerAsignarVentanilla;
    private JButton btnPerEliminarSolicitud;

    // Componentes: Pestaña 3 - Usuarios y Dependencias
    private JComboBox<String> cmbUsrRol;
    private JTextField txtUsrId;
    private JTextField txtUsrNombre;
    private JTextField txtUsrCorreo;
    private JLabel lblUsrExtra1;
    private JTextField txtUsrExtra1;
    private JLabel lblUsrExtra2;
    private JTextField txtUsrExtra2;
    private JComboBox<Dependencia> cmbUsrDepAsignada;
    private JPanel panelExtra2Contenedor;
    private CardLayout cardExtra2;
    private DefaultTableModel modeloTablaUsuarios;
    private JTable tablaUsuarios;
    private JTextField txtUsrBuscarId;
    private DefaultTableModel modeloTablaDependencias;

    // Componentes: Pestaña 4 - Ventanillas Rotativas (ListaCircular)
    private JComboBox<String> cmbVentSolicitudPendiente;
    private JComboBox<Dependencia> cmbVentDependenciaFiltro;
    private DefaultTableModel modeloTablaVentanillas;
    private JTable tablaVentanillas;
    private JLabel lblVentEstadoAnillo;
    private JLabel lblVentDiagramaAnillo;

    // Componentes: Pestaña 5 - Historial de Operaciones (ListaDoble)
    private JTextArea txtHistEventoActual;
    private JLabel lblHistContador;
    private JComboBox<String> cmbHistOrdenRecorrido;
    private DefaultTableModel modeloTablaHistorialGlobal;
    private JTable tablaHistorialGlobal;
    private RegistroHistorial eventoCursorActual;

    // Componentes: Pestaña 6 - Benchmarks y Pruebas QA (Semanas 02 y 03)
    private JTextArea txtConsolaQA;
    private JButton btnEjecutarPruebasSem2;
    private JButton btnEjecutarBenchmarkSem2;
    private JButton btnEjecutarPruebasSem3;
    private JButton btnEjecutarBenchmarkSem3;
    private JProgressBar barraProgresoQA;

    /**
     * Inicializa los gestores del sistema, precarga los datos base de prueba,
     * construye los componentes gráficos y sincroniza todas las vistas.
     */
    public VentanaSIGAU() {
        this.gestorUsuarios = new GestorUsuarios();
        this.gestorSolicitudes = new GestorSolicitudes();

        cargarDatosIniciales();
        configurarVentana();
        inicializarComponentes();
        this.eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
        refrescarTodo();
    }

    /**
     * Precarga registros iniciales coherentes con {@code vista.Main} para
     * demostración inmediata de flujos de Estudiante, Personal, Ventanillas e Historial.
     */
    private void cargarDatosIniciales() {
        gestorUsuarios.registrarUsuario(
                new Estudiante("1720001111", "Ana Pérez", "ana@epn.edu.ec", "Software", 4));
        gestorUsuarios.registrarUsuario(
                new PersonalAtencion("1710002222", "Carlos Méndez", "carlos.mendez@epn.edu.ec", "Analista", "DEP-02"));

        gestorSolicitudes.crearSolicitud("1720001111", "DEP-02", "Certificado de Matrícula", 2);
        gestorSolicitudes.crearSolicitud("1720001111", "DEP-01", "Préstamo de Libro", 3);
        gestorSolicitudes.crearSolicitud("1720001111", "DEP-03", "Atención Médica Urgente", 1);
    }

    /**
     * Configura título, dimensiones mínimas, centrado y layout principal del {@code JFrame}.
     */
    private void configurarVentana() {
        setTitle("SIGAU v2.0 — Sistema Inteligente de Atención Universitaria (EPN)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1040, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(COLOR_FONDO);
    }

    /**
     * Ensambla el encabezado de indicadores y las seis pestañas funcionales.
     */
    private void inicializarComponentes() {
        add(crearEncabezado(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("SansSerif", Font.BOLD, 13));
        pestanas.setBorder(new EmptyBorder(8, 12, 12, 12));

        pestanas.addTab("1. Portal Estudiante", crearPanelEstudiante());
        pestanas.addTab("2. Gestión de Solicitudes", crearPanelSolicitudes());
        pestanas.addTab("3. Usuarios y Dependencias", crearPanelUsuarios());
        pestanas.addTab("4. Ventanillas (ListaCircular)", crearPanelVentanillas());
        pestanas.addTab("5. Historial (ListaDoble)", crearPanelHistorial());
        pestanas.addTab("6. Benchmarks y Pruebas QA", crearPanelQA());

        add(pestanas, BorderLayout.CENTER);
    }

    // =========================================================================
    // ENCABEZADO Y TARJETAS KPI
    // =========================================================================

    private JPanel crearEncabezado() {
        JPanel contenedor = new JPanel(new BorderLayout(16, 8));
        contenedor.setBackground(COLOR_PRIMARIO);
        contenedor.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel panelTitulo = new JPanel(new GridLayout(2, 1, 0, 2));
        panelTitulo.setOpaque(false);

        JLabel lblTitulo = new JLabel("SIGAU v2.0 — Atención Universitaria");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Escuela Politécnica Nacional | TAD Manuales: Arreglos, TablaHash, ListaSimple, ListaDoble y ListaCircular");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(new Color(203, 213, 225));

        panelTitulo.add(lblTitulo);
        panelTitulo.add(lblSub);

        JPanel panelKpis = new JPanel(new GridLayout(1, 4, 10, 0));
        panelKpis.setOpaque(false);

        lblKpiUsuarios = new JLabel("0", SwingConstants.CENTER);
        lblKpiSolicitudes = new JLabel("0", SwingConstants.CENTER);
        lblKpiPendientes = new JLabel("0", SwingConstants.CENTER);
        lblKpiDependencias = new JLabel("0", SwingConstants.CENTER);

        panelKpis.add(crearTarjetaKpi("Usuarios", lblKpiUsuarios));
        panelKpis.add(crearTarjetaKpi("Solicitudes", lblKpiSolicitudes));
        panelKpis.add(crearTarjetaKpi("Pendientes", lblKpiPendientes));
        panelKpis.add(crearTarjetaKpi("Dependencias", lblKpiDependencias));

        contenedor.add(panelTitulo, BorderLayout.WEST);
        contenedor.add(panelKpis, BorderLayout.EAST);
        return contenedor;
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(new Color(34, 74, 134));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(66, 109, 173), 1),
                new EmptyBorder(6, 14, 6, 14)));

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblValor.setForeground(Color.WHITE);

        JLabel lblTit = new JLabel(titulo, SwingConstants.CENTER);
        lblTit.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblTit.setForeground(new Color(203, 213, 225));

        card.add(lblValor, BorderLayout.CENTER);
        card.add(lblTit, BorderLayout.SOUTH);
        return card;
    }

    // =========================================================================
    // PESTAÑA 1: PORTAL ESTUDIANTE
    // =========================================================================

    private JPanel crearPanelEstudiante() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // --- Sección superior: Formulario + Consulta Hash O(1) ---
        JPanel panelSuperior = new JPanel(new GridLayout(1, 2, 14, 0));
        panelSuperior.setOpaque(false);

        JPanel panelCrear = crearPanelConTitulo("Registrar Nueva Solicitud (Solo Estudiantes — RN-01)");
        panelCrear.setLayout(new GridBagLayout());
        GridBagConstraints gbc = crearGbcBase();

        txtEstIdUsuario = new JTextField("1720001111");
        cmbEstDependencia = new JComboBox<>();
        cargarComboDependencias(cmbEstDependencia);
        txtEstTramite = new JTextField();
        cmbEstPrioridad = new JComboBox<>(new String[]{
                "1 - Alta (Urgente)", "2 - Media", "3 - Normal"
        });

        agregarFilaFormulario(panelCrear, gbc, 0, "ID / Cédula Estudiante:", txtEstIdUsuario);
        agregarFilaFormulario(panelCrear, gbc, 1, "Dependencia:", cmbEstDependencia);
        agregarFilaFormulario(panelCrear, gbc, 2, "Tipo de Trámite:", txtEstTramite);
        agregarFilaFormulario(panelCrear, gbc, 3, "Prioridad:", cmbEstPrioridad);

        JButton btnCrearSol = crearBoton("Registrar Solicitud", COLOR_EXITO);
        btnCrearSol.addActionListener(e -> accionCrearSolicitud());

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 4, 6);
        panelCrear.add(btnCrearSol, gbc);

        JPanel panelConsultar = crearPanelConTitulo("Consultar Estado de Solicitud (Tabla Hash O(1))");
        panelConsultar.setLayout(new BorderLayout(8, 8));

        JPanel barraConsulta = new JPanel(new BorderLayout(8, 0));
        barraConsulta.setOpaque(false);
        txtEstBuscarSol = new JTextField("SOL-00001");
        JButton btnBuscarHash = crearBoton("Buscar O(1)", COLOR_ACENTO);
        btnBuscarHash.addActionListener(e -> accionBuscarHashEstudiante());

        barraConsulta.add(new JLabel("ID Solicitud:"), BorderLayout.WEST);
        barraConsulta.add(txtEstBuscarSol, BorderLayout.CENTER);
        barraConsulta.add(btnBuscarHash, BorderLayout.EAST);

        txtEstDetalleSol = new JTextArea(8, 30);
        txtEstDetalleSol.setEditable(false);
        txtEstDetalleSol.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtEstDetalleSol.setBackground(new Color(248, 250, 252));
        txtEstDetalleSol.setBorder(new EmptyBorder(10, 10, 10, 10));
        txtEstDetalleSol.setText("Ingrese un código (ej. SOL-00001) y presione 'Buscar O(1)'.");

        panelConsultar.add(barraConsulta, BorderLayout.NORTH);
        panelConsultar.add(new JScrollPane(txtEstDetalleSol), BorderLayout.CENTER);

        panelSuperior.add(panelCrear);
        panelSuperior.add(panelConsultar);

        // --- Sección inferior: Historial de solicitudes del estudiante (RF-02) ---
        JPanel panelHistorial = crearPanelConTitulo("Historial de Mis Solicitudes (RF-02)");
        panelHistorial.setLayout(new BorderLayout(8, 8));
        panelHistorial.setPreferredSize(new Dimension(0, 270));

        JPanel barraHistorial = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        barraHistorial.setOpaque(false);

        txtEstHistorialId = new JTextField("1720001111", 14);
        JButton btnVerHistorial = crearBoton("Ver Historial", COLOR_PRIMARIO);
        btnVerHistorial.addActionListener(e -> accionConsultarHistorialEstudiante(true));

        btnEstCancelarSol = crearBoton("Cancelar Seleccionada (Solo PENDIENTE)", COLOR_PELIGRO);
        btnEstCancelarSol.setEnabled(false);
        btnEstCancelarSol.addActionListener(e -> accionCancelarSolicitudEstudiante());

        lblEstResumenHistorial = new JLabel("Mostrando solicitudes del estudiante.");
        lblEstResumenHistorial.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblEstResumenHistorial.setForeground(new Color(71, 85, 105));

        barraHistorial.add(new JLabel("ID Estudiante:"));
        barraHistorial.add(txtEstHistorialId);
        barraHistorial.add(btnVerHistorial);
        barraHistorial.add(btnEstCancelarSol);
        barraHistorial.add(Box.createHorizontalStrut(8));
        barraHistorial.add(lblEstResumenHistorial);

        modeloTablaHistorialEst = new DefaultTableModel(
                new String[]{"ID Solicitud", "Dependencia", "Trámite", "Prioridad", "Estado", "Fecha Registro"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaHistorialEst = new JTable(modeloTablaHistorialEst);
        tablaHistorialEst.setRowHeight(24);
        tablaHistorialEst.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaHistorialEst.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaHistorialEst.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorPrioridad());
        tablaHistorialEst.getColumnModel().getColumn(4).setCellRenderer(new RenderizadorEstado());
        tablaHistorialEst.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarBotonCancelarEstudiante();
            }
        });

        panelHistorial.add(barraHistorial, BorderLayout.NORTH);
        panelHistorial.add(new JScrollPane(tablaHistorialEst), BorderLayout.CENTER);

        panel.add(panelSuperior, BorderLayout.CENTER);
        panel.add(panelHistorial, BorderLayout.SOUTH);
        return panel;
    }

    private void accionCrearSolicitud() {
        String idEst = txtEstIdUsuario.getText().trim();
        String tramite = txtEstTramite.getText().trim();
        Dependencia dep = (Dependencia) cmbEstDependencia.getSelectedItem();
        int prioridad = cmbEstPrioridad.getSelectedIndex() + 1;

        if (idEst.isEmpty() || tramite.isEmpty() || dep == null) {
            mostrarAdvertencia("Complete el ID de estudiante, la dependencia y el tipo de trámite.");
            return;
        }

        Usuario u = gestorUsuarios.buscarPorId(idEst);
        if (u == null) {
            mostrarError("El usuario con ID '" + idEst + "' no está registrado en el sistema.");
            return;
        }
        if (!(u instanceof Estudiante)) {
            mostrarError("Regla RN-01: El ID '" + idEst + "' pertenece a rol " + u.getRol()
                    + ". Solo usuarios con rol ESTUDIANTE pueden registrar solicitudes.");
            return;
        }

        Solicitud creada = gestorSolicitudes.crearSolicitud(idEst, dep.getIdDependencia(), tramite, prioridad);
        if (creada == null) {
            mostrarError("No se pudo registrar la solicitud. Verifique los parámetros.");
            return;
        }

        txtEstTramite.setText("");
        txtEstBuscarSol.setText(creada.getIdSolicitud());
        txtEstHistorialId.setText(idEst);
        eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
        refrescarTodo();
        mostrarDetalleSolicitud(creada, -1);
        JOptionPane.showMessageDialog(this,
                "Solicitud registrada con éxito.\nCódigo asignado: " + creada.getIdSolicitud(),
                "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
    }

    private void accionBuscarHashEstudiante() {
        String idSol = txtEstBuscarSol.getText().trim().toUpperCase();
        if (idSol.isEmpty()) {
            mostrarAdvertencia("Ingrese un ID de solicitud.");
            return;
        }
        long t0 = System.nanoTime();
        Solicitud s = gestorSolicitudes.buscarPorHash(idSol);
        long dtNs = System.nanoTime() - t0;

        if (s == null) {
            txtEstDetalleSol.setText("No se encontró ninguna solicitud con el código: " + idSol
                    + String.format("%nTiempo de búsqueda Hash: %.3f µs", dtNs / 1000.0));
        } else {
            mostrarDetalleSolicitud(s, dtNs);
        }
    }

    private void accionConsultarHistorialEstudiante(boolean mostrarAlertas) {
        String idEst = txtEstHistorialId.getText().trim();
        modeloTablaHistorialEst.setRowCount(0);
        btnEstCancelarSol.setEnabled(false);

        if (idEst.isEmpty()) {
            lblEstResumenHistorial.setText("Ingrese un ID de estudiante.");
            if (mostrarAlertas) {
                mostrarAdvertencia("Ingrese el ID del estudiante para consultar su historial.");
            }
            return;
        }

        Usuario u = gestorUsuarios.buscarPorId(idEst);
        if (u == null) {
            lblEstResumenHistorial.setText("Usuario no registrado: " + idEst);
            if (mostrarAlertas) {
                mostrarError("No existe ningún usuario registrado con ID: " + idEst);
            }
            return;
        }
        if (!(u instanceof Estudiante)) {
            lblEstResumenHistorial.setText("El ID " + idEst + " no corresponde a un estudiante (RN-01).");
            if (mostrarAlertas) {
                mostrarAdvertencia("Regla RN-01: El ID '" + idEst + "' pertenece a rol " + u.getRol() + ".");
            }
            return;
        }

        ArregloDinamico<Solicitud> todas = gestorSolicitudes.listarDesdeListaSimple();
        int encontradas = 0;
        for (int i = 0; i < todas.getTamano(); i++) {
            Solicitud s = todas.obtener(i);
            if (s.getIdEstudiante().equals(idEst)) {
                modeloTablaHistorialEst.addRow(new Object[]{
                        s.getIdSolicitud(),
                        s.getIdDependencia(),
                        s.getTipoTramite(),
                        textoPrioridad(s.getPrioridad()),
                        s.getEstado(),
                        formatoFecha.format(new Date(s.getFechaRegistro()))
                });
                encontradas++;
            }
        }
        lblEstResumenHistorial.setText(u.getNombre() + " — " + encontradas + " solicitud(es) registrada(s) [ListaSimple].");
    }

    private void actualizarBotonCancelarEstudiante() {
        int fila = tablaHistorialEst.getSelectedRow();
        if (fila < 0) {
            btnEstCancelarSol.setEnabled(false);
            return;
        }
        String estado = (String) modeloTablaHistorialEst.getValueAt(fila, 4);
        btnEstCancelarSol.setEnabled("PENDIENTE".equals(estado));
    }

    private void accionCancelarSolicitudEstudiante() {
        int fila = tablaHistorialEst.getSelectedRow();
        if (fila < 0) {
            mostrarAdvertencia("Seleccione una solicitud de su historial.");
            return;
        }
        String idSol = (String) modeloTablaHistorialEst.getValueAt(fila, 0);
        Solicitud s = gestorSolicitudes.buscarPorHash(idSol);
        if (s == null) {
            mostrarError("No se encontró la solicitud " + idSol + ".");
            return;
        }
        if (!esTransicionValida(s.getEstado(), "CANCELADA")) {
            mostrarError("Regla RN-06: Solo se pueden cancelar solicitudes en estado PENDIENTE "
                    + "(estado actual: " + s.getEstado() + ").");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Desea cancelar la solicitud " + idSol + "?",
                "Confirmar Cancelación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            gestorSolicitudes.actualizarEstado(idSol, "CANCELADA");
            eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
            refrescarTodo();
            mostrarDetalleSolicitud(s, -1);
        }
    }

    private void mostrarDetalleSolicitud(Solicitud s, long dtNs) {
        Usuario u = gestorUsuarios.buscarPorId(s.getIdEstudiante());
        Dependencia d = gestorSolicitudes.buscarDependencia(s.getIdDependencia());

        StringBuilder sb = new StringBuilder();
        sb.append("=============================================\n");
        sb.append("           DETALLE DE LA SOLICITUD           \n");
        sb.append("=============================================\n");
        sb.append("Código       : ").append(s.getIdSolicitud()).append("\n");
        sb.append("Estado       : ").append(s.getEstado()).append("\n");
        sb.append("Prioridad    : ").append(textoPrioridad(s.getPrioridad())).append("\n");
        sb.append("Trámite      : ").append(s.getTipoTramite()).append("\n");
        sb.append("Estudiante   : ").append(s.getIdEstudiante())
                .append(u != null ? " (" + u.getNombre() + ")" : "").append("\n");
        sb.append("Dependencia  : ").append(d != null ? d.toString() : s.getIdDependencia()).append("\n");
        sb.append("Registrada   : ").append(formatoFecha.format(new Date(s.getFechaRegistro()))).append("\n");
        if (dtNs >= 0) {
            sb.append("---------------------------------------------\n");
            sb.append(String.format("Tiempo TablaHash.buscar(): %.3f µs%n", dtNs / 1000.0));
        }
        txtEstDetalleSol.setText(sb.toString());
    }

    // =========================================================================
    // PESTAÑA 2: GESTIÓN DE SOLICITUDES (PERSONAL DE ATENCIÓN)
    // =========================================================================

    private JPanel crearPanelSolicitudes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // --- Barra superior: búsqueda y ordenamiento ---
        JPanel barraSuperior = new JPanel(new GridLayout(2, 1, 0, 8));
        barraSuperior.setOpaque(false);

        JPanel filaBusqueda = crearPanelConTitulo("Búsqueda y Ordenamiento de Solicitudes (RF-03 / RF-04 / ListaSimple)");
        filaBusqueda.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        txtPerBuscarSol = new JTextField(12);
        cmbPerMetodoBusqueda = new JComboBox<>(new String[]{
                "Tabla Hash O(1)",
                "Búsqueda Binaria O(log n)",
                "Búsqueda Lineal O(n)",
                "Lista Simple O(n)"
        });
        JButton btnBuscar = crearBoton("Buscar", COLOR_ACENTO);
        btnBuscar.addActionListener(e -> accionBuscarPersonal());

        JButton btnQuickSort = crearBoton("Ordenar ID (QuickSort)", COLOR_PRIMARIO);
        btnQuickSort.addActionListener(e -> accionOrdenarQuickSort());

        JButton btnInsertion = crearBoton("Ordenar Prioridad (Insertion)", COLOR_PRIMARIO);
        btnInsertion.addActionListener(e -> accionOrdenarInsertion());

        btnPerAsignarVentanilla = crearBoton("Asignar Ventanilla (Round-Robin)", COLOR_EXITO);
        btnPerAsignarVentanilla.setEnabled(false);
        btnPerAsignarVentanilla.addActionListener(e -> accionAsignarVentanillaDesdeTabla());

        btnPerEliminarSolicitud = crearBoton("Eliminar", COLOR_PELIGRO);
        btnPerEliminarSolicitud.setEnabled(false);
        btnPerEliminarSolicitud.addActionListener(e -> accionEliminarSolicitudPersonal());

        filaBusqueda.add(new JLabel("ID:"));
        filaBusqueda.add(txtPerBuscarSol);
        filaBusqueda.add(new JLabel("Método:"));
        filaBusqueda.add(cmbPerMetodoBusqueda);
        filaBusqueda.add(btnBuscar);
        filaBusqueda.add(Box.createHorizontalStrut(6));
        filaBusqueda.add(btnQuickSort);
        filaBusqueda.add(btnInsertion);
        filaBusqueda.add(btnPerAsignarVentanilla);
        filaBusqueda.add(btnPerEliminarSolicitud);

        lblPerEstadoOperacion = new JLabel("Listo. Seleccione una fila para gestionar estado (RN-06), prioridad, ventanilla rotativa o eliminación.");
        lblPerEstadoOperacion.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblPerEstadoOperacion.setForeground(new Color(51, 65, 85));
        lblPerEstadoOperacion.setBorder(new EmptyBorder(0, 4, 0, 4));

        barraSuperior.add(filaBusqueda);
        barraSuperior.add(lblPerEstadoOperacion);

        // --- Centro: Tabla de solicitudes ---
        modeloTablaSolicitudes = new DefaultTableModel(
                new String[]{"ID Solicitud", "ID Estudiante", "Dependencia", "Trámite", "Prioridad", "Estado", "Fecha Registro"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaSolicitudes = new JTable(modeloTablaSolicitudes);
        tablaSolicitudes.setRowHeight(26);
        tablaSolicitudes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaSolicitudes.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaSolicitudes.getColumnModel().getColumn(4).setCellRenderer(new RenderizadorPrioridad());
        tablaSolicitudes.getColumnModel().getColumn(5).setCellRenderer(new RenderizadorEstado());
        tablaSolicitudes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                actualizarControlesSolicitudSeleccionada();
            }
        });

        // --- Pie: Transiciones RN-06 y modificación de prioridad RF-02 ---
        JPanel barraInferior = new JPanel(new GridLayout(1, 2, 12, 0));
        barraInferior.setOpaque(false);

        JPanel panelEstado = crearPanelConTitulo("Ciclo de Vida de Solicitud (RN-06)");
        panelEstado.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        lblPerEstadoActual = new JLabel("Sin selección");
        lblPerEstadoActual.setFont(new Font("SansSerif", Font.BOLD, 12));
        cmbPerNuevoEstado = new JComboBox<>();
        cmbPerNuevoEstado.setPreferredSize(new Dimension(145, 28));
        btnCambiarEstado = crearBoton("Aplicar Transición", COLOR_EXITO);
        btnCambiarEstado.addActionListener(e -> accionActualizarEstado());

        panelEstado.add(new JLabel("Actual:"));
        panelEstado.add(lblPerEstadoActual);
        panelEstado.add(new JLabel("→ Siguiente:"));
        panelEstado.add(cmbPerNuevoEstado);
        panelEstado.add(btnCambiarEstado);

        JPanel panelPrioridad = crearPanelConTitulo("Modificar Prioridad de Solicitud Activa (RF-02 / RN-02)");
        panelPrioridad.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        cmbPerNuevaPrioridad = new JComboBox<>(new String[]{
                "1 - Alta (Urgente)", "2 - Media", "3 - Normal"
        });
        btnCambiarPrioridad = crearBoton("Actualizar Prioridad", COLOR_ADVERTENCIA);
        btnCambiarPrioridad.addActionListener(e -> accionActualizarPrioridad());

        panelPrioridad.add(new JLabel("Nueva Prioridad:"));
        panelPrioridad.add(cmbPerNuevaPrioridad);
        panelPrioridad.add(btnCambiarPrioridad);

        barraInferior.add(panelEstado);
        barraInferior.add(panelPrioridad);

        panel.add(barraSuperior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaSolicitudes), BorderLayout.CENTER);
        panel.add(barraInferior, BorderLayout.SOUTH);
        return panel;
    }

    private boolean esTransicionValida(String estadoActual, String estadoDestino) {
        if (estadoActual == null || estadoDestino == null) {
            return false;
        }
        return switch (estadoActual) {
            case "PENDIENTE" -> "EN_ATENCION".equals(estadoDestino) || "CANCELADA".equals(estadoDestino);
            case "EN_ATENCION" -> "FINALIZADA".equals(estadoDestino);
            default -> false;
        };
    }

    private String[] obtenerTransicionesPermitidas(String estadoActual) {
        if ("PENDIENTE".equals(estadoActual)) {
            return new String[]{"EN_ATENCION", "CANCELADA"};
        }
        if ("EN_ATENCION".equals(estadoActual)) {
            return new String[]{"FINALIZADA"};
        }
        return new String[0];
    }

    private void actualizarControlesSolicitudSeleccionada() {
        int fila = tablaSolicitudes.getSelectedRow();
        cmbPerNuevoEstado.removeAllItems();

        if (fila < 0) {
            lblPerEstadoActual.setText("Sin selección");
            cmbPerNuevoEstado.setEnabled(false);
            btnCambiarEstado.setEnabled(false);
            cmbPerNuevaPrioridad.setEnabled(false);
            btnCambiarPrioridad.setEnabled(false);
            btnPerAsignarVentanilla.setEnabled(false);
            btnPerEliminarSolicitud.setEnabled(false);
            return;
        }

        String idSol = (String) modeloTablaSolicitudes.getValueAt(fila, 0);
        Solicitud s = gestorSolicitudes.buscarPorHash(idSol);
        if (s == null) {
            return;
        }

        String estadoActual = s.getEstado();
        lblPerEstadoActual.setText(estadoActual);

        String[] permitidos = obtenerTransicionesPermitidas(estadoActual);
        for (String est : permitidos) {
            cmbPerNuevoEstado.addItem(est);
        }

        boolean esActiva = permitidos.length > 0;
        cmbPerNuevoEstado.setEnabled(esActiva);
        btnCambiarEstado.setEnabled(esActiva);

        int idxPrio = Math.max(0, Math.min(2, s.getPrioridad() - 1));
        cmbPerNuevaPrioridad.setSelectedIndex(idxPrio);
        cmbPerNuevaPrioridad.setEnabled(esActiva);
        btnCambiarPrioridad.setEnabled(esActiva);

        btnPerAsignarVentanilla.setEnabled("PENDIENTE".equals(estadoActual));
        btnPerEliminarSolicitud.setEnabled(true);
    }

    private void accionBuscarPersonal() {
        String idSol = txtPerBuscarSol.getText().trim().toUpperCase();
        if (idSol.isEmpty()) {
            mostrarAdvertencia("Ingrese un ID de solicitud (ej. SOL-00001).");
            return;
        }

        int metodo = cmbPerMetodoBusqueda.getSelectedIndex();
        long t0 = System.nanoTime();
        Solicitud resultado;
        String nombreMetodo;

        if (metodo == 0) {
            resultado = gestorSolicitudes.buscarPorHash(idSol);
            nombreMetodo = "Tabla Hash O(1)";
        } else if (metodo == 1) {
            resultado = gestorSolicitudes.buscarBinaria(idSol);
            nombreMetodo = "Búsqueda Binaria O(log n)";
            refrescarTablaSolicitudes();
        } else if (metodo == 2) {
            resultado = gestorSolicitudes.buscarLineal(idSol);
            nombreMetodo = "Búsqueda Lineal O(n)";
        } else {
            resultado = gestorSolicitudes.buscarEnListaSimple(idSol);
            nombreMetodo = "Lista Simple O(n)";
        }
        long dtNs = System.nanoTime() - t0;

        if (resultado == null) {
            lblPerEstadoOperacion.setText(String.format(
                    "[%s] No se encontró '%s' (%.3f µs).", nombreMetodo, idSol, dtNs / 1000.0));
            mostrarAdvertencia("Solicitud no encontrada: " + idSol);
            return;
        }

        seleccionarSolicitudEnTabla(resultado.getIdSolicitud());
        lblPerEstadoOperacion.setText(String.format(
                "[%s] Encontrada %s en %.3f µs | Estado: %s | Prioridad: %s",
                nombreMetodo, resultado.getIdSolicitud(), dtNs / 1000.0,
                resultado.getEstado(), textoPrioridad(resultado.getPrioridad())));
    }

    private void accionOrdenarQuickSort() {
        long t0 = System.nanoTime();
        gestorSolicitudes.ordenarPorIdQuickSort();
        long dtNs = System.nanoTime() - t0;
        refrescarTablaSolicitudes();
        actualizarControlesSolicitudSeleccionada();
        lblPerEstadoOperacion.setText(String.format(
                "Solicitudes ordenadas por ID mediante QuickSort en %.3f µs.", dtNs / 1000.0));
    }

    private void accionOrdenarInsertion() {
        long t0 = System.nanoTime();
        gestorSolicitudes.ordenarPorPrioridadInsertionSort();
        long dtNs = System.nanoTime() - t0;
        refrescarTablaSolicitudes();
        actualizarControlesSolicitudSeleccionada();
        lblPerEstadoOperacion.setText(String.format(
                "Solicitudes ordenadas por Prioridad (1->3) mediante Insertion Sort en %.3f µs.", dtNs / 1000.0));
    }

    private void accionAsignarVentanillaDesdeTabla() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) {
            mostrarAdvertencia("Seleccione una solicitud en estado PENDIENTE.");
            return;
        }
        String idSol = (String) modeloTablaSolicitudes.getValueAt(fila, 0);
        Solicitud s = gestorSolicitudes.buscarPorHash(idSol);
        if (s == null || !"PENDIENTE".equals(s.getEstado())) {
            mostrarError("Solo se puede asignar ventanilla a solicitudes en estado PENDIENTE.");
            return;
        }

        Ventanilla asignada = gestorSolicitudes.asignarVentanillaRotativa(idSol);
        if (asignada == null) {
            mostrarError("No se encontró una ventanilla disponible para " + s.getIdDependencia() + ".");
            return;
        }

        eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
        refrescarTodo();
        seleccionarSolicitudEnTabla(idSol);
        lblPerEstadoOperacion.setText("Asignación Round-Robin: " + idSol + " → "
                + asignada.getIdDependencia() + " Ventanilla #" + asignada.getNumero() + " (EN_ATENCION).");
    }

    private void accionEliminarSolicitudPersonal() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) {
            mostrarAdvertencia("Seleccione una solicitud de la tabla.");
            return;
        }
        String idSol = (String) modeloTablaSolicitudes.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar permanentemente la solicitud " + idSol
                        + " de TablaHash, ArregloDinamico y ListaSimple?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (gestorSolicitudes.eliminarSolicitud(idSol)) {
                eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
                refrescarTodo();
                lblPerEstadoOperacion.setText("Solicitud " + idSol + " eliminada de todas las estructuras.");
            } else {
                mostrarError("No se pudo eliminar la solicitud " + idSol + ".");
            }
        }
    }

    private void accionActualizarEstado() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) {
            mostrarAdvertencia("Seleccione una solicitud de la tabla.");
            return;
        }
        String idSol = (String) modeloTablaSolicitudes.getValueAt(fila, 0);
        String nuevoEstado = (String) cmbPerNuevoEstado.getSelectedItem();
        Solicitud s = gestorSolicitudes.buscarPorHash(idSol);

        if (s == null || nuevoEstado == null) {
            mostrarError("No existen transiciones válidas para esta solicitud.");
            return;
        }
        if (!esTransicionValida(s.getEstado(), nuevoEstado)) {
            mostrarError("Transición inválida según RN-06: " + s.getEstado() + " -> " + nuevoEstado + ".");
            return;
        }

        if (gestorSolicitudes.actualizarEstado(idSol, nuevoEstado)) {
            eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
            refrescarTodo();
            seleccionarSolicitudEnTabla(idSol);
            lblPerEstadoOperacion.setText("Estado de " + idSol + " actualizado a " + nuevoEstado + " (RN-06).");
        } else {
            mostrarError("No se pudo actualizar el estado de " + idSol + ".");
        }
    }

    private void accionActualizarPrioridad() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) {
            mostrarAdvertencia("Seleccione una solicitud de la tabla.");
            return;
        }
        String idSol = (String) modeloTablaSolicitudes.getValueAt(fila, 0);
        Solicitud s = gestorSolicitudes.buscarPorHash(idSol);
        if (s == null) {
            mostrarError("No se encontró la solicitud " + idSol + ".");
            return;
        }
        if ("FINALIZADA".equals(s.getEstado()) || "CANCELADA".equals(s.getEstado())) {
            mostrarError("No se puede modificar la prioridad de una solicitud en estado " + s.getEstado() + ".");
            return;
        }

        int nuevaPrioridad = cmbPerNuevaPrioridad.getSelectedIndex() + 1;
        if (nuevaPrioridad < 1 || nuevaPrioridad > 3) {
            mostrarError("Prioridad fuera del rango permitido (1 a 3).");
            return;
        }

        if (gestorSolicitudes.actualizarPrioridad(idSol, nuevaPrioridad)) {
            eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
            refrescarTodo();
            seleccionarSolicitudEnTabla(idSol);
            lblPerEstadoOperacion.setText("Prioridad de " + idSol + " actualizada a " + textoPrioridad(nuevaPrioridad) + ".");
        }
    }

    private void seleccionarSolicitudEnTabla(String idSol) {
        for (int i = 0; i < modeloTablaSolicitudes.getRowCount(); i++) {
            if (idSol.equals(modeloTablaSolicitudes.getValueAt(i, 0))) {
                tablaSolicitudes.setRowSelectionInterval(i, i);
                tablaSolicitudes.scrollRectToVisible(tablaSolicitudes.getCellRect(i, 0, true));
                actualizarControlesSolicitudSeleccionada();
                return;
            }
        }
    }

    // =========================================================================
    // PESTAÑA 3: USUARIOS Y DEPENDENCIAS
    // =========================================================================

    private JPanel crearPanelUsuarios() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // --- Izquierda: Registro de Usuario ---
        JPanel panelForm = crearPanelConTitulo("Registrar Usuario (RN-03 Unicidad)");
        panelForm.setPreferredSize(new Dimension(360, 0));
        panelForm.setLayout(new GridBagLayout());
        GridBagConstraints gbc = crearGbcBase();

        cmbUsrRol = new JComboBox<>(new String[]{"ESTUDIANTE", "PERSONAL"});
        txtUsrId = new JTextField();
        txtUsrNombre = new JTextField();
        txtUsrCorreo = new JTextField();
        lblUsrExtra1 = new JLabel("Carrera:");
        txtUsrExtra1 = new JTextField();
        lblUsrExtra2 = new JLabel("Semestre:");
        txtUsrExtra2 = new JTextField();
        cmbUsrDepAsignada = new JComboBox<>();
        cargarComboDependencias(cmbUsrDepAsignada);

        cardExtra2 = new CardLayout();
        panelExtra2Contenedor = new JPanel(cardExtra2);
        panelExtra2Contenedor.setOpaque(false);
        panelExtra2Contenedor.add(txtUsrExtra2, "ESTUDIANTE");
        panelExtra2Contenedor.add(cmbUsrDepAsignada, "PERSONAL");

        cmbUsrRol.addActionListener(e -> actualizarCamposRol());

        agregarFilaFormulario(panelForm, gbc, 0, "Rol:", cmbUsrRol);
        agregarFilaFormulario(panelForm, gbc, 1, "Cédula / ID:", txtUsrId);
        agregarFilaFormulario(panelForm, gbc, 2, "Nombre:", txtUsrNombre);
        agregarFilaFormulario(panelForm, gbc, 3, "Correo:", txtUsrCorreo);

        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0;
        panelForm.add(lblUsrExtra1, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(txtUsrExtra1, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        panelForm.add(lblUsrExtra2, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(panelExtra2Contenedor, gbc);

        JButton btnRegistrarUsr = crearBoton("Registrar Usuario", COLOR_EXITO);
        btnRegistrarUsr.addActionListener(e -> accionRegistrarUsuario());

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 6, 6);
        panelForm.add(btnRegistrarUsr, gbc);

        gbc.gridy = 7; gbc.weighty = 1.0;
        panelForm.add(Box.createVerticalGlue(), gbc);

        // --- Derecha: Tabla de Usuarios + Catálogo de Dependencias ---
        JPanel panelDerecho = new JPanel(new BorderLayout(0, 10));
        panelDerecho.setOpaque(false);

        JPanel panelTablaUsr = crearPanelConTitulo("Usuarios Registrados (TablaHash + ArregloDinamico)");
        panelTablaUsr.setLayout(new BorderLayout(8, 8));

        JPanel barraUsr = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        barraUsr.setOpaque(false);
        txtUsrBuscarId = new JTextField(14);
        JButton btnBuscarUsr = crearBoton("Buscar ID O(1)", COLOR_ACENTO);
        btnBuscarUsr.addActionListener(e -> accionBuscarUsuario());
        JButton btnModCorreo = crearBoton("Modificar Correo", COLOR_PRIMARIO);
        btnModCorreo.addActionListener(e -> accionModificarCorreo());
        JButton btnEliminarUsr = crearBoton("Eliminar", COLOR_PELIGRO);
        btnEliminarUsr.addActionListener(e -> accionEliminarUsuario());

        barraUsr.add(new JLabel("ID:"));
        barraUsr.add(txtUsrBuscarId);
        barraUsr.add(btnBuscarUsr);
        barraUsr.add(btnModCorreo);
        barraUsr.add(btnEliminarUsr);

        modeloTablaUsuarios = new DefaultTableModel(
                new String[]{"ID / Cédula", "Rol", "Nombre", "Correo", "Detalle"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaUsuarios = new JTable(modeloTablaUsuarios);
        tablaUsuarios.setRowHeight(24);
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        panelTablaUsr.add(barraUsr, BorderLayout.NORTH);
        panelTablaUsr.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        // Tabla de Dependencias (ArregloFijo)
        JPanel panelDeps = crearPanelConTitulo("Catálogo Fijo de Dependencias (ArregloFijo — RN-04)");
        panelDeps.setLayout(new BorderLayout());
        panelDeps.setPreferredSize(new Dimension(0, 185));

        modeloTablaDependencias = new DefaultTableModel(
                new String[]{"ID Dependencia", "Nombre", "Ventanillas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tablaDeps = new JTable(modeloTablaDependencias);
        tablaDeps.setRowHeight(22);
        tablaDeps.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        panelDeps.add(new JScrollPane(tablaDeps), BorderLayout.CENTER);

        panelDerecho.add(panelTablaUsr, BorderLayout.CENTER);
        panelDerecho.add(panelDeps, BorderLayout.SOUTH);

        panel.add(panelForm, BorderLayout.WEST);
        panel.add(panelDerecho, BorderLayout.CENTER);
        return panel;
    }

    private void actualizarCamposRol() {
        String rol = (String) cmbUsrRol.getSelectedItem();
        if ("ESTUDIANTE".equals(rol)) {
            lblUsrExtra1.setText("Carrera:");
            lblUsrExtra2.setText("Semestre:");
            cardExtra2.show(panelExtra2Contenedor, "ESTUDIANTE");
        } else {
            lblUsrExtra1.setText("Cargo:");
            lblUsrExtra2.setText("Dependencia:");
            cardExtra2.show(panelExtra2Contenedor, "PERSONAL");
        }
    }

    private void accionRegistrarUsuario() {
        String rol = (String) cmbUsrRol.getSelectedItem();
        String id = txtUsrId.getText().trim();
        String nombre = txtUsrNombre.getText().trim();
        String correo = txtUsrCorreo.getText().trim();
        String extra1 = txtUsrExtra1.getText().trim();

        if (id.isEmpty() || nombre.isEmpty() || correo.isEmpty() || extra1.isEmpty()) {
            mostrarAdvertencia("Complete todos los campos del formulario.");
            return;
        }

        Usuario nuevo;
        if ("ESTUDIANTE".equals(rol)) {
            int semestre;
            try {
                semestre = Integer.parseInt(txtUsrExtra2.getText().trim());
                if (semestre <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                mostrarError("El semestre debe ser un número entero positivo.");
                return;
            }
            nuevo = new Estudiante(id, nombre, correo, extra1, semestre);
        } else {
            Dependencia dep = (Dependencia) cmbUsrDepAsignada.getSelectedItem();
            if (dep == null) {
                mostrarError("Seleccione una dependencia válida.");
                return;
            }
            nuevo = new PersonalAtencion(id, nombre, correo, extra1, dep.getIdDependencia());
        }

        if (!gestorUsuarios.registrarUsuario(nuevo)) {
            mostrarError("Ya existe un usuario registrado con el ID: " + id + " (Regla RN-03).");
            return;
        }

        gestorSolicitudes.getGestorHistorial().registrarEvento(
                "REGISTRAR_USUARIO", id, "[" + nuevo.getRol() + "] " + nombre);
        eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();

        txtUsrId.setText("");
        txtUsrNombre.setText("");
        txtUsrCorreo.setText("");
        txtUsrExtra1.setText("");
        txtUsrExtra2.setText("");
        refrescarTodo();
        JOptionPane.showMessageDialog(this, "Usuario registrado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void accionBuscarUsuario() {
        String id = txtUsrBuscarId.getText().trim();
        if (id.isEmpty()) {
            mostrarAdvertencia("Ingrese el ID del usuario a buscar.");
            return;
        }
        long t0 = System.nanoTime();
        Usuario u = gestorUsuarios.buscarPorId(id);
        long dtNs = System.nanoTime() - t0;

        if (u == null) {
            mostrarAdvertencia("No existe ningún usuario con ID: " + id);
            return;
        }
        for (int i = 0; i < modeloTablaUsuarios.getRowCount(); i++) {
            if (id.equals(modeloTablaUsuarios.getValueAt(i, 0))) {
                tablaUsuarios.setRowSelectionInterval(i, i);
                tablaUsuarios.scrollRectToVisible(tablaUsuarios.getCellRect(i, 0, true));
                break;
            }
        }
        JOptionPane.showMessageDialog(this,
                u + String.format("%n%nTiempo de búsqueda Hash: %.3f µs", dtNs / 1000.0),
                "Usuario Encontrado", JOptionPane.INFORMATION_MESSAGE);
    }

    private void accionModificarCorreo() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila < 0) {
            mostrarAdvertencia("Seleccione un usuario de la tabla.");
            return;
        }
        String id = (String) modeloTablaUsuarios.getValueAt(fila, 0);
        String correoActual = (String) modeloTablaUsuarios.getValueAt(fila, 3);
        String nuevoCorreo = JOptionPane.showInputDialog(this, "Nuevo correo para " + id + ":", correoActual);
        if (nuevoCorreo == null || nuevoCorreo.trim().isEmpty()) return;

        if (gestorUsuarios.modificarCorreo(id, nuevoCorreo.trim())) {
            gestorSolicitudes.getGestorHistorial().registrarEvento(
                    "MODIFICAR_CORREO", id, correoActual + " -> " + nuevoCorreo.trim());
            eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
            refrescarTodo();
        } else {
            mostrarError("No se pudo actualizar el correo.");
        }
    }

    private void accionEliminarUsuario() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila < 0) {
            mostrarAdvertencia("Seleccione un usuario de la tabla.");
            return;
        }
        String id = (String) modeloTablaUsuarios.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar permanentemente al usuario " + id + "?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (gestorUsuarios.eliminarUsuario(id)) {
                gestorSolicitudes.getGestorHistorial().registrarEvento(
                        "ELIMINAR_USUARIO", id, "Usuario eliminado del registro.");
                eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
                refrescarTodo();
            } else {
                mostrarError("No se pudo eliminar al usuario.");
            }
        }
    }

    // =========================================================================
    // PESTAÑA 4: VENTANILLAS ROTATIVAS (ListaCircular — SEMANA 03 / RF-04)
    // =========================================================================

    private JPanel crearPanelVentanillas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // --- Panel superior: Asignación Round-Robin + Filtro de Dependencia ---
        JPanel panelSuperior = new JPanel(new GridLayout(2, 1, 0, 8));
        panelSuperior.setOpaque(false);

        JPanel panelAsignacion = crearPanelConTitulo("Asignación Rotativa Round-Robin (ListaCircular — O(1) — RF-04)");
        panelAsignacion.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));

        cmbVentSolicitudPendiente = new JComboBox<>();
        cmbVentSolicitudPendiente.setPreferredSize(new Dimension(340, 28));

        JButton btnAsignarRotativa = crearBoton("Asignar Siguiente Ventanilla (Round-Robin)", COLOR_EXITO);
        btnAsignarRotativa.addActionListener(e -> accionAsignarVentanillaPanel());

        JButton btnLiberarVentanilla = crearBoton("Liberar Ventanilla Seleccionada", COLOR_ADVERTENCIA);
        btnLiberarVentanilla.addActionListener(e -> accionLiberarVentanillaSeleccionada());

        panelAsignacion.add(new JLabel("Solicitud PENDIENTE:"));
        panelAsignacion.add(cmbVentSolicitudPendiente);
        panelAsignacion.add(btnAsignarRotativa);
        panelAsignacion.add(btnLiberarVentanilla);

        JPanel panelFiltro = crearPanelConTitulo("Inspección del Anillo Circular por Dependencia");
        panelFiltro.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));

        cmbVentDependenciaFiltro = new JComboBox<>();
        cargarComboDependencias(cmbVentDependenciaFiltro);
        cmbVentDependenciaFiltro.addActionListener(e -> refrescarTablaVentanillas());

        lblVentDiagramaAnillo = new JLabel("Anillo: -");
        lblVentDiagramaAnillo.setFont(new Font("Monospaced", Font.BOLD, 12));
        lblVentDiagramaAnillo.setForeground(COLOR_PRIMARIO);

        panelFiltro.add(new JLabel("Dependencia:"));
        panelFiltro.add(cmbVentDependenciaFiltro);
        panelFiltro.add(Box.createHorizontalStrut(12));
        panelFiltro.add(lblVentDiagramaAnillo);

        panelSuperior.add(panelAsignacion);
        panelSuperior.add(panelFiltro);

        // --- Centro: Tabla de ventanillas del anillo seleccionado ---
        modeloTablaVentanillas = new DefaultTableModel(
                new String[]{"Dependencia", "Ventanilla #", "Estado", "Solicitud Actual", "Total Atendidas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaVentanillas = new JTable(modeloTablaVentanillas);
        tablaVentanillas.setRowHeight(28);
        tablaVentanillas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaVentanillas.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaVentanillas.getColumnModel().getColumn(2).setCellRenderer(new RenderizadorEstadoVentanilla());

        // --- Pie: Estado de última operación rotativa ---
        lblVentEstadoAnillo = new JLabel("Seleccione una solicitud PENDIENTE para asignarla equitativamente en la lista circular de su dependencia.");
        lblVentEstadoAnillo.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblVentEstadoAnillo.setForeground(new Color(51, 65, 85));
        lblVentEstadoAnillo.setBorder(new EmptyBorder(4, 4, 2, 4));

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaVentanillas), BorderLayout.CENTER);
        panel.add(lblVentEstadoAnillo, BorderLayout.SOUTH);
        return panel;
    }

    private void accionAsignarVentanillaPanel() {
        String seleccion = (String) cmbVentSolicitudPendiente.getSelectedItem();
        if (seleccion == null || seleccion.startsWith("(")) {
            mostrarAdvertencia("No existen solicitudes en estado PENDIENTE para asignar.");
            return;
        }
        String idSol = seleccion.split(" ")[0].trim();
        Solicitud sol = gestorSolicitudes.buscarPorHash(idSol);
        if (sol == null) {
            mostrarError("No se encontró la solicitud " + idSol + ".");
            return;
        }

        long t0 = System.nanoTime();
        Ventanilla asignada = gestorSolicitudes.asignarVentanillaRotativa(idSol);
        long dtNs = System.nanoTime() - t0;

        if (asignada == null) {
            mostrarError("No fue posible asignar ventanilla para " + sol.getIdDependencia() + ".");
            return;
        }

        // Posicionar el filtro en la dependencia asignada para visualizar la rotación en vivo
        for (int i = 0; i < cmbVentDependenciaFiltro.getItemCount(); i++) {
            Dependencia d = cmbVentDependenciaFiltro.getItemAt(i);
            if (d.getIdDependencia().equals(asignada.getIdDependencia())) {
                cmbVentDependenciaFiltro.setSelectedIndex(i);
                break;
            }
        }

        eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
        refrescarTodo();
        lblVentEstadoAnillo.setText(String.format(
                "[ListaCircular O(1)] %s asignada a %s Ventanilla #%d (%.3f µs) — Atendidas en ventanilla: %d.",
                idSol, asignada.getIdDependencia(), asignada.getNumero(), dtNs / 1000.0, asignada.getTotalAtendidas()));
    }

    private void accionLiberarVentanillaSeleccionada() {
        int fila = tablaVentanillas.getSelectedRow();
        if (fila < 0) {
            mostrarAdvertencia("Seleccione una ventanilla de la tabla para liberarla.");
            return;
        }
        Dependencia dep = (Dependencia) cmbVentDependenciaFiltro.getSelectedItem();
        if (dep == null) return;

        int numVent = (Integer) modeloTablaVentanillas.getValueAt(fila, 1);
        GestorVentanillas gv = gestorSolicitudes.getGestorVentanillas();
        ArregloDinamico<Ventanilla> lista = gv.listarVentanillas(dep.getIdDependencia());

        for (int i = 0; i < lista.getTamano(); i++) {
            Ventanilla v = lista.obtener(i);
            if (v.getNumero() == numVent) {
                if ("LIBRE".equals(v.getEstado())) {
                    mostrarAdvertencia("La Ventanilla #" + numVent + " ya se encuentra LIBRE.");
                    return;
                }
                String solPrevia = v.getIdSolicitudActual();
                v.liberar();
                gestorSolicitudes.getGestorHistorial().registrarEvento(
                        "LIBERAR_VENTANILLA",
                        dep.getIdDependencia() + "-V" + numVent,
                        "Ventanilla liberada (atención previa: " + solPrevia + ")");
                eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
                refrescarTodo();
                lblVentEstadoAnillo.setText("Ventanilla #" + numVent + " de " + dep.getIdDependencia() + " liberada.");
                return;
            }
        }
    }

    private void refrescarComboSolicitudesPendientesVentanilla() {
        cmbVentSolicitudPendiente.removeAllItems();
        ArregloDinamico<Solicitud> todas = gestorSolicitudes.listarDesdeListaSimple();
        int pendientes = 0;
        for (int i = 0; i < todas.getTamano(); i++) {
            Solicitud s = todas.obtener(i);
            if ("PENDIENTE".equals(s.getEstado())) {
                cmbVentSolicitudPendiente.addItem(
                        s.getIdSolicitud() + " [" + s.getIdDependencia() + "] P" + s.getPrioridad() + " — " + s.getTipoTramite());
                pendientes++;
            }
        }
        if (pendientes == 0) {
            cmbVentSolicitudPendiente.addItem("(Sin solicitudes pendientes)");
        }
    }

    private void refrescarTablaVentanillas() {
        modeloTablaVentanillas.setRowCount(0);
        Dependencia dep = (Dependencia) cmbVentDependenciaFiltro.getSelectedItem();
        if (dep == null) return;

        ArregloDinamico<Ventanilla> anillo = gestorSolicitudes.getGestorVentanillas()
                .listarVentanillas(dep.getIdDependencia());
        StringBuilder diagrama = new StringBuilder("Anillo Circular: ");
        for (int i = 0; i < anillo.getTamano(); i++) {
            Ventanilla v = anillo.obtener(i);
            modeloTablaVentanillas.addRow(new Object[]{
                    v.getIdDependencia(),
                    v.getNumero(),
                    v.getEstado(),
                    v.getIdSolicitudActual(),
                    v.getTotalAtendidas()
            });
            diagrama.append("[V").append(v.getNumero()).append("] → ");
        }
        if (anillo.getTamano() > 0) {
            diagrama.append("[V").append(anillo.obtener(0).getNumero()).append("] (cíclico)");
        } else {
            diagrama.append("(vacío)");
        }
        lblVentDiagramaAnillo.setText(diagrama.toString());
    }

    // =========================================================================
    // PESTAÑA 5: HISTORIAL DE OPERACIONES (ListaDoble — SEMANA 03)
    // =========================================================================

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // --- Panel superior: Navegación bidireccional O(1) sobre ListaDoble ---
        JPanel panelNavegador = crearPanelConTitulo("Navegador Bidireccional del Historial (ListaDoble — Cursor O(1))");
        panelNavegador.setLayout(new BorderLayout(8, 8));

        JPanel barraNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        barraNav.setOpaque(false);

        JButton btnInicio = crearBoton("⏮ Más Antiguo", COLOR_PRIMARIO);
        btnInicio.addActionListener(e -> {
            RegistroHistorial r = gestorSolicitudes.getGestorHistorial().irMasAntiguo();
            if (r != null) {
                eventoCursorActual = r;
                actualizarVisorCursorHistorial();
            }
        });

        JButton btnAnterior = crearBoton("◀ Anterior (O(1))", COLOR_ACENTO);
        btnAnterior.addActionListener(e -> {
            RegistroHistorial r = gestorSolicitudes.getGestorHistorial().eventoAnterior();
            if (r != null) {
                eventoCursorActual = r;
                actualizarVisorCursorHistorial();
            } else {
                mostrarAdvertencia("Ya se encuentra en el evento más antiguo de la ListaDoble.");
            }
        });

        JButton btnSiguiente = crearBoton("Siguiente (O(1)) ▶", COLOR_ACENTO);
        btnSiguiente.addActionListener(e -> {
            RegistroHistorial r = gestorSolicitudes.getGestorHistorial().siguienteEvento();
            if (r != null) {
                eventoCursorActual = r;
                actualizarVisorCursorHistorial();
            } else {
                mostrarAdvertencia("Ya se encuentra en el evento más reciente de la ListaDoble.");
            }
        });

        JButton btnFinal = crearBoton("Más Reciente ⏭", COLOR_PRIMARIO);
        btnFinal.addActionListener(e -> {
            RegistroHistorial r = gestorSolicitudes.getGestorHistorial().irMasReciente();
            if (r != null) {
                eventoCursorActual = r;
                actualizarVisorCursorHistorial();
            }
        });

        lblHistContador = new JLabel("Total eventos en ListaDoble: 0");
        lblHistContador.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblHistContador.setForeground(COLOR_PRIMARIO);

        barraNav.add(btnInicio);
        barraNav.add(btnAnterior);
        barraNav.add(btnSiguiente);
        barraNav.add(btnFinal);
        barraNav.add(Box.createHorizontalStrut(14));
        barraNav.add(lblHistContador);

        txtHistEventoActual = new JTextArea(4, 40);
        txtHistEventoActual.setEditable(false);
        txtHistEventoActual.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtHistEventoActual.setBackground(new Color(248, 250, 252));
        txtHistEventoActual.setBorder(new EmptyBorder(8, 10, 8, 10));

        panelNavegador.add(barraNav, BorderLayout.NORTH);
        panelNavegador.add(new JScrollPane(txtHistEventoActual), BorderLayout.CENTER);

        // --- Centro: Tabla completa con selector de recorrido adelante/atrás ---
        JPanel panelTabla = crearPanelConTitulo("Bitácora Completa de Auditoría (Recorrido Adelante / Atrás)");
        panelTabla.setLayout(new BorderLayout(8, 8));

        JPanel barraOrden = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        barraOrden.setOpaque(false);
        cmbHistOrdenRecorrido = new JComboBox<>(new String[]{
                "Más recientes primero (recorrerAtras: Cola → Cabeza)",
                "Orden cronológico (recorrerAdelante: Cabeza → Cola)"
        });
        cmbHistOrdenRecorrido.addActionListener(e -> refrescarTablaHistorialGlobal());

        barraOrden.add(new JLabel("Dirección de recorrido:"));
        barraOrden.add(cmbHistOrdenRecorrido);

        modeloTablaHistorialGlobal = new DefaultTableModel(
                new String[]{"ID Registro", "Fecha / Hora", "Operación", "Entidad", "Detalle"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaHistorialGlobal = new JTable(modeloTablaHistorialGlobal);
        tablaHistorialGlobal.setRowHeight(24);
        tablaHistorialGlobal.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaHistorialGlobal.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        panelTabla.add(barraOrden, BorderLayout.NORTH);
        panelTabla.add(new JScrollPane(tablaHistorialGlobal), BorderLayout.CENTER);

        panel.add(panelNavegador, BorderLayout.NORTH);
        panel.add(panelTabla, BorderLayout.CENTER);
        return panel;
    }

    private void refrescarTablaHistorialGlobal() {
        GestorHistorial gh = gestorSolicitudes.getGestorHistorial();
        lblHistContador.setText("Total eventos en ListaDoble: " + gh.getTotalEventos());

        modeloTablaHistorialGlobal.setRowCount(0);
        ArregloDinamico<RegistroHistorial> lista = (cmbHistOrdenRecorrido.getSelectedIndex() == 0)
                ? gh.listarMasRecientesPrimero()
                : gh.listarCronologico();

        for (int i = 0; i < lista.getTamano(); i++) {
            RegistroHistorial r = lista.obtener(i);
            modeloTablaHistorialGlobal.addRow(new Object[]{
                    r.getIdRegistro(),
                    r.getFechaHora(),
                    r.getTipoOperacion(),
                    r.getIdEntidad(),
                    r.getDetalle()
            });
        }
        actualizarVisorCursorHistorial();
    }

    private void actualizarVisorCursorHistorial() {
        if (eventoCursorActual == null) {
            txtHistEventoActual.setText("No existen eventos registrados en el historial.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("CURSOR ACTUAL EN LISTA DOBLE\n");
        sb.append("ID: ").append(eventoCursorActual.getIdRegistro())
                .append("  |  Fecha/Hora: ").append(eventoCursorActual.getFechaHora())
                .append("  |  Operación: [").append(eventoCursorActual.getTipoOperacion()).append("]\n");
        sb.append("Entidad: ").append(eventoCursorActual.getIdEntidad())
                .append("  |  Detalle: ").append(eventoCursorActual.getDetalle());
        txtHistEventoActual.setText(sb.toString());

        // Resaltar en la tabla el evento apuntado por el cursor
        for (int i = 0; i < modeloTablaHistorialGlobal.getRowCount(); i++) {
            if (eventoCursorActual.getIdRegistro().equals(modeloTablaHistorialGlobal.getValueAt(i, 0))) {
                tablaHistorialGlobal.setRowSelectionInterval(i, i);
                tablaHistorialGlobal.scrollRectToVisible(tablaHistorialGlobal.getCellRect(i, 0, true));
                break;
            }
        }
    }

    // =========================================================================
    // PESTAÑA 6: BENCHMARKS Y PRUEBAS UNITARIAS (SEMANAS 02 Y 03)
    // =========================================================================

    private JPanel crearPanelQA() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelControles = crearPanelConTitulo("Módulo de Evaluación Algorítmica y Verificación (Semanas 02 y 03)");
        panelControles.setLayout(new GridLayout(2, 1, 0, 6));

        JPanel filaSem2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        filaSem2.setOpaque(false);

        btnEjecutarPruebasSem2 = crearBoton("Pruebas Unitarias Sem 02", COLOR_EXITO);
        btnEjecutarPruebasSem2.addActionListener(e -> ejecutarTareaEnConsola(
                "Ejecutando PruebasUnitariasSemana2...",
                PruebasUnitariasSemana2::ejecutarTodas));

        btnEjecutarBenchmarkSem2 = crearBoton("Benchmark Sem 02 (Hash / Orden N=100..50k)", COLOR_ACENTO);
        btnEjecutarBenchmarkSem2.addActionListener(e -> ejecutarTareaEnConsola(
                "Ejecutando BenchmarkSemana2 (puede tardar ~15-30s en Insertion Sort N=50,000)...",
                BenchmarkSemana2::ejecutarPruebasCompletas));

        filaSem2.add(new JLabel("Semana 02:"));
        filaSem2.add(btnEjecutarPruebasSem2);
        filaSem2.add(btnEjecutarBenchmarkSem2);

        JPanel filaSem3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        filaSem3.setOpaque(false);

        btnEjecutarPruebasSem3 = crearBoton("Pruebas Unitarias Sem 03 (Listas)", COLOR_EXITO);
        btnEjecutarPruebasSem3.addActionListener(e -> ejecutarTareaEnConsola(
                "Ejecutando PruebasUnitariasSemana3 (ListaSimple, ListaDoble, ListaCircular)...",
                () -> PruebasUnitariasSemana3.main(new String[0])));

        btnEjecutarBenchmarkSem3 = crearBoton("Benchmark Sem 03 (Listas vs Arreglo N=100..50k)", COLOR_PRIMARIO);
        btnEjecutarBenchmarkSem3.addActionListener(e -> ejecutarTareaEnConsola(
                "Ejecutando BenchmarkSemana3 (Listas Enlazadas vs. ArregloDinamico)...",
                BenchmarkSemana3::ejecutarSuiteCompleta));

        JButton btnLimpiar = crearBoton("Limpiar Consola", new Color(100, 116, 139));
        btnLimpiar.addActionListener(e -> txtConsolaQA.setText(""));

        barraProgresoQA = new JProgressBar();
        barraProgresoQA.setPreferredSize(new Dimension(150, 22));
        barraProgresoQA.setVisible(false);

        filaSem3.add(new JLabel("Semana 03:"));
        filaSem3.add(btnEjecutarPruebasSem3);
        filaSem3.add(btnEjecutarBenchmarkSem3);
        filaSem3.add(Box.createHorizontalStrut(8));
        filaSem3.add(btnLimpiar);
        filaSem3.add(barraProgresoQA);

        panelControles.add(filaSem2);
        panelControles.add(filaSem3);

        txtConsolaQA = new JTextArea();
        txtConsolaQA.setEditable(false);
        txtConsolaQA.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtConsolaQA.setBackground(new Color(15, 23, 42));
        txtConsolaQA.setForeground(new Color(226, 232, 240));
        txtConsolaQA.setCaretColor(Color.WHITE);
        txtConsolaQA.setBorder(new EmptyBorder(12, 12, 12, 12));
        txtConsolaQA.setText("Consola lista. Seleccione una suite de pruebas o benchmark de Semana 02 o Semana 03.\n");

        panel.add(panelControles, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtConsolaQA), BorderLayout.CENTER);
        return panel;
    }

    private void establecerEstadoBotonesQA(boolean habilitado) {
        btnEjecutarPruebasSem2.setEnabled(habilitado);
        btnEjecutarBenchmarkSem2.setEnabled(habilitado);
        btnEjecutarPruebasSem3.setEnabled(habilitado);
        btnEjecutarBenchmarkSem3.setEnabled(habilitado);
    }

    private void ejecutarTareaEnConsola(String mensajeInicio, Runnable tarea) {
        establecerEstadoBotonesQA(false);
        barraProgresoQA.setIndeterminate(true);
        barraProgresoQA.setVisible(true);
        txtConsolaQA.append("\n>>> " + mensajeInicio + "\n");

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                PrintStream salidaOriginal = System.out;
                OutputStream flujoConsola = new OutputStream() {
                    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

                    @Override
                    public void write(int b) {
                        buffer.write(b);
                        if (b == '\n') {
                            volcar();
                        }
                    }

                    @Override
                    public void write(byte[] b, int off, int len) {
                        buffer.write(b, off, len);
                        volcar();
                    }

                    @Override
                    public void flush() {
                        volcar();
                    }

                    private void volcar() {
                        if (buffer.size() == 0) return;
                        String texto = buffer.toString(StandardCharsets.UTF_8);
                        buffer.reset();
                        SwingUtilities.invokeLater(() -> {
                            txtConsolaQA.append(texto);
                            txtConsolaQA.setCaretPosition(txtConsolaQA.getDocument().getLength());
                        });
                    }
                };

                try (PrintStream ps = new PrintStream(flujoConsola, true, StandardCharsets.UTF_8)) {
                    System.setOut(ps);
                    tarea.run();
                    ps.flush();
                } catch (Throwable ex) {
                    SwingUtilities.invokeLater(() ->
                            txtConsolaQA.append("\n[ERROR] " + ex.getClass().getSimpleName() + ": " + ex.getMessage() + "\n"));
                } finally {
                    System.setOut(salidaOriginal);
                }
                return null;
            }

            @Override
            protected void done() {
                barraProgresoQA.setIndeterminate(false);
                barraProgresoQA.setVisible(false);
                establecerEstadoBotonesQA(true);
                txtConsolaQA.append(">>> Proceso finalizado.\n");
            }
        };
        worker.execute();
    }

    // =========================================================================
    // SINCRONIZACIÓN DE TABLAS Y KPIs
    // =========================================================================

    private void refrescarTodo() {
        refrescarTablaSolicitudes();
        refrescarTablaUsuarios();
        refrescarTablaDependencias();
        refrescarComboSolicitudesPendientesVentanilla();
        refrescarTablaVentanillas();
        refrescarTablaHistorialGlobal();
        accionConsultarHistorialEstudiante(false);
        actualizarControlesSolicitudSeleccionada();
        actualizarKpis();
    }

    private void refrescarTablaSolicitudes() {
        modeloTablaSolicitudes.setRowCount(0);
        ArregloDinamico<Solicitud> lista = gestorSolicitudes.obtenerTodas();
        for (int i = 0; i < lista.getTamano(); i++) {
            Solicitud s = lista.obtener(i);
            modeloTablaSolicitudes.addRow(new Object[]{
                    s.getIdSolicitud(),
                    s.getIdEstudiante(),
                    s.getIdDependencia(),
                    s.getTipoTramite(),
                    textoPrioridad(s.getPrioridad()),
                    s.getEstado(),
                    formatoFecha.format(new Date(s.getFechaRegistro()))
            });
        }
    }

    private void refrescarTablaUsuarios() {
        modeloTablaUsuarios.setRowCount(0);
        ArregloDinamico<Usuario> lista = gestorUsuarios.obtenerTodos();
        for (int i = 0; i < lista.getTamano(); i++) {
            Usuario u = lista.obtener(i);
            String detalle = "";
            if (u instanceof Estudiante e) {
                detalle = e.getCarrera() + " — Semestre " + e.getSemestre();
            } else if (u instanceof PersonalAtencion p) {
                detalle = p.getCargo() + " (" + p.getIdDependenciaAsignada() + ")";
            }
            modeloTablaUsuarios.addRow(new Object[]{
                    u.getIdUsuario(), u.getRol(), u.getNombre(), u.getCorreo(), detalle
            });
        }
    }

    private void refrescarTablaDependencias() {
        modeloTablaDependencias.setRowCount(0);
        ArregloFijo<Dependencia> deps = gestorSolicitudes.obtenerDependencias();
        for (int i = 0; i < deps.getTamano(); i++) {
            Dependencia d = deps.obtener(i);
            modeloTablaDependencias.addRow(new Object[]{
                    d.getIdDependencia(), d.getNombre(), d.getNumeroVentanillas()
            });
        }
    }

    private void actualizarKpis() {
        ArregloDinamico<Solicitud> sols = gestorSolicitudes.obtenerTodas();
        int pendientes = 0;
        for (int i = 0; i < sols.getTamano(); i++) {
            if ("PENDIENTE".equals(sols.obtener(i).getEstado())) {
                pendientes++;
            }
        }
        lblKpiUsuarios.setText(String.valueOf(gestorUsuarios.obtenerTodos().getTamano()));
        lblKpiSolicitudes.setText(String.valueOf(sols.getTamano()));
        lblKpiPendientes.setText(String.valueOf(pendientes));
        lblKpiDependencias.setText(String.valueOf(gestorSolicitudes.obtenerDependencias().getTamano()));
    }

    // =========================================================================
    // UTILIDADES VISUALES Y RENDERIZADORES
    // =========================================================================

    private void cargarComboDependencias(JComboBox<Dependencia> combo) {
        combo.removeAllItems();
        ArregloFijo<Dependencia> deps = gestorSolicitudes.obtenerDependencias();
        for (int i = 0; i < deps.getTamano(); i++) {
            combo.addItem(deps.obtener(i));
        }
    }

    private String textoPrioridad(int p) {
        return switch (p) {
            case 1 -> "1 - Alta";
            case 2 -> "2 - Media";
            case 3 -> "3 - Normal";
            default -> String.valueOf(p);
        };
    }

    private JPanel crearPanelConTitulo(String titulo) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(COLOR_BORDE), titulo);
        tb.setTitleFont(new Font("SansSerif", Font.BOLD, 12));
        tb.setTitleColor(COLOR_PRIMARIO);
        p.setBorder(BorderFactory.createCompoundBorder(tb, new EmptyBorder(8, 10, 8, 10)));
        return p;
    }

    private GridBagConstraints crearGbcBase() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void agregarFilaFormulario(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JComponent campo) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.weightx = 0.0;
        panel.add(new JLabel(etiqueta), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        panel.add(campo, gbc);
    }

    private JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(7, 14, 7, 14));
        return btn;
    }

    private void mostrarAdvertencia(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atención", JOptionPane.WARNING_MESSAGE);
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class RenderizadorPrioridad extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            if (!isSelected && value != null) {
                String txt = value.toString();
                if (txt.startsWith("1")) {
                    c.setBackground(new Color(254, 226, 226));
                    c.setForeground(new Color(153, 27, 27));
                } else if (txt.startsWith("2")) {
                    c.setBackground(new Color(254, 243, 199));
                    c.setForeground(new Color(146, 64, 14));
                } else {
                    c.setBackground(new Color(220, 252, 231));
                    c.setForeground(new Color(22, 101, 52));
                }
            }
            return c;
        }
    }

    private static class RenderizadorEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            if (!isSelected && value != null) {
                switch (value.toString()) {
                    case "FINALIZADA" -> {
                        c.setBackground(new Color(220, 252, 231));
                        c.setForeground(new Color(22, 101, 52));
                    }
                    case "EN_ATENCION" -> {
                        c.setBackground(new Color(219, 234, 254));
                        c.setForeground(new Color(30, 64, 175));
                    }
                    case "CANCELADA" -> {
                        c.setBackground(new Color(241, 245, 249));
                        c.setForeground(new Color(100, 116, 139));
                    }
                    default -> {
                        c.setBackground(new Color(255, 247, 237));
                        c.setForeground(new Color(154, 52, 18));
                    }
                }
            }
            return c;
        }
    }

    private static class RenderizadorEstadoVentanilla extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(SwingConstants.CENTER);
            if (!isSelected && value != null) {
                if ("LIBRE".equals(value.toString())) {
                    c.setBackground(new Color(220, 252, 231));
                    c.setForeground(new Color(22, 101, 52));
                } else {
                    c.setBackground(new Color(219, 234, 254));
                    c.setForeground(new Color(30, 64, 175));
                }
            }
            return c;
        }
    }

    /**
     * Punto de entrada para ejecutar la interfaz gráfica de SIGAU v2.0.
     *
     * @param args argumentos de línea de comandos (no utilizados)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // Usa Look & Feel por defecto si Nimbus no está disponible
            }
            new VentanaSIGAU().setVisible(true);
        });
    }
}