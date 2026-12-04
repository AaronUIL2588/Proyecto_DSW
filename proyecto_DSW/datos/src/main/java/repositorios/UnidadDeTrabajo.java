package repositorios;

import com.mongodb.client.ClientSession;
import conexion.ConexionMongo;

/**
 * Clase que ayuda a mantener una sola sesión para todas las operaciones de las
 * diferentes entidades. Los repositorios que intervienen comparten una sesión
 * única de MongoDB. Las unidades de trabajo son únicas, y se abre una cada que
 * sea necesario. Si existe una abierta, no se vuelve a abrir otra.
 * 
 * @author aaron
 */
public final class UnidadDeTrabajo implements AutoCloseable {
    private static final ThreadLocal<UnidadDeTrabajo> ACTUAL = new ThreadLocal<>();
    private ClientSession sesion;

    private UnidadDeTrabajo() {}

    /**
     * Método para abrir una unidad de trabajo para las operacioes.
     * 
     * @return Objeto de la clase UnidadDeTrabajo que sirve para realizar operaciones en cada repositorio
     */
    public static UnidadDeTrabajo abrir() {
        if (ACTUAL.get() != null) {
            throw new IllegalStateException("Ya hay una unidad de trabajo abierta en este hilo.");
        }
        UnidadDeTrabajo unidad = new UnidadDeTrabajo();
        ACTUAL.set(unidad);
        return unidad;
    }

    /**
     * Método para utilizar la sesión de MongoDB abierta en la clase ConexionMongo.
     * 
     * @return Objeto de la clase ClientSession que sirve para utilizar la sesión de la base de datos al realizar operaciones
     */
    static ClientSession sesionMongo() {
        UnidadDeTrabajo unidad = ACTUAL.get();
        if (unidad == null) throw new IllegalStateException("Abre una unidad de trabajo antes de usar el repositorio.");
        if (unidad.sesion == null) {
            unidad.sesion = ConexionMongo.abrirSesion();
            unidad.sesion.startTransaction();
        }
        return unidad.sesion;
    }

    /**
     * Método para confirmar el resultado y la realización de una operación (commit).
     */
    public void confirmar() {
        if (sesion != null) sesion.commitTransaction();
    }

    /**
     * Método para cerrar la unidad de trabajo y la sesión de la base de datos abierta actualmente.
     */
    @Override
    public void close() {
        ACTUAL.remove();
        if (sesion != null) sesion.close();
    }
}
