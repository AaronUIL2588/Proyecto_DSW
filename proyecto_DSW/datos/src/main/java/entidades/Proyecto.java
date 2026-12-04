package entidades;

import enumeradores.EstadoProyecto;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de la entidad Proyecto
 *
 * @author aron
 */
public class Proyecto implements Entidad {

    private Long id;

    // Versión del documento para detectar una edición desactualizada en MongoDB.
    private long version;

    private String titulo;

    private String descripcion;

    private String categoria;

    private int cantidadFreelancer;

    private EstadoProyecto estado;

    private LocalDate fechaCreacion;

    private String contacto;

    /**
     * Dueño (cliente) que publicó el proyecto.
     */
    private Usuario usuario;

    private List<Postulacion> listaPostulaciones = new ArrayList<>();

    /**
     * Los hitos solo existen dentro de un proyecto: se guardan y borran con él.
     */
    private List<Hito> listaHitos = new ArrayList<>();

    private List<Aportacion> listaAportaciones = new ArrayList<>();

    private BigDecimal montoRequerido;

    public Proyecto() {
    }

    public long getVersion() {
        return version;
    }

    public void setVersion(long version) {
        this.version = version;
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getCantidadFreelancer() {
        return cantidadFreelancer;
    }

    public void setCantidadFreelancer(int cantidadFreelancer) {
        this.cantidadFreelancer = cantidadFreelancer;
    }

    public EstadoProyecto getEstado() {
        return estado;
    }

    public void setEstado(EstadoProyecto estado) {
        this.estado = estado;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public List<Postulacion> getListaPostulaciones() {
        return listaPostulaciones;
    }

    public void setListaPostulaciones(List<Postulacion> listaPostulaciones) {
        this.listaPostulaciones = listaPostulaciones;
    }

    public List<Hito> getListaHitos() {
        return listaHitos;
    }

    public void setListaHitos(List<Hito> listaHitos) {
        this.listaHitos = listaHitos;
    }

    public List<Aportacion> getListaAportaciones() {
        return listaAportaciones;
    }

    public void setListaAportaciones(List<Aportacion> listaAportaciones) {
        this.listaAportaciones = listaAportaciones;
    }
    public BigDecimal getMontoRequerido() {
        return montoRequerido;
    }

    public void setMontoRequerido(BigDecimal montoRequerido) {
        this.montoRequerido = montoRequerido;
    }
}
