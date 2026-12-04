package repositorios;

import static repositorios.UnidadDeTrabajo.sesionMongo;

import entidades.Usuario;
import interfaces.IUsuarioRepositorio;
import java.util.List;
import org.bson.Document;
import static com.mongodb.client.model.Filters.eq;

public class UsuarioRepositorio extends RepositorioBase<Usuario> implements IUsuarioRepositorio {
    public UsuarioRepositorio() {
        super(Usuario.class, "usuarios");
    }

    @Override
    public Usuario buscarPorCorreo(String correo) {
        return buscar(eq("correo", correo));
    }

    @Override
    public List<Usuario> listarUsuarios() {
        return listar(new Document());
    }

    @Override
    public void eliminar(Long id) {
        for (String nombre : List.of("proyectos", "postulaciones", "aportaciones")) {
            if (base().getCollection(nombre).find(sesionMongo(), eq("usuarioId", id)).first() != null)
                throw new IllegalStateException("No se puede eliminar un usuario con " + nombre + ".");
        }
        super.eliminar(id);
    }
}
