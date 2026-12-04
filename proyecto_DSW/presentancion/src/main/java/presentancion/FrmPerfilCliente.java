package presentancion;

import interfaces.IUsuarioServicio;
import interfaces.IProyectoServicio;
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
    private final IUsuarioServicio usuarioServicio = new UsuarioServicio();
    private final IProyectoServicio proyectoServicio = new ProyectoServicio();

    private Usuario usuario;
    private final JLabel identidad = new JLabel("Inicia sesión para consultar tu perfil.");
    private final JLabel estado = new JLabel();
    private final JLabel activos = contador("Activos", Estilo.VERDE);
    private final JLabel finalizados = contador("Finalizados", Estilo.MORADO);
    private final JButton postular = Estilo.boton("Postularme para Freelancer", new Color(255, 112, 20), Color.WHITE);
    private final PanelDatosPerfil editor;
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
        editor = new PanelDatosPerfil(this, usuario.getId(), usuarioServicio, this::mostrarIdentidad);
        contenido.add(editor);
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
                Estilo.abrir(this, new FrmPerfilFreelancer(this.usuario));
            } else {
                Estilo.abrir(this, new FrmSolicitudFreelancer(this.usuario));
            }
        });
        Estilo.agregar(inferior, postular);
        contenido.add(inferior, BorderLayout.SOUTH);
        add(Estilo.scroll(contenido));
        Estilo.ejecutar(this, () -> {
            Usuario perfil = usuarioServicio.obtenerPerfil(usuario.getId());
            var proyectos = proyectoServicio.listarProyectosDeUsuario(usuario.getId());
            return new Resumen(perfil,
                    proyectos.stream().filter(p -> p.getEstado() == EstadoProyecto.ACTIVO).count(),
                    proyectos.stream().filter(p -> p.getEstado() == EstadoProyecto.FINALIZADO).count());
        }, resumenPerfil -> {
            editor.mostrar(resumenPerfil.usuario());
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
                ? "Cambiar vista a Freelancer" : "Postularme para Freelancer");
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
}
