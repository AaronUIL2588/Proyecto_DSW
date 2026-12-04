package presentancion;

import interfaces.IProyectoServicio;
import interfaces.IHitoServicio;
import interfaces.IPostulacionServicio;
import servicios.ProyectoServicio;
import servicios.HitoServicio;
import servicios.PostulacionServicio;
import java.util.List;
import java.math.BigDecimal;
import java.math.RoundingMode;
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
    private final IProyectoServicio proyectoServicio = new ProyectoServicio();
    private final IHitoServicio hitoServicio = new HitoServicio();
    private final IPostulacionServicio postulacionServicio = new PostulacionServicio();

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
        Proyecto proyecto = proyectoServicio.obtenerProyecto(proyectoId);
        // La lista de postulantes solo se consulta para la vista del dueño.
        boolean propio = usuario.getId().equals(proyecto.getUsuario().getId());
        return new Detalle(proyecto,
                propio ? postulacionServicio.listarPorProyecto(proyectoId) : List.of(),
                hitoServicio.listarPorProyecto(proyectoId), proyectoServicio.obtenerTotalRecaudado(proyectoId));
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
        
        actualizarNavegacion(propio);
        
        contenido.removeAll();
        contenido.add(crearColumnaIzquierda(datos, propio), BorderLayout.CENTER);
        contenido.add(crearColumnaDerecha(datos, propio), BorderLayout.EAST);
        
        contenido.revalidate();
        contenido.repaint();
    }
    
    /**
     * Resalta la sección desde la que se consulta el proyecto.
     *
     * @param propio Indica si el proyecto pertenece al usuario autenticado.
     */
    private void actualizarNavegacion(boolean propio) {
        Container panelPrincipal = getContentPane();
        BorderLayout layout = (BorderLayout) panelPrincipal.getLayout();
        Component barraAnterior = layout.getLayoutComponent(BorderLayout.NORTH);

        if (barraAnterior != null) {
            panelPrincipal.remove(barraAnterior);
        }

        String seccion = propio ? "Mis Proyectos" : "Explorar";
        panelPrincipal.add(
                Estilo.navegacion(this, usuario, seccion),
                BorderLayout.NORTH);
    }
    
    /**
     * Muestra los datos del proyecto y las acciones disponibles para el
     * usuario.
     *
     * @param datos Información consultada del proyecto.
     * @param propio Indica si el usuario es el dueño.
     * @return Panel izquierdo del detalle.
     */
    private JPanel crearColumnaIzquierda(Detalle datos, boolean propio) {
        Proyecto proyecto = datos.proyecto();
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
            agregarPostulaciones(izquierda, datos);
        } else if (proyecto.getEstado() == EstadoProyecto.ACTIVO) {
            agregarAccionesVisitante(izquierda, datos);
        }

        JButton volver = Estilo.boton("Volver");
        volver.addActionListener(e -> Estilo.abrir(this, propio
                ? new FrmMisProyectos(usuario)
                : new FrmExplorarProyectos(usuario)));
        Estilo.agregar(izquierda, volver);

        return izquierda;
    }

    /**
     * Agrupa el estado del proyecto, el financiamiento y los hitos.
     *
     * @param datos Información consultada del proyecto.
     * @param propio Indica si se muestran los controles del dueño.
     * @return Panel derecho del detalle.
     */
    private JPanel crearColumnaDerecha(Detalle datos, boolean propio) {
        Proyecto proyecto = datos.proyecto();
        JPanel derecha = Estilo.vertical(Estilo.FONDO);
        derecha.setPreferredSize(new Dimension(320, 580));
        
        if (propio) Estilo.agregar(derecha, panelEstado(proyecto));
        
        Estilo.espacio(derecha, 20);
        Estilo.agregar(derecha, financiamiento(proyecto.getMontoRequerido(), datos.total()));
        Estilo.espacio(derecha, 20);
        Estilo.agregar(derecha, crearPanelHitos(datos, propio));
        
        return derecha;
    }

    /**
     * Crea el panel de hitos para la columna derecha
     * 
     * @param datos Información consultada del proyecto.
     * @param propio Indica si se muestran los controles del dueño
     * @return Panel de hitos para el detalle.
     */
    private JPanel crearPanelHitos(Detalle datos, boolean propio) {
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
        
        return hitos;
    }

    /**
     * Agrega las acciones permitidas para el usuario visitante del proyecto.
     * 
     * @param izquierda Panel izquierdo del detalle.
     * @param datos Información consultada del proyecto.
     */
    private void agregarAccionesVisitante(JPanel izquierda, Detalle datos) {
        Proyecto proyecto = datos.proyecto();
        
        JButton apoyar = Estilo.boton("Apoyar", Estilo.VERDE, Color.WHITE);
        apoyar.addActionListener(e -> abrirAccion(
                new FrmRealizarAportacion(usuario, proyecto, datos.total())));
        Estilo.agregar(izquierda, apoyar);
        
        if (usuario.getEstadoVerificacion() == EstadoVerificacion.VERIFICADO) {
            JButton postular = Estilo.boton("Postularme");
            postular.addActionListener(e -> Estilo.abrir(this, new FrmPostulacionProyecto(
                    usuario, proyecto.getId(), FrmPostulacionProyecto.Origen.DETALLE_CLIENTE)));
            Estilo.agregar(izquierda, postular);
        }
    }

    /**
     * Agrega las acciones permitidas para el usuario dueño del proyecto.
     * 
     * @param izquierda Panel izquierdo del detalle.
     * @param datos Información consultada del proyecto.
     */
    private void agregarPostulaciones(JPanel izquierda, Detalle datos) {
        long visibles = datos.postulaciones().stream()
                .filter(p -> p.getEstadoPostulacion() != EstadoPostulacion.RECHAZADA).count();
        
        Estilo.agregar(izquierda, new JLabel("Postulaciones y freelancers seleccionados (" + visibles + ")"));
        Estilo.espacio(izquierda, 10);
        
        if (visibles == 0) {
            Estilo.agregar(izquierda, new JLabel("Todavía no hay postulaciones."));
            return;
        }
        
        EstadoProyecto estado = datos.proyecto().getEstado();
        for (Postulacion postulacion : datos.postulaciones()) {
            Estilo.agregar(izquierda, tarjetaPostulacion(postulacion, estado));
            Estilo.espacio(izquierda, 14);
        }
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
                    postulacionServicio.seleccionarFreelancer(postulacion.getId());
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
            if (activo) return proyectoServicio.finalizarProyecto(proyectoId);
            proyectoServicio.reactivarProyecto(proyectoId);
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
                    proyectoServicio.cancelarProyecto(proyectoId);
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
        JLabel total = new JLabel(Estilo.moneda(recaudado) + " recaudados");
        total.setForeground(Estilo.VERDE);
        Estilo.agregar(panel, total);
        if (meta == null || meta.signum() <= 0) {
            Estilo.agregar(panel, new JLabel("Monto requerido no disponible"));
            return panel;
        }
        Estilo.agregar(panel, new JLabel("de " + Estilo.moneda(meta.doubleValue()) + " requeridos (MXN)"));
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