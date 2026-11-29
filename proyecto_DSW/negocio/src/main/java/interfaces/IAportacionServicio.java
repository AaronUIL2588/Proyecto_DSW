package interfaces;

import dtos.SolicitudPagoDTO;
import entidades.Aportacion;
import java.util.List;

/**
 * Interfaz utilizada para la clase AportacionServicio
 *
 * @author aron
 */
public interface IAportacionServicio {
    double calcularComision(double monto);
    
    SolicitudPagoDTO iniciarPago(Long idUusario, Long idProyecto, double monto);

    Aportacion confirmarAportacion(Long idUsuario, Long idProyecto, double monto, String referencia);

    List<Aportacion> listarPorProyecto(Long idProyecto);

    List<Aportacion> listarPorUsuario(Long idUsuario);
}
