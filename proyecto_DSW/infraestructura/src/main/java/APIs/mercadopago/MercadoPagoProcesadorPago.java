/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package APIs.mercadopago;

import interfaces.IProcesadorPago;
import java.io.IOException;
/**
 *
 * @author Felix_isq
 */
public class MercadoPagoProcesadorPago implements IProcesadorPago {

    private static final String ESTADO_APROBADO = "approved";

    private final MercadoPagoAPI api;

    public MercadoPagoProcesadorPago() {
        this.api = new MercadoPagoAPI();
    }

    public String crearPago(String referencia, String descripcion, double monto) {
        try {
            PreferenciaDTO preferencia = api.crearPreferencia(referencia, descripcion, monto);
            return preferencia.getInitPoint();
            
        } catch (IOException e) {
            throw new IllegalStateException("Error al crear el pago en Mercado Pago", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la conexión con mercado Pago", e);
        }
    }
    
    public boolean pagoAprobado(String referencia){
        try{
            BusquedaPagosDTO busqueda = api.buscarPagos(referencia);
            if (busqueda.getResults() == null) {
                return false;
            }
            for (PagoDTO pago : busqueda.getResults()) {
                if (ESTADO_APROBADO.equals(pago.getStatus())) {
                    return true;
                }
            }
            return false;
        } catch (IOException e) {
            throw new IllegalStateException("Error al consultar el pago en Mercado Pago", e);
        }catch(InterruptedException e){
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la conexión con Mercado Pago",e);
        }
    }

}
