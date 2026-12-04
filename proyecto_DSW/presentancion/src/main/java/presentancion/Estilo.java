package presentancion;
import entidades.Proyecto;
import enumeradores.EstadoVerificacion;
import java.text.NumberFormat;
import java.util.Locale;
import entidades.Usuario;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import servicios.NegocioException;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.Border;

/**
 * Clase de utilidades de presentació. Ayuda a configurar ciertos aspectos de 
 * las ventanas: componentes Swing, navegación y ejecución de consultas fuera
 * del hilo de eventos.
 *
 * @author aaron
 */
final class Estilo {

    // Colores principales
    static final Color NARANJA = new Color(255, 112, 20);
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

    /**
     * Agrupa los métodos estáticos de presentación.
     */
    private Estilo() {}

    /**
     * Aplica la fuente y los colores comunes antes de crear la primera ventana.
     */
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

    /**
     * Configura el título, el tamaño inicial y el cierre de un formulario.
     *
     * @param frame Ventana que se prepara.
     * @param titulo Nombre de la pantalla.
     * @param ancho Ancho solicitado en píxeles.
     * @param alto Alto solicitado en píxeles.
     */
    static void ventana(JFrame frame, String titulo, int ancho, int alto) {

        frame.setTitle(titulo + " · Soporely");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Dimension disponible = tamanoVisible(ancho, alto);
        frame.setSize(disponible);
        frame.setMinimumSize(disponible);
        frame.setLocationRelativeTo(null);
        frame.getContentPane().setBackground(FONDO);
    }

    /**
     * Limita el tamaño solicitado al área disponible del escritorio.
     *
     * @param ancho Ancho solicitado en píxeles.
     * @param alto Alto solicitado en píxeles.
     * @return Dimensiones que caben en la pantalla.
     */
    static Dimension tamanoVisible(int ancho, int alto) {
        Rectangle limite = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        return new Dimension(Math.min(ancho, limite.width), Math.min(alto, limite.height));
    }

    /**
     * Crea un panel que coloca sus controles, de arriba hacia abajo.
     *
     * @param color Color de fondo.
     * @return Panel con distribución vertical.
     */
    static JPanel vertical(Color color) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(color);

        return panel;
    }

    /**
     * Coloca los componentes en una fila alineada a la izquierda.
     *
     * @param componentes Controles en el orden en que deben aparecer.
     * @return Panel transparente con los controles.
     */
    static JPanel fila(Component... componentes) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setOpaque(false);

        for (Component componente : componentes) {
            panel.add(componente);
        }

        return panel;
    }

    /**
     * Añade un componente alineado con el margen izquierdo del panel.
     *
     * @param panel Panel que recibe el componente.
     * @param componente Control que se agrega.
     */
    static void agregar(JPanel panel, Component componente) {

        if (componente instanceof JComponent) {
            ((JComponent) componente).setAlignmentX(Component.LEFT_ALIGNMENT);
        }

        panel.add(componente);
    }

    /**
     * Separa dos controles de un panel vertical.
     *
     * @param panel Panel al que se agrega la separación.
     * @param alto Altura del espacio en píxeles.
     */
    static void espacio(JPanel panel, int alto) {
        panel.add(Box.createVerticalStrut(alto));
    }

    /**
     * Deja un espacio entre el borde del componente y su contenido.
     *
     * @param componente Componente que recibe el borde vacío.
     * @param espacio Margen de cada lado, en píxeles.
     */
    static void margen(JComponent componente, int espacio) {

        componente.setBorder(
                BorderFactory.createEmptyBorder(
                        espacio, espacio, espacio, espacio
                )
        );
    }

    /**
     * Crea un botón con los colores de la acción que representa.
     *
     * @param texto Etiqueta del botón.
     * @param fondo Color de fondo.
     * @param letra Color del texto.
     * @return Botón listo para asociarle una acción.
     */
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

    /**
     * Crea un botón con los colores predeterminados del formulario.
     *
     * @param texto Etiqueta del botón.
     * @return Botón con fondo gris y texto negro.
     */
    static JButton boton(String texto) {
        return boton(texto, FONDO, Color.BLACK);
    }

    /**
     * Prepara la etiqueta de encabezado de una sección.
     *
     * @param texto Título que se mostrará.
     * @return Etiqueta en negrita.
     */
    static JLabel titulo(String texto) {

        JLabel label = new JLabel(texto);
        label.setFont(new Font("Arial", Font.BOLD, 17));

        return label;
    }

    /**
     * Muestra texto de lectura con ajuste de líneas al ancho disponible.
     *
     * @param contenido Texto que se mostrará.
     * @param fondo Color de fondo del área.
     * @return Área de texto de solo lectura.
     */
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

    /**
     * Agrupa una etiqueta y su control de entrada dentro del formulario.
     *
     * @param etiqueta Nombre visible del campo.
     * @param control Componente en el que se captura el dato.
     * @return Panel que contiene ambos elementos.
     */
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

    /**
     * Muestra la pantalla de destino y cierra la ventana de origen.
     *
     * @param origen Ventana actual.
     * @param destino Ventana que continuará el flujo.
     */
    static void abrir(JFrame origen, JFrame destino) {

        destino.setLocationRelativeTo(origen);
        destino.setVisible(true);
        origen.dispose();
    }

    /**
     * Crea el panel de esquinas redondeadas que se usa en tarjetas y desgloses.
     *
     * @param fondo Color de la tarjeta.
     * @return Panel que dibuja su propio fondo.
     */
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

    /**
     * Envuelve el contenido para poder recorrerlo cuando excede el espacio visible.
     *
     * @param contenido Componente que se desea desplazar.
     * @return Panel de desplazamiento.
     */
    static JScrollPane scroll(Component contenido) {

        JScrollPane scroll = new JScrollPane(contenido);

        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        return scroll;
    }
    /**
     * Formatea un importe en pesos Mexicanos. Todas las pantallas lo usan
     * para que el dinero se vea igual en todo el programa.
     */
    static String moneda(double monto){
        return NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX")).format(monto);
    }
    /**
     * Forma el nombre que se muestra en las pantallas de usuario.
     *
     * @param usuario Usuario del que se toman los nombres y el apellido paterno.
     * @return Nombre para mostrar.
     */
    static String nombre(Usuario usuario) {
        return usuario.getNombres() + " " + usuario.getApellidoPaterno();
    }

    /**
     * Prepara la barra que permite cambiar de pantalla con la misma cuenta.
     *
     * @param origen Ventana que contiene la barra.
     * @param usuario Usuario autenticado que recibe la pantalla de destino.
     * @param seleccion Nombre de la sección que se resalta.
     * @return Barra con las opciones de navegación y el nombre del usuario.
     */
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

    /**
     * Ejecuta una operación en segundo plano y entrega el resultado en el hilo de Swing.
     * La ventana admite una operación a la vez.
     *
     * @param <T> Tipo de dato que produce la tarea.
     * @param ventana Ventana que solicita la operación.
     * @param tarea Consulta u operación que puede tardar.
     * @param alTerminar Acción que recibe el resultado si la ventana sigue abierta.
     */
    static <T> void ejecutar(JFrame ventana, Callable<T> tarea, Consumer<T> alTerminar) {
        // La marca pertenece a esta ventana e impide lanzar dos tareas con un doble clic.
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

    /**
     * Presenta el mensaje de validación o un aviso general si falla la operación.
     *
     * @param ventana Ventana a la que pertenece el aviso.
     * @param error Causa de la operación fallida.
     */
    static void mostrarError(JFrame ventana, Throwable error) {
        String mensaje = error instanceof NegocioException ? error.getMessage()
                : "No se pudo completar la operación. Revisa la conexión y la configuración de la base de datos.";
        mostrarAviso(ventana, mensaje);
    }

    static void mostrarAviso(JFrame ventana, String mensaje) {
        JOptionPane.showMessageDialog(ventana, mensaje, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
    }

    static void prepararFreelancer(JFrame ventana, Usuario usuario, String titulo, String seleccion, Color fondo) {
        if (usuario == null || usuario.getId() == null || usuario.getEstadoVerificacion() != EstadoVerificacion.VERIFICADO) {
            throw new NegocioException("Necesitas una cuenta verificada para acceder a la vista freelancer.");
        }
        ventana(ventana, titulo, 980, 760);
        ventana.getContentPane().setBackground(fondo);
        ventana.add(menuFreelancer(ventana, usuario, seleccion, fondo), BorderLayout.WEST);
    }

    static JPanel menuFreelancer(JFrame ventana, Usuario usuario, String seleccion, Color fondo) {
        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(fondo);
        menu.setPreferredSize(new Dimension(150, 0));
        menu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Color.DARK_GRAY),
                BorderFactory.createEmptyBorder(16, 10, 18, 10)));
        JPanel botones = vertical(fondo);
        for (String nombre : new String[]{"Mis Trabajos", "Explorar", "Mi Perfil"}) {
            JButton boton = boton(nombre, seleccion.equals(nombre) ? NARANJA
                    : FONDO, Color.BLACK);
            boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            boton.addActionListener(e -> abrirSeccionFreelancer(ventana, usuario, nombre));
            agregar(botones, boton);
            espacio(botones, 14);
        }
        menu.add(botones, BorderLayout.NORTH);
        JTextArea identidad = texto("Freelancer:\n" + nombre(usuario), fondo);
        identidad.setRows(2);
        menu.add(identidad, BorderLayout.SOUTH);
        return menu;
    }

    static JPanel encabezado(String titulo, Runnable regresar) {
        JPanel panel = new JPanel(new BorderLayout(16, 0));
        panel.setOpaque(false);
        JLabel texto = new JLabel(titulo);
        texto.setBorder(BorderFactory.createCompoundBorder(BORDE,
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        panel.add(texto);
        JButton volver = boton("Volver", Color.WHITE, Color.BLACK);
        volver.addActionListener(e -> regresar.run());
        panel.add(volver, BorderLayout.EAST);
        return panel;
    }

    static JLabel categoria(String nombre) {
        JLabel label = new JLabel(nombre, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(NARANJA);
        label.setForeground(Color.BLACK);
        label.setBorder(BorderFactory.createEmptyBorder(7, 20, 7, 20));
        return label;
    }

    static JPanel resumen(Proyecto proyecto) {
        JPanel panel = redondeado(FONDO);
        panel.setLayout(new BorderLayout(0, 12));
        margen(panel, 24);
        panel.add(fila(categoria(proyecto.getCategoria())), BorderLayout.NORTH);
        JTextArea descripcion = texto(proyecto.getDescripcion(), FONDO);
        descripcion.setRows(3);
        panel.add(scroll(descripcion));
        panel.add(new JLabel("por " + nombre(proyecto.getUsuario()) + " · " + proyecto.getEstado()), BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(640, 180));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        return panel;
    }

    static JPanel tarjetaTrabajo(Proyecto proyecto, String estado, String accion, Runnable abrir) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 12));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setPreferredSize(new Dimension(310, 240));
        tarjeta.setBorder(BorderFactory.createCompoundBorder(BORDE,
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        JPanel datos = vertical(Color.WHITE);
        agregar(datos, categoria(proyecto.getCategoria()));
        espacio(datos, 10);
        agregar(datos, new JLabel(proyecto.getTitulo()));
        if (estado != null) agregar(datos, new JLabel(estado));
        tarjeta.add(datos, BorderLayout.NORTH);
        JTextArea descripcion = texto(proyecto.getDescripcion(), Color.WHITE);
        descripcion.setRows(3);
        tarjeta.add(scroll(descripcion));
        JButton boton = boton(accion, VERDE, Color.WHITE);
        boton.addActionListener(e -> abrir.run());
        tarjeta.add(boton, BorderLayout.SOUTH);
        return tarjeta;
    }

    static JLabel indicador(boolean aprobado) {
        JLabel cuadro = new JLabel();
        cuadro.setOpaque(true);
        cuadro.setBackground(aprobado ? VERDE : GRIS);
        cuadro.setPreferredSize(new Dimension(26, 26));
        return cuadro;
    }

    private static void abrirSeccionFreelancer(JFrame ventana, Usuario usuario, String nombre) {
        if (ventana instanceof FrmHitosProyecto hitos && !hitos.descartar()) return;
        JFrame destino = switch (nombre) {
            case "Mis Trabajos" -> ventana instanceof FrmTrabajosFreelancer ? null : new FrmTrabajosFreelancer(usuario);
            case "Explorar" -> ventana instanceof FrmExplorarFreelancer ? null : new FrmExplorarFreelancer(usuario);
            default -> ventana instanceof FrmPerfilFreelancer ? null : new FrmPerfilFreelancer(usuario);
        };
        if (destino != null) abrir(ventana, destino);
    }
}
