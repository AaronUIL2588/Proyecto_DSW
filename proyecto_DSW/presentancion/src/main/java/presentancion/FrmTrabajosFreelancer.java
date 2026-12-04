package presentancion;

import enumeradores.EstadoPostulacion;
import interfaces.IPostulacionServicio;
import servicios.PostulacionServicio;
import entidades.*;
import java.awt.*;
import java.util.List;
import javax.swing.*;

/**
 * Muestra los proyectos asignados y el estado de las postulaciones del freelancer.
 *
 * @author aaron
 */
public class FrmTrabajosFreelancer extends JFrame {
    private final Usuario usuario;
    private final IPostulacionServicio postulacionServicio = new PostulacionServicio();

    private final JComboBox<String> vista = new JComboBox<>(new String[]{"Trabajos asignados", "Mis postulaciones"});
    private final JPanel tarjetas = new JPanel(new GridLayout(0, 2, 20, 24));
    private final JLabel estado = new JLabel("Inicia sesión con una cuenta verificada.");
    private List<Proyecto> trabajos = List.of();
    private List<Postulacion> postulaciones = List.of();

    /**
     * Muestra los trabajos asignados al freelancer.
     *
     * @param usuario Cuenta verificada que abrió la pantalla.
     */
    public FrmTrabajosFreelancer(Usuario usuario) { this(usuario, false); }

    public FrmTrabajosFreelancer(Usuario usuario, boolean mostrarPostulaciones) {
        this.usuario = usuario;
        Estilo.prepararFreelancer(this, usuario, "Mis trabajos", "Mis Trabajos", Estilo.FONDO);
        iniciarComponentes(mostrarPostulaciones);
        cargar();
    }

    private void iniciarComponentes(boolean mostrarPostulaciones) {
        JPanel contenido = new JPanel(new BorderLayout(0, 20));
        Estilo.margen(contenido, 20);
        JButton actualizar = Estilo.boton("Actualizar");
        actualizar.addActionListener(e -> cargar());
        vista.setSelectedIndex(mostrarPostulaciones ? 1 : 0);
        vista.addActionListener(e -> mostrar());
        JPanel superior = new JPanel(new BorderLayout(0, 10));
        superior.add(Estilo.fila(vista, actualizar), BorderLayout.NORTH);
        superior.add(estado);
        contenido.add(superior, BorderLayout.NORTH);
        JPanel lista = new JPanel(new BorderLayout());
        lista.add(tarjetas, BorderLayout.NORTH);
        contenido.add(Estilo.scroll(lista));
        add(contenido);
    }

    private void cargar() {
        tarjetas.removeAll();
        trabajos = List.of();
        postulaciones = List.of();
        tarjetas.revalidate();
        tarjetas.repaint();
        estado.setText("Consultando tus trabajos y postulaciones…");
        Estilo.ejecutar(this, () -> postulacionServicio.listarPorUsuario(usuario.getId()), lista -> {
            postulaciones = lista;
            trabajos = lista.stream().filter(p -> p.getEstadoPostulacion() == EstadoPostulacion.ACEPTADA)
                    .map(Postulacion::getProyecto).toList();
            mostrar();
        });
    }

    private void mostrar() {
        tarjetas.removeAll();
        if (vista.getSelectedIndex() == 0) {
            for (Proyecto p : trabajos) {
                tarjetas.add(Estilo.tarjetaTrabajo(p, "Estado: " + p.getEstado(), "Seleccionar",
                        () -> Estilo.abrir(this, new FrmDetalleFreelancer(usuario, p.getId()))));
            }
        } else {
            for (Postulacion post : postulaciones) {
                Proyecto p = post.getProyecto();
                tarjetas.add(Estilo.tarjetaTrabajo(p, "Postulación: " + post.getEstadoPostulacion(), "Ver Postulación",
                        () -> Estilo.abrir(this, new FrmPostulacionProyecto(usuario, p.getId(), FrmPostulacionProyecto.Origen.POSTULACIONES))));
            }
        }
        int cantidad = tarjetas.getComponentCount();
        estado.setText(cantidad > 0 ? cantidad + " resultados" : vista.getSelectedIndex() == 0
                ? "Todavía no tienes proyectos asignados." : "Todavía no has enviado postulaciones.");
        if (cantidad % 2 != 0) tarjetas.add(new JPanel());
        tarjetas.revalidate();
        tarjetas.repaint();
    }
}
