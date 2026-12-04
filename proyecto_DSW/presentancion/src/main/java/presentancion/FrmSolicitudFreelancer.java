package presentancion;

import interfaces.IUsuarioServicio;
import entidades.Usuario;
import APIs.apimarket.ApiMarketValidadorCedula;
import servicios.UsuarioServicio;

import java.awt.*;
import javax.swing.*;

/**
 * Permite solicitar la verificación de una cédula profesional desde el perfil de una
 * cuenta existente.
 *
 * @author aaron
 */
public class FrmSolicitudFreelancer extends JFrame {
    private final IUsuarioServicio usuarioServicio = UsuarioServicio.conValidador(new ApiMarketValidadorCedula());

    private final Usuario usuario;
    private JTextField txtCedula;

    /**
     * Abre el formulario de verificación para la cuenta autenticada.
     *
     * @param usuario Usuario que solicita la verificación.
     */
    public FrmSolicitudFreelancer(Usuario usuario) {
        this.usuario = usuario;
        Estilo.ventana(this, "Postularse como Freelancer", 540, 410);
        iniciarComponentes();
    }

    /**
     * Configura la captura de la cédula y el envío de la solicitud; al recibir el
     * resultado vuelve al perfil.
     */
    private void iniciarComponentes() {
        JPanel exterior = new JPanel(new GridBagLayout());
        exterior.setBackground(Color.WHITE);
        JPanel formulario = Estilo.vertical(Color.WHITE);
        formulario.setPreferredSize(new Dimension(410, 290));
        Estilo.agregar(formulario, Estilo.titulo("Validación"));
        Estilo.espacio(formulario, 12);
        Estilo.agregar(formulario, new JLabel("¿Tienes cédula?"));
        JRadioButton si = new JRadioButton("Sí", true);
        JRadioButton no = new JRadioButton("No");
        si.setOpaque(false);
        no.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(si);
        grupo.add(no);
        Estilo.agregar(formulario, Estilo.fila(si, no));
        Estilo.espacio(formulario, 14);
        txtCedula = new JTextField();
        txtCedula.setToolTipText("Ingresa tu número de cédula profesional.");
        JPanel cedula = Estilo.campo("Número de cédula profesional", txtCedula);
        cedula.setBackground(Color.WHITE);
        Estilo.agregar(formulario, cedula);
        Estilo.espacio(formulario, 18);
        JButton registrar = Estilo.boton("Registrarse", Estilo.AZUL, Color.WHITE);
        si.addActionListener(e -> {
            txtCedula.setEnabled(true);
            registrar.setEnabled(true);
        });
        no.addActionListener(e -> {
            txtCedula.setEnabled(false);
            registrar.setEnabled(false);
        });
        registrar.addActionListener(e -> {
            String numero = txtCedula.getText().trim();
            Estilo.ejecutar(this, () -> usuarioServicio
                    .solicitarVerificacionFreelancer(usuario.getId(), numero), existe -> {
                JOptionPane.showMessageDialog(this, existe ? "Cédula verificada. Ya puedes postularte a proyectos."
                        : "La cédula no se encontró. Puedes corregir el número y volver a intentarlo.");
                Estilo.abrir(this, new FrmPerfilCliente(usuario));
            });
        });
        JButton cancelar = Estilo.boton("Cancelar", Estilo.GRIS, Color.WHITE);
        cancelar.addActionListener(e -> Estilo.abrir(this, new FrmPerfilCliente(usuario)));
        Estilo.agregar(formulario, Estilo.fila(registrar, cancelar));
        Estilo.espacio(formulario, 10);
        Estilo.agregar(formulario, new JLabel("Puedes solicitar la verificación más tarde desde Mi Perfil."));
        exterior.add(formulario);
        add(exterior);
    }
}
