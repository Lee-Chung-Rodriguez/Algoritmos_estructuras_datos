package vista;

import java.awt.*;
import javax.swing.*;
import servicio.SistemaPetLife;

public class LoginDialog extends JDialog {

    private boolean autenticado = false;
    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private final SistemaPetLife sistema;

    public LoginDialog(JFrame parent, SistemaPetLife sistema) {
        super(parent, "PetLife - Iniciar Sesión", true);
        this.sistema = sistema;
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setSize(380, 220);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void inicializarComponentes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelPrincipal.setBackground(new Color(245, 246, 248));

        // Título superior
        JLabel lblTitulo = new JLabel("Iniciar Sesión - PetLife", JLabel.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(34, 112, 147));
        panelPrincipal.add(lblTitulo, BorderLayout.NORTH);

        // Formulario central
        JPanel panelForm = new JPanel(new GridLayout(2, 2, 10, 15));
        panelForm.setOpaque(false);

        panelForm.add(new JLabel("Usuario:"));
        txtUsuario = new JTextField();
        panelForm.add(txtUsuario);

        panelForm.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        panelForm.add(txtPassword);

        panelPrincipal.add(panelForm, BorderLayout.CENTER);

        // Botones inferiores
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotones.setOpaque(false);

        JButton btnCancelar = new JButton("Cancelar");
        JButton btnIngresar = new JButton("Ingresar");
        btnIngresar.setBackground(new Color(34, 112, 147));
        btnIngresar.setForeground(Color.WHITE);

        btnIngresar.addActionListener(e -> validarCredenciales());
        txtPassword.addActionListener(e -> validarCredenciales()); // Permite dar Enter para loguearse
        btnCancelar.addActionListener(e -> dispose());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnIngresar);

        panelPrincipal.add(panelBotones, BorderLayout.SOUTH);
        add(panelPrincipal);
    }

    private void validarCredenciales() {
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());

        // Credenciales solicitadas: admin / admin
        if (usuario.equals("admin") && password.equals("admin")) {
            autenticado = true;
            dispose(); // Cierra el login y continúa
        } else {
            JOptionPane.showMessageDialog(this, 
                    "Usuario o contraseña incorrectos.\n(Prueba con: admin / admin)", 
                    "Error de Acceso", 
                    JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtUsuario.requestFocus();
        }
    }

    public boolean isAutenticado() {
        return autenticado;
    }
}