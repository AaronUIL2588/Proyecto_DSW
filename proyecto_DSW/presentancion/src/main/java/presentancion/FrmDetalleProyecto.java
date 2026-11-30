package presentancion;

import servicios.ProyectoServicio;
import servicios.HitoServicio;
import servicios.PostulacionServicio;
import java.util.List;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

import entidades.*;
import enumeradores.*;
import java.awt.*;
import javax.swing.*;

/**
 * Muestra un proyecto y las acciones disponibles para quien lo consulta. El dueño puede
 * gestionar postulaciones e hitos desde esta ventana.
 *
 * @author aaron
 */
public class FrmDetalleProyecto extends JFrame {
    private final Long proyectoId;
    private final JPanel contenido = new JPanel(new BorderLayout(30, 0));

    private final Usuario usuario;
    
    /**
     * Reúne los datos que se muestran después de consultar el proyecto.
     *
     * @param proyecto Proyecto consultado.
     * @param postulaciones Postulaciones consultadas para el dueño.
     * @param hitos Hitos del proyecto.
     * @param total Importe recaudado por aportaciones.
     */
    private record Detalle(Proyecto proyecto, List<Postulacion> postulaciones, List<Hito> hitos, double total) {}

    /**
     * Abre el detalle del proyecto elegido en el listado.
     *
     * @param usuario Usuario que está consultando el proyecto.
     * @param proyectoId Identificador del proyecto seleccionado.
     */
    public FrmDetalleProyecto(Usuario usuario, Long proyectoId) {
        this.usuario = usuario;
        this.proyectoId = proyectoId;
        Estilo.ventana(this, "Detalle del proyecto", 1080, 800);
        add(Estilo.navegacion(this, usuario, ""), BorderLayout.NORTH);
        Estilo.margen(contenido, 28);
        add(Estilo.scroll(contenido));
        cargar();
    }

    /**
     * Muestra el estado de carga mientras se consultan los datos del detalle.
     */
    private void cargar() {
        contenido.removeAll();
        contenido.add(new JLabel("Consultando el proyecto..."));
        Estilo.ejecutar(this, this::consultar, this::mostrar);
        contenido.revalidate();
        contenido.repaint();
    }

    /**
     * Consulta el proyecto, sus hitos y el total recaudado. Incluye las postulaciones
     * cuando la cuenta pertenece al dueño.
     *
     * @return Datos necesarios para dibujar el detalle.
     */
    private Detalle consultar() {
        ProyectoServicio servicio = new ProyectoServicio();
        Proyecto proyecto = servicio.obtenerProyecto(proyectoId);
        // La lista de postulantes solo se consulta para la vista del dueño.
        boolean propio = usuario.getId().equals(proyecto.getUsuario().getId());
        return new Detalle(proyecto,
                propio ? new PostulacionServicio().listarPorProyecto(proyectoId) : List.of(),
                new HitoServicio().listarPorProyecto(proyectoId), servicio.obtenerTotalRecaudado(proyectoId));
    }

    /**
     * Actualiza el detalle y habilita las acciones que corresponden al usuario y al estado
     * del proyecto.
     *
     * @param datos Resultado de la consulta del proyecto.
     */
    private void mostrar(Detalle datos) {
        Proyecto proyecto = datos.proyecto();
        boolean propio = usuario.getId().equals(proyecto.getUsuario().getId());
        BorderLayout layout = (BorderLayout) getContentPane().getLayout();
        Component barraAnterior = layout.getLayoutComponent(BorderLayout.NORTH);
        if (barraAnterior != null) remove(barraAnterior);
        add(Estilo.navegacion(this, usuario, propio ? "Mis Proyectos" : "Explorar"), BorderLayout.NORTH);
        contenido.removeAll();
        JPanel izquierda = Estilo.vertical(Estilo.FONDO);
        Estilo.agregar(izquierda, Estilo.titulo(proyecto.getTitulo()));
        Estilo.espacio(izquierda, 12);
        JTextArea descripcion = Estilo.texto(proyecto.getDescripcion(), Estilo.FONDO);
        descripcion.setRows(4);
        descripcion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        Estilo.agregar(izquierda, descripcion);
        Estilo.agregar(izquierda, new JLabel("Categoría: " + proyecto.getCategoria()));
        Estilo.agregar(izquierda, new JLabel("Freelancers necesarios: " + proyecto.getCantidadFreelancer()));
        JTextArea contacto = Estilo.texto("Contacto: " + proyecto.getContacto(), Estilo.FONDO);
        contacto.setRows(2);
        contacto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        Estilo.agregar(izquierda, contacto);
        Estilo.espacio(izquierda, 20);
        if (propio) {
            long visibles = datos.postulaciones().stream()
                    .filter(p -> p.getEstadoPostulacion() != EstadoPostulacion.RECHAZADA).count();
            Estilo.agregar(izquierda, new JLabel("Postulaciones y freelancers seleccionados (" + visibles + ")"));
            Estilo.espacio(izquierda, 10);
            if (visibles == 0) Estilo.agregar(izquierda, new JLabel("Todavía no hay postulaciones."));
            for (Postulacion postulacion : datos.postulaciones()) {
                if (postulacion.getEstadoPostulacion() == EstadoPostulacion.RECHAZADA) continue;
                Estilo.agregar(izquierda, tarjetaPostulacion(postulacion, proyecto.getEstado()));
                Estilo.espacio(izquierda, 14);
            }
        } else if (proyecto.getEstado() == EstadoProyecto.ACTIVO) {
            JButton apoyar = Estilo.boton("Apoyar", Estilo.VERDE, Color.WHITE);
            apoyar.addActionListener(e -> abrirAccion(new FrmRealizarAportacion(usuario, proyecto, datos.total())));
            Estilo.agregar(izquierda, apoyar);
            if (usuario.getEstadoVerificacion() == EstadoVerificacion.VERIFICADO) {
                JButton postular = Estilo.boton("Postularme");
                postular.addActionListener(e -> abrirAccion(new FrmEnviarPostulacion(usuario, proyecto)));
                Estilo.agregar(izquierda, postular);
            }
        }
        JButton volver = Estilo.boton("Volver");
        volver.addActionListener(e -> Estilo.abrir(this, propio ? new FrmMisProyectos(usuario) : new FrmExplorarProyectos(usuario)));
        Estilo.agregar(izquierda, volver);
        contenido.add(izquierda);
        JPanel derecha = Estilo.vertical(Estilo.FONDO);
        derecha.setPreferredSize(new Dimension(320, 580));
        if (propio) Estilo.agregar(derecha, panelEstado(proyecto));
        Estilo.espacio(derecha, 20);
        Estilo.agregar(derecha, financiamiento(proyecto.getMontoRequerido(), datos.total()));
        Estilo.espacio(derecha, 20);
        JPanel hitos = caja("Hitos del Proyecto");
        if (datos.hitos().isEmpty()) Estilo.agregar(hitos, new JLabel("Este proyecto no tiene hitos."));
        for (Hito hito : datos.hitos()) {
            JLabel estado = new JLabel(String.valueOf(hito.getEstado()));
            estado.setForeground(hito.getEstado() == EstadoHito.APROBADO ? Estilo.VERDE : Color.DARK_GRAY);
            Estilo.agregar(hitos, new JLabel(hito.getNombre()));
            Estilo.agregar(hitos, estado);
            Estilo.espacio(hitos, 8);
        }
        if (propio) {
            JButton revisar = Estilo.boton("Revisar hitos", Estilo.MORADO, Color.WHITE);
            revisar.addActionListener(e -> Estilo.abrir(this, new FrmRevisionHitos(usuario, proyectoId)));
            Estilo.agregar(hitos, revisar);
        }
        Estilo.agregar(derecha, hitos);
        contenido.add(derecha, BorderLayout.EAST);
        contenido.revalidate();
        contenido.repaint();
    }

    /**
     * Muestra el mensaje del postulante, el acceso a su perfil y la opción de
     * seleccionarlo cuando corresponda.
     *
     * @param postulacion Postulación que se presenta.
     * @param estadoProyecto Estado actual del proyecto.
     * @return Tarjeta del postulante.
     */
    private JPanel tarjetaPostulacion(Postulacion postulacion, EstadoProyecto estadoProyecto) {
        JPanel panel = caja(Estilo.nombre(postulacion.getUsuario()));
        Estilo.agregar(panel, Estilo.texto(postulacion.getMensaje(), Color.WHITE));
        Estilo.espacio(panel, 10);
        JPanel acciones = Estilo.fila();
        if (postulacion.getEstadoPostulacion() == EstadoPostulacion.ACEPTADA) {
            JLabel elegido = new JLabel("Seleccionado");
            elegido.setForeground(Estilo.VERDE);
            acciones.add(elegido);
        } else if (estadoProyecto == EstadoProyecto.ACTIVO) {
            JButton seleccionar = Estilo.boton("Seleccionar", Estilo.VERDE, Color.WHITE);
            seleccionar.addActionListener(e -> {
                if (JOptionPane.showConfirmDialog(this, "¿Seleccionar a "
                        + Estilo.nombre(postulacion.getUsuario()) + "?", "Seleccionar freelancer",
                        JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                Estilo.ejecutar(this, () -> {
                    new PostulacionServicio().seleccionarFreelancer(postulacion.getId());
                    return consultar();
                }, this::mostrar);
            });
            acciones.add(seleccionar);
        }
        JButton perfil = Estilo.boton("Ver Perfil", Estilo.VERDE, Color.WHITE);
        perfil.addActionListener(e -> {
            Estilo.abrir(this, new FrmVerPerfilFreelancer(usuario, postulacion));
        });
        acciones.add(perfil);
        Estilo.agregar(panel, acciones);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));
        return panel;
    }

    /**
     * Agrupa el estado actual y las acciones para finalizar, cancelar o reactivar el
     * proyecto.
     *
     * @param proyecto Proyecto administrado por el dueño.
     * @return Panel de gestión del estado.
     */
    private JPanel panelEstado(Proyecto proyecto) {
        JPanel panel = caja("Estado del Proyecto");
        Estilo.agregar(panel, new JLabel(String.valueOf(proyecto.getEstado())));
        Estilo.espacio(panel, 10);
        boolean activo = proyecto.getEstado() == EstadoProyecto.ACTIVO;
        JButton cambiar = Estilo.boton(activo ? "Marcar como Finalizado" : "Reactivar Proyecto");
        cambiar.addActionListener(e -> Estilo.ejecutar(this, () -> {
            ProyectoServicio servicio = new ProyectoServicio();
            if (activo) return servicio.finalizarProyecto(proyectoId);
            servicio.reactivarProyecto(proyectoId);
            return true;
        }, cambiado -> {
            if (!cambiado) JOptionPane.showMessageDialog(this,
                    "No se puede finalizar: el proyecto debe tener hitos y todos deben estar aprobados.");
            cargar();
        }));
        Estilo.agregar(panel, cambiar);
        if (activo) {
            Estilo.espacio(panel, 10);
            JButton cancelar = Estilo.boton("Cancelar Proyecto", Color.WHITE, Color.RED);
            cancelar.addActionListener(e -> {
                if (JOptionPane.showConfirmDialog(this,
                        "¿Cancelar este proyecto?\nLa integración de reembolsos bancarios sigue pendiente.",
                        "Cancelar proyecto", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                Estilo.ejecutar(this, () -> {
                    new ProyectoServicio().cancelarProyecto(proyectoId);
                    return consultar();
                }, this::mostrar);
            });
            Estilo.agregar(panel, cancelar);
        }
        return panel;
    }

    /**
     * Prepara una sección con fondo blanco, borde y encabezado para el detalle.
     *
     * @param titulo Texto del encabezado.
     * @return Panel al que se agregan los datos de la sección.
     */
    private JPanel caja(String titulo) {
        JPanel panel = Estilo.vertical(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(Estilo.BORDE,
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        Estilo.agregar(panel, new JLabel(titulo));
        Estilo.espacio(panel, 12);
        return panel;
    }

    /**
     * Oculta el detalle mientras se realiza una acción y vuelve a consultar el proyecto al
     * cerrar esa ventana.
     *
     * @param accion Formulario que se abre desde el detalle.
     */
    private void abrirAccion(JFrame accion) {
        setVisible(false);
        accion.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent evento) {
                setVisible(true);
                cargar();
            }
        });
        accion.setLocationRelativeTo(this);
        accion.setVisible(true);
    }

    /**
     * Muestra lo recaudado y, cuando existe una meta positiva, el porcentaje alcanzado.
     *
     * @param meta Monto requerido por el proyecto, si está disponible.
     * @param recaudado Suma de las aportaciones registradas.
     * @return Panel de financiamiento del proyecto.
     */
    private JPanel financiamiento(BigDecimal meta, double recaudado) {
        JPanel panel = caja("Financiamiento");
        NumberFormat moneda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"));
        JLabel total = new JLabel(moneda.format(recaudado) + " recaudados");
        total.setForeground(Estilo.VERDE);
        Estilo.agregar(panel, total);
        if (meta == null || meta.signum() <= 0) {
            Estilo.agregar(panel, new JLabel("Monto requerido no disponible"));
            return panel;
        }
        Estilo.agregar(panel, new JLabel("de " + moneda.format(meta) + " requeridos (MXN)"));
        BigDecimal porcentaje = BigDecimal.valueOf(recaudado).multiply(BigDecimal.valueOf(100))
                .divide(meta, 0, RoundingMode.DOWN);
        JProgressBar avance = new JProgressBar(0, 100);
        avance.setValue(porcentaje.max(BigDecimal.ZERO).min(BigDecimal.valueOf(100)).intValue());
        avance.setStringPainted(true);
        avance.setString(porcentaje.toPlainString() + " %");
        avance.setForeground(Estilo.VERDE);
        Estilo.espacio(panel, 8);
        Estilo.agregar(panel, avance);
        return panel;
    }
}
