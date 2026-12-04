package presentancion;

import interfaces.IProyectoServicio;
import entidades.Usuario;
import entidades.Hito;
import servicios.ProyectoServicio;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;

import entidades.Proyecto;
import java.awt.*;
import java.math.BigDecimal;
import javax.swing.*;

/**
 * Formulario para publicar un proyecto con su monto requerido, contacto y lista de hitos
 * iniciales.
 *
 * @author aaron
 */
public class FrmPublicarProyecto extends JFrame {
    private final IProyectoServicio proyectoServicio = new ProyectoServicio();

    private final Usuario usuario;
    private JTextField txtTitulo;
    private JTextArea txtDescripcion;
    private JComboBox<String> cmbCategoria;
    private JTextField txtMonto;
    private JTextField txtContacto;
    private JSpinner spnFreelancers;
    private final DefaultTableModel modelo = new DefaultTableModel(new String[]{"Nombre", "Descripción"}, 0);
    private final JTable tabla = new JTable(modelo);
    private String tipoContacto = "Correo";

    /**
     * Prepara la publicación de un proyecto a nombre del usuario autenticado.
     *
     * @param usuario Usuario que quedará como dueño del proyecto.
     */
    public FrmPublicarProyecto(Usuario usuario) {
        this.usuario = usuario;
        Estilo.ventana(this, "Publicar proyecto", 720, 900);
        iniciarComponentes();
    }

    /**
     * Distribuye los datos del proyecto, las opciones de contacto y la tabla de hitos en
     * el formulario.
     */
    private void iniciarComponentes() {
        JPanel exterior = new JPanel(new BorderLayout(0, 16));
        Estilo.margen(exterior, 28);
        exterior.add(crearEncabezado(), BorderLayout.NORTH);

        JPanel formulario = Estilo.vertical(Color.WHITE);
        Estilo.margen(formulario, 28);
        
        agregarDatosProyecto(formulario);
        
        Estilo.agregar(formulario, crearPanelContacto());
        Estilo.espacio(formulario, 20);
        
        Estilo.agregar(formulario, panelHitos());
        Estilo.espacio(formulario, 8);
        Estilo.agregar(formulario, new JLabel("Para finalizar el proyecto se necesitan hitos aprobados."));
        Estilo.espacio(formulario, 12);

        agregarAccionesPublicacion(formulario);
        
        exterior.add(formulario, BorderLayout.CENTER);
        add(Estilo.scroll(exterior));
    }

    private void agregarAccionesPublicacion(JPanel formulario) {
        JButton cancelar = Estilo.boton("Cancelar", Color.WHITE, Color.GRAY);
        cancelar.addActionListener(e -> Estilo.abrir(this, new FrmMisProyectos(usuario)));
        JButton publicar = Estilo.boton("Publicar Proyecto", Estilo.MORADO, Color.WHITE);
        publicar.addActionListener(e -> publicar());
        JPanel botones = Estilo.fila(cancelar, publicar);
        ((FlowLayout) botones.getLayout()).setAlignment(FlowLayout.RIGHT);
        Estilo.agregar(formulario, botones);
    }

    private JPanel crearPanelContacto() {
        JPanel contacto = Estilo.vertical(Estilo.FONDO);
        Estilo.margen(contacto, 12);
        Estilo.agregar(contacto, new JLabel("Información de contacto"));
        JPanel opciones = Estilo.fila();
        ButtonGroup grupo = new ButtonGroup();
        txtContacto = new JTextField();
        for (String tipo : new String[]{"Correo", "Teléfono", "Redes Sociales"}) {
            JToggleButton opcion = new JToggleButton(tipo);
            opcion.setForeground(Estilo.MORADO);
            opcion.setSelected(tipo.equals("Correo"));
            grupo.add(opcion);
            opciones.add(opcion);
            opcion.addActionListener(e -> {
                tipoContacto = tipo;
                txtContacto.setToolTipText("Contacto: " + tipo);
            });
        }
        Estilo.agregar(contacto, opciones);
        txtContacto.setToolTipText("Contacto: Correo");
        txtContacto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        txtContacto.setPreferredSize(new Dimension(400, 30));
        Estilo.agregar(contacto, txtContacto);
        contacto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        return contacto;
    }

    private void agregarDatosProyecto(JPanel formulario) {
        txtTitulo = new JTextField();
        agregarCampo(formulario, "Título del Proyecto", txtTitulo);
        Estilo.espacio(formulario, 20);
        Estilo.agregar(formulario, new JLabel("Descripción"));
        Estilo.espacio(formulario, 6);
        txtDescripcion = new JTextArea(5, 30);
        txtDescripcion.setFont(new Font("Arial", Font.PLAIN, 13));
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        JScrollPane descripcion = new JScrollPane(txtDescripcion);
        descripcion.setPreferredSize(new Dimension(480, 120));
        Estilo.agregar(formulario, descripcion);
        Estilo.espacio(formulario, 20);
        
        JPanel fila = new JPanel(new GridLayout(1, 2, 28, 0));
        fila.setOpaque(false);
        cmbCategoria = new JComboBox<>(Estilo.CATEGORIAS);
        txtMonto = new JTextField();
        txtMonto.setToolTipText("Ejemplo: 150000.50, sin separadores de miles. Máximo: 9999999999.99.");
        JPanel categoria = Estilo.campo("Categoría", cmbCategoria);
        JPanel monto = Estilo.campo("Monto requerido (MXN)", txtMonto);
        Estilo.agregar(monto, new JLabel("Ej.: 150000.50 (sin separadores de miles)"));
        categoria.setBackground(Color.WHITE);
        monto.setBackground(Color.WHITE);
        fila.add(categoria);
        fila.add(monto);
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        Estilo.agregar(formulario, fila);
        Estilo.espacio(formulario, 12);
        spnFreelancers = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        agregarCampo(formulario, "Freelancers necesarios", spnFreelancers);
        Estilo.espacio(formulario, 22);
    }

    private JPanel crearEncabezado() {
        JPanel encabezado = Estilo.vertical(Estilo.FONDO);
        Estilo.agregar(encabezado, Estilo.titulo("Publicar Proyecto"));
        Estilo.espacio(encabezado, 5);
        Estilo.agregar(encabezado, new JLabel(
                "Completa el formulario para que la comunidad pueda encontrar tu proyecto."));
        return encabezado;
    }

    /**
     * Valida los datos capturados, arma el proyecto con sus hitos y lo envía al servicio
     * para guardarlo.
     */
    private void publicar() {
        try {
            spnFreelancers.commitEdit();
            if (txtTitulo.getText().isBlank() || txtDescripcion.getText().isBlank()
                    || txtContacto.getText().isBlank()) {
                throw new IllegalArgumentException("Completa título, descripción y contacto.");
            }
            Proyecto proyecto = new Proyecto();
            proyecto.setTitulo(txtTitulo.getText().trim());
            proyecto.setDescripcion(txtDescripcion.getText().trim());
            proyecto.setCategoria((String) cmbCategoria.getSelectedItem());
            proyecto.setMontoRequerido(leerMonto(txtMonto.getText()));
            proyecto.setCantidadFreelancer((Integer) spnFreelancers.getValue());
            proyecto.setContacto(tipoContacto + ": " + txtContacto.getText().trim());
            proyecto.setUsuario(usuario);
            proyecto.setListaHitos(obtenerHitos(proyecto));
            Estilo.ejecutar(this, () -> proyectoServicio.crearProyecto(proyecto), guardado -> {
                JOptionPane.showMessageDialog(this, "Proyecto publicado correctamente.");
                Estilo.abrir(this, new FrmMisProyectos(usuario));
            });
        } catch (java.text.ParseException e) {
            JOptionPane.showMessageDialog(this, "La cantidad de freelancers debe ser un número entero.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            Estilo.mostrarAviso(this, e.getMessage());
        }
    }

    /**
     * Convierte el monto requerido a un importe positivo con dos decimales.
     *
     * @param texto Importe sin separadores de miles, con punto decimal opcional.
     * @return Monto requerido con escala de dos decimales.
     * @throws IllegalArgumentException Si el formato no es válido o el importe es cero.
     */
    static BigDecimal leerMonto(String texto) {
        String valor = texto.trim();
        if (!valor.matches("[0-9]{1,10}(\\.[0-9]{1,2})?")) {
            throw new IllegalArgumentException("Ingresa un monto sin separadores de miles, "
                    + "con punto decimal y hasta dos decimales (ejemplo: 150000.50). "
                    + "El máximo es 9999999999.99.");
        }
        BigDecimal monto = new BigDecimal(valor);
        if (monto.signum() <= 0) throw new IllegalArgumentException("El monto debe ser mayor que cero.");
        return monto.setScale(2);
    }

    /**
     * Coloca un control con su etiqueta en el formulario de publicación.
     *
     * @param formulario Panel que recibe el campo.
     * @param etiqueta Nombre visible del dato.
     * @param control Componente usado para la captura.
     */
    private void agregarCampo(JPanel formulario, String etiqueta, JComponent control) {
        JPanel campo = Estilo.campo(etiqueta, control);
        campo.setBackground(Color.WHITE);
        Estilo.agregar(formulario, campo);
    }

    /**
     * Prepara la tabla y los botones para agregar o quitar hitos antes de publicar.
     *
     * @return Panel de edición de los hitos iniciales.
     */
    private JPanel panelHitos() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBackground(Color.WHITE);
        panel.add(new JLabel("Hitos iniciales"), BorderLayout.NORTH);
        tabla.setRowHeight(26);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setPreferredSize(new Dimension(450, 100));
        panel.add(scroll);
        JButton agregar = Estilo.boton("Agregar hito");
        agregar.addActionListener(e -> modelo.addRow(new Object[]{"", ""}));
        JButton quitar = Estilo.boton("Quitar hito");
        quitar.addActionListener(e -> {
            if (tabla.isEditing()) tabla.getCellEditor().stopCellEditing();
            if (tabla.getSelectedRow() >= 0) modelo.removeRow(tabla.getSelectedRow());
        });
        panel.add(Estilo.fila(agregar, quitar), BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Lee las filas de la tabla y vincula cada hito con el proyecto que se va a publicar.
     *
     * @param proyecto Proyecto al que pertenecen los hitos.
     * @return Hitos capturados, en el orden de la tabla.
     * @throws IllegalArgumentException Si alguna fila tiene el nombre o la descripción en blanco.
     */
    private List<Hito> obtenerHitos(Proyecto proyecto) {
        // Si el usuario sigue escribiendo en la última celda, hay que pasar su valor al
        // modelo antes de leer la fila.
        if (tabla.isEditing()) tabla.getCellEditor().stopCellEditing();
        List<Hito> hitos = new ArrayList<>();
        for (int fila = 0; fila < modelo.getRowCount(); fila++) {
            String nombre = String.valueOf(modelo.getValueAt(fila, 0)).trim();
            String descripcion = String.valueOf(modelo.getValueAt(fila, 1)).trim();
            if (nombre.isBlank() || descripcion.isBlank()) {
                throw new IllegalArgumentException("Completa el nombre y la descripción del hito " + (fila + 1) + ".");
            }
            Hito hito = new Hito();
            hito.setNombre(nombre);
            hito.setDescripcion(descripcion);
            hito.setProyecto(proyecto);
            hitos.add(hito);
        }
        return hitos;
    }
}
