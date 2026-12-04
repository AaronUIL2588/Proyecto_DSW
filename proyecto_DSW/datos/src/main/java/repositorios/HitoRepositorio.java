package repositorios;

import static repositorios.UnidadDeTrabajo.sesionMongo;

import com.mongodb.client.MongoCollection;
import conexion.ConexionMongo;
import entidades.Hito;
import entidades.Proyecto;
import interfaces.IHitoRepositorio;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import static com.mongodb.client.model.Filters.*;
import static com.mongodb.client.model.Updates.*;

/** CRUD de hitos embebidos; no requiere una colección independiente de hitos. */
public class HitoRepositorio implements IHitoRepositorio {
    private MongoCollection<Document> proyectos() {
        return ConexionMongo.obtenerBase().getCollection("proyectos");
    }

    @Override
    public Hito buscarPorId(Long id) {
        Document d = proyectos().find(sesionMongo(), eq("hitos._id", id)).first();
        if (d == null) return null;
        return new DocumentosMongo(ConexionMongo.obtenerBase()).proyecto(d).getListaHitos().stream()
                .filter(h -> h.getId().equals(id)).findFirst().orElse(null);
    }

    @Override
    public List<Hito> listarPorProyecto(Long id) {
        Document d = proyectos().find(sesionMongo(), eq("_id", id)).first();
        return d == null ? new ArrayList<>() : new DocumentosMongo(ConexionMongo.obtenerBase()).proyecto(d).getListaHitos();
    }

    @Override
    public void guardar(Hito hito) {
        if (hito.getId() != null) throw new IllegalArgumentException("El hito nuevo ya tiene id.");
        Proyecto p = exigirProyecto(hito);
        Document d = new DocumentosMongo(ConexionMongo.obtenerBase()).escribir(hito);
        long id = RepositorioBase.siguienteId("hitos");
        d.put("_id", id);
        ProyectoRepositorio.exigirActualizado(proyectos().updateOne(sesionMongo(),
                and(eq("_id", p.getId()), ProyectoRepositorio.versionEsperada(p.getVersion())),
                combine(push("hitos", d), inc("version", 1L))).getMatchedCount());
        hito.setId(id);
        p.setVersion(p.getVersion() + 1);
        if (!p.getListaHitos().contains(hito)) p.getListaHitos().add(hito);
    }

    @Override
    public void actualizar(Hito hito) {
        if (hito.getId() == null) throw new IllegalArgumentException("Falta el id del hito.");
        Proyecto p = exigirProyecto(hito);
        Document d = new DocumentosMongo(ConexionMongo.obtenerBase()).escribir(hito);
        ProyectoRepositorio.exigirActualizado(proyectos().updateOne(sesionMongo(),
                and(eq("_id", p.getId()), ProyectoRepositorio.versionEsperada(p.getVersion()), eq("hitos._id", hito.getId())),
                combine(set("hitos.$", d), inc("version", 1L))).getMatchedCount());
        p.setVersion(p.getVersion() + 1);
        p.getListaHitos().replaceAll(h -> h.getId().equals(hito.getId()) ? hito : h);
    }

    @Override
    public void eliminar(Long id) {
        proyectos().updateOne(sesionMongo(), eq("hitos._id", id),
                combine(pull("hitos", new Document("_id", id)), inc("version", 1L)));
    }

    private Proyecto exigirProyecto(Hito hito) {
        if (hito.getProyecto() == null || hito.getProyecto().getId() == null)
            throw new IllegalArgumentException("Falta el proyecto del hito.");
        return hito.getProyecto();
    }
}
