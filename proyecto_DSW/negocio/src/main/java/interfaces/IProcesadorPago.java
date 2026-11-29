/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package interfaces;

/**
 * interfaz que define lo que la capa de negocio necesita de un sistema de 
 *  pagos externos. Negocio no sabe qué se usa (Mercado Pago, Paypal...);
 *  la implementación concreta esta en la capa de infraestructura 
 * 
 * @author Felix_isq
 */
public interface IProcesadorPago {
   /** 
    *  Crea un pago en el sistema externo.
    * 
    * @param referencia identificador único de la aportación, generado por el servidor
    * @param descripcion texto que verá el usuario al pagar (titulo del proyecto)
    * @param monto cantidad a cobrar 
    * @return el link donde el usuario realiza el pago
    */
    String crearPago(String referencia, String descripcion, double monto);
    
    /**
     * Pregunta al sistema externo si ya existe un pago aprobado con esa referencia.
     * 
     * @param referencia la misma referencia uada en crearPago
     * @return true si el pago fue aprobado
     */
    boolean pagoAprobado(String referencia);
    
}
