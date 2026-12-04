package APIs.apimarket;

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
    public boolean validarCedula(String numero) throws Exception {
        String cedula = normalizarNumero(numero);
        List<CedulaRegistroDTO> registros = obtenerRegistros(api.consultarCedula(cedula));
        return registros.stream().anyMatch(registro -> registro != null && cedula.equals(registro.getIdCedula()));
    }

    private String normalizarNumero(String numero) {
        if (numero == null || !numero.matches("\\d+")) {
            throw new IllegalArgumentException("El número de cédula debe contener solamente dígitos.");
        }
        return "0".repeat(Math.max(0, 7 - numero.length())) + numero;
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
