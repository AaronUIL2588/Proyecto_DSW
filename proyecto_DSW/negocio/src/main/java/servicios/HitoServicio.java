/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import repositorios.HitoRepositorio;
import repositorios.PostulacionRepositorio;
import repositorios.ProyectoRepositorio;
import interfaces.IPostulacionRepositorio;
import enumeradores.EstadoPostulacion;
import enumeradores.EstadoVerificacion;
import repositorios.UnidadDeTrabajo;
import entidades.Hito;
import entidades.Proyecto;
import enumeradores.EstadoHito;
import java.util.List;
import interfaces.IHitoRepositorio;
import interfaces.IProyectoRepositorio;
import interfaces.IHitoServicio;

/**
 * Reglas de negocio de los hitos. Un hito pasa por PENDIENTE (por hacer),
 * COMPLETADO (el freelancer lo marcó como terminado) y APROBADO (el dueño lo
 * aceptó). Si el dueño lo rechaza, vuelve a PENDIENTE.
 *
 * @author Felix_isq
 */
public class HitoServicio implements IHitoServicio {

    private final IHitoRepositorio hitoRepositorio;
    private final IProyectoRepositorio proyectoRepositorio;

    private final IPostulacionRepositorio postulacionRepositorio;

    public HitoServicio() {
        this(new HitoRepositorio(), new ProyectoRepositorio());
    }

    public HitoServicio(IHitoRepositorio hitoRepositorio, IProyectoRepositorio proyectoRepositorio) {
        this(hitoRepositorio, proyectoRepositorio, new PostulacionRepositorio());
    }

    public HitoServicio(IHitoRepositorio hitoRepositorio, IProyectoRepositorio proyectoRepositorio,
            IPostulacionRepositorio postulacionRepositorio) {
        this.postulacionRepositorio = postulacionRepositorio;
        this.hitoRepositorio = hitoRepositorio;
        this.proyectoRepositorio = proyectoRepositorio;
    }

    /**
     * Agrega un hito (queda PENDIENTE) a un proyecto activo que ya existe.
     */
    public Hito crearHito(Hito hito) {
        Validaciones.exigirNoNulo(hito, "El hito");
        Validaciones.exigirTexto(hito.getNombre(), "El nombre del hito");
        Validaciones.exigirTexto(hito.getDescripcion(), "La descripción del hito");
        if (hito.getProyecto() == null || hito.getProyecto().getId() == null) {
            throw new NegocioException("El hito debe pertenecer a un proyecto");
        }
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Proyecto proyecto = Validaciones.exigirExistente(
                    proyectoRepositorio.buscarParaActualizar(hito.getProyecto().getId()), "El proyecto");
            Validaciones.exigirProyectoActivo(proyecto);
            hito.setProyecto(proyecto);
            hito.setEstado(EstadoHito.PENDIENTE);
            if (hito.getNotas() == null) {
                hito.setNotas("");
            }
            hitoRepositorio.guardar(hito);
            unidad.confirmar();
            return hito;
        }
    }

    public List<Hito> listarPorProyecto(Long idProyecto) {
        Validaciones.exigirNoNulo(idProyecto, "El id del proyecto");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            List<Hito> resultado = hitoRepositorio.listarPorProyecto(idProyecto);
            unidad.confirmar();
            return resultado;
        }
    }

    /**
     * El freelancer marca un hito pendiente como terminado, para que el dueño
     * lo apruebe.
     */
    public void marcarParaAprobacion(Long idHito) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Hito hito = obtenerHitoDeProyectoActivo(idHito);
            if (hito.getEstado() != EstadoHito.PENDIENTE) {
                throw new NegocioException("Solo un hito pendiente puede marcarse como terminado");
            }
            hito.setEstado(EstadoHito.COMPLETADO);
            hitoRepositorio.actualizar(hito);
            unidad.confirmar();
        }
    }

    /**
     * El dueño aprueba un hito que el freelancer marcó como terminado.
     */
    public void aprobarHito(Long idHito) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Hito hito = obtenerHitoDeProyectoActivo(idHito);
            if (hito.getEstado() != EstadoHito.COMPLETADO) {
                throw new NegocioException("Solo se puede aprobar un hito marcado como terminado");
            }
            hito.setEstado(EstadoHito.APROBADO);
            hitoRepositorio.actualizar(hito);
            unidad.confirmar();
        }
    }

    /**
     * El dueño rechaza un hito marcado como terminado: vuelve a PENDIENTE.
     */
    public void rechazarHito(Long idHito) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Hito hito = obtenerHitoDeProyectoActivo(idHito);
            if (hito.getEstado() != EstadoHito.COMPLETADO) {
                throw new NegocioException("Solo se puede rechazar un hito marcado como terminado");
            }
            hito.setEstado(EstadoHito.PENDIENTE);
            hitoRepositorio.actualizar(hito);
            unidad.confirmar();
        }
    }

    private Hito obtenerHitoDeProyectoActivo(Long idHito) {
        Validaciones.exigirNoNulo(idHito, "El id del hito");
        proyectoRepositorio.buscarParaRevision(idHito);
        Hito hito = Validaciones.exigirExistente(hitoRepositorio.buscarPorId(idHito), "El hito");
        Validaciones.exigirProyectoActivo(hito.getProyecto());
        return hito;
    }

    @Override
    public List<Hito> listarDeTrabajo(Long idUsuario, Long idProyecto) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            exigirAsignacion(idUsuario, idProyecto);
            List<Hito> hitos = hitoRepositorio.listarPorProyecto(idProyecto);
            unidad.confirmar();
            return hitos;
        }
    }

    @Override
    public void guardarAvance(Long idUsuario, Long idProyecto, Long idHito, String notasOriginales,
            String notas, boolean enviarARevision) {
        String texto = notas == null ? "" : notas.trim();
        if (texto.length() > 255) throw new NegocioException("Las notas admiten hasta 255 caracteres.");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Hito hito = obtenerHitoDeProyectoActivo(idHito);
            if (!hito.getProyecto().getId().equals(idProyecto)) {
                throw new NegocioException("El hito no pertenece al trabajo seleccionado.");
            }
            exigirAsignacion(idUsuario, idProyecto);
            if (hito.getEstado() != EstadoHito.PENDIENTE) throw new NegocioException("Solo puedes editar hitos pendientes.");
            String anteriores = hito.getNotas() == null ? "" : hito.getNotas();
            if (!anteriores.equals(notasOriginales)) throw new NegocioException("Las notas cambiaron. Actualiza el trabajo.");
            hito.setNotas(texto);
            if (enviarARevision) hito.setEstado(EstadoHito.COMPLETADO);
            hitoRepositorio.actualizar(hito);
            unidad.confirmar();
        }
    }

    private void exigirAsignacion(Long idUsuario, Long idProyecto) {
        Validaciones.exigirNoNulo(idUsuario, "El id del usuario");
        Validaciones.exigirNoNulo(idProyecto, "El id del proyecto");
        boolean asignado = postulacionRepositorio.listarPorProyecto(idProyecto).stream()
                .anyMatch(p -> p.getEstadoPostulacion() == EstadoPostulacion.ACEPTADA
                        && p.getUsuario().getId().equals(idUsuario)
                        && p.getUsuario().getEstadoVerificacion() == EstadoVerificacion.VERIFICADO
                        && !p.getProyecto().getUsuario().getId().equals(idUsuario));
        if (!asignado) throw new NegocioException("Necesitas estar seleccionado para consultar o editar este trabajo.");
    }
}
