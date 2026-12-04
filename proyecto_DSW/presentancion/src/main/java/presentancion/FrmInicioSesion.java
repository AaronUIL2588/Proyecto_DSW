package presentancion;

import interfaces.IUsuarioServicio;
import servicios.UsuarioServicio;
import servicios.NegocioException;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;

/**
 * Pantalla de acceso a la plataforma. Desde aquí se puede iniciar sesión o abrir el
 * registro de una cuenta.
 *
 * @author aaron
 */
public class FrmInicioSesion extends JFrame {
    private final IUsuarioServicio usuarioServicio = new UsuarioServicio();


    private JTextField txtCorreo;
    private JPasswordField txtContrasena;

    /**
     * Prepara el formulario de acceso por correo y contraseña.
     */
    public FrmInicioSesion() {
        Estilo.ventana(this, "Iniciar sesión", 560, 400);
        iniciarComponentes();
    }

    /**
     * Configura los campos de acceso y enlaza los botones de registro e inicio de sesión.
     */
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

    /**
     * Valida los campos, consulta las credenciales y abre Mis Proyectos con el usuario
     * autenticado.
     */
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
                return usuarioServicio.iniciarSesion(correo, contrasenia);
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

    /**
     * Muestra el aviso que permite volver a intentar el acceso con otras credenciales.
     */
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

    /**
     * Aplica el estilo de la aplicación y abre la primera ventana en el hilo de Swing.
     *
     * @param args Argumentos de ejecución de Java.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            Estilo.configurar();
            new FrmInicioSesion().setVisible(true);
        });
    }
}