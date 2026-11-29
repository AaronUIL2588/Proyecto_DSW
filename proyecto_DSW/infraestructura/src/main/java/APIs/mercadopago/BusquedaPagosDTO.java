/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package APIs.mercadopago;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

/**
 * DTO con la respuesta de Mercado Pago al buscar pagos: una lista de pagos.
 *
 * @author Felix_isq
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class BusquedaPagosDTO {

    private List<PagoDTO> results;

    public List<PagoDTO> getResults() {
        return results;
    }

    public void setResults(List<PagoDTO> results) {
        this.results = results;
    }

}
