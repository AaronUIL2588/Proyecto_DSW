/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import repositorios.AportacionRepositorio;
import repositorios.HitoRepositorio;
import repositorios.ProyectoRepositorio;
import repositorios.UnidadDeTrabajo;
import entidades.Hito;
import entidades.Proyecto;
import enumeradores.EstadoHito;
import enumeradores.EstadoProyecto;
import java.time.LocalDate;
import java.util.List;
import interfaces.IAportacionRepositorio;
import interfaces.IHitoRepositorio;
import interfaces.IProyectoRepositorio;
import interfaces.IProyectoServicio;

/**
 * Reglas de negocio de los proyectos: publicar, consultar el catálogo,
 * cancelar, finalizar y reactivar.
 *
 * @author Felix_isq
 */
public class ProyectoServicio implements IProyectoServicio {

    private final IProyectoRepositorio proyectoRepositorio;
    private final IHitoRepositorio hitoRepositorio;
    private final IAportacionRepositorio aportacionRepositorio;

    public ProyectoServicio() {
        this(new ProyectoRepositorio(), new HitoRepositorio(), new AportacionRepositorio());
    }

    public ProyectoServicio(IProyectoRepositorio proyectoRepositorio,
            IHitoRepositorio hitoRepositorio,
            IAportacionRepositorio aportacionRepositorio) {
        this.proyectoRepositorio = proyectoRepositorio;
        this.hitoRepositorio = hitoRepositorio;
        this.aportacionRepositorio = aportacionRepositorio;
    }

    /**
     * Publica un proyecto nuevo (queda ACTIVO) junto con sus hitos (quedan
     * PENDIENTES). Valida los datos obligatorios.
     */
    public Proyecto crearProyecto(Proyecto proyecto) {
        Validaciones.exigirNoNulo(proyecto, "El proyecto");
        Validaciones.exigirTexto(proyecto.getTitulo(), "El título");
        Validaciones.exigirTexto(proyecto.getDescripcion(), "La descripción");
        Validaciones.exigirTexto(proyecto.getCategoria(), "La categoría");
        Validaciones.exigirTexto(proyecto.getContacto(), "El contacto");
        if (proyecto.getCantidadFreelancer() < 1) {
            throw new NegocioException("El proyecto necesita al menos un freelancer");
        }
        if (proyecto.getUsuario() == null || proyecto.getUsuario().getId() == null) {
            throw new NegocioException("El proyecto debe tener un dueño");
        }
        for (Hito hito : proyecto.getListaHitos()) {
            Validaciones.exigirTexto(hito.getNombre(), "El nombre del hito");
            Validaciones.exigirTexto(hito.getDescripcion(), "La descripción del hito");
            hito.setEstado(EstadoHito.PENDIENTE);
            if (hito.getNotas() == null) {
                hito.setNotas("");
            }
        }
        proyecto.setEstado(EstadoProyecto.ACTIVO);
        if (proyecto.getFechaCreacion() == null) {
            proyecto.setFechaCreacion(LocalDate.now());
        }
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            proyectoRepositorio.guardar(proyecto);
            unidad.confirmar();
            return proyecto;
        }
    }

    public Proyecto obtenerProyecto(Long idProyecto) {
        Validaciones.exigirNoNulo(idProyecto, "El id del proyecto");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Proyecto proyecto = Validaciones.exigirExistente(proyectoRepositorio.buscarPorId(idProyecto), "El proyecto");
            unidad.confirmar();
            return proyecto;
        }
    }

    /**
     * Catálogo de Explorar: solo los proyectos activos.
     */
    public List<Proyecto> listarProyectosActivos() {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            List<Proyecto> resultado = proyectoRepositorio.listarProyectos().stream()
                    .filter(p -> p.getEstado() == EstadoProyecto.ACTIVO)
                    .toList();
            unidad.confirmar();
            return resultado;
        }
    }

    /**
     * Catálogo de Explorar filtrado por categoría: solo los proyectos activos.
     */
    public List<Proyecto> listarPorCategoria(String categoria) {
        Validaciones.exigirTexto(categoria, "La categoría");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            List<Proyecto> resultado = proyectoRepositorio.buscarPorCategoria(categoria).stream()
                    .filter(p -> p.getEstado() == EstadoProyecto.ACTIVO)
                    .toList();
            unidad.confirmar();
            return resultado;
        }
    }

    /**
     * Proyectos publicados por un usuario, en cualquier estado ("Mis
     * proyectos").
     */
    public List<Proyecto> listarProyectosDeUsuario(Long idUsuario) {
        Validaciones.exigirNoNulo(idUsuario, "El id del usuario");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            List<Proyecto> resultado = proyectoRepositorio.listarPorUsuario(idUsuario);
            unidad.confirmar();
            return resultado;
        }
    }

    /**
     * Cancela un proyecto activo. Aquí es donde se haría el reembolso, con el
     * sistema bancario, del dinero que no se haya pagado en hitos aprobados.
     */
    public void cancelarProyecto(Long idProyecto) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Proyecto proyecto = buscarParaActualizar(idProyecto);
            Validaciones.exigirProyectoActivo(proyecto);
            proyecto.setEstado(EstadoProyecto.CANCELADO);
            proyectoRepositorio.actualizar(proyecto);
            unidad.confirmar();
        }
    }

    /**
     * Finaliza un proyecto activo. Regresa true si se finalizó, o false si
     * todavía tiene hitos sin aprobar (o no tiene hitos).
     */
    public boolean finalizarProyecto(Long idProyecto) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Proyecto proyecto = buscarParaActualizar(idProyecto);
            Validaciones.exigirProyectoActivo(proyecto);
            List<Hito> hitos = hitoRepositorio.listarPorProyecto(idProyecto);
            boolean completos = !hitos.isEmpty() && hitos.stream().allMatch(h -> h.getEstado() == EstadoHito.APROBADO);
            if (completos) {
                proyecto.setEstado(EstadoProyecto.FINALIZADO);
                proyectoRepositorio.actualizar(proyecto);
            }
            unidad.confirmar();
            return completos;
        }
    }

    /**
     * Vuelve a activar un proyecto que estaba finalizado o cancelado.
     */
    public void reactivarProyecto(Long idProyecto) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Proyecto proyecto = buscarParaActualizar(idProyecto);
            if (proyecto.getEstado() == EstadoProyecto.ACTIVO) {
                throw new NegocioException("El proyecto ya está activo");
            }
            proyecto.setEstado(EstadoProyecto.ACTIVO);
            proyectoRepositorio.actualizar(proyecto);
            unidad.confirmar();
        }
    }

    /**
     * Suma de las aportaciones del proyecto (el total no se guarda, se
     * calcula).
     */
    public double obtenerTotalRecaudado(Long idProyecto) {
        Validaciones.exigirNoNulo(idProyecto, "El id del proyecto");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Validaciones.exigirExistente(proyectoRepositorio.buscarPorId(idProyecto), "El proyecto");
            double total = aportacionRepositorio.obtenerTotalRecaudado(idProyecto);
            unidad.confirmar();
            return total;
        }
    }

    private Proyecto buscarParaActualizar(Long idProyecto) {
        Validaciones.exigirNoNulo(idProyecto, "El id del proyecto");
        return Validaciones.exigirExistente(proyectoRepositorio.buscarParaActualizar(idProyecto), "El proyecto");
    }
}
