package presentancion;

import interfaces.IPostulacionServicio;
import servicios.PostulacionServicio;
import entidades.Usuario;
import entidades.Proyecto;
import java.awt.*;
import java.util.List;
import java.util.*;
import javax.swing.*;
import javax.swing.event.*;

/**
 * Catálogo de proyectos disponibles con filtros de texto y categoría.
 *
 * @author aaron
 */
public class FrmExplorarFreelancer extends JFrame {
    private final Usuario usuario;
    private final IPostulacionServicio postulacionServicio = new PostulacionServicio();

    private final JTextField txtBuscar = new JTextField();
    private final JButton btnCategorias = Estilo.boton("Todas las Categorías");
    private final Set<String> seleccionadas = new HashSet<>();
    private final JPanel tarjetas = new JPanel(new GridLayout(0, 2, 20, 24));
    private final JLabel estado = new JLabel("Inicia sesión con una cuenta verificada.");
    private List<Proyecto> proyectos = List.of();

    /**
     * Carga los proyectos a los que puede postularse la cuenta.
     *
     * @param usuario Cuenta verificada que abrió la pantalla.
     */
    public FrmExplorarFreelancer(Usuario usuario) {
        this.usuario = usuario;
        Estilo.prepararFreelancer(this, usuario, "Explorar como freelancer", "Explorar", Estilo.FONDO);
        JPanel contenido = new JPanel(new BorderLayout(0, 20));
        Estilo.margen(contenido, 20);
        contenido.add(crearBuscador(), BorderLayout.NORTH);
        JPanel resultados = new JPanel(new BorderLayout(0, 14));
        resultados.add(estado, BorderLayout.NORTH);
        JPanel lista = new JPanel(new BorderLayout());
        lista.add(tarjetas, BorderLayout.NORTH);
        resultados.add(Estilo.scroll(lista));
        contenido.add(resultados);
        add(contenido);
        cargar();
    }

    private void cargar() {
        proyectos = List.of();
        tarjetas.removeAll();
        tarjetas.revalidate();
        tarjetas.repaint();
        estado.setText("Consultando proyectos disponibles…");
        Estilo.ejecutar(this, () -> postulacionServicio.listarDisponibles(usuario.getId()), lista -> {
            proyectos = lista;
            filtrar();
        });
    }

    private void filtrar() {
        tarjetas.removeAll();
        String texto = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        for (Proyecto p : proyectos) {
            if (!seleccionadas.isEmpty() && !seleccionadas.contains(p.getCategoria())) continue;
            if (!(p.getTitulo() + " " + p.getDescripcion()).toLowerCase(Locale.ROOT).contains(texto)) continue;
            tarjetas.add(Estilo.tarjetaTrabajo(p, null, "Ver Detalles",
                    () -> Estilo.abrir(this, new FrmPostulacionProyecto(usuario, p.getId()))));
        }
        int cantidad = tarjetas.getComponentCount();
        estado.setText(cantidad == 0 ? "No hay proyectos nuevos que coincidan con la búsqueda." : cantidad + " proyectos disponibles");
        if (cantidad % 2 != 0) tarjetas.add(new JPanel());
        tarjetas.revalidate();
        tarjetas.repaint();
    }

    private JPopupMenu crearCategorias() {
        JPopupMenu popup = new JPopupMenu();
        popup.setLayout(new GridLayout(0, 2, 4, 4));
        for (String categoria : Estilo.CATEGORIAS) {
            JCheckBox opcion = new JCheckBox(categoria);
            opcion.addActionListener(e -> {
                if (opcion.isSelected()) seleccionadas.add(categoria);
                else seleccionadas.remove(categoria);
                btnCategorias.setText(seleccionadas.isEmpty() ? "Todas las Categorías" : seleccionadas.size() + " categorías");
                filtrar();
            });
            popup.add(opcion);
        }
        return popup;
    }

    private JPanel crearBuscador() {
        JPanel busqueda = new JPanel(new BorderLayout(10, 0));
        busqueda.setBackground(Color.WHITE);
        Estilo.margen(busqueda, 10);
        busqueda.add(Estilo.campo("Buscar Proyectos", txtBuscar));
        JPopupMenu categorias = crearCategorias();
        btnCategorias.addActionListener(e -> categorias.show(btnCategorias, 0, btnCategorias.getHeight()));
        JButton actualizar = Estilo.boton("Actualizar");
        actualizar.addActionListener(e -> cargar());
        busqueda.add(Estilo.fila(btnCategorias, actualizar), BorderLayout.EAST);
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        return busqueda;
    }
}
