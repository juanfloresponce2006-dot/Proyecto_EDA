package vista;

import estructuras.ArregloFijo;
import modelo.Dependencia;
import modelo.Usuario;
import servicios.ContextoSIGAU;
import servicios.GestorAutenticacion;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Pantalla inicial de autenticacion (Login) y registro (Sign Up) de SIGAU v2.1.
 * Garantiza que cada usuario ingrese unicamente a los modulos de su rol (RBAC).
 */
public class VentanaLogin extends JFrame {
    private static final Color COLOR_PRIMARIO = new Color(24, 58, 107);
    private static final Color COLOR_ACENTO = new Color(37, 99, 235);
    private static final Color COLOR_EXITO = new Color(22, 163, 74);
    private static final Color COLOR_FONDO = new Color(244, 246, 250);

    private final ContextoSIGAU contexto;
    private JTabbedPane pestanasAuth;

    // Campos Login
    private JTextField txtLoginIdentificador;
    private JPasswordField txtLoginClave;

    // Campos Sign Up
    private JComboBox<String> cmbRegRol;
    private JTextField txtRegId;
    private JTextField txtRegNombre;
    private JTextField txtRegCorreo;
    private JPasswordField txtRegClave;
    private JPasswordField txtRegConfirmarClave;
    private JLabel lblRegExtra1;
    private JTextField txtRegExtra1;
    private JLabel lblRegExtra2;
    private JTextField txtRegSemestre;
    private JComboBox<Dependencia> cmbRegDependencia;
    private CardLayout cardExtra2;
    private JPanel panelExtra2;
    private JLabel lblRegCodigoAuth;
    private JTextField txtRegCodigoAuth;

    public VentanaLogin(ContextoSIGAU contexto) {
        this.contexto = contexto;
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("SIGAU v2.1 — Acceso al Sistema (Login / Sign Up)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 580);
        setMinimumSize(new Dimension(480, 540));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO);
    }

    private void inicializarComponentes() {
        // Encabezado
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 2));
        header.setBackground(COLOR_PRIMARIO);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel lblTit = new JLabel("SIGAU — Control de Acceso", SwingConstants.CENTER);
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblTit.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Escuela Politécnica Nacional | Autenticación por Roles (RBAC)", SwingConstants.CENTER);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(new Color(203, 213, 225));

        header.add(lblTit);
        header.add(lblSub);
        add(header, BorderLayout.NORTH);

        // Pestañas Login / Sign Up
        pestanasAuth = new JTabbedPane();
        pestanasAuth.setFont(new Font("SansSerif", Font.BOLD, 13));
        pestanasAuth.setBorder(new EmptyBorder(12, 16, 16, 16));
        pestanasAuth.addTab("Iniciar Sesión", crearPanelLogin());
        pestanasAuth.addTab("Registrarse (Sign Up)", crearPanelRegistro());

        add(pestanasAuth, BorderLayout.CENTER);
    }

    private JPanel crearPanelLogin() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(20, 24, 20, 24));
        GridBagConstraints gbc = crearGbcBase();

        txtLoginIdentificador = new JTextField();
        txtLoginClave = new JPasswordField();

        agregarFila(panel, gbc, 0, "Cédula / ID o Correo:", txtLoginIdentificador);
        agregarFila(panel, gbc, 1, "Contraseña:", txtLoginClave);

        JButton btnIngresar = crearBoton("Ingresar al Sistema", COLOR_ACENTO);
        btnIngresar.addActionListener(e -> accionIniciarSesion());
        getRootPane().setDefaultButton(btnIngresar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(16, 6, 12, 6);
        panel.add(btnIngresar, gbc);

        // Caja informativa de cuentas demo
        JTextArea infoDemo = new JTextArea(
                "Cuentas de demostración precargadas:\n"
                        + "• Estudiante : 1720001111 (o ana@epn.edu.ec)  |  Clave: est123\n"
                        + "• Personal   : 1710002222 (o carlos.mendez@epn.edu.ec)  |  Clave: adm123\n"
                        + "• Código registro Personal: " + GestorAutenticacion.CODIGO_AUTORIZACION_PERSONAL
        );
        infoDemo.setEditable(false);
        infoDemo.setFont(new Font("Monospaced", Font.PLAIN, 11));
        infoDemo.setBackground(new Color(248, 250, 252));
        infoDemo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(214, 220, 230)),
                new EmptyBorder(10, 10, 10, 10)));

        gbc.gridy = 3; gbc.insets = new Insets(8, 6, 6, 6);
        panel.add(infoDemo, gbc);

        gbc.gridy = 4; gbc.weighty = 1.0;
        panel.add(Box.createVerticalGlue(), gbc);
        return panel;
    }

    private JPanel crearPanelRegistro() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(14, 22, 14, 22));
        GridBagConstraints gbc = crearGbcBase();

        cmbRegRol = new JComboBox<>(new String[]{"ESTUDIANTE", "PERSONAL"});
        txtRegId = new JTextField();
        txtRegNombre = new JTextField();
        txtRegCorreo = new JTextField();
        txtRegClave = new JPasswordField();
        txtRegConfirmarClave = new JPasswordField();

        lblRegExtra1 = new JLabel("Carrera:");
        txtRegExtra1 = new JTextField();
        lblRegExtra2 = new JLabel("Semestre (1-12):");
        txtRegSemestre = new JTextField();

        cmbRegDependencia = new JComboBox<>();
        ArregloFijo<Dependencia> deps = contexto.getGestorSolicitudes().obtenerDependencias();
        for (int i = 0; i < deps.getTamano(); i++) {
            cmbRegDependencia.addItem(deps.obtener(i));
        }

        cardExtra2 = new CardLayout();
        panelExtra2 = new JPanel(cardExtra2);
        panelExtra2.setOpaque(false);
        panelExtra2.add(txtRegSemestre, "ESTUDIANTE");
        panelExtra2.add(cmbRegDependencia, "PERSONAL");

        lblRegCodigoAuth = new JLabel("Código Institucional:");
        txtRegCodigoAuth = new JTextField();
        lblRegCodigoAuth.setVisible(false);
        txtRegCodigoAuth.setVisible(false);

        cmbRegRol.addActionListener(e -> actualizarCamposRegistro());

        agregarFila(panel, gbc, 0, "Tipo de Cuenta:", cmbRegRol);
        agregarFila(panel, gbc, 1, "Cédula / ID:", txtRegId);
        agregarFila(panel, gbc, 2, "Nombre Completo:", txtRegNombre);
        agregarFila(panel, gbc, 3, "Correo Institucional:", txtRegCorreo);
        agregarFila(panel, gbc, 4, "Contraseña:", txtRegClave);
        agregarFila(panel, gbc, 5, "Confirmar Contraseña:", txtRegConfirmarClave);

        gbc.gridwidth = 1; gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.0;
        panel.add(lblRegExtra1, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtRegExtra1, gbc);

        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0.0;
        panel.add(lblRegExtra2, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(panelExtra2, gbc);

        gbc.gridx = 0; gbc.gridy = 8; gbc.weightx = 0.0;
        panel.add(lblRegCodigoAuth, gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(txtRegCodigoAuth, gbc);

        JButton btnRegistrar = crearBoton("Crear Cuenta", COLOR_EXITO);
        btnRegistrar.addActionListener(e -> accionRegistrarse());

        gbc.gridx = 0; gbc.gridy = 9; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 4, 6);
        panel.add(btnRegistrar, gbc);

        return panel;
    }

    private void actualizarCamposRegistro() {
        boolean esEstudiante = "ESTUDIANTE".equals(cmbRegRol.getSelectedItem());
        if (esEstudiante) {
            lblRegExtra1.setText("Carrera:");
            lblRegExtra2.setText("Semestre (1-12):");
            cardExtra2.show(panelExtra2, "ESTUDIANTE");
            lblRegCodigoAuth.setVisible(false);
            txtRegCodigoAuth.setVisible(false);
        } else {
            lblRegExtra1.setText("Cargo:");
            lblRegExtra2.setText("Dependencia:");
            cardExtra2.show(panelExtra2, "PERSONAL");
            lblRegCodigoAuth.setVisible(true);
            txtRegCodigoAuth.setVisible(true);
        }
        revalidate();
        repaint();
    }

    private void accionIniciarSesion() {
        String id = txtLoginIdentificador.getText().trim();
        String clave = new String(txtLoginClave.getPassword());

        Usuario autenticado = contexto.getGestorAutenticacion().iniciarSesion(id, clave);
        if (autenticado == null) {
            JOptionPane.showMessageDialog(this,
                    "Credenciales incorrectas. Verifique su ID/Correo y contraseña.",
                    "Acceso Denegado", JOptionPane.ERROR_MESSAGE);
            txtLoginClave.setText("");
            return;
        }

        dispose();
        SwingUtilities.invokeLater(() -> new VentanaSIGAU(contexto, autenticado).setVisible(true));
    }

    private void accionRegistrarse() {
        String rol = (String) cmbRegRol.getSelectedItem();
        String id = txtRegId.getText().trim();
        String nombre = txtRegNombre.getText().trim();
        String correo = txtRegCorreo.getText().trim();
        String clave = new String(txtRegClave.getPassword());
        String confirmar = new String(txtRegConfirmarClave.getPassword());
        String extra1 = txtRegExtra1.getText().trim();

        if (!clave.equals(confirmar)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            if ("ESTUDIANTE".equals(rol)) {
                int semestre;
                try {
                    semestre = Integer.parseInt(txtRegSemestre.getText().trim());
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("El semestre debe ser un número entero entre 1 y 12.");
                }
                contexto.getGestorAutenticacion().registrarEstudiante(id, nombre, correo, extra1, semestre, clave);
            } else {
                Dependencia dep = (Dependencia) cmbRegDependencia.getSelectedItem();
                String idDep = (dep != null) ? dep.getIdDependencia() : "";
                contexto.getGestorAutenticacion().registrarPersonal(
                        id, nombre, correo, extra1, idDep, clave, txtRegCodigoAuth.getText().trim());
            }

            JOptionPane.showMessageDialog(this,
                    "Cuenta creada exitosamente. Ahora puede iniciar sesión con su ID o correo.",
                    "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);

            txtLoginIdentificador.setText(id);
            txtLoginClave.setText("");
            limpiarFormularioRegistro();
            pestanasAuth.setSelectedIndex(0);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de Registro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormularioRegistro() {
        txtRegId.setText("");
        txtRegNombre.setText("");
        txtRegCorreo.setText("");
        txtRegClave.setText("");
        txtRegConfirmarClave.setText("");
        txtRegExtra1.setText("");
        txtRegSemestre.setText("");
        txtRegCodigoAuth.setText("");
    }

    private GridBagConstraints crearGbcBase() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void agregarFila(JPanel panel, GridBagConstraints gbc, int fila, String etiqueta, JComponent campo) {
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0.0;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panel.add(campo, gbc);
    }

    private JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        return btn;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) { }
            ContextoSIGAU contexto = new ContextoSIGAU();
            new VentanaLogin(contexto).setVisible(true);
        });
    }
}