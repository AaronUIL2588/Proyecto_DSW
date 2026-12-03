/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package servicios;
import entidades.Proyecto;
/**
 * Validaciones simples que repiten varios servicios.
 *
 * @author Felix_isq
 */
final class Validaciones {

    private Validaciones() {
    }

    static void exigirNoNulo(Object valor, String nombre) {
        if (valor == null) {
            throw new NegocioException(nombre + " es obligatorio");
        }
    }

    static void exigirTexto(String valor, String nombre) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new NegocioException(nombre + " es obligatorio");
        }
    }
    
    static void exigirProyectoAjeno(Proyecto proyecto, Long idUsuario, String mensaje){
        if (proyecto.getUsuario().getId().equals(idUsuario)) {
            throw new NegocioException(mensaje);
        }
   
    }
}
