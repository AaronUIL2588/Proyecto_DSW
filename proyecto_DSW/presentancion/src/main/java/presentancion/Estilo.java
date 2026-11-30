package presentancion;

import entidades.Usuario;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import servicios.NegocioException;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;

/**
 * Clase de utilidades para mantener un diseño visual uniforme
 * en las ventanas de la aplicación.
 */
final class Estilo {

    // Colores principales
    static final Color FONDO = new Color(217, 217, 217);
    static final Color MORADO = new Color(76, 57, 235);
    static final Color AZUL = new Color(35, 98, 225);
    static final Color VERDE = new Color(18, 171, 86);
    static final Color GRIS = new Color(155, 161, 175);

    static final Border BORDE =
            BorderFactory.createLineBorder(new Color(70, 70, 70));

    static final String[] CATEGORIAS = {"Mantenimiento", "Diseño Digital",
        "Limpieza", "Marketing/Publicidad", "Contenido Multimedia", "Educación",
        "Eventos", "Cuidado", "Desarrollo de software", "Transporte y logística"};

    private Estilo() {}

    // Configuración general
    static void configurar() {

        Font fuente = new Font("Arial", Font.PLAIN, 13);

        UIManager.put("Button.font", fuente);
        UIManager.put("Label.font", fuente);
        UIManager.put("TextField.font", fuente);
        UIManager.put("PasswordField.font", fuente);
        UIManager.put("ComboBox.font", fuente);
        UIManager.put("RadioButton.font", fuente);
        UIManager.put("Panel.background", FONDO);
    }

    static void ventana(JFrame frame, String titulo, int ancho, int alto) {

        frame.setTitle(titulo + " · Comunidad Freelancer");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Dimension disponible = tamanoVisible(ancho, alto);
        frame.setSize(disponible);
        frame.setMinimumSize(disponible);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(FONDO);
    }

    static Dimension tamanoVisible(int ancho, int alto) {
        Rectangle limite = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        return new Dimension(Math.min(ancho, limite.width), Math.min(alto, limite.height));
    }

    // Organización de componentes
    static JPanel vertical(Color color) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(color);

        return panel;
    }

    static JPanel fila(Component... componentes) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setOpaque(false);

        for (Component componente : componentes) {
            panel.add(componente);
        }

        return panel;
    }

    static void agregar(JPanel panel, Component componente) {

        if (componente instanceof JComponent) {
            ((JComponent) componente).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        panel.add(componente);
    }

    static void espacio(JPanel panel, int alto) {
        panel.add(Box.createVerticalStrut(alto));
    }

    static void margen(JComponent componente, int espacio) {

        componente.setBorder(
                BorderFactory.createEmptyBorder(
                        espacio, espacio, espacio, espacio
                )
        );
    }

    // Componentes visuales
    static JButton boton(String texto, Color fondo, Color letra) {

        JButton boton = new JButton(texto);

        boton.setBackground(fondo);
        boton.setForeground(letra);
        boton.setOpaque(true);
        boton.setFocusPainted(false);

        boton.setBorder(BorderFactory.createCompoundBorder(
                BORDE,
                BorderFactory.createEmptyBorder(7, 14, 7, 14)
        ));

        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return boton;
    }

    static JButton boton(String texto) {
        return boton(texto, FONDO, Color.BLACK);
    }

    static JLabel titulo(String texto) {

        JLabel label = new JLabel(texto);
        label.setFont(new Font("Arial", Font.BOLD, 17));

        return label;
    }

    static JTextArea texto(String contenido, Color fondo) {

        JTextArea area = new JTextArea(contenido);

        area.setFont(new Font("Arial", Font.PLAIN, 13));
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(fondo);
        area.setFocusable(false);

        return area;
    }

    static JPanel campo(String etiqueta, JComponent control) {

        JPanel panel = vertical(FONDO);

        agregar(panel, new JLabel(etiqueta));
        espacio(panel, 5);

        control.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        control.setPreferredSize(new Dimension(180, 32));

        agregar(panel, control);

        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        return panel;
    }

    // Navegación entre ventanas
    static void abrir(JFrame origen, JFrame destino) {

        destino.setLocationRelativeTo(origen);
        destino.setVisible(true);
        origen.dispose();
    }

    // Componentes adicionales
    static JPanel redondeado(Color fondo) {

        return new JPanel() {

            {
                setOpaque(false);
            }

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(fondo);

                g2.fillRoundRect(
                        1, 1, getWidth() - 3, getHeight() - 3, 32, 32
                );

                if (Color.WHITE.equals(fondo)) {
                    g2.setColor(Color.DARK_GRAY);

                    g2.drawRoundRect(
                            1, 1, getWidth() - 3, getHeight() - 3, 32, 32
                    );
                }

                g2.dispose();
            }
        };
    }

    static JScrollPane scroll(Component contenido) {

        JScrollPane scroll = new JScrollPane(contenido);

        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        return scroll;
    }

    static String nombre(Usuario usuario) {
        return usuario.getNombres() + " " + usuario.getApellidoPaterno();
    }

    static JPanel navegacion(JFrame origen, Usuario usuario, String seleccion) {
        JPanel barra = new JPanel(new BorderLayout(8, 0));
        JPanel opciones = fila();
        for (String nombre : new String[]{"Mis Proyectos", "Explorar", "Publicar Proyecto", "Mi Perfil"}) {
            boolean activo = nombre.equals(seleccion);
            JButton boton = boton(nombre, activo ? MORADO : FONDO, activo ? Color.WHITE : Color.BLACK);
            boton.addActionListener(e -> {
                if (activo && (origen instanceof FrmMisProyectos || origen instanceof FrmPerfilCliente
                        || origen instanceof FrmExplorarProyectos)) return;
                JFrame destino = switch (nombre) {
                    case "Mis Proyectos" -> new FrmMisProyectos(usuario);
                    case "Explorar" -> new FrmExplorarProyectos(usuario);
                    case "Publicar Proyecto" -> new FrmPublicarProyecto(usuario);
                    default -> new FrmPerfilCliente(usuario);
                };
                abrir(origen, destino);
            });
            opciones.add(boton);
        }
        barra.add(opciones, BorderLayout.WEST);
        barra.add(new JLabel(nombre(usuario)), BorderLayout.EAST);
        barra.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.DARK_GRAY),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        return barra;
    }

    static <T> void ejecutar(JFrame ventana, Callable<T> tarea, Consumer<T> alTerminar) {
        if (Boolean.TRUE.equals(ventana.getRootPane().getClientProperty("ocupada"))) return;
        ventana.getRootPane().putClientProperty("ocupada", true);
        ventana.setEnabled(false);
        ventana.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<T, Void>() {
            @Override protected T doInBackground() throws Exception { return tarea.call(); }
            @Override protected void done() {
                ventana.getRootPane().putClientProperty("ocupada", false);
                ventana.setEnabled(true);
                ventana.setCursor(Cursor.getDefaultCursor());
                try {
                    T resultado = get();
                    if (ventana.isDisplayable()) alTerminar.accept(resultado);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    if (ventana.isDisplayable()) mostrarError(ventana, e.getCause());
                } catch (RuntimeException e) {
                    if (ventana.isDisplayable()) mostrarError(ventana, e);
                }
            }
        }.execute();
    }

    static void mostrarError(JFrame ventana, Throwable error) {
        String mensaje = error instanceof NegocioException || error instanceof IllegalArgumentException
                || error instanceof IllegalStateException ? error.getMessage()
                : "No se pudo completar la operación. Revisa la conexión y la configuración de la base de datos.";
        JOptionPane.showMessageDialog(ventana, mensaje, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }
}
