package presentancion;

import entidades.Aportacion;
import java.awt.*;
import javax.swing.*;

/**
 * Clase de la pantalla de confirmación del aporte. Muestra el comprobante de
 * la aportación con el importe registrado y la comisión de plataforma.
 *
 * @author aaron
 */
public class FrmConfirmacionAporte extends JFrame {

    /**
     * Muestra el desglose cuando la aportación ya tiene un identificador asignado.
     *
     * @param origen Ventana de pago que sirve de referencia para ubicar el comprobante.
     * @param aporte Aportación devuelta por el servicio después de verificar el pago.
     */
    public FrmConfirmacionAporte(
            JFrame origen, Aportacion aporte) {
        // Se valida que el aporte no sea nulo y se haya hecho correctamente (que exista)
        boolean guardado = aporte != null && aporte.getId() != null;
        // Se configura la ventana
        Estilo.ventana(this, "Confirmación de aporte", 560, 440);
        setLocationRelativeTo(origen);
        JPanel contenido = new JPanel(new GridBagLayout());
        contenido.setBackground(Color.WHITE);
        JPanel mensaje = Estilo.vertical(Color.WHITE);
        Estilo.agregar(mensaje, Estilo.titulo(
                guardado
                        ? "¡Aporte Confirmado!"
                        : "No hay un aporte confirmado"));
        Estilo.espacio(mensaje, 18);
        // Si el aporte es valido, se agregan los datos del mismo
        // para mostrarlos en pantalla.
        if (guardado) {
            Estilo.agregar(mensaje, new JLabel(
                    aporte.getProyecto().getTitulo()));
            Estilo.agregar(mensaje, new JLabel(
                    "Aporte: " + moneda(aporte.getMonto())));
            Estilo.agregar(mensaje, new JLabel(
                    "Comisión: "
                    + moneda(aporte.getComisionPlataforma())));
            double total = aporte.getMonto()
                    + aporte.getComisionPlataforma();
            Estilo.agregar(mensaje, new JLabel(
                    "Total: " + moneda(total)));
            Estilo.agregar(mensaje, new JLabel(
                    "Con tu ayuda podemos seguir mejorando nuestro proyecto."));
        }
        Estilo.espacio(mensaje, 22);
        Estilo.agregar(mensaje, new JLabel(
                guardado
                        ? "El pago fue confirmado correctamente mediante Mercado Pago."
                        : "No se ha confirmado ningún pago."));
        Estilo.espacio(mensaje, 38);
        JButton regresar = Estilo.boton(
                "Regresar", Estilo.VERDE, Color.WHITE);
        regresar.addActionListener(e -> dispose());
        regresar.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 36));
        Estilo.agregar(mensaje, regresar);
        contenido.add(mensaje);
        add(contenido);
    }

    /**
     * Da a los importes del comprobante el mismo formato que en la pantalla de pago.
     *
     * @param monto Importe en pesos mexicanos.
     * @return Importe con formato de moneda.
     */
    private static String moneda(double monto) {
        return FrmRealizarAportacion.moneda(monto);
    }
}