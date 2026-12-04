package conexion;

import com.mongodb.ConnectionString;
import com.mongodb.client.ClientSession;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import java.util.concurrent.TimeUnit;
import org.bson.Document;

/**
 * Clase que crea la conexión con la base de datos. Realiza configuraciones 
 * usando propiedades Java o variables de entorno.
 * 
 * @author aron
 */
public final class ConexionMongo {
    private static MongoClient cliente;
    private static MongoDatabase base;

    private ConexionMongo() {}

    /**
     * Método para obtener la base de datos como un objeto de MongoDatabase.
     * Realiza las configuraciones y operaciones necesarias para recibir la
     * base de datos correcta.
     * 
     * @return Objeto de la clase MongoDatabase, que representa la base de datos.
     */
    public static synchronized MongoDatabase obtenerBase() {
        if (base == null) {
            String uri = configuracion("mongodb.uri", "MONGODB_URI", "mongodb://localhost:27017");
            String nombre = configuracion("mongodb.database", "MONGODB_DATABASE", "equipo_dsw");
            MongoClient nuevo = MongoClients.create(MongoClientSettings.builder()
                    .applyConnectionString(new ConnectionString(uri))
                    .applyToClusterSettings(b -> b.serverSelectionTimeout(5, TimeUnit.SECONDS))
                    .build());
            try {
                MongoDatabase candidata = nuevo.getDatabase(nombre);
                Document servidor = candidata.runCommand(new Document("hello", 1));
                if (!servidor.containsKey("setName") && !"isdbgrid".equals(servidor.getString("msg"))) {
                    throw new IllegalStateException("La unidad de trabajo requiere un replica set o un clúster MongoDB.");
                }
                prepararIndices(candidata);
                cliente = nuevo;
                base = candidata;
            } catch (RuntimeException e) {
                nuevo.close();
                if (e instanceof IllegalStateException) throw e;
                throw new IllegalStateException("No se pudo preparar MongoDB. Revisa el servidor, "
                        + "MONGODB_URI, MONGODB_DATABASE y los permisos para crear índices.", e);
            }
        }
        return base;
    }

    /**
     * Método para configurar los valores que identifican a la base de datos.
     * Obtiene los valores desde las variables de entorno y las propiedades
     * guardadas en la computadora actual.
     * 
     * @param propiedad Nombre de la propiedad que se obtendra desde el sistema
     * @param variable Nombre de la variable de entorno que obtendra desde el sistema
     * @param defecto Valor por defecto, en caso que no se encuentren los anteriores
     * @return Valor obtenido, después de validar y buscar los valores en el sistema
     */
    private static String configuracion(String propiedad, String variable, String defecto) {
        String valor = System.getProperty(propiedad);
        if (valor == null || valor.isBlank()) valor = System.getenv(variable);
        return valor == null || valor.isBlank() ? defecto : valor;
    }

    /**
     * Método que prepara los indices de cada colección creada
     * 
     * @param db Base de datos (Mongo) obtenida al conectar con la misma
     */
    private static void prepararIndices(MongoDatabase db) {
        db.getCollection("contadores").createIndex(Indexes.ascending("_id"));
        db.getCollection("usuarios").createIndex(Indexes.ascending("correo"), new IndexOptions().unique(true));
        db.getCollection("proyectos").createIndex(Indexes.ascending("usuarioId"));
        db.getCollection("proyectos").createIndex(Indexes.ascending("categoria"));
        db.getCollection("proyectos").createIndex(Indexes.ascending("hitos._id"));
        db.getCollection("postulaciones").createIndex(Indexes.ascending("usuarioId", "proyectoId"),
                new IndexOptions().unique(true));
        db.getCollection("postulaciones").createIndex(Indexes.ascending("proyectoId"));
        db.getCollection("aportaciones").createIndex(Indexes.ascending("usuarioId"));
        db.getCollection("aportaciones").createIndex(Indexes.ascending("proyectoId"));
    }

    /**
     * Método utilizado para abrir la sesión de la base de datos y permitir
     * realizar las operaciones y transacciones que se requieran en la misma.
     * 
     * @return Objeto de la clase ClientSession que permite realizar transacciones en la base de datos
     */
    public static synchronized ClientSession abrirSesion() {
        obtenerBase();
        return cliente.startSession();
    }

    /**
     * Método utilizado para cerrar la sesión y limpiar los valores obtenidos de la base de datos
     */
    public static synchronized void cerrar() {
        if (cliente != null) cliente.close();
        cliente = null;
        base = null;
    }

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(ConexionMongo::cerrar, "cerrar-mongodb"));
    }
}
