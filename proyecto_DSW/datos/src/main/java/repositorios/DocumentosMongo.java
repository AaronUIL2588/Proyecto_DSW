package repositorios;

import static repositorios.UnidadDeTrabajo.sesionMongo;

import com.mongodb.client.MongoDatabase;
import entidades.*;
import enumeradores.*;
import java.time.LocalDate;
import java.util.*;
import org.bson.Document;
import org.bson.types.Decimal128;
import static com.mongodb.client.model.Filters.eq;

/**
 * Clase que realiza la conversión explícita de BSON a entidades y viceversa.
 * 
 * @author aron
 */
final class DocumentosMongo {
    private final MongoDatabase base;
    private final Map<Long, Usuario> usuarios = new HashMap<>();
    private final Map<Long, Proyecto> proyectos = new HashMap<>();

    DocumentosMongo(MongoDatabase base) { this.base = base; }

    /**
     * Método para escribir el documento de una entidad.
     * 
     * @param entidad Valor de la entidad específica que se escribirá como documento
     * @return Valor de la clase Document como resultado de la escritura del documento
     */
    Document escribir(Entidad entidad) {
        if (entidad instanceof Usuario u) return escribirUsuario(u);
        if (entidad instanceof Proyecto p) return escribirProyecto(p);
        if (entidad instanceof Hito h) return escribirHito(h);
        if (entidad instanceof Postulacion p) return escribirPostulacion(p);
        if (entidad instanceof Aportacion a) return escribirAportacion(a);
        throw new IllegalArgumentException("Entidad no soportada.");
    }

    /**
     * Método para escribir un documento de la entidad Usuario.
     * 
     * @param u Valor de la entidad Usuario que se escribirá como documento
     * @return Valor de la clase Document como resultado de la escritura del documento
     */
    private Document escribirUsuario(Usuario u) {
        return new Document("nombres", requerido(u.getNombres(), "nombres"))
                .append("apellidoPaterno", requerido(u.getApellidoPaterno(), "apellido paterno"))
                .append("apellidoMaterno", requerido(u.getApellidoMaterno(), "apellido materno"))
                .append("nombreUsuario", requerido(u.getNombreUsuario(), "nombre de usuario"))
                .append("correo", requerido(u.getCorreo(), "correo"))
                .append("contrasenia", requerido(u.getContrasenia(), "contraseña"))
                .append("telefono", requerido(u.getTelefono(), "teléfono"))
                .append("descripcion", u.getDescripcion())
                .append("numeroCedulaProfesional", u.getNumeroCedulaProfesional())
                .append("estadoVerificacion", u.getEstadoVerificacion() == null ? null : u.getEstadoVerificacion().name());
    }

    /**
     * Método para escribir un documento de la entidad Proyecto.
     * 
     * @param u Valor de la entidad Proyecto que se escribirá como documento
     * @return Valor de la clase Document como resultado de la escritura del documento
     */
    private Document escribirProyecto(Proyecto p) {
        return new Document("titulo", requerido(p.getTitulo(), "título"))
                .append("descripcion", requerido(p.getDescripcion(), "descripción"))
                .append("categoria", requerido(p.getCategoria(), "categoría"))
                .append("cantidadFreelancer", p.getCantidadFreelancer())
                .append("montoRequerido", p.getMontoRequerido() == null ? null : new Decimal128(p.getMontoRequerido()))
                .append("estado", requerido(p.getEstado(), "estado").name())
                .append("fechaCreacion", requerido(p.getFechaCreacion(), "fecha").toString())
                .append("contacto", requerido(p.getContacto(), "contacto"))
                .append("usuarioId", referencia(p.getUsuario(), "usuarios"));
    }

    /**
     * Método para escribir un documento de la entidad Hito.
     * 
     * @param u Valor de la entidad Hito que se escribirá como documento
     * @return Valor de la clase Document como resultado de la escritura del documento
     */
    private Document escribirHito(Hito h) {
        return new Document("_id", h.getId())
                .append("nombre", requerido(h.getNombre(), "nombre del hito"))
                .append("descripcion", requerido(h.getDescripcion(), "descripción del hito"))
                .append("estado", requerido(h.getEstado(), "estado del hito").name())
                .append("notas", requerido(h.getNotas(), "notas"));
    }

    /**
     * Método para escribir un documento de la entidad Postulacion.
     * 
     * @param u Valor de la entidad Postulacion que se escribirá como documento
     * @return Valor de la clase Document como resultado de la escritura del documento
     */
    private Document escribirPostulacion(Postulacion p) {
        return new Document("mensaje", requerido(p.getMensaje(), "mensaje"))
                .append("fecha", requerido(p.getFecha(), "fecha").toString())
                .append("estado", requerido(p.getEstadoPostulacion(), "estado").name())
                .append("usuarioId", referencia(p.getUsuario(), "usuarios"))
                .append("proyectoId", referencia(p.getProyecto(), "proyectos"));
    }

    /**
     * Método para escribir un documento de la entidad Aportacion.
     * 
     * @param u Valor de la entidad Aportacion que se escribirá como documento
     * @return Valor de la clase Document como resultado de la escritura del documento
     */
    private Document escribirAportacion(Aportacion a) {
        if (!Double.isFinite(a.getMonto()) || !Double.isFinite(a.getComisionPlataforma()))
            throw new IllegalArgumentException("El monto y la comisión deben ser finitos.");
        return new Document("monto", a.getMonto())
                .append("comisionPlataforma", a.getComisionPlataforma())
                .append("fecha", requerido(a.getFecha(), "fecha").toString())
                .append("usuarioId", referencia(a.getUsuario(), "usuarios"))
                .append("proyectoId", referencia(a.getProyecto(), "proyectos"));
    }

    /**
     * Método que sirve para obtener la referencia de la entidad relacionada con otra.
     * 
     * @param entidad Entidad de la cual se busca su referencia con la entidad principal
     * @param coleccion Colección a la que pertenece esta misma entidad
     * @return Valor númerico que representa el ID de la entidad que se busca como referencia de la entidad principal
     */
    private long referencia(Entidad entidad, String coleccion) {
        if (entidad == null || entidad.getId() == null) {
            throw new IllegalArgumentException("Falta la referencia a " + coleccion + ".");
        }
        // Tocar el padre en la misma transacción coordina el alta con un posible borrado.
        long encontrados = base.getCollection(coleccion).updateOne(sesionMongo(), eq("_id", entidad.getId()),
                new Document("$inc", new Document("control", 1L))).getMatchedCount();
        if (encontrados == 0) throw new IllegalArgumentException("No existe la referencia a " + coleccion + ".");
        return entidad.getId();
    }

    /**
     * Método utilizado para los campos que son requeridos en las entidades.
     * 
     * @param <T> Valor génerico del valor que se requiere en una entidad.
     * @param valor Valor a validar como requerido en la entidad
     * @param campo Campo al cual le pertenece el valor requerido de la entidad
     * @return Valor como resultado, con el cual se asigna al campo obligatorio o requerido.
     */
    private static <T> T requerido(T valor, String campo) {
        if (valor == null) throw new IllegalArgumentException("Falta " + campo + ".");
        return valor;
    }

    static long numero(Document d, String campo) { return ((Number) d.get(campo)).longValue(); }

    /**
     * Método para buscar una entidad en una colección, usando su ID.
     * 
     * @param coleccion Nombre de la colección en la que se busca la entidad
     * @param id Valor númerico que representa el ID de la entidad a buscar
     * @return Objeto de la clase Document que representa el resultado de la busqueda
     */
    private Document buscar(String coleccion, long id) {
        Document d = base.getCollection(coleccion).find(sesionMongo(), eq("_id", id)).first();
        if (d == null) throw new IllegalStateException("Referencia inexistente en " + coleccion + ": " + id);
        return d;
    }

    // Métodos para obtener los valores de las entidades desde la base de datos.
    private Usuario usuario(long id) {
        return usuarios.containsKey(id) ? usuarios.get(id) : usuario(buscar("usuarios", id));
    }

    private Usuario usuario(Document d) {
        long id = numero(d, "_id");
        if (usuarios.containsKey(id)) return usuarios.get(id);
        Usuario u = new Usuario();
        usuarios.put(id, u);
        u.setId(id);
        u.setNombres(d.getString("nombres"));
        u.setApellidoPaterno(d.getString("apellidoPaterno"));
        u.setApellidoMaterno(d.getString("apellidoMaterno"));
        u.setNombreUsuario(d.getString("nombreUsuario"));
        u.setCorreo(d.getString("correo"));
        u.setContrasenia(d.getString("contrasenia"));
        u.setTelefono(d.getString("telefono"));
        u.setDescripcion(d.getString("descripcion"));
        u.setNumeroCedulaProfesional(d.getString("numeroCedulaProfesional"));
        String estado = d.getString("estadoVerificacion");
        u.setEstadoVerificacion(estado == null ? null : EstadoVerificacion.valueOf(estado));
        return u;
    }

    private Proyecto proyecto(long id) {
        return proyectos.containsKey(id) ? proyectos.get(id) : proyecto(buscar("proyectos", id));
    }

    Proyecto proyecto(Document d) {
        long id = numero(d, "_id");
        if (proyectos.containsKey(id)) return proyectos.get(id);
        Proyecto p = new Proyecto();
        proyectos.put(id, p);
        p.setId(id);
        p.setVersion(((Number) d.getOrDefault("version", 0L)).longValue());
        p.setTitulo(d.getString("titulo"));
        p.setDescripcion(d.getString("descripcion"));
        p.setCategoria(d.getString("categoria"));
        p.setCantidadFreelancer(((Number) d.get("cantidadFreelancer")).intValue());
        Decimal128 meta = d.get("montoRequerido", Decimal128.class);
        if (meta != null) p.setMontoRequerido(meta.bigDecimalValue());
        p.setEstado(EstadoProyecto.valueOf(d.getString("estado")));
        p.setFechaCreacion(LocalDate.parse(d.getString("fechaCreacion")));
        p.setContacto(d.getString("contacto"));
        p.setUsuario(usuario(numero(d, "usuarioId")));
        for (Document h : d.getList("hitos", Document.class, List.of())) p.getListaHitos().add(hito(h, p));
        return p;
    }

    private Hito hito(Document d, Proyecto p) {
        Hito h = new Hito();
        h.setId(numero(d, "_id"));
        h.setNombre(d.getString("nombre"));
        h.setDescripcion(d.getString("descripcion"));
        h.setNotas(d.getString("notas"));
        h.setEstado(EstadoHito.valueOf(d.getString("estado")));
        h.setProyecto(p);
        return h;
    }

    private Postulacion postulacion(Document d) {
        Postulacion p = new Postulacion();
        p.setId(numero(d, "_id"));
        p.setMensaje(d.getString("mensaje"));
        p.setFecha(LocalDate.parse(d.getString("fecha")));
        p.setEstadoPostulacion(EstadoPostulacion.valueOf(d.getString("estado")));
        p.setUsuario(usuario(numero(d, "usuarioId")));
        p.setProyecto(proyecto(numero(d, "proyectoId")));
        return p;
    }

    private Aportacion aportacion(Document d) {
        Aportacion a = new Aportacion();
        a.setId(numero(d, "_id"));
        a.setMonto(((Number) d.get("monto")).doubleValue());
        a.setComisionPlataforma(((Number) d.get("comisionPlataforma")).doubleValue());
        a.setFecha(LocalDate.parse(d.getString("fecha")));
        a.setUsuario(usuario(numero(d, "usuarioId")));
        a.setProyecto(proyecto(numero(d, "proyectoId")));
        return a;
    }

    // Solo se completan las listas de la entidad solicitada, para no recorrer las relaciones en círculos.
    <T extends Entidad> T leerCompleto(Class<T> clase, Document datos) {
        if (datos == null) return null;
        if (clase == Usuario.class) return clase.cast(usuarioConRelaciones(datos));
        if (clase == Proyecto.class) return clase.cast(proyectoConRelaciones(datos));
        if (clase == Postulacion.class) return clase.cast(postulacion(datos));
        if (clase == Aportacion.class) return clase.cast(aportacion(datos));
        throw new IllegalArgumentException("Tipo no soportado.");
    }

    /**
     * Método para completar una entidad Usuario con sus relaciones, buscando
     * la misma en la base de datos.
     * 
     * @param datos Datos obtenidos como objeto de la clase Document para formar la entidad Usuario
     * @return Objeto de la clase Usuario, que representa la entidad en el programa
     */
    private Usuario usuarioConRelaciones(Document datos) {
        Usuario usuario = usuario(datos);
        usuario.getProyecto().clear();
        usuario.getPostulacion().clear();
        usuario.getAportacion().clear();
        var filtro = eq("usuarioId", usuario.getId());
        for (Document d : base.getCollection("proyectos").find(sesionMongo(), filtro)) {
            usuario.getProyecto().add(proyecto(d));
        }
        for (Document d : base.getCollection("postulaciones").find(sesionMongo(), filtro)) {
            usuario.getPostulacion().add(postulacion(d));
        }
        for (Document d : base.getCollection("aportaciones").find(sesionMongo(), filtro)) {
            usuario.getAportacion().add(aportacion(d));
        }
        return usuario;
    }

    /**
     * Método para completar una entidad Proyecto con sus relaciones, buscando
     * la misma en la base de datos.
     * 
     * @param datos Datos obtenidos como objeto de la clase Document para formar la entidad Proyecto
     * @return Objeto de la clase Proyecto, que representa la entidad en el programa
     */
    private Proyecto proyectoConRelaciones(Document datos) {
        Proyecto proyecto = proyecto(datos);
        proyecto.getListaPostulaciones().clear();
        proyecto.getListaAportaciones().clear();
        var filtro = eq("proyectoId", proyecto.getId());
        for (Document d : base.getCollection("postulaciones").find(sesionMongo(), filtro)) {
            proyecto.getListaPostulaciones().add(postulacion(d));
        }
        for (Document d : base.getCollection("aportaciones").find(sesionMongo(), filtro)) {
            proyecto.getListaAportaciones().add(aportacion(d));
        }
        return proyecto;
    }
}
