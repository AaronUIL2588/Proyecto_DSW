package entidades;

import enumeradores.EstadoVerificacion;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase de la entidad Usuario
 *
 * @author aron
 */
public class Usuario implements Entidad {

    private Long id;

    private String nombres;

    private String apellidoPaterno;

    private String apellidoMaterno;

    private String nombreUsuario;

    private String correo;

    private String contrasenia;

    private String telefono;

    private String numeroCedulaProfesional;

    private EstadoVerificacion estadoVerificacion;

    /**
     * Postulaciones que este usuario ha enviado (como freelancer).
     */
    private List<Postulacion> postulacion = new ArrayList<>();

    /**
     * Aportaciones que este usuario ha hecho a proyectos.
     */
    private List<Aportacion> aportacion = new ArrayList<>();

    /**
     * Proyectos que este usuario ha publicado (como cliente / dueño).
     */
    private List<Proyecto> proyecto = new ArrayList<>();

    private String descripcion;

    public Usuario() {
    }

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidoPaterno() {
        return apellidoPaterno;
    }

    public void setApellidoPaterno(String apellidoPaterno) {
        this.apellidoPaterno = apellidoPaterno;
    }

    public String getApellidoMaterno() {
        return apellidoMaterno;
    }

    public void setApellidoMaterno(String apellidoMaterno) {
        this.apellidoMaterno = apellidoMaterno;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasenia() {
        return contrasenia;
    }

    public void setContrasenia(String contrasenia) {
        this.contrasenia = contrasenia;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getNumeroCedulaProfesional() {
        return numeroCedulaProfesional;
    }

    public void setNumeroCedulaProfesional(String numeroCedulaProfesional) {
        this.numeroCedulaProfesional = numeroCedulaProfesional;
    }

    public EstadoVerificacion getEstadoVerificacion() {
        return estadoVerificacion;
    }

    public void setEstadoVerificacion(EstadoVerificacion estadoVerificacion) {
        this.estadoVerificacion = estadoVerificacion;
    }

    public List<Postulacion> getPostulacion() {
        return postulacion;
    }

    public void setPostulacion(List<Postulacion> postulacion) {
        this.postulacion = postulacion;
    }

    public List<Aportacion> getAportacion() {
        return aportacion;
    }

    public void setAportacion(List<Aportacion> aportacion) {
        this.aportacion = aportacion;
    }

    public List<Proyecto> getProyecto() {
        return proyecto;
    }

    public void setProyecto(List<Proyecto> proyecto) {
        this.proyecto = proyecto;
    }
    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
