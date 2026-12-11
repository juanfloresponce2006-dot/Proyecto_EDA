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
import servicios.ContextoSIGAU;
import servicios.GestorAutenticacion;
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
 * Interfaz grafica Swing de SIGAU v2.1 con Control de Acceso Basado en Roles (RBAC).
 * - Si el usuario autenticado es ESTUDIANTE: solo carga el Portal Estudiante con su ID bloqueado.
 * - Si el usuario autenticado es PERSONAL: carga Gestion de Solicitudes, Usuarios/Dependencias,
 *   Ventanillas (ListaCircular), Historial (ListaDoble) y Benchmarks/Pruebas QA.
 */
public class VentanaSIGAU extends JFrame {

    private static final Color COLOR_PRIMARIO = new Color(24, 58, 107);
    private static final Color COLOR_ACENTO = new Color(37, 99, 235);
    private static final Color COLOR_EXITO = new Color(22, 163, 74);
    private static final Color COLOR_ADVERTENCIA = new Color(217, 119, 6);
    private static final Color COLOR_PELIGRO = new Color(220, 38, 38);
    private static final Color COLOR_FONDO = new Color(244, 246, 250);
    private static final Color COLOR_BORDE = new Color(214, 220, 230);

    private final ContextoSIGAU contexto;
    private final Usuario usuarioActual;
    private final GestorUsuarios gestorUsuarios;
    private final GestorSolicitudes gestorSolicitudes;
    private final SimpleDateFormat formatoFecha = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    // KPIs
    private JLabel lblKpiUsuarios;
    private JLabel lblKpiSolicitudes;
    private JLabel lblKpiPendientes;
    private JLabel lblKpiDependencias;

    // Pestaña Portal Estudiante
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

    // Pestaña Gestión de Solicitudes (Personal)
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

    // Pestaña Usuarios y Dependencias (Personal)
    private JComboBox<String> cmbUsrRol;
    private JTextField txtUsrId;
    private JTextField txtUsrNombre;
    private JTextField txtUsrCorreo;
    private JPasswordField txtUsrContrasena;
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

    // Pestaña Ventanillas (ListaCircular)
    private JComboBox<String> cmbVentSolicitudPendiente;
    private JComboBox<Dependencia> cmbVentDependenciaFiltro;
    private DefaultTableModel modeloTablaVentanillas;
    private JTable tablaVentanillas;
    private JLabel lblVentEstadoAnillo;
    private JLabel lblVentDiagramaAnillo;

    // Pestaña Historial (ListaDoble)
    private JTextArea txtHistEventoActual;
    private JLabel lblHistContador;
    private JComboBox<String> cmbHistOrdenRecorrido;
    private DefaultTableModel modeloTablaHistorialGlobal;
    private JTable tablaHistorialGlobal;
    private RegistroHistorial eventoCursorActual;

    // Pestaña QA
    private JTextArea txtConsolaQA;
    private JButton btnEjecutarPruebasSem2;
    private JButton btnEjecutarBenchmarkSem2;
    private JButton btnEjecutarPruebasSem3;
    private JButton btnEjecutarBenchmarkSem3;
    private JProgressBar barraProgresoQA;

    public VentanaSIGAU(ContextoSIGAU contexto, Usuario usuarioActual) {
        this.contexto = contexto;
        this.usuarioActual = usuarioActual;
        this.gestorUsuarios = contexto.getGestorUsuarios();
        this.gestorSolicitudes = contexto.getGestorSolicitudes();

        configurarVentana();
        inicializarComponentes();
        this.eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
        refrescarTodo();
    }

    private void configurarVentana() {
        setTitle("SIGAU v2.1 — " + usuarioActual.getNombre() + " [" + usuarioActual.getRol() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1040, 700));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(COLOR_FONDO);
    }

    private void inicializarComponentes() {
        add(crearEncabezado(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("SansSerif", Font.BOLD, 13));
        pestanas.setBorder(new EmptyBorder(8, 12, 12, 12));

        if ("ESTUDIANTE".equals(usuarioActual.getRol())) {
            pestanas.addTab("Portal Estudiante", crearPanelEstudiante());
        } else {
            pestanas.addTab("1. Gestión de Solicitudes", crearPanelSolicitudes());
            pestanas.addTab("2. Usuarios y Dependencias", crearPanelUsuarios());
            pestanas.addTab("3. Ventanillas (ListaCircular)", crearPanelVentanillas());
            pestanas.addTab("4. Historial (ListaDoble)", crearPanelHistorial());
            pestanas.addTab("5. Benchmarks y Pruebas QA", crearPanelQA());
        }

        add(pestanas, BorderLayout.CENTER);
    }

    // =========================================================================
    // ENCABEZADO CON SESIÓN ACTIVA Y BOTÓN CERRAR SESIÓN
    // =========================================================================

    private JPanel crearEncabezado() {
        JPanel contenedor = new JPanel(new BorderLayout(16, 8));
        contenedor.setBackground(COLOR_PRIMARIO);
        contenedor.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel panelTitulo = new JPanel(new GridLayout(2, 1, 0, 2));
        panelTitulo.setOpaque(false);

        JLabel lblTitulo = new JLabel("SIGAU v2.1 — Atención Universitaria");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 19));
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblSesion = new JLabel("Sesión activa: " + usuarioActual.getNombre()
                + "  |  ID: " + usuarioActual.getIdUsuario()
                + "  |  Rol: " + usuarioActual.getRol());
        lblSesion.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSesion.setForeground(new Color(203, 213, 225));

        panelTitulo.add(lblTitulo);
        panelTitulo.add(lblSesion);

        JPanel panelDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelDerecha.setOpaque(false);

        lblKpiUsuarios = new JLabel("0", SwingConstants.CENTER);
        lblKpiSolicitudes = new JLabel("0", SwingConstants.CENTER);
        lblKpiPendientes = new JLabel("0", SwingConstants.CENTER);
        lblKpiDependencias = new JLabel("0", SwingConstants.CENTER);

        if ("ESTUDIANTE".equals(usuarioActual.getRol())) {
            panelDerecha.add(crearTarjetaKpi("Mis Solicitudes", lblKpiSolicitudes));
            panelDerecha.add(crearTarjetaKpi("Pendientes", lblKpiPendientes));
            panelDerecha.add(crearTarjetaKpi("Dependencias", lblKpiDependencias));
        } else {
            panelDerecha.add(crearTarjetaKpi("Usuarios", lblKpiUsuarios));
            panelDerecha.add(crearTarjetaKpi("Solicitudes", lblKpiSolicitudes));
            panelDerecha.add(crearTarjetaKpi("Pendientes", lblKpiPendientes));
            panelDerecha.add(crearTarjetaKpi("Dependencias", lblKpiDependencias));
        }

        JButton btnCerrarSesion = crearBoton("Cerrar Sesión", COLOR_PELIGRO);
        btnCerrarSesion.addActionListener(e -> accionCerrarSesion());
        panelDerecha.add(btnCerrarSesion);

        contenedor.add(panelTitulo, BorderLayout.WEST);
        contenedor.add(panelDerecha, BorderLayout.EAST);
        return contenedor;
    }

    private void accionCerrarSesion() {
        contexto.getGestorAutenticacion().cerrarSesion();
        dispose();
        SwingUtilities.invokeLater(() -> new VentanaLogin(contexto).setVisible(true));
    }

    private JPanel crearTarjetaKpi(String titulo, JLabel lblValor) {
        JPanel card = new JPanel(new BorderLayout(0, 2));
        card.setBackground(new Color(34, 74, 134));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(66, 109, 173), 1),
                new EmptyBorder(5, 12, 5, 12)));

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblValor.setForeground(Color.WHITE);

        JLabel lblTit = new JLabel(titulo, SwingConstants.CENTER);
        lblTit.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblTit.setForeground(new Color(203, 213, 225));

        card.add(lblValor, BorderLayout.CENTER);
        card.add(lblTit, BorderLayout.SOUTH);
        return card;
    }

    // =========================================================================
    // PORTAL ESTUDIANTE (AISLADO AL USUARIO DE LA SESIÓN)
    // =========================================================================

    private JPanel crearPanelEstudiante() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelSuperior = new JPanel(new GridLayout(1, 2, 14, 0));
        panelSuperior.setOpaque(false);

        JPanel panelCrear = crearPanelConTitulo("Registrar Nueva Solicitud");
        panelCrear.setLayout(new GridBagLayout());
        GridBagConstraints gbc = crearGbcBase();

        txtEstIdUsuario = new JTextField(usuarioActual.getIdUsuario());
        txtEstIdUsuario.setEditable(false);
        txtEstIdUsuario.setBackground(new Color(241, 245, 249));

        cmbEstDependencia = new JComboBox<>();
        cargarComboDependencias(cmbEstDependencia);
        txtEstTramite = new JTextField();
        cmbEstPrioridad = new JComboBox<>(new String[]{
                "1 - Alta (Urgente)", "2 - Media", "3 - Normal"
        });

        agregarFilaFormulario(panelCrear, gbc, 0, "Mi ID Estudiante:", txtEstIdUsuario);
        agregarFilaFormulario(panelCrear, gbc, 1, "Dependencia:", cmbEstDependencia);
        agregarFilaFormulario(panelCrear, gbc, 2, "Tipo de Trámite:", txtEstTramite);
        agregarFilaFormulario(panelCrear, gbc, 3, "Prioridad:", cmbEstPrioridad);

        JButton btnCrearSol = crearBoton("Registrar Solicitud", COLOR_EXITO);
        btnCrearSol.addActionListener(e -> accionCrearSolicitud());

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 6, 4, 6);
        panelCrear.add(btnCrearSol, gbc);

        JPanel panelConsultar = crearPanelConTitulo("Consultar Estado de Mi Solicitud (Tabla Hash O(1))");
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
        txtEstDetalleSol.setText("Ingrese un código propio (ej. SOL-00001) y presione 'Buscar O(1)'.");

        panelConsultar.add(barraConsulta, BorderLayout.NORTH);
        panelConsultar.add(new JScrollPane(txtEstDetalleSol), BorderLayout.CENTER);

        panelSuperior.add(panelCrear);
        panelSuperior.add(panelConsultar);

        JPanel panelHistorial = crearPanelConTitulo("Historial de Mis Solicitudes (ListaSimple)");
        panelHistorial.setLayout(new BorderLayout(8, 8));
        panelHistorial.setPreferredSize(new Dimension(0, 270));

        JPanel barraHistorial = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        barraHistorial.setOpaque(false);

        txtEstHistorialId = new JTextField(usuarioActual.getIdUsuario(), 14);
        txtEstHistorialId.setEditable(false);
        txtEstHistorialId.setBackground(new Color(241, 245, 249));

        btnEstCancelarSol = crearBoton("Cancelar Seleccionada (Solo PENDIENTE)", COLOR_PELIGRO);
        btnEstCancelarSol.setEnabled(false);
        btnEstCancelarSol.addActionListener(e -> accionCancelarSolicitudEstudiante());

        lblEstResumenHistorial = new JLabel("Mostrando únicamente sus solicitudes.");
        lblEstResumenHistorial.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblEstResumenHistorial.setForeground(new Color(71, 85, 105));

        barraHistorial.add(new JLabel("Mi ID:"));
        barraHistorial.add(txtEstHistorialId);
        barraHistorial.add(btnEstCancelarSol);
        barraHistorial.add(Box.createHorizontalStrut(8));
        barraHistorial.add(lblEstResumenHistorial);

        modeloTablaHistorialEst = new DefaultTableModel(
                new String[]{"ID Solicitud", "Dependencia", "Trámite", "Prioridad", "Estado", "Fecha Registro"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaHistorialEst = new JTable(modeloTablaHistorialEst);
        tablaHistorialEst.setRowHeight(24);
        tablaHistorialEst.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaHistorialEst.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaHistorialEst.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorPrioridad());
        tablaHistorialEst.getColumnModel().getColumn(4).setCellRenderer(new RenderizadorEstado());
        tablaHistorialEst.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarBotonCancelarEstudiante();
        });

        panelHistorial.add(barraHistorial, BorderLayout.NORTH);
        panelHistorial.add(new JScrollPane(tablaHistorialEst), BorderLayout.CENTER);

        panel.add(panelSuperior, BorderLayout.CENTER);
        panel.add(panelHistorial, BorderLayout.SOUTH);
        return panel;
    }

    private void accionCrearSolicitud() {
        String idEst = usuarioActual.getIdUsuario();
        String tramite = txtEstTramite.getText().trim();
        Dependencia dep = (Dependencia) cmbEstDependencia.getSelectedItem();
        int prioridad = cmbEstPrioridad.getSelectedIndex() + 1;

        if (tramite.isEmpty() || dep == null) {
            mostrarAdvertencia("Complete la dependencia y el tipo de trámite.");
            return;
        }

        Solicitud creada = gestorSolicitudes.crearSolicitud(idEst, dep.getIdDependencia(), tramite, prioridad);
        if (creada == null) {
            mostrarError("No se pudo registrar la solicitud.");
            return;
        }

        txtEstTramite.setText("");
        txtEstBuscarSol.setText(creada.getIdSolicitud());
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

        if (s == null || !s.getIdEstudiante().equals(usuarioActual.getIdUsuario())) {
            txtEstDetalleSol.setText("No se encontró ninguna solicitud propia con el código: " + idSol
                    + String.format("%nTiempo de búsqueda Hash: %.3f µs", dtNs / 1000.0));
        } else {
            mostrarDetalleSolicitud(s, dtNs);
        }
    }

    private void refrescarHistorialEstudiante() {
        if (modeloTablaHistorialEst == null) return;
        String idEst = usuarioActual.getIdUsuario();
        modeloTablaHistorialEst.setRowCount(0);
        btnEstCancelarSol.setEnabled(false);

        ArregloDinamico<Solicitud> todas = gestorSolicitudes.listarDesdeListaSimple();
        int encontradas = 0;
        for (int i = 0; i < todas.getTamano(); i++) {
            Solicitud s = todas.obtener(i);
            if (s.getIdEstudiante().equals(idEst)) {
                modeloTablaHistorialEst.addRow(new Object[]{
                        s.getIdSolicitud(), s.getIdDependencia(), s.getTipoTramite(),
                        textoPrioridad(s.getPrioridad()), s.getEstado(),
                        formatoFecha.format(new Date(s.getFechaRegistro()))
                });
                encontradas++;
            }
        }
        lblEstResumenHistorial.setText(usuarioActual.getNombre() + " — " + encontradas + " solicitud(es) [ListaSimple].");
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
        if (fila < 0) return;
        String idSol = (String) modeloTablaHistorialEst.getValueAt(fila, 0);
        Solicitud s = gestorSolicitudes.buscarPorHash(idSol);
        if (s == null || !s.getIdEstudiante().equals(usuarioActual.getIdUsuario())) return;

        if (!esTransicionValida(s.getEstado(), "CANCELADA")) {
            mostrarError("Regla RN-06: Solo se pueden cancelar solicitudes PENDIENTE.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Desea cancelar su solicitud " + idSol + "?",
                "Confirmar Cancelación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            gestorSolicitudes.actualizarEstado(idSol, "CANCELADA");
            refrescarTodo();
            mostrarDetalleSolicitud(s, -1);
        }
    }

    private void mostrarDetalleSolicitud(Solicitud s, long dtNs) {
        Dependencia d = gestorSolicitudes.buscarDependencia(s.getIdDependencia());
        StringBuilder sb = new StringBuilder();
        sb.append("=============================================\n");
        sb.append("           DETALLE DE LA SOLICITUD           \n");
        sb.append("=============================================\n");
        sb.append("Código       : ").append(s.getIdSolicitud()).append("\n");
        sb.append("Estado       : ").append(s.getEstado()).append("\n");
        sb.append("Prioridad    : ").append(textoPrioridad(s.getPrioridad())).append("\n");
        sb.append("Trámite      : ").append(s.getTipoTramite()).append("\n");
        sb.append("Dependencia  : ").append(d != null ? d.toString() : s.getIdDependencia()).append("\n");
        sb.append("Registrada   : ").append(formatoFecha.format(new Date(s.getFechaRegistro()))).append("\n");
        if (dtNs >= 0) {
            sb.append("---------------------------------------------\n");
            sb.append(String.format("Tiempo TablaHash.buscar(): %.3f µs%n", dtNs / 1000.0));
        }
        txtEstDetalleSol.setText(sb.toString());
    }

    // =========================================================================
    // PESTAÑAS DE PERSONAL DE ATENCIÓN
    // =========================================================================

    private JPanel crearPanelSolicitudes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel barraSuperior = new JPanel(new GridLayout(2, 1, 0, 8));
        barraSuperior.setOpaque(false);

        JPanel filaBusqueda = crearPanelConTitulo("Búsqueda y Ordenamiento de Solicitudes (RF-03 / RF-04 / ListaSimple)");
        filaBusqueda.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        txtPerBuscarSol = new JTextField(12);
        cmbPerMetodoBusqueda = new JComboBox<>(new String[]{
                "Tabla Hash O(1)", "Búsqueda Binaria O(log n)", "Búsqueda Lineal O(n)", "Lista Simple O(n)"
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

        lblPerEstadoOperacion = new JLabel("Seleccione una fila para gestionar estado (RN-06), prioridad, ventanilla rotativa o eliminación.");
        lblPerEstadoOperacion.setFont(new Font("SansSerif", Font.ITALIC, 12));
        lblPerEstadoOperacion.setForeground(new Color(51, 65, 85));

        barraSuperior.add(filaBusqueda);
        barraSuperior.add(lblPerEstadoOperacion);

        modeloTablaSolicitudes = new DefaultTableModel(
                new String[]{"ID Solicitud", "ID Estudiante", "Dependencia", "Trámite", "Prioridad", "Estado", "Fecha Registro"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaSolicitudes = new JTable(modeloTablaSolicitudes);
        tablaSolicitudes.setRowHeight(26);
        tablaSolicitudes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaSolicitudes.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaSolicitudes.getColumnModel().getColumn(4).setCellRenderer(new RenderizadorPrioridad());
        tablaSolicitudes.getColumnModel().getColumn(5).setCellRenderer(new RenderizadorEstado());
        tablaSolicitudes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarControlesSolicitudSeleccionada();
        });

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

        JPanel panelPrioridad = crearPanelConTitulo("Modificar Prioridad de Solicitud Activa (RF-02)");
        panelPrioridad.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        cmbPerNuevaPrioridad = new JComboBox<>(new String[]{"1 - Alta (Urgente)", "2 - Media", "3 - Normal"});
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

    private boolean esTransicionValida(String actual, String destino) {
        if (actual == null || destino == null) return false;
        return switch (actual) {
            case "PENDIENTE" -> "EN_ATENCION".equals(destino) || "CANCELADA".equals(destino);
            case "EN_ATENCION" -> "FINALIZADA".equals(destino);
            default -> false;
        };
    }

    private String[] obtenerTransicionesPermitidas(String actual) {
        if ("PENDIENTE".equals(actual)) return new String[]{"EN_ATENCION", "CANCELADA"};
        if ("EN_ATENCION".equals(actual)) return new String[]{"FINALIZADA"};
        return new String[0];
    }

    private void actualizarControlesSolicitudSeleccionada() {
        if (tablaSolicitudes == null) return;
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
        if (s == null) return;

        lblPerEstadoActual.setText(s.getEstado());
        String[] permitidos = obtenerTransicionesPermitidas(s.getEstado());
        for (String est : permitidos) cmbPerNuevoEstado.addItem(est);

        boolean esActiva = permitidos.length > 0;
        cmbPerNuevoEstado.setEnabled(esActiva);
        btnCambiarEstado.setEnabled(esActiva);
        cmbPerNuevaPrioridad.setSelectedIndex(Math.max(0, Math.min(2, s.getPrioridad() - 1)));
        cmbPerNuevaPrioridad.setEnabled(esActiva);
        btnCambiarPrioridad.setEnabled(esActiva);
        btnPerAsignarVentanilla.setEnabled("PENDIENTE".equals(s.getEstado()));
        btnPerEliminarSolicitud.setEnabled(true);
    }

    private void accionBuscarPersonal() {
        String idSol = txtPerBuscarSol.getText().trim().toUpperCase();
        if (idSol.isEmpty()) {
            mostrarAdvertencia("Ingrese un ID de solicitud.");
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
            lblPerEstadoOperacion.setText(String.format("[%s] No se encontró '%s' (%.3f µs).", nombreMetodo, idSol, dtNs / 1000.0));
            mostrarAdvertencia("Solicitud no encontrada: " + idSol);
            return;
        }
        seleccionarSolicitudEnTabla(resultado.getIdSolicitud());
        lblPerEstadoOperacion.setText(String.format("[%s] Encontrada %s en %.3f µs.", nombreMetodo, resultado.getIdSolicitud(), dtNs / 1000.0));
    }

    private void accionOrdenarQuickSort() {
        long t0 = System.nanoTime();
        gestorSolicitudes.ordenarPorIdQuickSort();
        long dtNs = System.nanoTime() - t0;
        refrescarTablaSolicitudes();
        actualizarControlesSolicitudSeleccionada();
        lblPerEstadoOperacion.setText(String.format("Ordenado por ID (QuickSort) en %.3f µs.", dtNs / 1000.0));
    }

    private void accionOrdenarInsertion() {
        long t0 = System.nanoTime();
        gestorSolicitudes.ordenarPorPrioridadInsertionSort();
        long dtNs = System.nanoTime() - t0;
        refrescarTablaSolicitudes();
        actualizarControlesSolicitudSeleccionada();
        lblPerEstadoOperacion.setText(String.format("Ordenado por Prioridad (Insertion Sort) en %.3f µs.", dtNs / 1000.0));
    }

    private void accionAsignarVentanillaDesdeTabla() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) return;
        String idSol = (String) modeloTablaSolicitudes.getValueAt(fila, 0);
        Ventanilla asignada = gestorSolicitudes.asignarVentanillaRotativa(idSol);
        if (asignada == null) {
            mostrarError("No se pudo asignar ventanilla para " + idSol + ".");
            return;
        }
        eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
        refrescarTodo();
        seleccionarSolicitudEnTabla(idSol);
        lblPerEstadoOperacion.setText("Asignación Round-Robin: " + idSol + " → "
                + asignada.getIdDependencia() + " Ventanilla #" + asignada.getNumero() + ".");
    }

    private void accionEliminarSolicitudPersonal() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) return;
        String idSol = (String) modeloTablaSolicitudes.getValueAt(fila, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar permanentemente " + idSol + " de TablaHash, ArregloDinamico y ListaSimple?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && gestorSolicitudes.eliminarSolicitud(idSol)) {
            eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
            refrescarTodo();
            lblPerEstadoOperacion.setText("Solicitud " + idSol + " eliminada.");
        }
    }

    private void accionActualizarEstado() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) return;
        String idSol = (String) modeloTablaSolicitudes.getValueAt(fila, 0);
        String nuevoEstado = (String) cmbPerNuevoEstado.getSelectedItem();
        if (nuevoEstado != null && gestorSolicitudes.actualizarEstado(idSol, nuevoEstado)) {
            eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
            refrescarTodo();
            seleccionarSolicitudEnTabla(idSol);
        }
    }

    private void accionActualizarPrioridad() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) return;
        String idSol = (String) modeloTablaSolicitudes.getValueAt(fila, 0);
        int nuevaPrio = cmbPerNuevaPrioridad.getSelectedIndex() + 1;
        if (gestorSolicitudes.actualizarPrioridad(idSol, nuevaPrio)) {
            eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
            refrescarTodo();
            seleccionarSolicitudEnTabla(idSol);
        }
    }

    private void seleccionarSolicitudEnTabla(String idSol) {
        if (modeloTablaSolicitudes == null) return;
        for (int i = 0; i < modeloTablaSolicitudes.getRowCount(); i++) {
            if (idSol.equals(modeloTablaSolicitudes.getValueAt(i, 0))) {
                tablaSolicitudes.setRowSelectionInterval(i, i);
                tablaSolicitudes.scrollRectToVisible(tablaSolicitudes.getCellRect(i, 0, true));
                actualizarControlesSolicitudSeleccionada();
                return;
            }
        }
    }

    private JPanel crearPanelUsuarios() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelForm = crearPanelConTitulo("Registrar Usuario (RN-03 Unicidad)");
        panelForm.setPreferredSize(new Dimension(360, 0));
        panelForm.setLayout(new GridBagLayout());
        GridBagConstraints gbc = crearGbcBase();

        cmbUsrRol = new JComboBox<>(new String[]{"ESTUDIANTE", "PERSONAL"});
        txtUsrId = new JTextField();
        txtUsrNombre = new JTextField();
        txtUsrCorreo = new JTextField();
        txtUsrContrasena = new JPasswordField();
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
        agregarFilaFormulario(panelForm, gbc, 4, "Contraseña:", txtUsrContrasena);

        gbc.gridwidth = 1; gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.0;
        panelForm.add(lblUsrExtra1, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(txtUsrExtra1, gbc);

        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.0;
        panelForm.add(lblUsrExtra2, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(panelExtra2Contenedor, gbc);

        JButton btnRegistrarUsr = crearBoton("Registrar Usuario", COLOR_EXITO);
        btnRegistrarUsr.addActionListener(e -> accionRegistrarUsuario());

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 6, 6);
        panelForm.add(btnRegistrarUsr, gbc);

        gbc.gridy = 8; gbc.weighty = 1.0;
        panelForm.add(Box.createVerticalGlue(), gbc);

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
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaUsuarios = new JTable(modeloTablaUsuarios);
        tablaUsuarios.setRowHeight(24);
        tablaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaUsuarios.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        panelTablaUsr.add(barraUsr, BorderLayout.NORTH);
        panelTablaUsr.add(new JScrollPane(tablaUsuarios), BorderLayout.CENTER);

        JPanel panelDeps = crearPanelConTitulo("Catálogo Fijo de Dependencias (ArregloFijo — RN-04)");
        panelDeps.setLayout(new BorderLayout());
        panelDeps.setPreferredSize(new Dimension(0, 185));

        modeloTablaDependencias = new DefaultTableModel(
                new String[]{"ID Dependencia", "Nombre", "Ventanillas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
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
        if ("ESTUDIANTE".equals(cmbUsrRol.getSelectedItem())) {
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
        String clave = new String(txtUsrContrasena.getPassword());
        String extra1 = txtUsrExtra1.getText().trim();

        if (id.isEmpty() || nombre.isEmpty() || correo.isEmpty() || extra1.isEmpty() || clave.length() < 4) {
            mostrarAdvertencia("Complete todos los campos y use una contraseña de al menos 4 caracteres.");
            return;
        }

        String hash = GestorAutenticacion.hashContrasena(clave);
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
            nuevo = new Estudiante(id, nombre, correo, extra1, semestre, hash);
        } else {
            Dependencia dep = (Dependencia) cmbUsrDepAsignada.getSelectedItem();
            if (dep == null) return;
            nuevo = new PersonalAtencion(id, nombre, correo, extra1, dep.getIdDependencia(), hash);
        }

        if (!gestorUsuarios.registrarUsuario(nuevo)) {
            mostrarError("Ya existe un usuario con ese ID o correo (RN-03).");
            return;
        }
        gestorSolicitudes.getGestorHistorial().registrarEvento("REGISTRAR_USUARIO", id, "[" + nuevo.getRol() + "] " + nombre);
        eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();

        txtUsrId.setText("");
        txtUsrNombre.setText("");
        txtUsrCorreo.setText("");
        txtUsrContrasena.setText("");
        txtUsrExtra1.setText("");
        txtUsrExtra2.setText("");
        refrescarTodo();
    }

    private void accionBuscarUsuario() {
        String id = txtUsrBuscarId.getText().trim();
        if (id.isEmpty()) return;
        long t0 = System.nanoTime();
        Usuario u = gestorUsuarios.buscarPorIdentificador(id);
        long dtNs = System.nanoTime() - t0;
        if (u == null) {
            mostrarAdvertencia("Usuario no encontrado: " + id);
            return;
        }
        JOptionPane.showMessageDialog(this, u + String.format("%n%nTiempo Hash: %.3f µs", dtNs / 1000.0));
    }

    private void accionModificarCorreo() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila < 0) return;
        String id = (String) modeloTablaUsuarios.getValueAt(fila, 0);
        String correoActual = (String) modeloTablaUsuarios.getValueAt(fila, 3);
        String nuevoCorreo = JOptionPane.showInputDialog(this, "Nuevo correo para " + id + ":", correoActual);
        if (nuevoCorreo == null || nuevoCorreo.trim().isEmpty()) return;
        if (gestorUsuarios.modificarCorreo(id, nuevoCorreo.trim())) {
            gestorSolicitudes.getGestorHistorial().registrarEvento("MODIFICAR_CORREO", id, correoActual + " -> " + nuevoCorreo.trim());
            eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
            refrescarTodo();
        } else {
            mostrarError("No se pudo actualizar el correo (verifique que no esté en uso).");
        }
    }

    private void accionEliminarUsuario() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila < 0) return;
        String id = (String) modeloTablaUsuarios.getValueAt(fila, 0);
        if (id.equals(usuarioActual.getIdUsuario())) {
            mostrarError("No puede eliminar el usuario con la sesión activa.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "¿Eliminar al usuario " + id + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION && gestorUsuarios.eliminarUsuario(id)) {
            gestorSolicitudes.getGestorHistorial().registrarEvento("ELIMINAR_USUARIO", id, "Usuario eliminado.");
            eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
            refrescarTodo();
        }
    }

    // =========================================================================
    // VENTANILLAS (ListaCircular), HISTORIAL (ListaDoble) Y QA
    // =========================================================================

    private JPanel crearPanelVentanillas() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelSuperior = new JPanel(new GridLayout(2, 1, 0, 8));
        panelSuperior.setOpaque(false);

        JPanel panelAsignacion = crearPanelConTitulo("Asignación Rotativa Round-Robin (ListaCircular — O(1))");
        panelAsignacion.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        cmbVentSolicitudPendiente = new JComboBox<>();
        cmbVentSolicitudPendiente.setPreferredSize(new Dimension(340, 28));
        JButton btnAsignar = crearBoton("Asignar Siguiente Ventanilla", COLOR_EXITO);
        btnAsignar.addActionListener(e -> accionAsignarVentanillaPanel());
        JButton btnLiberar = crearBoton("Liberar Ventanilla Seleccionada", COLOR_ADVERTENCIA);
        btnLiberar.addActionListener(e -> accionLiberarVentanillaSeleccionada());

        panelAsignacion.add(new JLabel("Solicitud PENDIENTE:"));
        panelAsignacion.add(cmbVentSolicitudPendiente);
        panelAsignacion.add(btnAsignar);
        panelAsignacion.add(btnLiberar);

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

        modeloTablaVentanillas = new DefaultTableModel(
                new String[]{"Dependencia", "Ventanilla #", "Estado", "Solicitud Actual", "Total Atendidas"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaVentanillas = new JTable(modeloTablaVentanillas);
        tablaVentanillas.setRowHeight(28);
        tablaVentanillas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaVentanillas.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        tablaVentanillas.getColumnModel().getColumn(2).setCellRenderer(new RenderizadorEstadoVentanilla());

        lblVentEstadoAnillo = new JLabel("Seleccione una solicitud PENDIENTE para asignarla en el anillo circular.");
        lblVentEstadoAnillo.setFont(new Font("SansSerif", Font.ITALIC, 12));

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaVentanillas), BorderLayout.CENTER);
        panel.add(lblVentEstadoAnillo, BorderLayout.SOUTH);
        return panel;
    }

    private void accionAsignarVentanillaPanel() {
        String sel = (String) cmbVentSolicitudPendiente.getSelectedItem();
        if (sel == null || sel.startsWith("(")) return;
        String idSol = sel.split(" ")[0].trim();
        Ventanilla asignada = gestorSolicitudes.asignarVentanillaRotativa(idSol);
        if (asignada == null) return;

        for (int i = 0; i < cmbVentDependenciaFiltro.getItemCount(); i++) {
            if (cmbVentDependenciaFiltro.getItemAt(i).getIdDependencia().equals(asignada.getIdDependencia())) {
                cmbVentDependenciaFiltro.setSelectedIndex(i);
                break;
            }
        }
        eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
        refrescarTodo();
        lblVentEstadoAnillo.setText("Asignación Round-Robin: " + idSol + " → " + asignada);
    }

    private void accionLiberarVentanillaSeleccionada() {
        int fila = tablaVentanillas.getSelectedRow();
        if (fila < 0) return;
        Dependencia dep = (Dependencia) cmbVentDependenciaFiltro.getSelectedItem();
        if (dep == null) return;
        int num = (Integer) modeloTablaVentanillas.getValueAt(fila, 1);
        GestorVentanillas gv = gestorSolicitudes.getGestorVentanillas();
        ArregloDinamico<Ventanilla> lista = gv.listarVentanillas(dep.getIdDependencia());
        for (int i = 0; i < lista.getTamano(); i++) {
            Ventanilla v = lista.obtener(i);
            if (v.getNumero() == num && !"LIBRE".equals(v.getEstado())) {
                v.liberar();
                gestorSolicitudes.getGestorHistorial().registrarEvento("LIBERAR_VENTANILLA", dep.getIdDependencia() + "-V" + num, "Ventanilla liberada.");
                eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente();
                refrescarTodo();
                return;
            }
        }
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel panelNav = crearPanelConTitulo("Navegador Bidireccional (ListaDoble — Cursor O(1))");
        panelNav.setLayout(new BorderLayout(8, 8));

        JPanel barraNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        barraNav.setOpaque(false);

        JButton btnIni = crearBoton("⏮ Más Antiguo", COLOR_PRIMARIO);
        btnIni.addActionListener(e -> { eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasAntiguo(); actualizarVisorCursorHistorial(); });
        JButton btnAnt = crearBoton("◀ Anterior", COLOR_ACENTO);
        btnAnt.addActionListener(e -> { RegistroHistorial r = gestorSolicitudes.getGestorHistorial().eventoAnterior(); if (r != null) { eventoCursorActual = r; actualizarVisorCursorHistorial(); } });
        JButton btnSig = crearBoton("Siguiente ▶", COLOR_ACENTO);
        btnSig.addActionListener(e -> { RegistroHistorial r = gestorSolicitudes.getGestorHistorial().siguienteEvento(); if (r != null) { eventoCursorActual = r; actualizarVisorCursorHistorial(); } });
        JButton btnFin = crearBoton("Más Reciente ⏭", COLOR_PRIMARIO);
        btnFin.addActionListener(e -> { eventoCursorActual = gestorSolicitudes.getGestorHistorial().irMasReciente(); actualizarVisorCursorHistorial(); });

        lblHistContador = new JLabel("Total eventos: 0");
        lblHistContador.setFont(new Font("SansSerif", Font.BOLD, 12));

        barraNav.add(btnIni); barraNav.add(btnAnt); barraNav.add(btnSig); barraNav.add(btnFin);
        barraNav.add(Box.createHorizontalStrut(12));
        barraNav.add(lblHistContador);

        txtHistEventoActual = new JTextArea(4, 40);
        txtHistEventoActual.setEditable(false);
        txtHistEventoActual.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtHistEventoActual.setBackground(new Color(248, 250, 252));

        panelNav.add(barraNav, BorderLayout.NORTH);
        panelNav.add(new JScrollPane(txtHistEventoActual), BorderLayout.CENTER);

        JPanel panelTabla = crearPanelConTitulo("Bitácora Completa de Auditoría");
        panelTabla.setLayout(new BorderLayout(8, 8));
        cmbHistOrdenRecorrido = new JComboBox<>(new String[]{"Más recientes primero (Cola → Cabeza)", "Cronológico (Cabeza → Cola)"});
        cmbHistOrdenRecorrido.addActionListener(e -> refrescarTablaHistorialGlobal());

        modeloTablaHistorialGlobal = new DefaultTableModel(
                new String[]{"ID Registro", "Fecha / Hora", "Operación", "Entidad", "Detalle"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaHistorialGlobal = new JTable(modeloTablaHistorialGlobal);
        tablaHistorialGlobal.setRowHeight(24);
        tablaHistorialGlobal.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));

        panelTabla.add(cmbHistOrdenRecorrido, BorderLayout.NORTH);
        panelTabla.add(new JScrollPane(tablaHistorialGlobal), BorderLayout.CENTER);

        panel.add(panelNav, BorderLayout.NORTH);
        panel.add(panelTabla, BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelQA() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(COLOR_FONDO);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel controles = crearPanelConTitulo("Evaluación Algorítmica y Pruebas QA (Semanas 02 y 03)");
        controles.setLayout(new GridLayout(2, 1, 0, 6));

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        fila2.setOpaque(false);
        btnEjecutarPruebasSem2 = crearBoton("Pruebas Unitarias Sem 02", COLOR_EXITO);
        btnEjecutarPruebasSem2.addActionListener(e -> ejecutarTareaEnConsola("PruebasUnitariasSemana2...", PruebasUnitariasSemana2::ejecutarTodas));
        btnEjecutarBenchmarkSem2 = crearBoton("Benchmark Sem 02 (Hash/Orden)", COLOR_ACENTO);
        btnEjecutarBenchmarkSem2.addActionListener(e -> ejecutarTareaEnConsola("BenchmarkSemana2...", BenchmarkSemana2::ejecutarPruebasCompletas));
        fila2.add(new JLabel("Semana 02:")); fila2.add(btnEjecutarPruebasSem2); fila2.add(btnEjecutarBenchmarkSem2);

        JPanel fila3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        fila3.setOpaque(false);
        btnEjecutarPruebasSem3 = crearBoton("Pruebas Unitarias Sem 03 (Listas)", COLOR_EXITO);
        btnEjecutarPruebasSem3.addActionListener(e -> ejecutarTareaEnConsola("PruebasUnitariasSemana3...", () -> PruebasUnitariasSemana3.main(new String[0])));
        btnEjecutarBenchmarkSem3 = crearBoton("Benchmark Sem 03 (Listas vs Arreglo)", COLOR_PRIMARIO);
        btnEjecutarBenchmarkSem3.addActionListener(e -> ejecutarTareaEnConsola("BenchmarkSemana3...", BenchmarkSemana3::ejecutarSuiteCompleta));
        JButton btnLimpiar = crearBoton("Limpiar", new Color(100, 116, 139));
        btnLimpiar.addActionListener(e -> txtConsolaQA.setText(""));
        barraProgresoQA = new JProgressBar();
        barraProgresoQA.setPreferredSize(new Dimension(140, 22));
        barraProgresoQA.setVisible(false);

        fila3.add(new JLabel("Semana 03:")); fila3.add(btnEjecutarPruebasSem3); fila3.add(btnEjecutarBenchmarkSem3);
        fila3.add(btnLimpiar); fila3.add(barraProgresoQA);

        controles.add(fila2); controles.add(fila3);

        txtConsolaQA = new JTextArea("Consola QA lista.\n");
        txtConsolaQA.setEditable(false);
        txtConsolaQA.setFont(new Font("Monospaced", Font.PLAIN, 13));
        txtConsolaQA.setBackground(new Color(15, 23, 42));
        txtConsolaQA.setForeground(new Color(226, 232, 240));

        panel.add(controles, BorderLayout.NORTH);
        panel.add(new JScrollPane(txtConsolaQA), BorderLayout.CENTER);
        return panel;
    }

    private void ejecutarTareaEnConsola(String msg, Runnable tarea) {
        btnEjecutarPruebasSem2.setEnabled(false);
        btnEjecutarBenchmarkSem2.setEnabled(false);
        btnEjecutarPruebasSem3.setEnabled(false);
        btnEjecutarBenchmarkSem3.setEnabled(false);
        barraProgresoQA.setIndeterminate(true);
        barraProgresoQA.setVisible(true);
        txtConsolaQA.append("\n>>> " + msg + "\n");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                PrintStream orig = System.out;
                OutputStream os = new OutputStream() {
                    private final ByteArrayOutputStream buf = new ByteArrayOutputStream();
                    @Override public void write(int b) { buf.write(b); if (b == '\n') volcar(); }
                    @Override public void write(byte[] b, int off, int len) { buf.write(b, off, len); volcar(); }
                    private void volcar() {
                        if (buf.size() == 0) return;
                        String s = buf.toString(StandardCharsets.UTF_8);
                        buf.reset();
                        SwingUtilities.invokeLater(() -> txtConsolaQA.append(s));
                    }
                };
                try (PrintStream ps = new PrintStream(os, true, StandardCharsets.UTF_8)) {
                    System.setOut(ps);
                    tarea.run();
                } finally {
                    System.setOut(orig);
                }
                return null;
            }
            @Override
            protected void done() {
                barraProgresoQA.setIndeterminate(false);
                barraProgresoQA.setVisible(false);
                btnEjecutarPruebasSem2.setEnabled(true);
                btnEjecutarBenchmarkSem2.setEnabled(true);
                btnEjecutarPruebasSem3.setEnabled(true);
                btnEjecutarBenchmarkSem3.setEnabled(true);
            }
        }.execute();
    }

    // =========================================================================
    // SINCRONIZACIÓN PROTEGIDA POR ROL
    // =========================================================================

    private void refrescarTodo() {
        refrescarHistorialEstudiante();
        refrescarTablaSolicitudes();
        refrescarTablaUsuarios();
        refrescarTablaDependencias();
        refrescarComboSolicitudesPendientesVentanilla();
        refrescarTablaVentanillas();
        refrescarTablaHistorialGlobal();
        actualizarControlesSolicitudSeleccionada();
        actualizarKpis();
    }

    private void refrescarTablaSolicitudes() {
        if (modeloTablaSolicitudes == null) return;
        modeloTablaSolicitudes.setRowCount(0);
        ArregloDinamico<Solicitud> lista = gestorSolicitudes.obtenerTodas();
        for (int i = 0; i < lista.getTamano(); i++) {
            Solicitud s = lista.obtener(i);
            modeloTablaSolicitudes.addRow(new Object[]{
                    s.getIdSolicitud(), s.getIdEstudiante(), s.getIdDependencia(),
                    s.getTipoTramite(), textoPrioridad(s.getPrioridad()), s.getEstado(),
                    formatoFecha.format(new Date(s.getFechaRegistro()))
            });
        }
    }

    private void refrescarTablaUsuarios() {
        if (modeloTablaUsuarios == null) return;
        modeloTablaUsuarios.setRowCount(0);
        ArregloDinamico<Usuario> lista = gestorUsuarios.obtenerTodos();
        for (int i = 0; i < lista.getTamano(); i++) {
            Usuario u = lista.obtener(i);
            String det = (u instanceof Estudiante e) ? e.getCarrera() + " — Sem " + e.getSemestre()
                    : (u instanceof PersonalAtencion p ? p.getCargo() + " (" + p.getIdDependenciaAsignada() + ")" : "");
            modeloTablaUsuarios.addRow(new Object[]{u.getIdUsuario(), u.getRol(), u.getNombre(), u.getCorreo(), det});
        }
    }

    private void refrescarTablaDependencias() {
        if (modeloTablaDependencias == null) return;
        modeloTablaDependencias.setRowCount(0);
        ArregloFijo<Dependencia> deps = gestorSolicitudes.obtenerDependencias();
        for (int i = 0; i < deps.getTamano(); i++) {
            Dependencia d = deps.obtener(i);
            modeloTablaDependencias.addRow(new Object[]{d.getIdDependencia(), d.getNombre(), d.getNumeroVentanillas()});
        }
    }

    private void refrescarComboSolicitudesPendientesVentanilla() {
        if (cmbVentSolicitudPendiente == null) return;
        cmbVentSolicitudPendiente.removeAllItems();
        ArregloDinamico<Solicitud> todas = gestorSolicitudes.listarDesdeListaSimple();
        int c = 0;
        for (int i = 0; i < todas.getTamano(); i++) {
            Solicitud s = todas.obtener(i);
            if ("PENDIENTE".equals(s.getEstado())) {
                cmbVentSolicitudPendiente.addItem(s.getIdSolicitud() + " [" + s.getIdDependencia() + "] P" + s.getPrioridad() + " — " + s.getTipoTramite());
                c++;
            }
        }
        if (c == 0) cmbVentSolicitudPendiente.addItem("(Sin solicitudes pendientes)");
    }

    private void refrescarTablaVentanillas() {
        if (modeloTablaVentanillas == null) return;
        modeloTablaVentanillas.setRowCount(0);
        Dependencia dep = (Dependencia) cmbVentDependenciaFiltro.getSelectedItem();
        if (dep == null) return;
        ArregloDinamico<Ventanilla> anillo = gestorSolicitudes.getGestorVentanillas().listarVentanillas(dep.getIdDependencia());
        StringBuilder sb = new StringBuilder("Anillo Circular: ");
        for (int i = 0; i < anillo.getTamano(); i++) {
            Ventanilla v = anillo.obtener(i);
            modeloTablaVentanillas.addRow(new Object[]{v.getIdDependencia(), v.getNumero(), v.getEstado(), v.getIdSolicitudActual(), v.getTotalAtendidas()});
            sb.append("[V").append(v.getNumero()).append("] → ");
        }
        if (anillo.getTamano() > 0) sb.append("[V").append(anillo.obtener(0).getNumero()).append("]");
        lblVentDiagramaAnillo.setText(sb.toString());
    }

    private void refrescarTablaHistorialGlobal() {
        if (modeloTablaHistorialGlobal == null) return;
        GestorHistorial gh = gestorSolicitudes.getGestorHistorial();
        lblHistContador.setText("Total eventos en ListaDoble: " + gh.getTotalEventos());
        modeloTablaHistorialGlobal.setRowCount(0);
        ArregloDinamico<RegistroHistorial> lista = (cmbHistOrdenRecorrido.getSelectedIndex() == 0)
                ? gh.listarMasRecientesPrimero() : gh.listarCronologico();
        for (int i = 0; i < lista.getTamano(); i++) {
            RegistroHistorial r = lista.obtener(i);
            modeloTablaHistorialGlobal.addRow(new Object[]{r.getIdRegistro(), r.getFechaHora(), r.getTipoOperacion(), r.getIdEntidad(), r.getDetalle()});
        }
        actualizarVisorCursorHistorial();
    }

    private void actualizarVisorCursorHistorial() {
        if (txtHistEventoActual == null) return;
        if (eventoCursorActual == null) {
            txtHistEventoActual.setText("Historial vacío.");
            return;
        }
        txtHistEventoActual.setText("CURSOR ACTUAL EN LISTA DOBLE\n" + eventoCursorActual);
    }

    private void actualizarKpis() {
        ArregloDinamico<Solicitud> sols = gestorSolicitudes.obtenerTodas();
        int totalSols = 0;
        int pendientes = 0;
        boolean esEst = "ESTUDIANTE".equals(usuarioActual.getRol());
        for (int i = 0; i < sols.getTamano(); i++) {
            Solicitud s = sols.obtener(i);
            if (!esEst || s.getIdEstudiante().equals(usuarioActual.getIdUsuario())) {
                totalSols++;
                if ("PENDIENTE".equals(s.getEstado())) pendientes++;
            }
        }
        lblKpiUsuarios.setText(String.valueOf(gestorUsuarios.obtenerTodos().getTamano()));
        lblKpiSolicitudes.setText(String.valueOf(totalSols));
        lblKpiPendientes.setText(String.valueOf(pendientes));
        lblKpiDependencias.setText(String.valueOf(gestorSolicitudes.obtenerDependencias().getTamano()));
    }

    // =========================================================================
    // UTILIDADES Y RENDERIZADORES
    // =========================================================================

    private void cargarComboDependencias(JComboBox<Dependencia> combo) {
        combo.removeAllItems();
        ArregloFijo<Dependencia> deps = gestorSolicitudes.obtenerDependencias();
        for (int i = 0; i < deps.getTamano(); i++) combo.addItem(deps.obtener(i));
    }

    private String textoPrioridad(int p) {
        return switch (p) { case 1 -> "1 - Alta"; case 2 -> "2 - Media"; default -> "3 - Normal"; };
    }

    private JPanel crearPanelConTitulo(String titulo) {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        TitledBorder tb = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(COLOR_BORDE), titulo);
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
        gbc.gridwidth = 1; gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0.0;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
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

    private void mostrarAdvertencia(String msg) { JOptionPane.showMessageDialog(this, msg, "Atención", JOptionPane.WARNING_MESSAGE); }
    private void mostrarError(String msg) { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }

    private static class RenderizadorPrioridad extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
            setHorizontalAlignment(SwingConstants.CENTER);
            if (!s && v != null) {
                if (v.toString().startsWith("1")) { comp.setBackground(new Color(254, 226, 226)); comp.setForeground(new Color(153, 27, 27)); }
                else if (v.toString().startsWith("2")) { comp.setBackground(new Color(254, 243, 199)); comp.setForeground(new Color(146, 64, 14)); }
                else { comp.setBackground(new Color(220, 252, 231)); comp.setForeground(new Color(22, 101, 52)); }
            }
            return comp;
        }
    }

    private static class RenderizadorEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
            setHorizontalAlignment(SwingConstants.CENTER);
            if (!s && v != null) {
                switch (v.toString()) {
                    case "FINALIZADA" -> { comp.setBackground(new Color(220, 252, 231)); comp.setForeground(new Color(22, 101, 52)); }
                    case "EN_ATENCION" -> { comp.setBackground(new Color(219, 234, 254)); comp.setForeground(new Color(30, 64, 175)); }
                    case "CANCELADA" -> { comp.setBackground(new Color(241, 245, 249)); comp.setForeground(new Color(100, 116, 139)); }
                    default -> { comp.setBackground(new Color(255, 247, 237)); comp.setForeground(new Color(154, 52, 18)); }
                }
            }
            return comp;
        }
    }

    private static class RenderizadorEstadoVentanilla extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            Component comp = super.getTableCellRendererComponent(t, v, s, f, r, c);
            setHorizontalAlignment(SwingConstants.CENTER);
            if (!s && v != null) {
                if ("LIBRE".equals(v.toString())) { comp.setBackground(new Color(220, 252, 231)); comp.setForeground(new Color(22, 101, 52)); }
                else { comp.setBackground(new Color(219, 234, 254)); comp.setForeground(new Color(30, 64, 175)); }
            }
            return comp;
        }
    }

    public static void main(String[] args) {
        VentanaLogin.main(args);
    }
}