package presentancion;

import entidades.Proyecto;
import java.util.List;
import interfaces.IHitoServicio;
import servicios.HitoServicio;
import interfaces.IProyectoServicio;
import servicios.ProyectoServicio;
import entidades.Usuario;
import entidades.Hito;
import enumeradores.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

/**
 * Edición de notas y entrega de hitos de un proyecto asignado al freelancer.
 *
 * @author aaron
 */
public class FrmHitosProyecto extends JFrame {
    private final Usuario usuario;
    private final IProyectoServicio proyectoServicio = new ProyectoServicio();
    private final IHitoServicio hitoServicio = new HitoServicio();

    private final Long proyectoId;
    private final JPanel contenido = new JPanel(new BorderLayout(0, 16));
    private final JPanel lista = Estilo.vertical(Color.WHITE);
    private final Map<Long, JTextArea> editores = new HashMap<>();
    private final Map<Long, String> originales = new HashMap<>();
    private record Borrador(String original, String texto) {}
    private Map<Long, Borrador> borradores = new HashMap<>();

    private record Detalle(Proyecto proyecto, List<Hito> hitos) {}

    /**
     * Abre las entregas del trabajo seleccionado.
     *
     * @param usuario Cuenta verificada que abrió la pantalla.
     * @param proyectoId Identificador del proyecto seleccionado.
     */
    public FrmHitosProyecto(Usuario usuario, Long proyectoId) {
        this.usuario = usuario;
        this.proyectoId = proyectoId;
        Estilo.prepararFreelancer(this, usuario, "Gestionar hitos", "Mis Trabajos", Color.WHITE);
        contenido.setBackground(Color.WHITE);
        Estilo.margen(contenido, 20);
        contenido.add(Estilo.encabezado("Lista de Hitos", this::regresar), BorderLayout.NORTH);
        contenido.add(Estilo.scroll(lista));
        contenido.add(crearAcciones(), BorderLayout.SOUTH);
        add(contenido);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosing(java.awt.event.WindowEvent evento) {
                if (descartar()) dispose();
            }
        });
        cargar();
    }

    private JPanel crearAcciones() {
        JButton cancelar = Estilo.boton("Cancelar", Estilo.GRIS, Color.WHITE);
        cancelar.addActionListener(e -> regresar());
        JButton actualizar = Estilo.boton("Actualizar");
        actualizar.addActionListener(e -> {
            if (descartar()) { borradores.clear(); cargar(); }
        });
        return Estilo.fila(cancelar, actualizar);
    }

    private void cargar() {
        Estilo.ejecutar(this, () -> {
            List<Hito> hitos = hitoServicio.listarDeTrabajo(usuario.getId(), proyectoId);
            return new Detalle(proyectoServicio.obtenerProyecto(proyectoId), hitos);
        }, this::mostrar);
    }

    private void mostrar(Detalle datos) {
        Component anterior = ((BorderLayout) contenido.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        contenido.remove(anterior);
        contenido.add(Estilo.encabezado("Lista de Hitos · " + datos.proyecto().getTitulo(), this::regresar), BorderLayout.NORTH);
        lista.removeAll();
        editores.clear();
        originales.clear();
        boolean activo = datos.proyecto().getEstado() == EstadoProyecto.ACTIVO;
        if (!activo) Estilo.agregar(lista, new JLabel("Proyecto " + datos.proyecto().getEstado() + ": solo consulta."));
        if (datos.hitos().isEmpty()) Estilo.agregar(lista, new JLabel("Este proyecto todavía no tiene hitos."));
        for (Hito h : datos.hitos()) {
            Estilo.agregar(lista, tarjeta(h, activo));
            Estilo.espacio(lista, 12);
        }
        contenido.revalidate();
        contenido.repaint();
    }

    private JPanel tarjeta(Hito hito, boolean activo) {
        JPanel tarjeta = Estilo.redondeado(Color.WHITE);
        tarjeta.setLayout(new BorderLayout(16, 8));
        Estilo.margen(tarjeta, 18);
        tarjeta.add(Estilo.fila(Estilo.indicador(hito.getEstado() == EstadoHito.APROBADO)), BorderLayout.WEST);
        JPanel campos = new JPanel(new BorderLayout(0, 8));
        campos.setOpaque(false);
        campos.add(crearEncabezadoHito(hito), BorderLayout.NORTH);
        boolean editable = activo && hito.getEstado() == EstadoHito.PENDIENTE;
        JTextArea notas = crearEditor(hito, editable);
        JScrollPane texto = new JScrollPane(notas);
        texto.setBorder(BorderFactory.createTitledBorder("Notas del Hito (máximo 255 caracteres)"));
        campos.add(texto);
        if (editable) {
            JButton guardar = Estilo.boton("Guardar Notas", Estilo.VERDE, Color.WHITE);
            JButton enviar = Estilo.boton("Enviar a revisión", Estilo.AZUL, Color.WHITE);
            guardar.addActionListener(e -> guardar(hito.getId(), notas.getText(), false));
            enviar.addActionListener(e -> guardar(hito.getId(), notas.getText(), true));
            campos.add(Estilo.fila(guardar, enviar), BorderLayout.SOUTH);
        }
        tarjeta.add(campos);
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));
        tarjeta.setPreferredSize(new Dimension(640, 210));
        return tarjeta;
    }

    private void guardar(Long hitoId, String notas, boolean completado) {
        if (notas.trim().length() > 255) {
            Estilo.mostrarAviso(this, "Las notas admiten hasta 255 caracteres.");
            return;
        }
        Map<Long, Borrador> otros = cambios();
        otros.remove(hitoId);
        String original = originales.get(hitoId);
        Estilo.ejecutar(this, () -> {
            hitoServicio.guardarAvance(usuario.getId(), proyectoId, hitoId, original, notas, completado);
            return true;
        }, guardado -> {
            borradores = otros;
            JOptionPane.showMessageDialog(this, completado ? "Hito enviado a revisión." : "Notas guardadas.");
            cargar();
        });
    }

    private void regresar() {
        if (descartar()) Estilo.abrir(this, new FrmDetalleFreelancer(usuario, proyectoId));
    }

    private Map<Long, Borrador> cambios() {
        Map<Long, Borrador> cambios = new HashMap<>();
        editores.forEach((id, editor) -> {
            String original = originales.get(id);
            if (!editor.getText().equals(original)) cambios.put(id, new Borrador(original, editor.getText()));
        });
        return cambios;
    }

    boolean descartar() {
        return cambios().isEmpty() || JOptionPane.showConfirmDialog(this,
                "Hay notas sin guardar. ¿Deseas descartarlas?", "Notas pendientes",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private JPanel crearEncabezadoHito(Hito hito) {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.add(new JLabel(hito.getNombre()));
        String estado = hito.getEstado() == EstadoHito.COMPLETADO ? "En revisión por el cliente" : hito.getEstado().toString();
        encabezado.add(new JLabel(estado), BorderLayout.EAST);
        return encabezado;
    }

    private JTextArea crearEditor(Hito hito, boolean editable) {
        JTextArea notas = new JTextArea(hito.getNotas(), 3, 30);
        notas.setLineWrap(true);
        notas.setWrapStyleWord(true);
        notas.setFont(new Font("Arial", Font.PLAIN, 13));
        notas.getAccessibleContext().setAccessibleName("Notas del hito: " + hito.getNombre());
        notas.setEditable(editable);
        if (editable) {
            // Al guardar otro hito se conserva la versión sobre la que se escribió el borrador.
            Borrador borrador = borradores.get(hito.getId());
            originales.put(hito.getId(), borrador == null ? notas.getText() : borrador.original());
            if (borrador != null) notas.setText(borrador.texto());
            editores.put(hito.getId(), notas);
        }
        return notas;
    }
}
