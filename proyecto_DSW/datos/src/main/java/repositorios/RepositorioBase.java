package repositorios;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import conexion.ConexionMongo;
import entidades.Entidad;
import interfaces.IRepositorioBase;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.bson.conversions.Bson;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Sorts.ascending;
import static com.mongodb.client.model.Updates.inc;
import static repositorios.UnidadDeTrabajo.sesionMongo;

/**
 * Clase que realiza peraciones comunes sobre las entidades. Es utilizada para 
 * mantener limpias las clases de repositorios de cada entidad y no duplicar
 * el mismo código, enfocado a cada entidad.
 * 
 * @author aron
 * @param <T> Valor definido como génerico, que representa a cualquier entidad
 */
public abstract class RepositorioBase<T extends Entidad> implements IRepositorioBase<T> {
    private final Class<T> tipo;
    private final String nombre;

    protected RepositorioBase(Class<T> tipo, String nombre) {
        this.tipo = tipo;
        this.nombre = nombre;
    }

    /**
     * Método para cerrar la conexión con la base de datos.
     */
    public static void cerrar() {
        ConexionMongo.cerrar();
    }

    /**
     * Método para devolver la base de datos como valor.
     * 
     * @return Objeto de la clase MongoDatabase que devuelve la base de datos como valor
     */
    protected MongoDatabase base() {
        return ConexionMongo.obtenerBase();
    }

    /**
     * Método para obtener la colección a consultar. Utiliza el nombre definido
     * de la clase por medio del constructor.
     * 
     * @return Objeto de la clase MongoCollection que representa la colección consultada
     */
    protected MongoCollection<Document> coleccion() {
        return base().getCollection(nombre);
    }

    /**
     * Método para guardar los objetos de las entidades en la base de datos.
     * 
     * @param entidad Parametro de la entidad a guardar en la base de datos.
     */
    @Override
    public void guardar(T entidad) {
        if (entidad.getId() != null) throw new IllegalArgumentException("La entidad nueva ya tiene id.");
        Document datos = new DocumentosMongo(base()).escribir(entidad);
        long id = siguienteId(nombre);
        datos.put("_id", id);
        coleccion().insertOne(sesionMongo(), datos);
        entidad.setId(id);
    }

    /**
     * Método para buscar una entidad por medio de su ID.
     * 
     * @param id Valor númerico que representa el ID de la entidad a buscar.
     * @return Valor de la entidad (génerico, de la clase padre Entidad) obtenido de la busqueda.
     */
    @Override
    public T buscarPorId(Long id) {
        return buscar(eq("_id", id));
    }

    /**
     * Método que busca la entidad con los valores definidos como filtro.
     * 
     * @param filtro Filtro definido para la búsqueda.
     * @return Valor de resultado obtenido en base a la búsqueda.
     */
    protected T buscar(Bson filtro) {
        Document datos = coleccion().find(sesionMongo(), filtro).first();
        return new DocumentosMongo(base()).leerCompleto(tipo, datos);
    }

    /**
     * Método que busca varias entidades con los valores definidos como filtro.
     * 
     * @param filtro Filtro definido para la búsqueda.
     * @return Lista de valores de resultado obtenidos en base a la búsqueda.
     */
    protected List<T> listar(Bson filtro) {
        List<T> resultado = new ArrayList<>();
        DocumentosMongo lector = new DocumentosMongo(base());
        for (Document datos : coleccion().find(sesionMongo(), filtro).sort(ascending("_id"))) {
            resultado.add(lector.leerCompleto(tipo, datos));
        }
        return resultado;
    }

    /**
     * Método que actualiza los valores de una entidad en la base de datos.
     * 
     * @param entidad Valor como parámetro con el ID de la entidad a actualizar
     */
    @Override
    public void actualizar(T entidad) {
        Document campos = new DocumentosMongo(base()).escribir(entidad);
        long encontrados = coleccion().updateOne(sesionMongo(), eq("_id", entidad.getId()),
                new Document("$set", campos)).getMatchedCount();
        if (encontrados == 0) throw new IllegalArgumentException("El registro ya no existe.");
    }

    /**
     * Método para eliminar una entidad de la base de datos.
     * 
     * @param id Valor númerico que representa el ID de la entidad a eliminar.
     */
    @Override
    public void eliminar(Long id) {
        coleccion().deleteOne(sesionMongo(), eq("_id", id));
    }

    /**
     * Método que sirve para realizar un autoincremento para cada entidad de 
     * cada colección diferente.
     * 
     * @param nombre Nombre de la colección
     * @return Valor númerico que representa el ID de la siguiente entidad.
     */
    static long siguienteId(String nombre) {
        // Se reserva un número aunque después se cancele la operación, igual que un autoincremento.
        Document contador = ConexionMongo.obtenerBase().getCollection("contadores").findOneAndUpdate(
                eq("_id", nombre), inc("valor", 1L),
                new FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER));
        return contador.get("valor", Number.class).longValue();
    }
}
