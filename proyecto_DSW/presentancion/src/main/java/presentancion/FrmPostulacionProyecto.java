package presentancion;

import servicios.NegocioException;
import interfaces.IPostulacionServicio;
import servicios.PostulacionServicio;
import interfaces.IProyectoServicio;
import servicios.ProyectoServicio;
import entidades.*;
import enumeradores.EstadoProyecto;
import java.awt.*;
import javax.swing.*;

/**
 * Consulta la propuesta de la cuenta o envía una postulación al proyecto seleccionado.
 *
 * @author aaron
 */
public class FrmPostulacionProyecto extends JFrame {
    private final Usuario usuario;
    private final IProyectoServicio proyectoServicio = new ProyectoServicio();
    private final IPostulacionServicio postulacionServicio = new PostulacionServicio();

    private final Long proyectoId;
    private final JPanel contenido = new JPanel(new BorderLayout(0, 22));
    private JTextArea txtPostulacion;
    private JButton enviar;

    enum Origen { EXPLORAR, POSTULACIONES, DETALLE_CLIENTE }
    private final Origen origen;
    private record Oferta(Proyecto proyecto, Postulacion postulacion, boolean cupo) {}

    /**
     * Abre la propuesta para el proyecto elegido en Explorar.
     *
     * @param usuario Cuenta verificada que abrió la pantalla.
     * @param proyectoId Identificador del proyecto seleccionado.
     */
    public FrmPostulacionProyecto(Usuario usuario, Long proyectoId) {
        this(usuario, proyectoId, Origen.EXPLORAR);
    }

    FrmPostulacionProyecto(Usuario usuario, Long proyectoId, Origen origen) {
        this.usuario = usuario;
        this.proyectoId = proyectoId;
        this.origen = origen;
        Estilo.prepararFreelancer(this, usuario, "Postularse al proyecto",
                origen == Origen.POSTULACIONES ? "Mis Trabajos" : "Explorar", Color.WHITE);
        contenido.setBackground(Color.WHITE);
        Estilo.margen(contenido, 20);
        contenido.add(Estilo.encabezado("Selecciona un proyecto en Explorar.",
                this::volver), BorderLayout.NORTH);
        add(Estilo.scroll(contenido));
        Estilo.ejecutar(this, this::consultar, this::mostrar);
    }

    private void volver() {
        JFrame destino = switch (origen) {
            case POSTULACIONES -> new FrmTrabajosFreelancer(usuario, true);
            case DETALLE_CLIENTE -> new FrmDetalleProyecto(usuario, proyectoId);
            case EXPLORAR -> new FrmExplorarFreelancer(usuario);
        };
        Estilo.abrir(this, destino);
    }

    private Oferta consultar() {
        Proyecto proyecto = proyectoServicio.obtenerProyecto(proyectoId);
        if (usuario.getId().equals(proyecto.getUsuario().getId())) {
            throw new NegocioException("No puedes postularte a tu propio proyecto.");
        }
        Postulacion previa = postulacionServicio.listarPorUsuario(usuario.getId()).stream()
                .filter(p -> proyectoId.equals(p.getProyecto().getId())).findFirst().orElse(null);
        boolean cupo = previa == null && proyecto.getEstado() == EstadoProyecto.ACTIVO
                && postulacionServicio.tieneCupo(proyectoId);
        return new Oferta(proyecto, previa, cupo);
    }

    private void mostrar(Oferta oferta) {
        contenido.removeAll();
        Proyecto proyecto = oferta.proyecto();
        contenido.add(Estilo.encabezado(proyecto.getTitulo(),
                this::volver), BorderLayout.NORTH);
        JPanel centro = Estilo.vertical(Color.WHITE);
        Estilo.agregar(centro, Estilo.resumen(proyecto));
        Estilo.espacio(centro, 12);
        JTextArea contacto = Estilo.texto("Contacto del cliente: " + proyecto.getContacto(), new Color(132, 120, 237));
        contacto.setRows(2);
        contacto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));
        Estilo.agregar(centro, contacto);
        Estilo.espacio(centro, 20);
        Estilo.agregar(centro, crearFormulario(oferta));
        contenido.add(centro);
        contenido.revalidate();
        contenido.repaint();
    }

    private void enviar(Proyecto proyecto) {
        String mensaje = txtPostulacion.getText().trim();
        if (mensaje.isEmpty() || mensaje.length() > 255) {
            Estilo.mostrarAviso(this, "Escribe una propuesta de 1 a 255 caracteres.");
            return;
        }
        Postulacion propuesta = new Postulacion();
        propuesta.setProyecto(proyecto);
        propuesta.setUsuario(usuario);
        propuesta.setMensaje(mensaje);
        Estilo.ejecutar(this, () -> postulacionServicio.enviarPostulacion(propuesta), guardada -> {
            enviar.setEnabled(false);
            txtPostulacion.setEditable(false);
            JOptionPane.showMessageDialog(this, "Postulación enviada. Puedes consultar su estado en Mis Trabajos.");
            Estilo.abrir(this, new FrmTrabajosFreelancer(usuario, true));
        });
    }

    private JPanel crearFormulario(Oferta oferta) {
        JPanel formulario = Estilo.redondeado(Color.WHITE);
        formulario.setLayout(new BorderLayout(0, 14));
        Estilo.margen(formulario, 24);
        Postulacion previa = oferta.postulacion();
        boolean disponible = previa == null && oferta.cupo();
        String estado = previa != null ? "Estado de tu postulación: " + previa.getEstadoPostulacion()
                : disponible ? "Postularse al Proyecto" : "Este proyecto no admite nuevas postulaciones.";
        formulario.add(new JLabel(estado), BorderLayout.NORTH);
        txtPostulacion = new JTextArea(previa == null ? "" : previa.getMensaje(), 6, 30);
        txtPostulacion.setLineWrap(true);
        txtPostulacion.setWrapStyleWord(true);
        txtPostulacion.setEditable(disponible);
        formulario.add(new JScrollPane(txtPostulacion));
        enviar = Estilo.boton("Enviar Postulación", Estilo.AZUL, Color.WHITE);
        enviar.setEnabled(disponible);
        enviar.addActionListener(e -> enviar(oferta.proyecto()));
        formulario.add(enviar, BorderLayout.SOUTH);
        formulario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 285));
        return formulario;
    }
}
