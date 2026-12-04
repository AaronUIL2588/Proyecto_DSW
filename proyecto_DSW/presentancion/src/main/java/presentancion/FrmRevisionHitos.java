package presentancion;

import interfaces.IProyectoServicio;
import interfaces.IHitoServicio;
import servicios.NegocioException;
import entidades.Usuario;
import entidades.Proyecto;
import servicios.ProyectoServicio;
import servicios.HitoServicio;
import java.util.List;

import entidades.Hito;
import enumeradores.EstadoHito;
import enumeradores.EstadoProyecto;
import java.awt.*;
import javax.swing.*;

/**
 * Permite al dueño revisar las entregas marcadas como completadas en su proyecto.
 *
 * @author aaron
 */
public class FrmRevisionHitos extends JFrame {
    private final IProyectoServicio proyectoServicio = new ProyectoServicio();
    private final IHitoServicio hitoServicio = new HitoServicio();

    private final Long proyectoId;
    private final JPanel lista = Estilo.vertical(Estilo.FONDO);
    private final JLabel titulo = Estilo.titulo("Revisar hitos");

    private final Usuario usuario;
    /**
     * Reúne el proyecto y los hitos que se revisan en la misma consulta de pantalla.
     *
     * @param proyecto Proyecto del dueño autenticado.
     * @param hitos Hitos que pertenecen al proyecto.
     */
    private record Revision(Proyecto proyecto, List<Hito> hitos) {}

    /**
     * Abre la revisión de entregas de un proyecto específico.
     *
     * @param usuario Usuario que solicita revisar las entregas.
     * @param proyectoId Identificador del proyecto seleccionado.
     */
    public FrmRevisionHitos(Usuario usuario, Long proyectoId) {
        this.usuario = usuario;
        this.proyectoId = proyectoId;
        Estilo.ventana(this, "Revisar hitos", 1100, 780);
        add(Estilo.navegacion(this, usuario, "Mis Proyectos"), BorderLayout.NORTH);
        JPanel contenido = new JPanel(new BorderLayout(0, 24));
        Estilo.margen(contenido, 28);
        JButton volver = Estilo.boton("Volver");
        volver.addActionListener(e -> Estilo.abrir(this, new FrmDetalleProyecto(usuario, proyectoId)));
        JPanel encabezado = new JPanel(new BorderLayout(20, 0));
        encabezado.add(titulo);
        encabezado.add(volver, BorderLayout.EAST);
        contenido.add(encabezado, BorderLayout.NORTH);
        contenido.add(Estilo.scroll(lista));
        add(contenido);
        cargar();
    }

    /**
     * Comprueba que el proyecto pertenece al usuario y muestra los hitos completados
     * pendientes de revisión.
     */
    private void cargar() {
        lista.removeAll();
        Estilo.ejecutar(this, () -> {
            Proyecto proyecto = proyectoServicio.obtenerProyecto(proyectoId);
            if (!usuario.getId().equals(proyecto.getUsuario().getId())) {
                throw new NegocioException("Solo el dueño puede revisar los hitos del proyecto.");
            }
            return new Revision(proyecto, hitoServicio.listarPorProyecto(proyectoId));
        }, datos -> {
            titulo.setText("Revisar hitos · " + datos.proyecto().getTitulo());
            lista.removeAll();
            for (Hito hito : datos.hitos()) {
                if (hito.getEstado() != EstadoHito.COMPLETADO) continue;
                Estilo.agregar(lista, tarjeta(hito, datos.proyecto().getEstado() == EstadoProyecto.ACTIVO));
                Estilo.espacio(lista, 20);
            }
            if (lista.getComponentCount() == 0) {
                Estilo.agregar(lista, new JLabel("No hay hitos completados pendientes de revisión."));
            }
            lista.revalidate();
            lista.repaint();
        });
    }

    /**
     * Muestra la descripción y las notas de entrega con las opciones para resolver la
     * revisión.
     *
     * @param hito Hito completado que se va a revisar.
     * @param activo Indica si el proyecto todavía permite aprobar o rechazar la entrega.
     * @return Tarjeta de revisión del hito.
     */
    private JPanel tarjeta(Hito hito, boolean activo) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 14));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(Estilo.BORDE,
                BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.add(Estilo.titulo(hito.getNombre()));
        encabezado.add(new JLabel("Completado · Pendiente de revisión"), BorderLayout.EAST);
        tarjeta.add(encabezado, BorderLayout.NORTH);
        // La entidad Hito no registra autor: no atribuir la entrega a un freelancer inventado.
        tarjeta.add(Estilo.texto("Descripción: " + hito.getDescripcion() + "\n\nEntrega: "
                + (hito.getNotas() == null || hito.getNotas().isBlank() ? "Sin notas." : hito.getNotas()), Color.WHITE));
        JButton aprobar = Estilo.boton("Aprobar", Estilo.VERDE, Color.WHITE);
        JButton rechazar = Estilo.boton("Rechazar", new Color(218, 35, 39), Color.WHITE);
        aprobar.setEnabled(activo);
        rechazar.setEnabled(activo);
        aprobar.addActionListener(e -> decidir(hito, true));
        rechazar.addActionListener(e -> decidir(hito, false));
        JPanel acciones = Estilo.fila(aprobar, rechazar);
        ((FlowLayout) acciones.getLayout()).setAlignment(FlowLayout.RIGHT);
        tarjeta.add(acciones, BorderLayout.SOUTH);
        tarjeta.setPreferredSize(new Dimension(980, 220));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));
        return tarjeta;
    }

    /**
     * Pide confirmación antes de aprobar o rechazar el hito y actualiza las entregas
     * pendientes.
     *
     * @param hito Hito seleccionado por el dueño.
     * @param aprobar {@code true} para aprobar la entrega; {@code false} para rechazarla.
     */
    private void decidir(Hito hito, boolean aprobar) {
        String accion = aprobar ? "aprobar" : "rechazar";
        if (JOptionPane.showConfirmDialog(this, "¿Deseas " + accion + " el hito " + hito.getNombre() + "?",
                "Revisar entrega", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Estilo.ejecutar(this, () -> {
            if (aprobar) hitoServicio.aprobarHito(hito.getId());
            else hitoServicio.rechazarHito(hito.getId());
            return true;
        }, resultado -> cargar());
    }
}
