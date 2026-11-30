package vista;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import servicio.SistemaPetLife;

public class App {

    public static void main(String[] args) {
       try {
            // Estilo visual moderno nativo del sistema operativo
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SistemaPetLife sistema = new SistemaPetLife();

        SwingUtilities.invokeLater(() -> {
            // Creamos una ventana padre invisible para sostener los diálogos
            javax.swing.JFrame ventanaInvisible = new javax.swing.JFrame();
            
            // Mostramos la ventana de Login
            LoginDialog login = new LoginDialog(ventanaInvisible, sistema);
            login.setVisible(true);

            // Si el usuario se logueó correctamente (admin / admin)
            if (login.isAutenticado()) {
                VentanaPrincipal principal = new VentanaPrincipal(sistema);
                principal.setVisible(true);
            } else {
                // Si canceló o cerró el login, se cierra la aplicación completamente
                System.exit(0);
            }
            
            ventanaInvisible.dispose();
        });
    }
}
