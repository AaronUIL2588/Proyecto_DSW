package servicios;

import Builders.AportacionBuilder;
import dtos.SolicitudPagoDTO;
import entidades.Aportacion;
import entidades.Proyecto;
import entidades.Usuario;
import enumeradores.EstadoProyecto;
import java.util.List;
import repositorios.AportacionRepositorio;
import interfaces.IAportacionRepositorio;
import interfaces.IAportacionServicio;
import interfaces.IProcesadorPago;
import interfaces.IProyectoRepositorio;
import interfaces.IUsuarioRepositorio;
import repositorios.ProyectoRepositorio;
import repositorios.UsuarioRepositorio;

/**
 * Clase de servicio para los objetos Aportacion, El cobro se hace con un
 * sistema de pago externo (IProcesadorPago) y la aportación solo se guarda
 * cuando el pago ya fue aprobado
 *
 * @author Felix_isq
 */
public class AportacionServicio implements IAportacionServicio {

    /**
     * Comisión de la plataforma sobre cada aportación: 5 %.
     */
    private static final double COMISION_POR_DEFECTO = 0.05;

    private final IAportacionRepositorio aportacionRepositorio;
    private final IProyectoRepositorio proyectoRepositorio;
    private final IUsuarioRepositorio usuarioRepositorio;
    private final IProcesadorPago procesadorPago;
    private final double porcentajeComision;

    /**
     * Constructor vacio que inicializa los repositorios necesarios para el
     * funcionamiento de esta misma clase.
     *
     * @param procesadorPago
     */
    public AportacionServicio(IProcesadorPago procesadorPago) {
        this(new AportacionRepositorio(), new ProyectoRepositorio(),
                new UsuarioRepositorio(), procesadorPago, COMISION_POR_DEFECTO);

    }

    /**
     * Constructor con parametros, utilizado por el constructor vacio, para
     * inicializar los repositorios necesarios para esta clase.
     *
     * @param aportacionRepositorio Interfaz de la clase AportacionRepositorio
     * @param proyectoRepositorio Interfaz de la clase ProyectoRepositorio
     * @param usuarioRepositorio Interfaz de la clase UsuarioRepositorio
     * @param procesadorPago
     * @param porcentajeComision comisión de la plataforma, por ejemplo 0.05 =
     * 5%
     */
    public AportacionServicio(IAportacionRepositorio aportacionRepositorio,
            IProyectoRepositorio proyectoRepositorio,
            IUsuarioRepositorio usuarioRepositorio,
            IProcesadorPago procesadorPago,
             double porcentajeComision) {
        this.aportacionRepositorio = aportacionRepositorio;
        this.proyectoRepositorio = proyectoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.procesadorPago = procesadorPago;
        this.porcentajeComision = porcentajeComision;
    }

    /**
     * Calcula la comisión de la plataforma sobre un monto, redondeada a
     * centavos. El porcentaje es el que recibió el constructor (5 % si no se
     * indica otro). Sirve para mostrarse justo antes de confirmar.
     *
     * @param monto monto de la aportación
     * @return comisión de la plataforma sobre ese monto
     */
    @Override
    public double calcularComision(double monto) {
        return Math.round(monto * porcentajeComision * 100.0) / 100.0;
    }

    /**
     * Método que registra la aportación de un usuario a un proyecto de otro
     * usuario. El proyecto debe estar activo. Aquí es donde se haría el cobro
     * con el sistema bancario antes de guardar.
     *
     * @param idUsuario valor numerico que representa el ID del usuario al que
     * le pertenece la aportacion
     * @param idProyecto valor numerico que representa el ID del proyecto al que
     * se le hara la aportacion
     * @param monto valor numerico que representa el monto de la aportacion
     * @param referencia
     * @return valor del tipo Aportacion con los datos de la aportacion, al
     * procesar correctamente la aportacion
     */
    @Override
    public Aportacion confirmarAportacion(Long idUsuario, Long idProyecto, double monto, String referencia) {
        Validaciones.exigirTexto(referencia, "La referencia del Pago");
        Aportacion aportacion = prepararAportacion(idUsuario, idProyecto, monto);

        boolean aprobado;
        try {
            aprobado = procesadorPago.pagoAprobado(referencia);
        } catch (RuntimeException e) {
            throw new NegocioException("No se pudo consultar el pago, intenta más tarde");
        }
        if (!aprobado) {
            throw new NegocioException("El pago aún no ha sido aprobado");
        }
        aportacionRepositorio.guardar(aportacion);
        return aportacion;
    }

    /**
     * Método para obtener la lista de las aportaciones, agrupadas por proyecto.
     * Utiliza el ID del proyecto para la busqueda.
     *
     * @param idProyecto valor numerico que representa el ID del proyecto
     * @return Lista de aportaciones del proyecto buscado
     */
    @Override
    public List<Aportacion> listarPorProyecto(Long idProyecto) {
        // Se realiza la validacion del ID del proyecto
        Validaciones.exigirNoNulo(idProyecto, "El id del proyecto");
        // Se realiza la busqueda de las aportaciones directa en la base de datos
        return aportacionRepositorio.listarPorProyecto(idProyecto);
    }

    /**
     * Método para obtener la lista de las aportaciones, agrupadas por usuario.
     * Utiliza el ID del usuario para la busqueda.
     *
     * @param idUsuario valor nummerico que representa el ID del usuario
     * @return Lista de aportaciones del usuario buscado
     */
    @Override
    public List<Aportacion> listarPorUsuario(Long idUsuario) {
        // Se realiza la validacion del ID del usuario
        Validaciones.exigirNoNulo(idUsuario, "El id del usuario");
        // Se realiza la busqueda de las aportaciones directa en la base de datos
        return aportacionRepositorio.listarPorUsuario(idUsuario);
    }

    private Aportacion prepararAportacion(Long idUsuario, Long idProyecto, double monto) {
        Validaciones.exigirNoNulo(idUsuario, "El id del usuario");
        Validaciones.exigirNoNulo(idProyecto, "El id del proyecto");

        if (monto <= 0) {
            throw new NegocioException("El monto debe ser mayor a cero");
        }
        Usuario usuario = usuarioRepositorio.buscarPorId(idUsuario);
        if (usuario == null) {
            throw new NegocioException("El usuario no existe");
        }
        Proyecto proyecto = proyectoRepositorio.buscarPorId(idProyecto);
        if (proyecto == null) {
            throw new NegocioException("El proyecto no existe");
        }
        if (proyecto.getEstado() != EstadoProyecto.ACTIVO) {
            throw new NegocioException("Solo se puede aportar a proyectos activos");
        }
        Validaciones.exigirProyectoAjeno(proyecto, idUsuario, "No puedes aportar a tu propio proyecto");
        return new AportacionBuilder()
                .monto(monto)
                .comisionPlataforma(calcularComision(monto))
                .usuario(usuario)
                .proyecto(proyecto)
                .build();
    }

    /**
     * Paso 1 del pago: valida la aportación y crea el cobro en el sistema de
     * pagos. Regla de la comisión (acordada por el quipo): la comisión se cobra
     * aparte, el aportante paga monto + comisión. Ejemplo: aporta $100, paga
     * $105; el proyecto recibe ñps $100 completos y la plataforma los $5
     *
     * @param idUusario usuario que aporta
     * @param idProyecto proyecto que recibe la aportación
     * @param monto lo que recibe el proyecto (sin comisión)
     * @return referencia del pago y link para pagar
     */
    @Override
    public SolicitudPagoDTO iniciarPago(Long idUusario, Long idProyecto, double monto) {
        Aportacion aportacion = prepararAportacion(idUusario, idProyecto, monto);

        String referencia = "AP-" + idUusario + "-" + idProyecto + "-" + System.currentTimeMillis();
        String descripcion = "Aportación al proyecto: " + aportacion.getProyecto().getTitulo();
        // Se cobra el monto más la comisión (ver la regla en el javadoc)
        double total = aportacion.getMonto() + aportacion.getComisionPlataforma();

        try {
            String urlPago = procesadorPago.crearPago(referencia, descripcion, total);
            return new SolicitudPagoDTO(referencia, urlPago);
        } catch (RuntimeException e) {
            throw new NegocioException("No se pudo conectar con el sistema de pagos, intenta más tarde");
        }

    }

}
