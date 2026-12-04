/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import repositorios.PostulacionRepositorio;
import repositorios.ProyectoRepositorio;
import repositorios.UsuarioRepositorio;
import enumeradores.EstadoProyecto;
import java.util.Set;
import java.util.stream.Collectors;
import repositorios.UnidadDeTrabajo;
import entidades.Postulacion;
import entidades.Proyecto;
import entidades.Usuario;
import enumeradores.EstadoPostulacion;
import enumeradores.EstadoVerificacion;
import java.time.LocalDate;
import java.util.List;
import interfaces.IPostulacionRepositorio;
import interfaces.IProyectoRepositorio;
import interfaces.IUsuarioRepositorio;
import interfaces.IPostulacionServicio;

/**
 * Reglas de negocio de las postulaciones de freelancers a los proyectos.
 *
 * @author Felix_isq
 */
public class PostulacionServicio implements IPostulacionServicio {

    private final IPostulacionRepositorio postulacionRepositorio;
    private final IProyectoRepositorio proyectoRepositorio;
    private final IUsuarioRepositorio usuarioRepositorio;

    public PostulacionServicio() {
        this(new PostulacionRepositorio(), new ProyectoRepositorio(), new UsuarioRepositorio());
    }

    public PostulacionServicio(IPostulacionRepositorio postulacionRepositorio,
            IProyectoRepositorio proyectoRepositorio,
            IUsuarioRepositorio usuarioRepositorio) {
        this.postulacionRepositorio = postulacionRepositorio;
        this.proyectoRepositorio = proyectoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    /**
     * Envía una postulación. Solo pueden postularse los freelancers
     * verificados, a proyectos activos de otra persona y una sola vez por
     * proyecto. La postulación queda PENDIENTE con la fecha de hoy.
     */
    public Postulacion enviarPostulacion(Postulacion postulacion) {
        validarDatos(postulacion);
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Proyecto proyecto = Validaciones.exigirExistente(
                    proyectoRepositorio.buscarParaActualizar(postulacion.getProyecto().getId()), "El proyecto");
            Usuario usuario = Validaciones.exigirExistente(
                    usuarioRepositorio.buscarPorId(postulacion.getUsuario().getId()), "El usuario");
            validarCandidatura(usuario, proyecto);
            postulacion.setUsuario(usuario);
            postulacion.setProyecto(proyecto);
            postulacion.setEstadoPostulacion(EstadoPostulacion.PENDIENTE);
            postulacion.setFecha(LocalDate.now());
            postulacionRepositorio.guardar(postulacion);
            unidad.confirmar();
            return postulacion;
        }
    }

    public List<Postulacion> listarPorProyecto(Long idProyecto) {
        Validaciones.exigirNoNulo(idProyecto, "El id del proyecto");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            List<Postulacion> resultado = postulacionRepositorio.listarPorProyecto(idProyecto);
            unidad.confirmar();
            return resultado;
        }
    }

    public List<Postulacion> listarPorUsuario(Long idUsuario) {
        Validaciones.exigirNoNulo(idUsuario, "El id del usuario");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            List<Postulacion> resultado = postulacionRepositorio.listarPorUsuario(idUsuario);
            unidad.confirmar();
            return resultado;
        }
    }

    /**
     * El dueño elige a un freelancer. Si con esa elección ya se completa la
     * cantidad de freelancers que pidió el proyecto, las demás postulaciones
     * pendientes pasan a RECHAZADA (dejan de verse).
     */
    public void seleccionarFreelancer(Long idPostulacion) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Postulacion postulacion = obtenerPostulacion(idPostulacion);
            if (postulacion.getEstadoPostulacion() != EstadoPostulacion.PENDIENTE) {
                throw new NegocioException("Solo se puede seleccionar una postulación pendiente");
            }
            Proyecto proyecto = postulacion.getProyecto();
            Validaciones.exigirProyectoActivo(proyecto);
            List<Postulacion> todas = postulacionRepositorio.listarPorProyecto(proyecto.getId());
            long aceptadas = todas.stream()
                    .filter(p -> p.getEstadoPostulacion() == EstadoPostulacion.ACEPTADA).count();
            if (aceptadas >= proyecto.getCantidadFreelancer()) {
                throw new NegocioException("El proyecto ya tiene todos los freelancers que necesita");
            }
            // Cada consulta reconstruye sus objetos. Excluimos al elegido por su id.
            List<Postulacion> restantes = todas.stream()
                    .filter(p -> !p.getId().equals(idPostulacion)).toList();
            cambiarEstado(postulacion, EstadoPostulacion.ACEPTADA);
            if (aceptadas + 1 == proyecto.getCantidadFreelancer()) {
                cambiarEstados(restantes, EstadoPostulacion.PENDIENTE, EstadoPostulacion.RECHAZADA);
            }
            unidad.confirmar();
        }
    }

    /**
     * El dueño deshace la elección de un freelancer. La postulación vuelve a
     * PENDIENTE y, como se libera un lugar, las que se habían rechazado también
     * vuelven a PENDIENTE.
     */
    public void cancelarSeleccion(Long idPostulacion) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Postulacion postulacion = obtenerPostulacion(idPostulacion);
            if (postulacion.getEstadoPostulacion() != EstadoPostulacion.ACEPTADA) {
                throw new NegocioException("Solo se puede cancelar la selección de una postulación aceptada");
            }
            cambiarEstado(postulacion, EstadoPostulacion.PENDIENTE);
            List<Postulacion> todas = postulacionRepositorio.listarPorProyecto(postulacion.getProyecto().getId());
            cambiarEstados(todas, EstadoPostulacion.RECHAZADA, EstadoPostulacion.PENDIENTE);
            unidad.confirmar();
        }
    }

    private Postulacion obtenerPostulacion(Long idPostulacion) {
        Validaciones.exigirNoNulo(idPostulacion, "El id de la postulación");
        proyectoRepositorio.buscarParaSeleccion(idPostulacion);
        return Validaciones.exigirExistente(postulacionRepositorio.buscarPorId(idPostulacion), "La postulación");
    }

    private void validarDatos(Postulacion postulacion) {
        Validaciones.exigirNoNulo(postulacion, "La postulación");
        Validaciones.exigirTexto(postulacion.getMensaje(), "El mensaje");
        if (postulacion.getUsuario() == null || postulacion.getUsuario().getId() == null) {
            throw new NegocioException("La postulación debe tener un usuario");
        }
        if (postulacion.getProyecto() == null || postulacion.getProyecto().getId() == null) {
            throw new NegocioException("La postulación debe tener un proyecto");
        }
    }

    private void validarCandidatura(Usuario usuario, Proyecto proyecto) {
        exigirVerificado(usuario);
        Validaciones.exigirProyectoActivo(proyecto);
        Validaciones.exigirProyectoAjeno(proyecto, usuario.getId(), "No puedes postularte a tu propio proyecto");
        if (postulacionRepositorio.existePostulacion(usuario.getId(), proyecto.getId())) {
            throw new NegocioException("Ya te postulaste a este proyecto");
        }
        if (!tieneCupo(proyecto)) {
            throw new NegocioException("Este proyecto ya tiene todos sus freelancers.");
        }
    }

    private void cambiarEstado(Postulacion postulacion, EstadoPostulacion estado) {
        postulacion.setEstadoPostulacion(estado);
        postulacionRepositorio.actualizar(postulacion);
    }

    private void cambiarEstados(List<Postulacion> postulaciones, EstadoPostulacion anterior, EstadoPostulacion nuevo) {
        for (Postulacion postulacion : postulaciones) {
            if (postulacion.getEstadoPostulacion() == anterior) {
                cambiarEstado(postulacion, nuevo);
            }
        }
    }

    @Override
    public List<Proyecto> listarDisponibles(Long idUsuario) {
        Validaciones.exigirNoNulo(idUsuario, "El id del usuario");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Usuario usuario = Validaciones.exigirExistente(usuarioRepositorio.buscarPorId(idUsuario), "El usuario");
            exigirVerificado(usuario);
            Set<Long> postulados = postulacionRepositorio.listarPorUsuario(idUsuario).stream()
                    .map(p -> p.getProyecto().getId()).collect(Collectors.toSet());
            List<Proyecto> proyectos = proyectoRepositorio.listarProyectos().stream()
                    .filter(p -> p.getEstado() == EstadoProyecto.ACTIVO && !p.getUsuario().getId().equals(idUsuario))
                    .filter(p -> !postulados.contains(p.getId()) && tieneCupo(p)).toList();
            unidad.confirmar();
            return proyectos;
        }
    }

    @Override
    public boolean tieneCupo(Long idProyecto) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Proyecto proyecto = Validaciones.exigirExistente(proyectoRepositorio.buscarPorId(idProyecto), "El proyecto");
            boolean disponible = tieneCupo(proyecto);
            unidad.confirmar();
            return disponible;
        }
    }

    private boolean tieneCupo(Proyecto proyecto) {
        long asignados = postulacionRepositorio.listarPorProyecto(proyecto.getId()).stream()
                .filter(p -> p.getEstadoPostulacion() == EstadoPostulacion.ACEPTADA).count();
        return asignados < proyecto.getCantidadFreelancer();
    }

    private void exigirVerificado(Usuario usuario) {
        if (usuario.getEstadoVerificacion() != EstadoVerificacion.VERIFICADO) {
            throw new NegocioException("Solo los freelancers verificados pueden postularse");
        }
    }
}
