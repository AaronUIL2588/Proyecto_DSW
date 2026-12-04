package presentancion;

import interfaces.IProyectoServicio;
import entidades.Usuario;
import servicios.ProyectoServicio;

import entidades.Proyecto;
import java.awt.*;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Permite explorar los proyectos activos de otros usuarios y consultar su detalle.
 *
 * @author aaron
 */
public class FrmExplorarProyectos extends JFrame {
    private final IProyectoServicio proyectoServicio = new ProyectoServicio();

    private final Usuario usuario;
    private final JTextField txtBuscar = new JTextField();
    private final JComboBox<String> cmbCategoria = new JComboBox<>();
    private final JPanel tarjetas = new JPanel(new GridLayout(0, 2, 24, 28));
    private final JLabel estado = new JLabel("Consultando proyectos...");
    private List<Proyecto> proyectos = List.of();

    /**
     * Abre el catálogo y prepara los filtros por texto y categoría.
     *
     * @param usuario Usuario autenticado cuyos proyectos se excluyen del catálogo.
     */
    public FrmExplorarProyectos(Usuario usuario) {
        this.usuario = usuario;
        Estilo.ventana(this, "Explorar proyectos", 880, 740);
        add(Estilo.navegacion(this, usuario, "Explorar"), BorderLayout.NORTH);
        JPanel contenido = new JPanel(new BorderLayout(0, 24));
        Estilo.margen(contenido, 28);
        JPanel busqueda = new JPanel(new BorderLayout(10, 8));
        busqueda.setBackground(Color.WHITE);
        Estilo.margen(busqueda, 12);
        busqueda.add(Estilo.campo("Buscar proyectos", txtBuscar));
        cmbCategoria.addItem("Todas las categorías");
        for (String categoria : Estilo.CATEGORIAS) cmbCategoria.addItem(categoria);
        JButton actualizar = Estilo.boton("Actualizar");
        actualizar.addActionListener(e -> cargar());
        busqueda.add(Estilo.fila(cmbCategoria, actualizar), BorderLayout.EAST);
        contenido.add(busqueda, BorderLayout.NORTH);
        JPanel resultados = new JPanel(new BorderLayout(0, 12));
        resultados.add(estado, BorderLayout.NORTH);
        JPanel lista = new JPanel(new BorderLayout());
        lista.add(tarjetas, BorderLayout.NORTH);
        resultados.add(Estilo.scroll(lista));
        contenido.add(resultados);
        add(contenido);
        cmbCategoria.addActionListener(e -> filtrar());
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        cargar();
    }

    /**
     * Consulta los proyectos activos y conserva los de otros usuarios para aplicar los
     * filtros.
     */
    private void cargar() {
        proyectos = List.of();
        tarjetas.removeAll();
        estado.setText("Consultando proyectos...");
        tarjetas.revalidate();
        tarjetas.repaint();
        Estilo.ejecutar(this, () -> proyectoServicio.listarProyectosActivos().stream()
                        .filter(p -> !usuario.getId().equals(p.getUsuario().getId())).toList(),
                lista -> { proyectos = lista; filtrar(); });
    }

    /**
     * Actualiza las tarjetas según la categoría y el texto que aparezca en el título o la
     * descripción.
     */
    private void filtrar() {
        tarjetas.removeAll();
        String texto = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        for (Proyecto p : proyectos) {
            if (cmbCategoria.getSelectedIndex() > 0 && !p.getCategoria().equals(cmbCategoria.getSelectedItem())) continue;
            if (!(p.getTitulo() + " " + p.getDescripcion()).toLowerCase(Locale.ROOT).contains(texto)) continue;
            tarjetas.add(tarjeta(p));
        }
        int cantidad = tarjetas.getComponentCount();
        estado.setText(cantidad == 0 ? "No hay proyectos que coincidan con la búsqueda." : cantidad + " proyectos disponibles");
        if (cantidad % 2 != 0) tarjetas.add(new JPanel());
        tarjetas.revalidate();
        tarjetas.repaint();
    }

    /**
     * Muestra la categoría, el título y la descripción con acceso al detalle del proyecto.
     *
     * @param p Proyecto que se presenta en el catálogo.
     * @return Tarjeta del proyecto.
     */
    private JPanel tarjeta(Proyecto p) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 12));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(Estilo.BORDE,
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        JPanel datos = Estilo.vertical(Color.WHITE);
        Estilo.agregar(datos, new JLabel(p.getCategoria()));
        Estilo.espacio(datos, 12);
        Estilo.agregar(datos, new JLabel(p.getTitulo()));
        tarjeta.add(datos, BorderLayout.NORTH);
        JTextArea descripcion = Estilo.texto(p.getDescripcion(), Color.WHITE);
        descripcion.setRows(4);
        tarjeta.add(Estilo.scroll(descripcion));
        JButton detalle = Estilo.boton("Ver proyecto", Estilo.VERDE, Color.WHITE);
        detalle.addActionListener(e -> Estilo.abrir(this, new FrmDetalleProyecto(usuario, p.getId())));
        tarjeta.add(detalle, BorderLayout.SOUTH);
        tarjeta.setPreferredSize(new Dimension(330, 230));
        return tarjeta;
    }
}