package presentancion;

import interfaces.IProyectoServicio;
import entidades.Usuario;
import servicios.ProyectoServicio;

import entidades.Proyecto;
import java.awt.*;
import java.util.List;
import javax.swing.*;

/**
 * Pantalla principal de la cuenta. Reúne los proyectos publicados por el usuario y permite
 * abrir su detalle o crear uno nuevo.
 *
 * @author aaron
 */
public class FrmMisProyectos extends JFrame {
    private final IProyectoServicio proyectoServicio = new ProyectoServicio();

    private final Usuario usuario;
    private JPanel tarjetas;
    private JLabel estado;

    /**
     * Abre el listado de proyectos del usuario después del registro o del inicio de
     * sesión.
     *
     * @param usuario Usuario autenticado.
     * @throws IllegalArgumentException Si falta el usuario o su identificador.
     */
    public FrmMisProyectos(Usuario usuario) {
        if (usuario == null || usuario.getId() == null) throw new IllegalArgumentException("Debes iniciar sesión.");
        this.usuario = usuario;
        Estilo.ventana(this, "Mis proyectos", 980, 700);
        iniciarComponentes();
        cargarProyectos();
    }

    /**
     * Organiza las tarjetas y los accesos para publicar, actualizar el listado y cerrar
     * sesión.
     */
    private void iniciarComponentes() {
        add(Estilo.navegacion(this, usuario, "Mis Proyectos"), BorderLayout.NORTH);
        JPanel contenido = new JPanel(new BorderLayout(20, 20));
        Estilo.margen(contenido, 28);
        estado = new JLabel(" ");
        contenido.add(estado, BorderLayout.NORTH);
        tarjetas = new JPanel(new GridLayout(0, 2, 22, 22));
        JPanel lista = new JPanel(new BorderLayout());
        lista.add(tarjetas, BorderLayout.NORTH);
        contenido.add(Estilo.scroll(lista));
        JButton nuevo = Estilo.boton("+ Nuevo Proyecto", Estilo.MORADO, Color.WHITE);
        nuevo.addActionListener(e -> Estilo.abrir(this, new FrmPublicarProyecto(usuario)));
        JButton actualizar = Estilo.boton("Actualizar");
        actualizar.addActionListener(e -> cargarProyectos());
        JPanel lateral = Estilo.vertical(Estilo.FONDO);
        Estilo.agregar(lateral, nuevo);
        Estilo.espacio(lateral, 12);
        Estilo.agregar(lateral, actualizar);
        JButton salir = Estilo.boton("Cerrar sesión");
        salir.addActionListener(e -> Estilo.abrir(this, new FrmInicioSesion()));
        Estilo.espacio(lateral, 12);
        Estilo.agregar(lateral, salir);
        contenido.add(lateral, BorderLayout.EAST);
        add(contenido);
    }

    /**
     * Consulta los proyectos del usuario por su identificador y actualiza el listado al
     * terminar.
     */
    void cargarProyectos() {
        estado.setText("Consultando proyectos...");
        Estilo.ejecutar(this, () -> proyectoServicio.listarProyectosDeUsuario(usuario.getId()), this::mostrar);
    }

    /**
     * Reemplaza las tarjetas anteriores y muestra cuántos proyectos tiene la cuenta.
     *
     * @param proyectos Proyectos devueltos por la consulta.
     */
    private void mostrar(List<Proyecto> proyectos) {
        tarjetas.removeAll();
        for (Proyecto proyecto : proyectos) tarjetas.add(tarjeta(proyecto));
        estado.setText(proyectos.isEmpty() ? "Todavía no tienes proyectos. Publica el primero."
                : proyectos.size() + " proyecto(s) de " + Estilo.nombre(usuario));
        tarjetas.revalidate();
        tarjetas.repaint();
    }

    /**
     * Prepara el resumen del proyecto y su botón para abrir el detalle.
     *
     * @param proyecto Proyecto publicado por el usuario.
     * @return Tarjeta con estado, categoría, título y descripción.
     */
    private JPanel tarjeta(Proyecto proyecto) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 12));
        tarjeta.setPreferredSize(new Dimension(320, 230));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(Estilo.BORDE,
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        JPanel etiquetas = new JPanel(new BorderLayout(6, 0));
        JLabel estadoProyecto = new JLabel(String.valueOf(proyecto.getEstado()));
        estadoProyecto.setOpaque(true);
        estadoProyecto.setBackground(Estilo.MORADO);
        estadoProyecto.setForeground(Color.WHITE);
        Estilo.margen(estadoProyecto, 5);
        etiquetas.add(estadoProyecto, BorderLayout.WEST);
        etiquetas.add(new JLabel(proyecto.getCategoria()), BorderLayout.CENTER);
        tarjeta.add(etiquetas, BorderLayout.NORTH);
        JPanel texto = Estilo.vertical(Estilo.FONDO);
        JLabel titulo = new JLabel(proyecto.getTitulo());
        titulo.setToolTipText(proyecto.getTitulo());
        titulo.setFont(new Font("Arial", Font.BOLD, 14));
        Estilo.agregar(texto, titulo);
        Estilo.espacio(texto, 10);
        JTextArea descripcion = Estilo.texto(proyecto.getDescripcion(), Estilo.FONDO);
        descripcion.setRows(4);
        Estilo.agregar(texto, Estilo.scroll(descripcion));
        tarjeta.add(texto);
        JButton detalle = Estilo.boton("Ver proyecto");
        detalle.addActionListener(e -> {
            Estilo.abrir(this, new FrmDetalleProyecto(usuario, proyecto.getId()));
        });
        tarjeta.add(detalle, BorderLayout.SOUTH);
        return tarjeta;
    }
}