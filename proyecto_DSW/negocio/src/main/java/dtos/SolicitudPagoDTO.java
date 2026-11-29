/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dtos;

/**
 * DTO que transporta a la capa de presentación los datos de un pago iniciado:
 * la referencia (para verificarlo después) y el link donde el usuario paga.
 * @author Felix_isq
 */
public class SolicitudPagoDTO {
 private final String referencia;
 private final String urlPago;

    public SolicitudPagoDTO(String referencia, String urlPago) {
        this.referencia = referencia;
        this.urlPago = urlPago;
    }

    public String getReferencia() {
        return referencia;
    }

    public String getUrlPago() {
        return urlPago;
    }
 
 
}
