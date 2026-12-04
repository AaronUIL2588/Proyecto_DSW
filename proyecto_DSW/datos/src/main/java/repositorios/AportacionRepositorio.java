package repositorios;

import static repositorios.UnidadDeTrabajo.sesionMongo;

import entidades.Aportacion;
import interfaces.IAportacionRepositorio;
import java.util.List;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;

public class AportacionRepositorio extends RepositorioBase<Aportacion> implements IAportacionRepositorio {
    public AportacionRepositorio() {
        super(Aportacion.class, "aportaciones");
    }

    @Override
    public List<Aportacion> listarPorProyecto(Long id) {
        return listar(eq("proyectoId", id));
    }

    @Override
    public List<Aportacion> listarPorUsuario(Long id) {
        return listar(eq("usuarioId", id));
    }

    @Override
    public double obtenerTotalRecaudado(Long id) {
        Document resultado = coleccion().aggregate(sesionMongo(), List.of(
                new Document("$match", new Document("proyectoId", id)),
                new Document("$group", new Document("_id", null)
                        .append("total", new Document("$sum", "$monto"))))).first();
        return resultado == null ? 0 : ((Number) resultado.get("total")).doubleValue();
    }
}
