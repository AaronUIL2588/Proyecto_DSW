package repositorios;

import static repositorios.UnidadDeTrabajo.sesionMongo;

import entidades.Postulacion;
import interfaces.IPostulacionRepositorio;
import java.util.List;
import static com.mongodb.client.model.Filters.*;

public class PostulacionRepositorio extends RepositorioBase<Postulacion> implements IPostulacionRepositorio {
    public PostulacionRepositorio() {
        super(Postulacion.class, "postulaciones");
    }

    @Override
    public List<Postulacion> listarPorProyecto(Long id) {
        return listar(eq("proyectoId", id));
    }

    @Override
    public List<Postulacion> listarPorUsuario(Long id) {
        return listar(eq("usuarioId", id));
    }

    @Override
    public boolean existePostulacion(Long usuario, Long proyecto) {
        return coleccion().find(sesionMongo(), and(eq("usuarioId", usuario), eq("proyectoId", proyecto))).first() != null;
    }
}
