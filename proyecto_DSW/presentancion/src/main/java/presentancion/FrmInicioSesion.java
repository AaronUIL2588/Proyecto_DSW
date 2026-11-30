package presentancion;

import servicios.UsuarioServicio;
import servicios.NegocioException;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;

public class FrmInicioSesion extends JFrame {

    private JTextField txtCorreo;
    private JPasswordField txtContrasena;

    public FrmInicioSesion() {
        Estilo.ventana(this, "Iniciar sesión", 560, 400);
        iniciarComponentes();
    }

    private void iniciarComponentes() {

        JPanel centro = new JPanel(new GridBagLayout());

        JPanel formulario = Estilo.vertical(Estilo.FONDO);
        formulario.setPreferredSize(new Dimension(310, 280));

        Estilo.agregar(formulario,
                Estilo.titulo("Iniciar Sesión o regístrate"));

        Estilo.espacio(formulario, 22);

        txtCorreo = new JTextField();
        txtContrasena = new JPasswordField();

        Estilo.agregar(formulario,
                Estilo.campo("Correo electrónico:", txtCorreo));

        Estilo.espacio(formulario, 10);

        Estilo.agregar(formulario,
                Estilo.campo("Contraseña:", txtContrasena));

        // Botón para registrar una nueva cuenta
        JButton registrar = new JButton("Crear nueva cuenta");

        registrar.setBorderPainted(false);
        registrar.setContentAreaFilled(false);
        registrar.setForeground(Estilo.AZUL);

        registrar.addActionListener(e ->
                Estilo.abrir(this, new FrmRegistro())
        );

        // Botón para iniciar sesión
        JButton continuar = Estilo.boton(
                "Continuar",
                Estilo.AZUL,
                Color.WHITE
        );

        continuar.addActionListener(e -> iniciarSesion());

        Estilo.agregar(formulario, Estilo.fila(registrar));
        Estilo.agregar(formulario, Estilo.fila(continuar));

        centro.add(formulario);

        add(centro);

        getRootPane().setDefaultButton(continuar);
    }

    private void iniciarSesion() {

        String correo = txtCorreo.getText().trim();

        char[] clave = txtContrasena.getPassword();
        String contrasenia = new String(clave);

        Arrays.fill(clave, '\0');

        if (correo.isBlank() || contrasenia.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Escribe tu correo y contraseña.",
                    "Campos incompletos",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Estilo.ejecutar(this, () -> {
            try {
                return new UsuarioServicio().iniciarSesion(correo, contrasenia);
            } catch (NegocioException credenciales) {
                return null;
            }
        }, usuario -> {
            if (usuario == null) {
                mostrarErrorInicio();
                txtContrasena.setText("");
                txtContrasena.requestFocusInWindow();
            } else {
                Estilo.abrir(this, new FrmMisProyectos(usuario));
            }
        });
    }

    public void mostrarErrorInicio() {

        JDialog dialogo = new JDialog(
                this,
                "Error de Inicio de Sesión",
                true
        );

        JPanel panel = Estilo.vertical(Color.WHITE);

        Estilo.margen(panel, 18);

        Estilo.agregar(panel,
                Estilo.titulo("Error de Inicio de Sesión"));

        Estilo.espacio(panel, 12);

        Estilo.agregar(panel,
                Estilo.texto(
                        "El correo electrónico o contraseña son incorrectos.\n"
                        + "Intenta iniciar sesión nuevamente.",
                        Color.WHITE
                ));

        JButton aceptar = Estilo.boton(
                "Aceptar",
                Color.RED,
                Color.WHITE
        );

        aceptar.addActionListener(e -> dialogo.dispose());

        Estilo.agregar(panel, Estilo.fila(aceptar));

        dialogo.add(panel);
        dialogo.setSize(360, 210);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            Estilo.configurar();
            new FrmInicioSesion().setVisible(true);
        });
    }
}