package pt.upt.lp.api.exception;

import org.springframework.http.HttpStatus;

/** Exceção de negócio com o código HTTP a devolver. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static ApiException naoEncontrado(String m) { return new ApiException(HttpStatus.NOT_FOUND, m); }
    public static ApiException proibido(String m)      { return new ApiException(HttpStatus.FORBIDDEN, m); }
    public static ApiException pedidoInvalido(String m){ return new ApiException(HttpStatus.BAD_REQUEST, m); }
    public static ApiException regra(String m)         { return new ApiException(HttpStatus.CONFLICT, m); }
}
