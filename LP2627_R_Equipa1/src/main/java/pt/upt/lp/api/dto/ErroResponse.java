package pt.upt.lp.api.dto;

import java.time.LocalDateTime;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroResponse(int status, String mensagem, Map<String, String> campos, LocalDateTime timestamp) {
    public static ErroResponse de(int status, String mensagem) {
        return new ErroResponse(status, mensagem, null, LocalDateTime.now());
    }
}
