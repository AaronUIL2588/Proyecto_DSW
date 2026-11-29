package presentancion;

import APIs.mercadopago.MercadoPagoProcesadorPago;
import dtos.SolicitudPagoDTO;
import entidades.Proyecto;
import entidades.Usuario;
import interfaces.IAportacionServicio;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.GridLayout;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import servicios.AportacionServicio;
import servicios.NegocioException;
import servicios.ProyectoServicio;

/**
 * Pantalla para aportar a un proyecto. El pago se hace en dos pasos:
 * 1) "Pagar con Mercado Pago" abre el link de pago en el navegador.
 * 2) "Verificar pago" revisa si se aprobó y, si es así, guarda la aportación.
 *
 * @author rober
 */
public class FrmRealizarAportacion extends JFrame {

    private final Usuario usuario;
    private final ProyectoServicio proyectoServicio;
    private final IAportacionServicio aportacionServicio;

    private JComboBox<String> cmbProyectos;
    private JTextField txtMonto;
    private JLabel lblComision;
    private JLabel lblEstado;
    private JButton btnPagar;
    private JButton btnVerificar;

    private final List<Proyecto> proyectos;

    // Datos del pago en curso (null si no hay ninguno)
    private SolicitudPagoDTO pagoEnCurso;
    private Long idProyectoPago;
    private double montoPago;

    public FrmRealizarAportacion(Usuario usuario) {

        if (usuario == null || usuario.getId() == null) {
            throw new IllegalArgumentException("Se necesita un usuario registrado.");
        }

        this.usuario = usuario;
        proyectoServicio = new ProyectoServicio();
        // Aquí se elige el sistema de pagos: la pantalla conecta negocio con infraestructura
        aportacionServicio = new AportacionServicio(new MercadoPagoProcesadorPago());
        proyectos = new ArrayList<>();

        setTitle("Realizar aportación");
        setSize(600, 330);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        iniciarComponentes();
        cargarProyectos();
    }

    private void iniciarComponentes() {

        setLayout(new BorderLayout(10, 10));

        JPanel formulario = new JPanel(new GridLayout(4, 2, 10, 15));

        formulario.add(new JLabel("Proyecto:"));
        cmbProyectos = new JComboBox<>();
        formulario.add(cmbProyectos);

        formulario.add(new JLabel("Monto a aportar ($):"));
        txtMonto = new JTextField();
        formulario.add(txtMonto);

        formulario.add(new JLabel("Comisión de plataforma (5%):"));
        lblComision = new JLabel("$0.00");
        formulario.add(lblComision);

        formulario.add(new JLabel("Estado del pago:"));
        lblEstado = new JLabel("Sin pago iniciado");
        formulario.add(lblEstado);

        formulario.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));
        add(formulario, BorderLayout.CENTER);

        JPanel botones = new JPanel();

        JButton btnCalcular = new JButton("Calcular comisión");
        btnPagar = new JButton("Pagar con Mercado Pago");
        btnVerificar = new JButton("Verificar pago");
        btnVerificar.setEnabled(false);

        botones.add(btnCalcular);
        botones.add(btnPagar);
        botones.add(btnVerificar);

        add(botones, BorderLayout.SOUTH);

        btnCalcular.addActionListener(e -> calcularComision());
        btnPagar.addActionListener(e -> iniciarPago());
        btnVerificar.addActionListener(e -> verificarPago());
    }

    private void cargarProyectos() {

        try {

            cmbProyectos.removeAllItems();
            proyectos.clear();

            for (Proyecto proyecto : proyectoServicio.listarProyectosActivos()) {

                if (!proyecto.getUsuario().getId().equals(usuario.getId())) {
                    proyectos.add(proyecto);
                    cmbProyectos.addItem(proyecto.getId() + " - " + proyecto.getTitulo());
                }
            }

            if (proyectos.isEmpty()) {
                cmbProyectos.addItem("No hay proyectos disponibles");
            }

        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, "Error al cargar proyectos: " + e.getMessage());
        } catch (RuntimeException e) {
            mostrarErrorInesperado(e);
        }
    }

    private Double leerMonto() {

        try {

            double monto = Double.parseDouble(txtMonto.getText().trim());

            if (monto <= 0) {
                throw new NumberFormatException();
            }

            return monto;

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(this, "Ingresa un monto numérico mayor a cero.");
            return null;
        }
    }

    private void calcularComision() {

        Double monto = leerMonto();

        if (monto == null) {
            return;
        }

        lblComision.setText(String.format("$%.2f", aportacionServicio.calcularComision(monto)));
    }

    /**
     * Paso 1: crea el pago en Mercado Pago y abre el link en el navegador.
     */
    private void iniciarPago() {

        int indice = cmbProyectos.getSelectedIndex();

        if (indice < 0 || indice >= proyectos.size()) {
            JOptionPane.showMessageDialog(this, "No hay un proyecto disponible.");
            return;
        }

        Double monto = leerMonto();

        if (monto == null) {
            return;
        }

        double comision = aportacionServicio.calcularComision(monto);

        int opcion = JOptionPane.showConfirmDialog(
                this,
                String.format(
                        "Aportación: $%.2f%nComisión (5%%): $%.2f%n"
                        + "Se abrirá Mercado Pago en el navegador. ¿Deseas continuar?",
                        monto, comision),
                "Confirmar aportación",
                JOptionPane.YES_NO_OPTION);

        if (opcion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            Long idProyecto = proyectos.get(indice).getId();
            SolicitudPagoDTO solicitud = aportacionServicio.iniciarPago(usuario.getId(), idProyecto, monto);

            // Se guardan los datos para verificar exactamente este pago después
            pagoEnCurso = solicitud;
            idProyectoPago = idProyecto;
            montoPago = monto;

            abrirNavegador(solicitud.getUrlPago());

            lblEstado.setText("Esperando pago...");
            bloquearFormulario(true);

            JOptionPane.showMessageDialog(this,
                    "Completa el pago en el navegador y después presiona \"Verificar pago\".");

        } catch (NegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException e) {
            mostrarErrorInesperado(e);
        }
    }

    /**
     * Paso 2: pregunta si el pago ya se aprobó. Si sí, la aportación queda guardada.
     */
    private void verificarPago() {

        if (pagoEnCurso == null) {
            return;
        }

        try {

            aportacionServicio.confirmarAportacion(
                    usuario.getId(), idProyectoPago, montoPago, pagoEnCurso.getReferencia());

            JOptionPane.showMessageDialog(this, "Pago aprobado. La aportación se registró correctamente.");
            limpiar();

        } catch (NegocioException e) {
            // Por ejemplo "El pago aún no ha sido aprobado": se puede volver a verificar
            JOptionPane.showMessageDialog(this, e.getMessage(), "Pago pendiente", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            mostrarErrorInesperado(e);
        }
    }

    /**
     * Abre el link de pago en el navegador. Si no se puede, lo muestra para copiarlo.
     */
    private void abrirNavegador(String url) {

        try {

            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI(url));
                return;
            }

        } catch (Exception e) {
            // Si falla, se muestra el link abajo
        }

        JTextField txtLink = new JTextField(url);
        txtLink.setEditable(false);
        JOptionPane.showMessageDialog(this, txtLink, "Copia este link en tu navegador",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Mientras hay un pago en curso no se puede cambiar el proyecto ni el monto.
     */
    private void bloquearFormulario(boolean pagoIniciado) {
        cmbProyectos.setEnabled(!pagoIniciado);
        txtMonto.setEnabled(!pagoIniciado);
        btnPagar.setEnabled(!pagoIniciado);
        btnVerificar.setEnabled(pagoIniciado);
    }

    /**
     * Errores que no son de negocio (por ejemplo, la base de datos no responde).
     * Se registran en consola y al usuario se le muestra un mensaje general.
     */
    private void mostrarErrorInesperado(RuntimeException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Ocurrió un error inesperado. Intenta de nuevo.",
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void limpiar() {
        pagoEnCurso = null;
        idProyectoPago = null;
        montoPago = 0;
        txtMonto.setText("");
        lblComision.setText("$0.00");
        lblEstado.setText("Sin pago iniciado");
        bloquearFormulario(false);
    }
}