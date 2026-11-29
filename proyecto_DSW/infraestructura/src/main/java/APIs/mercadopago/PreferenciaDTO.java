/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package APIs.mercadopago;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO con la respuesta de Mercado Pago al crear una preferencia de pago.
 *  Solo se toman los campos que usa el programa; los demás se ignoran.
 * 
 * @author Felix_isq
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class PreferenciaDTO {

    private String id;

    @JsonProperty("init_point")
    private String initPoint;

    @JsonProperty("sandbox_init_point")
    private String sandoboxInitPoint;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInitPoint() {
        return initPoint;
    }

    public void setInitPoint(String initPoint) {
        this.initPoint = initPoint;
    }

    public String getSandoboxInitPoint() {
        return sandoboxInitPoint;
    }

    public void setSandoboxInitPoint(String sandoboxInitPoint) {
        this.sandoboxInitPoint = sandoboxInitPoint;
    }

}
