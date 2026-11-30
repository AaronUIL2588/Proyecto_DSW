package presentancion;

import entidades.Postulacion;
import entidades.Usuario;
import java.awt.*;
import javax.swing.*;

/**
 * Permite al dueño consultar el perfil de un postulante y el mensaje que envió para el
 * proyecto.
 *
 * @author aaron
 */
public class FrmVerPerfilFreelancer extends JFrame {
    /**
     * Muestra los datos del postulante y conserva el proyecto al que se debe volver.
     *
     * @param usuario Usuario que está revisando la postulación.
     * @param postulacion Postulación de la que se obtienen el freelancer, el mensaje y el proyecto.
     */
    public FrmVerPerfilFreelancer(Usuario usuario, Postulacion postulacion) {
        Usuario postulante = postulacion.getUsuario();
        Estilo.ventana(this, "Perfil del postulante", 980, 740);
        add(Estilo.navegacion(this, usuario, "Mis Proyectos"), BorderLayout.NORTH);
        JPanel exterior = new JPanel(new BorderLayout(0, 26));
        Estilo.margen(exterior, 36);
        JPanel encabezado = new JPanel(new BorderLayout(16, 0));
        JLabel titulo = Estilo.titulo("Perfil del Freelancer");
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        titulo.setOpaque(true);
        titulo.setBackground(Color.WHITE);
        titulo.setBorder(Estilo.BORDE);
        encabezado.add(titulo);
        JButton volver = Estilo.boton("Volver");
        volver.addActionListener(e -> Estilo.abrir(this, new FrmDetalleProyecto(usuario, postulacion.getProyecto().getId())));
        encabezado.add(volver, BorderLayout.EAST);
        exterior.add(encabezado, BorderLayout.NORTH);
        JPanel centro = Estilo.vertical(Estilo.FONDO);
        JPanel perfil = Estilo.redondeado(Color.WHITE);
        perfil.setLayout(new BorderLayout(0, 24));
        Estilo.margen(perfil, 30);
        JPanel identidad = new JPanel(new BorderLayout(20, 0));
        identidad.setOpaque(false);
        JPanel persona = Estilo.vertical(Color.WHITE);
        Estilo.agregar(persona, Estilo.titulo(Estilo.nombre(postulante)));
        Estilo.espacio(persona, 12);
        JLabel habilidades = new JLabel("@" + postulante.getNombreUsuario());
        habilidades.setForeground(Color.GRAY);
        Estilo.agregar(persona, habilidades);
        identidad.add(persona);
        JLabel estado = new JLabel("Estado: " + postulante.getEstadoVerificacion());
        estado.setOpaque(true);
        estado.setBackground(new Color(255, 112, 20));
        estado.setForeground(Color.BLACK);
        Estilo.margen(estado, 12);
        identidad.add(estado, BorderLayout.EAST);
        perfil.add(identidad, BorderLayout.NORTH);
        JPanel cifras = new JPanel(new GridLayout(1, 2, 24, 0));
        cifras.setOpaque(false);
        cifras.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.GRAY));
        cifras.add(new JLabel("Calificación no disponible", SwingConstants.CENTER));
        cifras.add(new JLabel(postulante.getDescripcion(), SwingConstants.CENTER));
        perfil.add(cifras);
        String correo = postulante.getCorreo();
        perfil.add(new JLabel("Correo electrónico: " + correo), BorderLayout.SOUTH);
        perfil.setPreferredSize(new Dimension(800, 290));
        perfil.setMaximumSize(new Dimension(Integer.MAX_VALUE, 290));
        Estilo.agregar(centro, perfil);
        Estilo.espacio(centro, 28);
        JPanel panelMensaje = Estilo.redondeado(Color.WHITE);
        panelMensaje.setLayout(new BorderLayout(0, 12));
        Estilo.margen(panelMensaje, 24);
        panelMensaje.add(new JLabel("Mensaje de Postulación"), BorderLayout.NORTH);
        JTextArea texto = Estilo.texto(postulacion.getMensaje(), Color.WHITE);
        texto.setForeground(Color.GRAY);
        panelMensaje.add(texto);
        panelMensaje.setPreferredSize(new Dimension(800, 130));
        panelMensaje.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        Estilo.agregar(centro, panelMensaje);
        exterior.add(centro);
        add(Estilo.scroll(exterior));
        // El modelo todavía no registra habilidades ni calificaciones.
    }
}
