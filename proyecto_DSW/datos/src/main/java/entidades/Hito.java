package entidades;

import enumeradores.EstadoHito;

/**
 * Clase de la entidad Hito
 *
 * @author aron
 */
public class Hito implements Entidad {

    private Long id;

    private String nombre;

    private String descripcion;

    private EstadoHito estado;

    private String notas;

    private Proyecto proyecto;

    public Hito() {
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public EstadoHito getEstado() {
        return estado;
    }

    public void setEstado(EstadoHito estado) {
        this.estado = estado;
    }

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }
}
