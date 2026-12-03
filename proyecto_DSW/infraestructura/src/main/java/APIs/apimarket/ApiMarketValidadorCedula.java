package APIs.apimarket;

import interfaces.ValidadorCedula;
import java.io.IOException;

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
    public boolean validarCedula(String numero){

        if (numero == null || !numero.matches("\\d+")) {
            throw new IllegalArgumentException(
                    "El número de cédula debe contener solamente dígitos."
            );
        }
        // Las cédulas de la SEP tienen 7 dígitos (antiguas) u 8 dígitos(nuevas)
        if (numero.length() > 8) {
            throw new IllegalArgumentException(
                    "El número de cédula debe tener máximo ocho dígitos."
            );
        }
        // Las de menos de 7 dígitos se completan con ceros a la izquierda,
        // que es como las regresa la API
        String cedulaNormalizada = numero.length() < 7
                ? "0".repeat(7 - numero.length()) + numero : numero;

        RespuestaCedulaDTO respuesta;
        try{
            respuesta = api.consultarCedula(cedulaNormalizada);
        }catch(IOException e){
            throw new IllegalStateException("Error al consultar la cédula en API Market",e);
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
           throw new IllegalStateException("Se interrumpió la conexión con API Market ",e); 
        }
        
        if (respuesta == null
                || !Boolean.TRUE.equals(respuesta.getSuccess())) {

            throw new IllegalStateException(
                    "No fue posible validar la cédula profesional."
            );
        }

        if (respuesta.getData() == null) {
            throw new IllegalStateException(
                    "La API devolvió una respuesta sin información de registros."
            );
        }

        for (CedulaRegistroDTO registro : respuesta.getData()) {

            if (registro != null
                    && cedulaNormalizada.equals(registro.getIdCedula())) {
                return true;
            }
        }

        return false;
    }
}
