

package servicios;
import entidades.Proyecto;
import enumeradores.EstadoProyecto;
/**
 * Validaciones simples que repiten varios servicios.
 *
 * @author Felix_isq
 */
final class Validaciones {

    private Validaciones() {
    }

    static void exigirNoNulo(Object valor, String nombre) {
        if (valor == null) {
            throw new NegocioException(nombre + " es obligatorio");
        }
    }

    static void exigirTexto(String valor, String nombre) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new NegocioException(nombre + " es obligatorio");
        }
    }
    
    static void exigirProyectoAjeno(Proyecto proyecto, Long idUsuario, String mensaje){
        if (proyecto.getUsuario().getId().equals(idUsuario)) {
            throw new NegocioException(mensaje);
        }
    }
    
    static <T> T exigirExistente(T objeto, String nombre) {
    if (objeto == null) {
        throw new NegocioException(nombre + " no existe");
    }
    return objeto;
    
  }
    static Proyecto exigirProyectoActivo(Proyecto proyecto) {
        exigirExistente(proyecto, "El proyecto");

    if (proyecto.getEstado() != EstadoProyecto.ACTIVO) {
        throw new NegocioException(
            "El proyecto debe estar activo"
        );
    }

    return proyecto;
    }
}

