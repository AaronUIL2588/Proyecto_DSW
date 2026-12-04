package presentancion;

import entidades.Usuario;
import interfaces.IUsuarioServicio;
import java.awt.*;
import java.util.function.Consumer;
import javax.swing.*;

/**
 * Editor compartido por las vistas de cliente y freelancer de una misma cuenta.
 *
 * @author aaron
 */
final class PanelDatosPerfil extends JPanel {
    private final JFrame ventana;
    private final Long idUsuario;
    private final IUsuarioServicio usuarioServicio;
    private final Consumer<Usuario> alGuardar;
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtPaterno = new JTextField();
    private final JTextField txtMaterno = new JTextField();
    private final JTextField txtUsuario = new JTextField();
    private final JTextField txtCorreo = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtDescripcion = new JTextField();
    private final JButton guardar = Estilo.boton("Guardar Cambios", new Color(132, 120, 237), Color.WHITE);

    PanelDatosPerfil(JFrame ventana, Long idUsuario, IUsuarioServicio usuarioServicio, Consumer<Usuario> alGuardar) {
        this.ventana = ventana;
        this.idUsuario = idUsuario;
        this.usuarioServicio = usuarioServicio;
        this.alGuardar = alGuardar;
        iniciarComponentes();
    }

    private void iniciarComponentes() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
        Estilo.margen(this, 20);
        Estilo.agregar(this, new JLabel("Editar Perfil"));
        Estilo.espacio(this, 10);
        JPanel campos = new JPanel(new GridLayout(0, 2, 16, 10));
        campos.setOpaque(false);
        campo(campos, "Nombre(s)", txtNombre);
        campo(campos, "Nombre de usuario", txtUsuario);
        campo(campos, "Apellido paterno", txtPaterno);
        campo(campos, "Apellido materno", txtMaterno);
        campo(campos, "Correo electrónico", txtCorreo);
        campo(campos, "Teléfono", txtTelefono);
        campo(campos, "Descripción", txtDescripcion);
        campos.setMaximumSize(new Dimension(Integer.MAX_VALUE, campos.getPreferredSize().height));
        Estilo.agregar(this, campos);
        Estilo.espacio(this, 16);
        guardar.setEnabled(false);
        guardar.addActionListener(e -> guardarPerfil());
        Estilo.agregar(this, guardar);
    }

    /**
     * Llena los campos con el perfil recuperado y habilita el guardado.
     *
     * @param usuario Usuario cuyos datos se muestran en el editor.
     */
    void mostrar(Usuario usuario) {
        txtNombre.setText(usuario.getNombres());
        txtPaterno.setText(usuario.getApellidoPaterno());
        txtMaterno.setText(usuario.getApellidoMaterno());
        txtUsuario.setText(usuario.getNombreUsuario());
        txtCorreo.setText(usuario.getCorreo());
        txtTelefono.setText(usuario.getTelefono());
        txtDescripcion.setText(usuario.getDescripcion());
        guardar.setEnabled(true);
    }

    /**
     * Añade un campo de texto con su etiqueta al panel de edición.
     *
     * @param panel Panel donde se agrega el campo.
     * @param nombre Etiqueta visible.
     * @param control Campo en el que se captura el valor.
     */
    private void campo(JPanel panel, String nombre, JTextField control) {
        JPanel campo = Estilo.campo(nombre, control);
        campo.setBackground(Color.WHITE);
        panel.add(campo);
    }

    /**
     * Recoge los cambios del formulario y actualiza el perfil de la cuenta autenticada.
     */
    private void guardarPerfil() {
        String nombres = txtNombre.getText().trim();
        String paterno = txtPaterno.getText().trim();
        String materno = txtMaterno.getText().trim();
        String alias = txtUsuario.getText().trim();
        String correo = txtCorreo.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        Estilo.ejecutar(ventana, () -> {
            // Se parte del perfil guardado para conservar los datos que este formulario no
            // edita.
            Usuario perfil = usuarioServicio.obtenerPerfil(idUsuario);
            perfil.setNombres(nombres);
            perfil.setApellidoPaterno(paterno);
            perfil.setApellidoMaterno(materno);
            perfil.setNombreUsuario(alias);
            perfil.setCorreo(correo);
            perfil.setTelefono(telefono);
            perfil.setDescripcion(descripcion);
            usuarioServicio.actualizarPerfil(perfil);
            return perfil;
        }, perfil -> {
            alGuardar.accept(perfil);
            JOptionPane.showMessageDialog(ventana, "Perfil actualizado correctamente.");
        });
    }
}
