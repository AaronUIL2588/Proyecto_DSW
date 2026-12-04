package interfaces;

import entidades.Proyecto;
import java.util.List;

/**
 * Operaciones de base de datos para la entidad Proyecto. Al guardar un proyecto
 * se guardan también sus hitos.
 *
 * @author Felix_isq
 */
public interface IProyectoRepositorio extends IRepositorioBase<Proyecto> {

    List<Proyecto> listarProyectos();

    List<Proyecto> listarPorUsuario(Long idUsuario);

    List<Proyecto> buscarPorCategoria(String categoria);

    /** Bloquea el proyecto mientras se comprueba o modifica su estado. */
    Proyecto buscarParaActualizar(Long idProyecto);

    /** Bloquea el proyecto antes de leer el cupo y sus postulaciones. */
    Proyecto buscarParaSeleccion(Long idPostulacion);

    /** Coordina la revisión del hito con la finalización del proyecto. */
    Proyecto buscarParaRevision(Long idHito);
}
