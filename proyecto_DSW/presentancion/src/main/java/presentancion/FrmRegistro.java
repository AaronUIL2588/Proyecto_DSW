package presentancion;

import interfaces.IUsuarioServicio;
import APIs.apimarket.ApiMarketValidadorCedula;
import servicios.UsuarioServicio;

import entidades.Usuario;
import enumeradores.EstadoVerificacion;
import java.awt.*;
import javax.swing.*;

/**
 * Registro de una cuenta de cliente con opción de solicitar la verificación de cédula como
 * freelancer.
 *
 * @author aaron
 */
public class FrmRegistro extends JFrame {
    private JTextField txtNombre, txtUsuario, txtCorreo, txtCedula;
    private JTextField txtApellidoPaterno, txtApellidoMaterno, txtTelefono;
    private JPasswordField txtContrasena, txtConfirmar;
    private JComboBox<String> cmbHabilidades;
    private JPanel panelFreelancer;
    private JButton btnCliente, btnFreelancer;
    private boolean esFreelancer;

    /**
     * Abre el registro con la opción de cliente seleccionada.
     */
    public FrmRegistro() {
        this(false);
    }

    /**
     * Prepara el registro en la modalidad elegida.
     *
     * @param freelancer {@code true} para mostrar desde el inicio los campos de freelancer.
     */
    public FrmRegistro(boolean freelancer) {
        Estilo.ventana(this, "Registrarse", 580, 770);
        iniciarComponentes();
        cambiarTipo(freelancer);
    }

    /**
     * Prepara los datos de la cuenta, la confirmación de contraseña y los campos
     * opcionales de cédula.
     */
    private void iniciarComponentes() {
        JPanel formulario = Estilo.vertical(Estilo.FONDO);
        Estilo.margen(formulario, 38);
        
        Estilo.agregar(formulario, Estilo.titulo("Registrarse"));
        Estilo.espacio(formulario, 18);
        
        agregarSelectorTipoCuenta(formulario);
        agregarDatosCuenta(formulario);

        panelFreelancer = crearPanelFreelancer();
        Estilo.agregar(formulario, panelFreelancer);
        
        agregarAccionesRegistro(formulario);
        add(Estilo.scroll(formulario));
    }

    private void agregarAccionesRegistro(JPanel formulario) {
        Estilo.espacio(formulario, 22);
        JButton registrar = Estilo.boton("Registrarse", Estilo.AZUL, Color.WHITE);
        registrar.addActionListener(e -> registrarUsuario());
        JButton cancelar = Estilo.boton("Cancelar", Estilo.GRIS, Color.WHITE);
        cancelar.addActionListener(e -> Estilo.abrir(this, new FrmInicioSesion()));
        Estilo.agregar(formulario, Estilo.fila(registrar, cancelar));
        Estilo.espacio(formulario, 12);
        JTextArea nota = Estilo.texto("*Al seleccionar un método de pago, se agregará\n"
                + "el método de pago desde un sistema externo.", Estilo.FONDO);
        nota.setForeground(new Color(120, 110, 110));
        nota.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        Estilo.agregar(formulario, nota);
    }

    private JPanel crearPanelFreelancer() {
        JPanel panel = Estilo.vertical(Estilo.FONDO);
        Estilo.espacio(panel, 14);
        cmbHabilidades = new JComboBox<>(Estilo.CATEGORIAS);
        cmbHabilidades.setSelectedItem("Diseño Digital");
        cmbHabilidades.setEnabled(false);
        cmbHabilidades.setToolTipText("Pendiente: el modelo de Usuario todavía no incluye habilidades.");
        Estilo.agregar(panel, Estilo.campo("Habilidades", cmbHabilidades));
        Estilo.espacio(panel, 14);
        Estilo.agregar(panel, new JLabel("Validación"));
        JRadioButton si = new JRadioButton("Sí");
        JRadioButton no = new JRadioButton("No", true);
        ButtonGroup cedula = new ButtonGroup();
        cedula.add(si);
        cedula.add(no);
        Estilo.agregar(panel, Estilo.fila(new JLabel("¿Tienes cédula?"), si, no));
        txtCedula = new JTextField();
        txtCedula.setEnabled(false);
        si.addActionListener(e -> txtCedula.setEnabled(true));
        no.addActionListener(e -> txtCedula.setEnabled(false));
        Estilo.agregar(panel, Estilo.campo("Número de cédula profesional", txtCedula));
        return panel;
    }

    private void agregarDatosCuenta(JPanel formulario) {
        txtNombre = new JTextField();
        txtUsuario = new JTextField();
        JPanel nombres = new JPanel(new GridLayout(1, 2, 14, 0));
        nombres.add(Estilo.campo("Nombres", txtNombre));
        nombres.add(Estilo.campo("Nombre de usuario", txtUsuario));
        nombres.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        Estilo.agregar(formulario, nombres);
        Estilo.espacio(formulario, 10);
        txtApellidoPaterno = new JTextField();
        txtApellidoMaterno = new JTextField();
        JPanel apellidos = new JPanel(new GridLayout(1, 2, 14, 0));
        apellidos.add(Estilo.campo("Apellido paterno", txtApellidoPaterno));
        apellidos.add(Estilo.campo("Apellido materno", txtApellidoMaterno));
        apellidos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        Estilo.agregar(formulario, apellidos);
        txtTelefono = new JTextField();
        Estilo.espacio(formulario, 10);
        Estilo.agregar(formulario, Estilo.campo("Teléfono", txtTelefono));
        txtCorreo = new JTextField();
        txtContrasena = new JPasswordField();
        txtConfirmar = new JPasswordField();
        Estilo.espacio(formulario, 10);
        Estilo.agregar(formulario, Estilo.campo("Correo electrónico", txtCorreo));
        Estilo.espacio(formulario, 10);
        Estilo.agregar(formulario, Estilo.campo("Contraseña", txtContrasena));
        Estilo.espacio(formulario, 10);
        Estilo.agregar(formulario, Estilo.campo("Confirma contraseña", txtConfirmar));
    }

    private void agregarSelectorTipoCuenta(JPanel formulario) {
        btnCliente = new JButton("<html>Publicar Un Proyecto<br>"
                + "<small>Contrata freelancers o lanza<br>un proyecto.</small></html>");
        btnFreelancer = new JButton("<html>Postularme<br>"
                + "<small>Ofrece tus servicios y trabaja<br>en proyectos.</small></html>");
        btnCliente.setFocusPainted(false);
        btnFreelancer.setFocusPainted(false);
        btnCliente.setBorder(Estilo.BORDE);
        btnFreelancer.setBorder(Estilo.BORDE);
        JPanel tipos = new JPanel(new GridLayout(1, 2, 10, 0));
        tipos.add(btnCliente);
        tipos.add(btnFreelancer);
        tipos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        tipos.setPreferredSize(new Dimension(450, 70));
        Estilo.agregar(formulario, tipos);
        btnCliente.addActionListener(e -> cambiarTipo(false));
        btnFreelancer.addActionListener(e -> cambiarTipo(true));
        Estilo.espacio(formulario, 18);
    }

    /**
     * Actualiza la opción seleccionada y la visibilidad de los campos de freelancer.
     *
     * @param freelancer Indica si el usuario eligió ofrecer sus servicios.
     */
    private void cambiarTipo(boolean freelancer) {
        esFreelancer = freelancer;
        btnCliente.setBackground(freelancer ? Estilo.FONDO : Estilo.MORADO);
        btnCliente.setForeground(freelancer ? Color.BLACK : Color.WHITE);
        btnFreelancer.setBackground(freelancer ? new Color(255, 112, 20) : Estilo.FONDO);
        btnFreelancer.setForeground(freelancer ? Color.WHITE : Color.BLACK);
        panelFreelancer.setVisible(freelancer);
        setMinimumSize(Estilo.tamanoVisible(580, 600));
        setSize(Estilo.tamanoVisible(620, freelancer ? 920 : 770));
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    /**
     * Comprueba las contraseñas, solicita la validación de cédula cuando corresponde y
     * abre Mis Proyectos tras guardar la cuenta.
     */
    private void registrarUsuario() {
        char[] clave = txtContrasena.getPassword();
        char[] confirmacion = txtConfirmar.getPassword();
        try {
            if (!java.util.Arrays.equals(clave, confirmacion)) {
                throw new IllegalArgumentException("Las contraseñas no coinciden.");
            }
            Usuario usuario = new Usuario();
            usuario.setNombres(txtNombre.getText().trim());
            usuario.setApellidoPaterno(txtApellidoPaterno.getText().trim());
            usuario.setApellidoMaterno(txtApellidoMaterno.getText().trim());
            usuario.setNombreUsuario(txtUsuario.getText().trim());
            usuario.setTelefono(txtTelefono.getText().trim());
            usuario.setCorreo(txtCorreo.getText().trim());
            usuario.setContrasenia(new String(clave));
            boolean consultar = esFreelancer && txtCedula.isEnabled();
            if (consultar) {
                String numero = txtCedula.getText().trim();
                if (numero.isEmpty()) throw new IllegalArgumentException("Escribe tu número de cédula.");
                usuario.setNumeroCedulaProfesional(numero);
            }
            Estilo.ejecutar(this, () -> {
                IUsuarioServicio servicio = consultar
                        ? UsuarioServicio.conValidador(new ApiMarketValidadorCedula()) : new UsuarioServicio();
                return servicio.registrarUsuario(usuario);
            }, registrado -> {
                if (registrado.getEstadoVerificacion() == EstadoVerificacion.RECHAZADO) {
                    JOptionPane.showMessageDialog(this,
                            "Cuenta creada. La cédula no se encontró. Puedes volver a solicitar la verificación desde Mi Perfil.");
                }
                Estilo.abrir(this, new FrmMisProyectos(registrado));
            });
        } catch (IllegalArgumentException e) {
            Estilo.mostrarAviso(this, e.getMessage());
        } finally {
            java.util.Arrays.fill(clave, '\0');
            java.util.Arrays.fill(confirmacion, '\0');
        }
    }
}
