package presentancion;

import interfaces.IPostulacionServicio;
import servicios.PostulacionServicio;
import interfaces.IUsuarioServicio;
import servicios.UsuarioServicio;
import entidades.Usuario;
import enumeradores.EstadoProyecto;
import enumeradores.EstadoPostulacion;
import java.awt.*;
import javax.swing.*;

/**
 * Perfil, estadísticas y cambio de vista del freelancer autenticado.
 *
 * @author aaron
 */
public class FrmPerfilFreelancer extends JFrame {
    private Usuario usuario;
    private final IUsuarioServicio usuarioServicio = new UsuarioServicio();
    private final IPostulacionServicio postulacionServicio = new PostulacionServicio();

    private final JTextArea identidad = Estilo.texto("Inicia sesión para consultar tu perfil.", Color.WHITE);
    private final PanelDatosPerfil editor;
    private final JLabel completados = new JLabel("—", SwingConstants.CENTER);

    private record Perfil(Usuario usuario, long completados) {}

    /**
     * Carga el perfil editable y el número de trabajos terminados.
     *
     * @param usuario Cuenta verificada que abrió la pantalla.
     */
    public FrmPerfilFreelancer(Usuario usuario) {
        this.usuario = usuario;
        Estilo.prepararFreelancer(this, usuario, "Perfil del freelancer", "Mi Perfil", Estilo.FONDO);
        editor = new PanelDatosPerfil(this, usuario.getId(), usuarioServicio, this::mostrar);
        setSize(Estilo.tamanoVisible(980, 840));
        setLocationRelativeTo(null);
        JPanel contenido = new JPanel(new BorderLayout(0, 22));
        Estilo.margen(contenido, 28);
        contenido.add(crearResumen(), BorderLayout.NORTH);
        contenido.add(editor);
        JButton cliente = Estilo.boton("Cambiar vista a Cliente", Estilo.MORADO, Color.WHITE);
        cliente.addActionListener(e -> Estilo.abrir(this, new FrmPerfilCliente(this.usuario)));
        contenido.add(cliente, BorderLayout.SOUTH);
        add(Estilo.scroll(contenido));
        Estilo.ejecutar(this, this::consultar, perfil -> {
            editor.mostrar(perfil.usuario());
            completados.setText(Long.toString(perfil.completados()));
            mostrar(perfil.usuario());
        });
    }

    private Perfil consultar() {
        Usuario perfil = usuarioServicio.obtenerPerfil(usuario.getId());
        long terminados = postulacionServicio.listarPorUsuario(perfil.getId()).stream()
                .filter(p -> p.getEstadoPostulacion() == EstadoPostulacion.ACEPTADA)
                .map(p -> p.getProyecto()).filter(p -> p.getEstado() == EstadoProyecto.FINALIZADO)
                .map(p -> p.getId()).distinct().count();
        return new Perfil(perfil, terminados);
    }

    private JPanel crearResumen() {
        JPanel superior = Estilo.vertical(Estilo.FONDO);
        JPanel resumen = new JPanel(new BorderLayout(10, 0));
        resumen.setBackground(Color.WHITE);
        Estilo.margen(resumen, 20);
        identidad.setRows(4);
        resumen.add(identidad);
        resumen.add(new JLabel("Freelancer"), BorderLayout.EAST);
        Estilo.agregar(superior, resumen);
        Estilo.espacio(superior, 15);
        Estilo.agregar(superior, Estilo.fila(estadistica("Calificación", new JLabel("—", SwingConstants.CENTER)),
                estadistica("Completados", completados)));
        return superior;
    }

    private void mostrar(Usuario usuario) {
        this.usuario = usuario;
        identidad.setText(Estilo.nombre(usuario) + "\n@" + usuario.getNombreUsuario()
                + "\n" + usuario.getCorreo() + "\nEstado: " + usuario.getEstadoVerificacion());
        Component anterior = ((BorderLayout) getContentPane().getLayout()).getLayoutComponent(BorderLayout.WEST);
        if (anterior != null) getContentPane().remove(anterior);
        add(Estilo.menuFreelancer(this, usuario, "Mi Perfil", Estilo.FONDO), BorderLayout.WEST);
        revalidate();
        repaint();
    }

    private JPanel estadistica(String nombre, JLabel valor) {
        JPanel panel = Estilo.redondeado(Color.WHITE);
        panel.setLayout(new GridLayout(2, 1));
        Estilo.margen(panel, 10);
        panel.setPreferredSize(new Dimension(145, 70));
        panel.add(valor);
        panel.add(new JLabel(nombre, SwingConstants.CENTER));
        if (nombre.equals("Calificación")) panel.setToolTipText("Todavía no se registran calificaciones.");
        return panel;
    }
}
