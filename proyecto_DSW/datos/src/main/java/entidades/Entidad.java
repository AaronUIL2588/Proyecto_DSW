package entidades;

import java.io.Serializable;

/**
 * Interfaz que sirve como padre de las entidades (representa las diferentes
 * entidades del programa, usando los métodos para definir y obtener el ID que
 * se repite en cada entidad)
 * 
 * @author aron
 */
public interface Entidad extends Serializable {
    Long getId();
    void setId(Long id);
}
