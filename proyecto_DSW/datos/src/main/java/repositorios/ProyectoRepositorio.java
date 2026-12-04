package repositorios;

import static repositorios.UnidadDeTrabajo.sesionMongo;

import entidades.Hito;
import entidades.Proyecto;
import interfaces.IProyectoRepositorio;
import java.util.*;
import org.bson.Document;
import org.bson.conversions.Bson;
import static com.mongodb.client.model.Filters.*;
import static repositorios.RepositorioBase.siguienteId;
import static repositorios.UnidadDeTrabajo.sesionMongo;

/** El proyecto y todos sus hitos se escriben atómicamente en un documento. */
public class ProyectoRepositorio extends RepositorioBase<Proyecto> implements IProyectoRepositorio {
    public ProyectoRepositorio() {
        super(Proyecto.class, "proyectos");
    }

    @Override
    public List<Proyecto> listarProyectos() {
        return listar(new Document());
    }

    @Override
    public List<Proyecto> listarPorUsuario(Long id) {
        return listar(eq("usuarioId", id));
    }

    @Override
    public List<Proyecto> buscarPorCategoria(String categoria) {
        return listar(eq("categoria", categoria));
    }

    @Override
    public void guardar(Proyecto proyecto) {
        if (proyecto.getId() != null) throw new IllegalArgumentException("El proyecto nuevo ya tiene id.");
        DocumentosMongo mapeador = new DocumentosMongo(base());
        Document d = mapeador.escribir(proyecto);
        List<Document> hitos = prepararHitos(proyecto, Set.of(), mapeador);
        long id = siguienteId("proyectos");
        d.append("_id", id).append("version", 0L).append("hitos", hitos);
        coleccion().insertOne(sesionMongo(), d);
        proyecto.setId(id);
        proyecto.setVersion(0);
        asignarHitos(proyecto, hitos);
    }

    @Override
    public void actualizar(Proyecto proyecto) {
        if (proyecto.getId() == null) throw new IllegalArgumentException("Falta el id del proyecto.");
        Document actual = coleccion().find(sesionMongo(), eq("_id", proyecto.getId())).first();
        if (actual == null) throw new IllegalArgumentException("El proyecto ya no existe.");
        Set<Long> existentes = new HashSet<>();
        for (Document h : actual.getList("hitos", Document.class, List.of())) existentes.add(DocumentosMongo.numero(h, "_id"));
        DocumentosMongo mapeador = new DocumentosMongo(base());
        Document campos = mapeador.escribir(proyecto);
        List<Document> hitos = prepararHitos(proyecto, existentes, mapeador);
        campos.append("hitos", hitos).append("version", proyecto.getVersion() + 1);
        long coincidencias = coleccion().updateOne(sesionMongo(),
                and(eq("_id", proyecto.getId()), versionEsperada(proyecto.getVersion())),
                new Document("$set", campos)).getMatchedCount();
        exigirActualizado(coincidencias);
        proyecto.setVersion(proyecto.getVersion() + 1);
        asignarHitos(proyecto, hitos);
    }

    private List<Document> prepararHitos(Proyecto p, Set<Long> existentes, DocumentosMongo mapeador) {
        if (p.getListaHitos() == null) throw new IllegalArgumentException("Falta la lista de hitos.");
        List<Document> documentos = new ArrayList<>();
        Set<Long> usados = new HashSet<>();
        Set<Hito> objetos = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Hito h : p.getListaHitos()) {
            if (!objetos.add(h)) throw new IllegalArgumentException("El mismo hito aparece dos veces.");
            if (h.getProyecto() != null && h.getProyecto() != p
                    && !Objects.equals(h.getProyecto().getId(), p.getId()))
                throw new IllegalArgumentException("El hito pertenece a otro proyecto.");
            Long id = h.getId();
            if (id != null && (!existentes.contains(id) || !usados.add(id)))
                throw new IllegalArgumentException("El hito es ajeno al proyecto o está repetido.");
            Document d = mapeador.escribir(h);
            d.put("_id", id == null ? siguienteId("hitos") : id);
            documentos.add(d);
        }
        return documentos;
    }

    private void asignarHitos(Proyecto proyecto, List<Document> documentos) {
        for (int i = 0; i < documentos.size(); i++) {
            Hito h = proyecto.getListaHitos().get(i);
            h.setId(DocumentosMongo.numero(documentos.get(i), "_id"));
            h.setProyecto(proyecto);
        }
    }

    static Bson versionEsperada(long version) {
        // Los proyectos anteriores al control de versiones comienzan en cero.
        return version == 0 ? or(eq("version", 0L), exists("version", false)) : eq("version", version);
    }

    static void exigirActualizado(long coincidencias) {
        if (coincidencias == 0) throw new IllegalStateException(
                "El proyecto cambió o ya no existe. Vuelve a abrirlo antes de guardar.");
    }

    @Override
    public void eliminar(Long id) {
        for (String nombre : List.of("postulaciones", "aportaciones")) {
            if (base().getCollection(nombre).find(sesionMongo(), eq("proyectoId", id)).first() != null)
                throw new IllegalStateException("No se puede eliminar un proyecto con " + nombre + ".");
        }
        super.eliminar(id); // Los hitos desaparecen con el documento.
    }

    @Override
    public Proyecto buscarParaActualizar(Long idProyecto) {
        // Escribir en este proyecto impide que dos selecciones confirmen el mismo cupo.
        Document proyecto = coleccion().findOneAndUpdate(sesionMongo(), eq("_id", idProyecto),
                new Document("$inc", new Document("control", 1L)));
        return new DocumentosMongo(base()).leerCompleto(Proyecto.class, proyecto);
    }

    @Override
    public Proyecto buscarParaSeleccion(Long idPostulacion) {
        Document post = base().getCollection("postulaciones").find(sesionMongo(), eq("_id", idPostulacion))
                .projection(new Document("proyectoId", 1)).first();
        return post == null ? null : buscarParaActualizar(DocumentosMongo.numero(post, "proyectoId"));
    }

    @Override
    public Proyecto buscarParaRevision(Long idHito) {
        Document proyecto = coleccion().findOneAndUpdate(sesionMongo(), eq("hitos._id", idHito),
                new Document("$inc", new Document("control", 1L)));
        return new DocumentosMongo(base()).leerCompleto(Proyecto.class, proyecto);
    }
}
