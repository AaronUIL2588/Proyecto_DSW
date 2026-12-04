package presentancion;

import APIs.mercadopago.MercadoPagoProcesadorPago;
import dtos.SolicitudPagoDTO;
import entidades.Proyecto;
import entidades.Usuario;
import enumeradores.EstadoProyecto;
import interfaces.IAportacionServicio;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.math.BigDecimal;
import java.net.URI;
import javax.swing.*;
import static javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import servicios.AportacionServicio;

/**
 * Gestiona la aportación al proyecto elegido, desde la captura del monto hasta la
 * verificación del pago en Mercado Pago.
 *
 * @author aaron
 */
public class FrmRealizarAportacion extends JFrame {

    private final Usuario usuario;
    private final Proyecto proyecto;
    private final IAportacionServicio servicio;

    private final boolean disponible;
    private boolean enviada;

    private final JLabel lblProyecto = new JLabel();
    private final JLabel lblRecaudado = new JLabel();

    private final JTextField txtMonto = new JTextField("25000");
    private final JPanel sugeridos = new JPanel(
            new GridLayout(1, 4, 8, 0));

    private final JLabel lblAporte = new JLabel();
    private final JLabel lblComision = new JLabel();
    private final JLabel lblTotal = new JLabel();

    private final JLabel lblEstado = new JLabel(
            "El pago se realiza en Mercado Pago.");

    private final JButton pagar = Estilo.boton(
            "Pagar con Mercado Pago", Estilo.VERDE, Color.WHITE);

    private final JButton verificar = Estilo.boton(
            "Verificar pago", Estilo.VERDE, Color.WHITE);

    private final JButton reabrir = Estilo.boton(
            "Abrir enlace de pago");

   /**
 * Pago iniciado que falta verificar. Solo vive en memoria: si se cierra la pantalla
 * antes de "Verificar pago", la referencia se pierde y la aportación no se registra
 * aunque Mercado Pago la haya aprobado.
 * Limitación conocida: no usamos webhook (Mercado Pago avisando a nuestro servidor),
 * por eso volver() advierte antes de salir.
 */
    private SolicitudPagoDTO pagoEnCurso;
    private double montoPago;

    /**
     * Abre la aportación con el procesador de pagos de Mercado Pago.
     *
     * @param usuario Usuario que hará la aportación.
     * @param proyecto Proyecto elegido al pulsar Apoyar.
     * @param recaudado Monto ya recaudado que se muestra en la ficha.
     * @throws IllegalArgumentException Si falta el usuario, el proyecto o alguno de sus identificadores.
     */
    public FrmRealizarAportacion(
            Usuario usuario, Proyecto proyecto, double recaudado) {

        this(usuario, proyecto, recaudado,
                new AportacionServicio(
                        new MercadoPagoProcesadorPago()));
    }

    /**
     * Prepara el formulario con el servicio que se encargará del pago y de su
     * verificación.
     *
     * @param usuario Usuario que hará la aportación.
     * @param proyecto Proyecto que recibirá el aporte.
     * @param recaudado Importe recaudado antes de esta aportación.
     * @param servicio Servicio que inicia el pago y confirma la aportación.
     * @throws IllegalArgumentException Si falta el usuario, el proyecto o alguno de sus identificadores.
     */
    FrmRealizarAportacion(
            Usuario usuario,
            Proyecto proyecto,
            double recaudado,
            IAportacionServicio servicio) {

        if (usuario == null || usuario.getId() == null
                || proyecto == null || proyecto.getId() == null) {
            throw new IllegalArgumentException(
                    "Selecciona un proyecto con tu sesión iniciada.");
        }

        this.usuario = usuario;
        this.proyecto = proyecto;
        this.servicio = servicio;

        this.disponible =
                proyecto.getEstado() == EstadoProyecto.ACTIVO;
        Estilo.ventana(this, "Aportación", 580, 750);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                volver();
            }
        });

        iniciarComponentes(recaudado);
    }

    /**
     * Muestra el proyecto, los montos sugeridos, el desglose y las acciones para pagar y
     * verificar.
     *
     * @param recaudado Total recaudado que se recibió desde el detalle.
     */
    private void iniciarComponentes(double recaudado) {
        JPanel exterior = new JPanel(new BorderLayout(0, 20));
        Estilo.margen(exterior, 26);
        exterior.add(crearFichaProyecto(recaudado), BorderLayout.NORTH);
        exterior.add(crearFormularioMonto(), BorderLayout.CENTER);
        exterior.add(crearAccionesPago(), BorderLayout.SOUTH);
        
        add(Estilo.scroll(exterior));
        mostrarMontosSugeridos();
        actualizarDesglose();
    }

    private void mostrarMontosSugeridos() {
        // Actualización automática del desglose.
        txtMonto.getDocument().addDocumentListener(
                new DocumentListener() {
                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        actualizarDesglose();
                    }
                    
                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        actualizarDesglose();
                    }
                    
                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        actualizarDesglose();
                    }
                });
        
        if (!disponible) {
            txtMonto.setEditable(false);
            for (Component boton : sugeridos.getComponents()) {
                boton.setEnabled(false);
            }
            lblEstado.setText(
                    "No es posible aportar a este proyecto.");
        }
    }

    private JPanel crearAccionesPago() {
        // Sección inferior y operaciones de pago.
        JPanel inferior = Estilo.vertical(Estilo.FONDO);
        Estilo.agregar(inferior, lblEstado);
        Estilo.espacio(inferior, 10);
        pagar.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36));
        verificar.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36));
        reabrir.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36));
        Estilo.agregar(inferior, pagar);
        Estilo.agregar(inferior, verificar);
        Estilo.agregar(inferior, reabrir);
        verificar.setVisible(false);
        reabrir.setVisible(false);
        pagar.addActionListener(e -> iniciarPago());
        verificar.addActionListener(e -> verificarPago());
        reabrir.addActionListener(e -> {
            if (pagoEnCurso != null) {
                abrirNavegador(pagoEnCurso.getUrlPago());
            }
        });
        return inferior;
    }

    private JPanel crearFormularioMonto() {
        // Formulario de aportación.
        JPanel formulario = Estilo.vertical(Color.WHITE);
        Estilo.margen(formulario, 20);
        Estilo.agregar(formulario, new JLabel("Montos Sugeridos"));
        Estilo.espacio(formulario, 12);
        sugeridos.setOpaque(false);
        for (int valor : new int[]{100000, 50000, 25000, 5000}) {
            JButton boton = Estilo.boton(Estilo.moneda(valor));
            boton.setBorder(BorderFactory.createCompoundBorder(
                    Estilo.BORDE,
                    BorderFactory.createEmptyBorder(8, 4, 8, 4)));
            boton.addActionListener(
                    e -> txtMonto.setText(Integer.toString(valor)));
            sugeridos.add(boton);
        }
        sugeridos.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36));
        Estilo.agregar(formulario, sugeridos);
        Estilo.espacio(formulario, 18);
        JPanel personalizado = Estilo.campo(
                "Monto (MXN): ejemplo 25000.50, sin separadores de miles",
                txtMonto);
        personalizado.setBackground(Color.WHITE);
        Estilo.agregar(formulario, personalizado);
        Estilo.espacio(formulario, 28);
        // Desglose de la aportación.
        JPanel desglose = Estilo.redondeado(Estilo.FONDO);
        desglose.setLayout(new GridLayout(4, 2, 12, 18));
        Estilo.margen(desglose, 22);
        desglose.add(new JLabel("Desglose de tu aporte"));
        desglose.add(new JLabel());
        desglose.add(new JLabel("Aporte al Proyecto"));
        desglose.add(lblAporte);
        desglose.add(new JLabel("Comisión de la plataforma"));
        desglose.add(lblComision);
        desglose.add(new JLabel("Total a pagar"));
        desglose.add(lblTotal);
        desglose.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 200));
        Estilo.agregar(formulario, desglose);
        return formulario;
    }

    private JPanel crearFichaProyecto(double recaudado) {
        // Sección superior.
        JPanel superior = Estilo.vertical(Estilo.FONDO);
        JButton volver = Estilo.boton("Volver");
        volver.addActionListener(e -> volver());
        Estilo.agregar(superior, volver);
        Estilo.espacio(superior, 18);
        JPanel ficha = Estilo.vertical(Color.WHITE);
        ficha.setBorder(BorderFactory.createCompoundBorder(
                Estilo.BORDE,
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        Estilo.agregar(ficha, new JLabel("Apoyando a:"));
        Estilo.espacio(ficha, 6);
        lblProyecto.setText(proyecto.getTitulo());
        Estilo.agregar(ficha, lblProyecto);
        Estilo.espacio(ficha, 12);
        lblRecaudado.setForeground(Estilo.VERDE);
        if (disponible) {
            lblRecaudado.setText(
                    Estilo.moneda(recaudado) + " recaudados");
        } else {
            lblRecaudado.setText(
                    "Este proyecto ya no está activo.");
        }
        Estilo.agregar(ficha, lblRecaudado);
        Estilo.agregar(superior, ficha);
        return superior;
    }


    /**
     * Lee el importe escrito sin separadores de miles y con un máximo de dos decimales.
     *
     * @return Monto capturado, o cero si el campo está vacío o tiene un formato inválido.
     */
    private double leerMonto() {
        String texto = txtMonto.getText().trim();
        if (!texto.matches("[0-9]{1,10}(\\.[0-9]{1,2})?")) {
            return 0;
        }
        return new BigDecimal(texto).doubleValue();
    }

    /**
     * Calcula la comisión, muestra el total a pagar y habilita el pago cuando la
     * aportación está disponible.
     */
    private void actualizarDesglose() {
        double monto = leerMonto();
        pagar.setEnabled(
                disponible
                && !enviada
                && monto > 0
                && pagoEnCurso == null);
        if (monto > 0) {
            double comision = servicio.calcularComision(monto);
            double total = monto + comision;
            lblAporte.setText(Estilo.moneda(monto));
            lblComision.setText(Estilo.moneda(comision));
            lblTotal.setText(Estilo.moneda(total));
            txtMonto.setToolTipText(
                    "Monto positivo, hasta dos decimales "
                    + "y máximo 9999999999.99.");
        } else {
            lblAporte.setText("—");
            lblComision.setText("—");
            lblTotal.setText("Ingresa un monto válido");
            txtMonto.setToolTipText(
                    "Ingresa un monto válido.");
        }
    }

    /**
     * Pide confirmación del total, solicita el enlace a Mercado Pago y conserva la
     * referencia para verificarlo.
     */
    private void iniciarPago() {
        double monto = leerMonto();
        if (!disponible || enviada
                || monto <= 0 || pagoEnCurso != null) {
            return;
        }        
        double comision = servicio.calcularComision(monto);
        double total = monto + comision;
        int opcion = JOptionPane.showConfirmDialog(
                this,
                "Total a pagar: " + Estilo.moneda(total)
                + " MXN\nSe abrirá Mercado Pago. ¿Deseas continuar?",
                "Confirmar aportación",
                JOptionPane.YES_NO_OPTION);
        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }
        Estilo.ejecutar(this,
                () -> servicio.iniciarPago(
                        usuario.getId(),
                        proyecto.getId(),
                        monto),
                solicitud -> {
                    pagoEnCurso = solicitud;
                    // La verificación usa el aporte original y la referencia de esta misma
                    // solicitud.
                    montoPago = monto;
                    txtMonto.setEditable(false);
                    for (Component boton : sugeridos.getComponents()) {
                        boton.setEnabled(false);
                    }
                    pagar.setVisible(false);
                    verificar.setVisible(true);
                    reabrir.setVisible(true);
                    lblEstado.setText(
                            "Completa el pago en Mercado Pago "
                            + "y pulsa Verificar pago.");
                    abrirNavegador(solicitud.getUrlPago());
                });
    }

    /**
     * Consulta el pago en curso por su referencia y abre el comprobante cuando el servicio
     * devuelve una aportación con identificador.
     */
    private void verificarPago() {
        if (pagoEnCurso == null || enviada) {
            return;
        }
        String referencia = pagoEnCurso.getReferencia();
        Estilo.ejecutar(this,
                () -> servicio.confirmarAportacion(
                        usuario.getId(),
                        proyecto.getId(),
                        montoPago,
                        referencia),
                guardada -> {
                    if (guardada == null || guardada.getId() == null) {
                        JOptionPane.showMessageDialog(
                                this,
                                "No se pudo confirmar la aportación.",
                                "Aportación",
                                JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    enviada = true;
                    pagoEnCurso = null;
                    FrmConfirmacionAporte confirmacion =
                            new FrmConfirmacionAporte(this, guardada);
                    setVisible(false);
                    confirmacion.setVisible(true);
                    dispose();
                });
    }

    /**
     * Abre el enlace de Mercado Pago o lo muestra para copiarlo si el navegador no está
     * disponible.
     *
     * @param url Dirección de pago entregada por el servicio.
     */
    private void abrirNavegador(String url) {
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(
                            Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
                return;
            }
        } catch (Exception e) {
            // Permite copiar el enlace si el navegador no se abre.
        }

        JTextField enlace = new JTextField(url);
        enlace.setEditable(false);
        JOptionPane.showMessageDialog(
                this,
                enlace,
                "Copia este enlace en tu navegador",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Cierra el formulario y pide confirmación si todavía hay un pago por verificar.
     */
    private void volver() {
        if (!isEnabled()) {
            return;
        }
        if (pagoEnCurso != null
                && JOptionPane.showConfirmDialog(
                        this,
                        "Al salir perderás el enlace para verificar "
                        + "este pago. ¿Salir de todos modos?",
                        "Pago en curso",
                        JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {

            return;
        }
        dispose();
    }
}