package presentancion;

import entidades.Aportacion;
import java.awt.*;
import javax.swing.*;

public class FrmConfirmacionAporte extends JFrame {

    public FrmConfirmacionAporte(
            JFrame origen, Aportacion aporte) {

        boolean guardado =
                aporte != null && aporte.getId() != null;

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

    private static String moneda(double monto) {
        return FrmRealizarAportacion.moneda(monto);
    }
}