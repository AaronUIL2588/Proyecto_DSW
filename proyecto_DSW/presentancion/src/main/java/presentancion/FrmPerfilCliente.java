package presentancion;

import servicios.UsuarioServicio;
import servicios.ProyectoServicio;
import enumeradores.EstadoProyecto;

import entidades.Usuario;
import enumeradores.EstadoVerificacion;
import java.awt.*;
import javax.swing.*;

/**
 * Muestra los datos de la cuenta, su estado de verificación y el recuento de proyectos
 * activos y finalizados.
 *
 * @author aaron
 */
public class FrmPerfilCliente extends JFrame {
    private Usuario usuario;
    private final JLabel identidad = new JLabel("Inicia sesión para consultar tu perfil.");
    private final JLabel estado = new JLabel();
    private final JLabel activos = contador("Activos", Estilo.VERDE);
    private final JLabel finalizados = contador("Finalizados", Estilo.MORADO);
    private final JButton postular = Estilo.boton("Postularme para Freelancer", new Color(255, 112, 20), Color.WHITE);
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtPaterno = new JTextField();
    private final JTextField txtMaterno = new JTextField();
    private final JTextField txtUsuario = new JTextField();
    private final JTextField txtCorreo = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtDescripcion = new JTextField();
    private final JButton guardar = Estilo.boton("Guardar Cambios", new Color(132, 120, 237), Color.WHITE);
    /**
     * Agrupa el perfil y los contadores que se actualizan juntos en la pantalla.
     *
     * @param usuario Usuario consultado.
     * @param activos Cantidad de proyectos activos.
     * @param finalizados Cantidad de proyectos finalizados.
     */
    private record Resumen(Usuario usuario, long activos, long finalizados) {}

    /**
     * Abre el perfil del cliente y consulta los datos con los que se llenará el
     * formulario.
     *
     * @param usuario Usuario autenticado.
     */
    public FrmPerfilCliente(Usuario usuario) {
        this.usuario = usuario;
        Estilo.ventana(this, "Mi perfil de cliente", 980, 850);
        add(Estilo.navegacion(this, usuario, "Mi Perfil"), BorderLayout.NORTH);
        JPanel contenido = new JPanel(new BorderLayout(0, 18));
        contenido.setBorder(BorderFactory.createEmptyBorder(24, 90, 24, 90));
        JPanel resumen = new JPanel(new BorderLayout(20, 12));
        resumen.setBackground(Color.WHITE);
        Estilo.margen(resumen, 18);
        resumen.add(identidad);
        estado.setForeground(Estilo.VERDE);
        resumen.add(estado, BorderLayout.EAST);
        JPanel contadores = new JPanel(new GridLayout(1, 2, 24, 0));
        contadores.setOpaque(false);
        contadores.add(finalizados);
        contadores.add(activos);
        resumen.add(contadores, BorderLayout.SOUTH);
        contenido.add(resumen, BorderLayout.NORTH);
        contenido.add(editor());
        JPanel inferior = Estilo.vertical(Color.WHITE);
        Estilo.margen(inferior, 14);
        JButton pago = Estilo.boton("Actualizar método de pago");
        pago.setEnabled(false);
        pago.setToolTipText("La conexión con el banco se implementará después.");
        Estilo.agregar(inferior, Estilo.fila(new JLabel("Método de pago pendiente"), pago));
        Estilo.espacio(inferior, 12);
        postular.setEnabled(false);
        postular.addActionListener(e -> {
            if (this.usuario.getEstadoVerificacion() == EstadoVerificacion.VERIFICADO) {
                Estilo.abrir(this, new FrmExplorarProyectos(this.usuario));
            } else {
                Estilo.abrir(this, new FrmSolicitudFreelancer(this.usuario));
            }
        });
        Estilo.agregar(inferior, postular);
        contenido.add(inferior, BorderLayout.SOUTH);
        add(Estilo.scroll(contenido));
        Estilo.ejecutar(this, () -> {
            Usuario perfil = new UsuarioServicio().obtenerPerfil(usuario.getId());
            var proyectos = new ProyectoServicio().listarProyectosDeUsuario(usuario.getId());
            return new Resumen(perfil,
                    proyectos.stream().filter(p -> p.getEstado() == EstadoProyecto.ACTIVO).count(),
                    proyectos.stream().filter(p -> p.getEstado() == EstadoProyecto.FINALIZADO).count());
        }, resumenPerfil -> {
            mostrarDatos(resumenPerfil.usuario());
            mostrarIdentidad(resumenPerfil.usuario());
            activos.setText("Activos: " + resumenPerfil.activos());
            finalizados.setText("Finalizados: " + resumenPerfil.finalizados());
        });
    }

    /**
     * Actualiza el nombre, el estado de verificación y el acceso disponible para el
     * freelancer.
     *
     * @param usuario Perfil que se acaba de consultar o guardar.
     */
    private void mostrarIdentidad(Usuario usuario) {
        this.usuario = usuario;
        identidad.setText(Estilo.nombre(usuario) + " · @" + usuario.getNombreUsuario());
        estado.setText("Estado: " + (usuario.getEstadoVerificacion() == null ? "Sin verificar" : usuario.getEstadoVerificacion()));
        estado.setForeground(usuario.getEstadoVerificacion() == EstadoVerificacion.VERIFICADO
                ? Estilo.VERDE : Color.DARK_GRAY);
        postular.setText(usuario.getEstadoVerificacion() == EstadoVerificacion.VERIFICADO
                ? "Explorar proyectos para postularme" : "Postularme para Freelancer");
        postular.setEnabled(true);
        Component anterior = ((BorderLayout) getContentPane().getLayout()).getLayoutComponent(BorderLayout.NORTH);
        if (anterior != null) getContentPane().remove(anterior);
        add(Estilo.navegacion(this, usuario, "Mi Perfil"), BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    /**
     * Crea una etiqueta para mostrar la cantidad de proyectos de un estado.
     *
     * @param nombre Nombre del estado mostrado.
     * @param color Color de fondo del contador.
     * @return Etiqueta que se actualiza al cargar el perfil.
     */
    private static JLabel contador(String nombre, Color color) {
        JLabel label = new JLabel(nombre + ": —", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(color);
        label.setForeground(Color.WHITE);
        Estilo.margen(label, 10);
        return label;
    }

    /**
     * Prepara los campos editables y el botón para guardar sus valores.
     *
     * @return Panel de edición del perfil.
     */
    private JPanel editor() {
        JPanel panel = Estilo.vertical(Color.WHITE);
        Estilo.margen(panel, 20);
        Estilo.agregar(panel, new JLabel("Editar Perfil"));
        Estilo.espacio(panel, 10);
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
        Estilo.agregar(panel, campos);
        Estilo.espacio(panel, 16);
        guardar.setEnabled(false);
        guardar.addActionListener(e -> guardarPerfil());
        Estilo.agregar(panel, guardar);
        return panel;
    }

    /**
     * Llena los campos con el perfil recuperado y habilita el guardado.
     *
     * @param usuario Usuario cuyos datos se muestran en el editor.
     */
    private void mostrarDatos(Usuario usuario) {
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
        Estilo.ejecutar(this, () -> {
            UsuarioServicio servicio = new UsuarioServicio();
            // Se parte del perfil guardado para conservar los datos que este formulario no
            // edita.
            Usuario perfil = servicio.obtenerPerfil(usuario.getId());
            perfil.setNombres(nombres);
            perfil.setApellidoPaterno(paterno);
            perfil.setApellidoMaterno(materno);
            perfil.setNombreUsuario(alias);
            perfil.setCorreo(correo);
            perfil.setTelefono(telefono);
            perfil.setDescripcion(descripcion);
            servicio.actualizarPerfil(perfil);
            return perfil;
        }, perfil -> {
            mostrarIdentidad(perfil);
            JOptionPane.showMessageDialog(this, "Perfil actualizado correctamente.");
        });
    }
}
