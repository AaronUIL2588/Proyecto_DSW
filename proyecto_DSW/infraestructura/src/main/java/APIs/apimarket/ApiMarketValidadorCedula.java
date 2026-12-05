package APIs.apimarket;

import java.io.IOException;
import java.util.List;
import interfaces.ValidadorCedula;

/**
 * Clase que implementa la interfaz de Negocio para usarse con API Market
 * 
 * @author aron
 */
public class ApiMarketValidadorCedula implements ValidadorCedula {

    private final CedulaProfesionalAPI api;

    public ApiMarketValidadorCedula() {
        this.api = new CedulaProfesionalAPI();
    }

    @Override
    public boolean validarCedula(String numero) {
        String cedula = normalizarNumero(numero);
        List<CedulaRegistroDTO> registros = obtenerRegistros(consultar(cedula));
        return registros.stream().anyMatch(registro -> registro != null && cedula.equals(registro.getIdCedula()));
    }

    private String normalizarNumero(String numero) {
        if (numero == null || !numero.matches("\\d+")) {
            throw new IllegalArgumentException("El número de cédula debe contener solamente dígitos.");
        }
        // Las cédulas de la SEP tienen 7 dígitos (antiguas) u 8 dígitos (nuevas)
        if (numero.length() > 8) {
            throw new IllegalArgumentException("El número de cédula debe tener máximo ocho dígitos.");
        }
        // Las de menos de 7 dígitos se completan con ceros a la izquierda, como las regresa la API
        return "0".repeat(Math.max(0, 7 - numero.length())) + numero;
    }

    // Los errores de conexión se convierten en IllegalStateException, igual que en MercadoPagoProcesadorPago
    private RespuestaCedulaDTO consultar(String cedula) {
        try {
            return api.consultarCedula(cedula);
        } catch (IOException e) {
            throw new IllegalStateException("Error al consultar la cédula en API Market", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la conexión con API Market", e);
        }
    }

    private List<CedulaRegistroDTO> obtenerRegistros(RespuestaCedulaDTO respuesta) {
        if (respuesta == null || !Boolean.TRUE.equals(respuesta.getSuccess())) {
            throw new IllegalStateException("No fue posible validar la cédula profesional.");
        }
        if (respuesta.getData() == null) {
            throw new IllegalStateException("La API devolvió una respuesta sin información de registros.");
        }
        return respuesta.getData();
    }
}
