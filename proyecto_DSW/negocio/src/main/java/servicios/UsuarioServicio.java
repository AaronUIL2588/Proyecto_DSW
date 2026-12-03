package servicios;

import entidades.Usuario;
import enumeradores.EstadoVerificacion;
import interfaces.IUsuarioRepositorio;
import repositorios.UsuarioRepositorio;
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
     * Registra un usuario nuevo. La contraseña se guarda cifrada con SHA-256
     * @param usuario
     * @return 
     */
    @Override
    public Usuario registrarUsuario(Usuario usuario) {
        validarDatos(usuario);
        if (usuarioRepositorio.buscarPorCorreo(usuario.getCorreo()) != null) {
            throw new NegocioException("Ya existe un usuario con ese correo");
        }
        String numero = usuario.getNumeroCedulaProfesional();
        if (numero != null && !numero.isBlank()) {
            verificarUsuario(usuario, numero);
        } else {
            usuario.setNumeroCedulaProfesional(null);
            usuario.setEstadoVerificacion(null);
        }
        usuario.setContrasenia(cifrar(usuario.getContrasenia()));
        usuarioRepositorio.guardar(usuario);
        return usuario;
    }

    /**
     * Regresa el usuario si el correo y la contraseña coinciden.
     * @param correo
     * @param contrasenia
     * @return 
     */
    @Override
    public Usuario iniciarSesion(String correo, String contrasenia) {
        Validaciones.exigirTexto(correo, "El correo");
        Validaciones.exigirTexto(contrasenia, "La contraseña");
        Usuario usuario = usuarioRepositorio.buscarPorCorreo(correo);
        if (usuario == null || !usuario.getContrasenia().equals(cifrar(contrasenia))) {
            throw new NegocioException("Correo o contraseña incorrectos");
        }
        return usuario;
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
        Validaciones.exigirNoNulo(idUsuario, "El id del usuario");
        Usuario usuario = usuarioRepositorio.buscarPorId(idUsuario);
        if (usuario == null) {
            throw new NegocioException("El usuario no existe");
        }
        return usuario;
    }

    /**
     * Guarda los cambios del perfil. El correo no puede ser el de otro usuario.
     * @param usuario
     */
    @Override
    public void actualizarPerfil(Usuario usuario) {
        validarDatos(usuario);
        obtenerPerfil(usuario.getId());
        Usuario otro = usuarioRepositorio.buscarPorCorreo(usuario.getCorreo());
        if (otro != null && !otro.getId().equals(usuario.getId())) {
            throw new NegocioException("Ese correo ya pertenece a otro usuario");
        }
        usuarioRepositorio.actualizar(usuario);
    }

    /**
     * Consulta la cédula. Un fallo técnico se puede reintentar.
     * @param numero
     * @return 
     */
    @Override
    public boolean verificarCedula(String numero) {
        if (numero == null || !numero.matches("\\d+")) {
            throw new NegocioException("El número de cédula debe contener solamente dígitos");
        }

        if (validadorCedula == null) {
            throw new IllegalStateException(
                "No se ha configurado el servicio de validación de cédulas."
            );
        }

        try {
            return validadorCedula.validarCedula(numero);
        } catch (IllegalArgumentException e) {
            //Error de formato, por ejemplo más de 8 dígitos: el mensaje sirve al usuario
           throw new NegocioException(e.getMessage());
        } catch (Exception ex) {
            //Error técnico: la API no responde, no hay internet
            throw new NegocioException("No se pudo consultar la cédula. Intenta de nuevo más tarde");
        }
    }

    @Override
    public boolean solicitarVerificacionFreelancer(Long idUsuario, String numeroCedula) {
        Usuario usuario = obtenerPerfil(idUsuario);
        boolean existe = verificarUsuario(usuario, numeroCedula);
        usuarioRepositorio.actualizar(usuario);
        return existe;
    }

    private boolean verificarUsuario(Usuario usuario, String numero) {
        boolean existe = verificarCedula(numero);
        usuario.setNumeroCedulaProfesional(numero);
        usuario.setEstadoVerificacion(existe ? EstadoVerificacion.VERIFICADO : EstadoVerificacion.RECHAZADO);
        return existe;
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
}
