package pt.upt.lp.cliente;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Cliente HTTP da API REST (autenticação HTTP Basic). */
public class ApiClient {

    public static final String BASE_URL = "http://localhost:8080";

    /** Erro apresentado ao utilizador (mensagem já em português). */
    public static class ClienteException extends RuntimeException {
        public ClienteException(String mensagem) {
            super(mensagem);
        }
    }

    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private String authorization;

    public void definirCredenciais(String email, String password) {
        String par = email + ":" + password;
        authorization = "Basic " + Base64.getEncoder().encodeToString(par.getBytes(StandardCharsets.UTF_8));
    }

    public JsonNode get(String caminho)                 { return enviar("GET", caminho, null); }
    public JsonNode post(String caminho, Object corpo)  { return enviar("POST", caminho, corpo); }
    public JsonNode patch(String caminho, Object corpo) { return enviar("PATCH", caminho, corpo); }

    private JsonNode enviar(String metodo, String caminho, Object corpo) {
        try {
            HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(BASE_URL + caminho))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json");
            if (authorization != null) {
                b.header("Authorization", authorization);
            }
            HttpRequest.BodyPublisher corpoHttp = corpo == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(corpo), StandardCharsets.UTF_8);
            HttpResponse<String> resp = http.send(b.method(metodo, corpoHttp).build(),
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            String texto = resp.body();
            JsonNode json = (texto == null || texto.isBlank()) ? mapper.createObjectNode() : mapper.readTree(texto);
            if (resp.statusCode() >= 400) {
                throw new ClienteException(mensagemDeErro(json, resp.statusCode()));
            }
            return json;
        } catch (IOException e) {
            throw new ClienteException("Não foi possível contactar o servidor (" + BASE_URL + "). A API está a correr?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ClienteException("Pedido interrompido.");
        }
    }

    private String mensagemDeErro(JsonNode json, int status) {
        StringBuilder sb = new StringBuilder(json.path("mensagem").asText("Erro " + status));
        JsonNode campos = json.path("campos");
        if (campos.isObject()) {
            campos.fields().forEachRemaining(e -> sb.append("\n• ").append(e.getValue().asText()));
        }
        return sb.toString();
    }
}
