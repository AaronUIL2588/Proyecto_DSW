/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package APIs.mercadopago;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;


/**
 *
 * @author Felix_isq
 */
public class MercadoPagoAPI {
    private static final String URL_BASE = "https://api.mercadopago.com";
    
    private final HttpClient cliente;
    private final ObjectMapper mapper;

    public MercadoPagoAPI() {
        this.cliente = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        this.mapper = new ObjectMapper();
    }
    
    public PreferenciaDTO crearPreferencia(String referencia, String titulo,double monto )
            throws IOException, InterruptedException {
        
        ObjectNode cuerpo = mapper.createObjectNode();
        ObjectNode item = cuerpo.putArray("items").addObject();
        item.put("title", titulo);
        item.put("quantity", 1);
        item.put("currency_id", "MXN");
        item.put("unit_price", monto);
        cuerpo.put("external_reference", referencia);
        
        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(URL_BASE + "/checkout/preferences"))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + obtenerToken())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(cuerpo)))
                .build();
        return mapper.readValue(enviar(peticion), PreferenciaDTO.class);
    }
    
    public BusquedaPagosDTO buscarPagos(String referencia)
            throws IOException, InterruptedException {

        String url = URL_BASE + "/v1/payments/search?external_reference="
                + URLEncoder.encode(referencia, StandardCharsets.UTF_8);

        HttpRequest peticion = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer " + obtenerToken())
                .GET()
                .build();

        return mapper.readValue(enviar(peticion), BusquedaPagosDTO.class);
    }
    
    private String enviar(HttpRequest peticion) throws IOException, InterruptedException {
    HttpResponse<String> respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        if (respuesta.statusCode() < 200 || respuesta.statusCode() >= 300) {
            throw new IOException("Error HTTP " + respuesta.statusCode() + ": "+ respuesta.body());
        }
        return respuesta.body();
    }
    
    private String obtenerToken(){
        String token = System.getenv("MERCADO_PAGO_TOKEN");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("No se encontró la variable MERCADO_PAGO_TOKEN.");
        }
        return token;
    }
            
}
