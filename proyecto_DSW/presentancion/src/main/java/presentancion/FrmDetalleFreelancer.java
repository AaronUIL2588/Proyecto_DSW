package presentancion;

import entidades.Proyecto;
import java.util.List;
import interfaces.IHitoServicio;
import servicios.HitoServicio;
import interfaces.IProyectoServicio;
import servicios.ProyectoServicio;
import entidades.Usuario;
import entidades.Hito;
import enumeradores.EstadoHito;
import java.awt.*;
import javax.swing.*;

/**
 * Detalle de un trabajo asignado con su descripción, hitos y acceso a las entregas.
 *
 * @author aaron
 */
public class FrmDetalleFreelancer extends JFrame {
    private final Usuario usuario;
    private final IProyectoServicio proyectoServicio = new ProyectoServicio();
    private final IHitoServicio hitoServicio = new HitoServicio();

    private final Long proyectoId;
    private final JPanel contenido = new JPanel(new BorderLayout(0, 16));

    private record Detalle(Proyecto proyecto, List<Hito> hitos) {}

    /**
     * Abre el detalle de un proyecto asignado.
     *
     * @param usuario Cuenta verificada que abrió la pantalla.
     * @param proyectoId Identificador del proyecto seleccionado.
     */
    public FrmDetalleFreelancer(Usuario usuario, Long proyectoId) {
        this.usuario = usuario;
        this.proyectoId = proyectoId;
        Estilo.prepararFreelancer(this, usuario, "Detalle del trabajo", "Mis Trabajos", Color.WHITE);
        contenido.setBackground(Color.WHITE);
        Estilo.margen(contenido, 20);
        contenido.add(Estilo.encabezado("Selecciona un proyecto asignado en Mis Trabajos.",
                () -> Estilo.abrir(this, new FrmTrabajosFreelancer(usuario))), BorderLayout.NORTH);
        add(Estilo.scroll(contenido));
        Estilo.ejecutar(this, this::consultar, this::mostrar);
    }

    private Detalle consultar() {
        List<Hito> hitos = hitoServicio.listarDeTrabajo(usuario.getId(), proyectoId);
        return new Detalle(proyectoServicio.obtenerProyecto(proyectoId), hitos);
    }

    private void mostrar(Detalle datos) {
        contenido.removeAll();
        contenido.add(Estilo.encabezado(datos.proyecto().getTitulo(),
                () -> Estilo.abrir(this, new FrmTrabajosFreelancer(usuario))), BorderLayout.NORTH);
        JPanel centro = Estilo.vertical(Color.WHITE);
        Estilo.agregar(centro, Estilo.resumen(datos.proyecto()));
        Estilo.espacio(centro, 14);
        if (datos.hitos().isEmpty()) Estilo.agregar(centro, new JLabel("Este proyecto todavía no tiene hitos."));
        for (Hito h : datos.hitos()) {
            Estilo.agregar(centro, crearTarjetaHito(h));
            Estilo.espacio(centro, 12);
        }
        JButton gestionar = Estilo.boton("Gestionar Hitos", Estilo.AZUL, Color.WHITE);
        gestionar.addActionListener(e -> Estilo.abrir(this, new FrmHitosProyecto(usuario, proyectoId)));
        Estilo.agregar(centro, gestionar);
        contenido.add(centro);
        contenido.revalidate();
        contenido.repaint();
    }

    private JPanel crearTarjetaHito(Hito h) {
        JPanel tarjeta = Estilo.redondeado(Color.WHITE);
        tarjeta.setLayout(new BorderLayout(14, 0));
        Estilo.margen(tarjeta, 18);
        tarjeta.add(Estilo.fila(Estilo.indicador(h.getEstado() == EstadoHito.APROBADO)), BorderLayout.WEST);
        JPanel texto = Estilo.vertical(Color.WHITE);
        Estilo.agregar(texto, new JLabel(h.getNombre()));
        Estilo.agregar(texto, new JLabel("Estado: " + h.getEstado()));
        JTextArea descripcion = Estilo.texto(h.getDescripcion(), Color.WHITE);
        descripcion.setRows(2);
        Estilo.agregar(texto, Estilo.scroll(descripcion));
        tarjeta.add(texto);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));
        tarjeta.setPreferredSize(new Dimension(640, 125));
        return tarjeta;
    }
}
