/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicios;

import entidades.Hito;
import entidades.Proyecto;
import enumeradores.EstadoHito;
import enumeradores.EstadoProyecto;
import java.util.List;
import repositorios.HitoRepositorio;
import interfaces.IHitoRepositorio;
import interfaces.IProyectoRepositorio;
import repositorios.ProyectoRepositorio;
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

    public HitoServicio() {
        this(new HitoRepositorio(), new ProyectoRepositorio());
    }

    public HitoServicio(IHitoRepositorio hitoRepositorio, IProyectoRepositorio proyectoRepositorio) {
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
        Proyecto proyecto = Validaciones.exigirExistente(
            proyectoRepositorio.buscarPorId(hito.getProyecto().getId()),
            "El proyecto"
        );
        Validaciones.exigirProyectoActivo(proyecto);
        hito.setProyecto(proyecto);
        hito.setEstado(EstadoHito.PENDIENTE);
        if (hito.getNotas() == null) {
            hito.setNotas("");
        }
        hitoRepositorio.guardar(hito);
        return hito;
    }

    public List<Hito> listarPorProyecto(Long idProyecto) {
        Validaciones.exigirNoNulo(idProyecto, "El id del proyecto");
        return hitoRepositorio.listarPorProyecto(idProyecto);
    }

    /**
     * El freelancer marca un hito pendiente como terminado, para que el dueño
     * lo apruebe.
     */
    public void marcarParaAprobacion(Long idHito) {
        Hito hito = obtenerHitoDeProyectoActivo(idHito);
        if (hito.getEstado() != EstadoHito.PENDIENTE) {
            throw new NegocioException("Solo un hito pendiente puede marcarse como terminado");
        }
        hito.setEstado(EstadoHito.COMPLETADO);
        hitoRepositorio.actualizar(hito);
    }

    /**
     * El dueño aprueba un hito que el freelancer marcó como terminado.
     */
    public void aprobarHito(Long idHito) {
        Hito hito = obtenerHitoDeProyectoActivo(idHito);
        if (hito.getEstado() != EstadoHito.COMPLETADO) {
            throw new NegocioException("Solo se puede aprobar un hito marcado como terminado");
        }
        hito.setEstado(EstadoHito.APROBADO);
        hitoRepositorio.actualizar(hito);
    }

    /**
     * El dueño rechaza un hito marcado como terminado: vuelve a PENDIENTE.
     */
    public void rechazarHito(Long idHito) {
        Hito hito = obtenerHitoDeProyectoActivo(idHito);
        if (hito.getEstado() != EstadoHito.COMPLETADO) {
            throw new NegocioException("Solo se puede rechazar un hito marcado como terminado");
        }
        hito.setEstado(EstadoHito.PENDIENTE);
        hitoRepositorio.actualizar(hito);
    }

    private Hito obtenerHitoDeProyectoActivo(Long idHito) {
        Validaciones.exigirNoNulo(idHito, "El id del hito");
        Hito hito = Validaciones.exigirExistente(
            hitoRepositorio.buscarPorId(idHito),
            "El hito"
        );
        Validaciones.exigirProyectoActivo(hito.getProyecto());
        return hito;
    }
}
