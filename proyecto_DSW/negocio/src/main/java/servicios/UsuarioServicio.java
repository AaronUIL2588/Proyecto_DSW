package servicios;

import repositorios.UsuarioRepositorio;
import repositorios.UnidadDeTrabajo;
import entidades.Usuario;
import enumeradores.EstadoVerificacion;
import interfaces.IUsuarioRepositorio;
import interfaces.IUsuarioServicio;
import interfaces.ValidadorCedula;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Reglas de negocio de los usuarios: registro, inicio de sesión, perfil y
 * verificación de freelancers.
 *
 * Los errores de regla (correo repetido, datos faltantes...) se avisan con
 * NegocioException.
 *
 * @author Felix_isq
 */
public class UsuarioServicio implements IUsuarioServicio {

    private final IUsuarioRepositorio usuarioRepositorio;
    private final ValidadorCedula validadorCedula;

    public UsuarioServicio() {
        this(new UsuarioRepositorio(), null);
    }

    public static UsuarioServicio conValidador(ValidadorCedula validador) {
        return new UsuarioServicio(new UsuarioRepositorio(), validador);
    }

    public UsuarioServicio(IUsuarioRepositorio usuarioRepositorio) {
        this(usuarioRepositorio, null);
    }

    public UsuarioServicio(IUsuarioRepositorio usuarioRepositorio, ValidadorCedula validadorCedula) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.validadorCedula = validadorCedula;
    }

    /**
     * Registra un usuario nuevo. Valida los datos y que el correo no esté en
     * uso. La contraseña se guarda cifrada con SHA-256, nunca en texto plano.
     */
    public Usuario registrarUsuario(Usuario usuario) {
        validarDatos(usuario);
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            if (usuarioRepositorio.buscarPorCorreo(usuario.getCorreo()) != null) {
                throw new NegocioException("Ya existe un usuario con ese correo");
            }
            String numero = usuario.getNumeroCedulaProfesional();
            if (numero != null && !numero.isBlank()) {
                asignarVerificacion(usuario, numero, verificarCedula(numero));
            } else {
                usuario.setNumeroCedulaProfesional(null);
                usuario.setEstadoVerificacion(null);
            }
            usuario.setContrasenia(cifrar(usuario.getContrasenia()));
            usuarioRepositorio.guardar(usuario);
            unidad.confirmar();
            return usuario;
        }
    }

    /**
     * Regresa el usuario si el correo y la contraseña coinciden. Como en la BD
     * está el hash, se cifra la contraseña escrita y se comparan los hashes.
     */
    public Usuario iniciarSesion(String correo, String contrasenia) {
        Validaciones.exigirTexto(correo, "El correo");
        Validaciones.exigirTexto(contrasenia, "La contraseña");
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Usuario usuario = usuarioRepositorio.buscarPorCorreo(correo);
            if (usuario == null || !usuario.getContrasenia().equals(cifrar(contrasenia))) {
                throw new NegocioException("Correo o contraseña incorrectos");
            }
            unidad.confirmar();
            return usuario;
        }
    }
    
    private String cifrar(String contrasenia) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(contrasenia.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no está disponible", e);
        }
    }

    @Override
    public Usuario obtenerPerfil(Long idUsuario) {
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Usuario usuario = buscarUsuario(idUsuario);
            unidad.confirmar();
            return usuario;
        }
    }

    /**
     * Guarda los cambios del perfil. El correo no puede ser el de otro usuario.
     */
    public void actualizarPerfil(Usuario usuario) {
        validarDatos(usuario);
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            buscarUsuario(usuario.getId());
            Usuario otro = usuarioRepositorio.buscarPorCorreo(usuario.getCorreo());
            if (otro != null && !otro.getId().equals(usuario.getId())) {
                throw new NegocioException("Ese correo ya pertenece a otro usuario");
            }
            usuarioRepositorio.actualizar(usuario);
            unidad.confirmar();
        }
    }

    /**
     * Consulta la cédula. Un fallo técnico se puede reintentar.
     */
    @Override
    public boolean verificarCedula(String numero) {
        if (numero == null || !numero.matches("\\d+")) {
            throw new NegocioException("El número de cédula debe contener solamente dígitos");
        }
        if (validadorCedula == null) {
            throw new IllegalStateException("No se ha configurado el servicio de validación de cédulas.");
        }
        try {
            return validadorCedula.validarCedula(numero);
        } catch (IllegalArgumentException e) {
            // Error de formato, por ejemplo más de 8 dígitos: el mensaje sirve al usuario
            throw new NegocioException(e.getMessage());
        } catch (RuntimeException e) {
            // Error técnico: la API no responde, no hay internet
            throw new NegocioException("No se pudo consultar la cédula. Intenta de nuevo más tarde.", e);
        }
    }

    public boolean solicitarVerificacionFreelancer(Long idUsuario, String numeroCedula) {
        boolean existe = verificarCedula(numeroCedula);
        try (UnidadDeTrabajo unidad = UnidadDeTrabajo.abrir()) {
            Usuario usuario = buscarUsuario(idUsuario);
            asignarVerificacion(usuario, numeroCedula, existe);
            usuarioRepositorio.actualizar(usuario);
            unidad.confirmar();
            return existe;
        }
    }

    private void asignarVerificacion(Usuario usuario, String numero, boolean existe) {
        usuario.setNumeroCedulaProfesional(numero);
        usuario.setEstadoVerificacion(existe ? EstadoVerificacion.VERIFICADO : EstadoVerificacion.RECHAZADO);
    }

    private void validarDatos(Usuario usuario) {
        Validaciones.exigirNoNulo(usuario, "El usuario");
        Validaciones.exigirTexto(usuario.getNombres(), "El nombre");
        Validaciones.exigirTexto(usuario.getApellidoPaterno(), "El apellido paterno");
        Validaciones.exigirTexto(usuario.getApellidoMaterno(), "El apellido materno");
        Validaciones.exigirTexto(usuario.getNombreUsuario(), "El nombre de usuario");
        Validaciones.exigirTexto(usuario.getCorreo(), "El correo");
        Validaciones.exigirTexto(usuario.getContrasenia(), "La contraseña");
        Validaciones.exigirTexto(usuario.getTelefono(), "El teléfono");
        if (!usuario.getCorreo().contains("@")) {
            throw new NegocioException("El correo no es válido");
        }
    }

    private Usuario buscarUsuario(Long idUsuario) {
        Validaciones.exigirNoNulo(idUsuario, "El id del usuario");
        return Validaciones.exigirExistente(usuarioRepositorio.buscarPorId(idUsuario), "El usuario");
    }
}
