package pt.upt.lp.api.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import pt.upt.lp.api.model.Utilizador;
import pt.upt.lp.api.service.GereUtilizadores;

/**
 * Autenticação HTTP Basic (email + palavra-passe). Se as credenciais forem válidas,
 * o utilizador fica no atributo "utilizador" do pedido; caso contrário responde 401.
 */
public class AutenticacaoInterceptor implements HandlerInterceptor {

    public static final String ATRIBUTO = "utilizador";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        Utilizador utilizador = autenticar(request.getHeader("Authorization"));
        if (utilizador != null) {
            request.setAttribute(ATRIBUTO, utilizador);
            return true;
        }
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":401,\"mensagem\":\"Credenciais inválidas ou em falta\"}");
        return false;
    }

    private Utilizador autenticar(String cabecalho) {
        if (cabecalho == null || !cabecalho.startsWith("Basic ")) {
            return null;
        }
        try {
            String credenciais = new String(Base64.getDecoder().decode(cabecalho.substring(6)),
                    StandardCharsets.UTF_8);
            String[] partes = credenciais.split(":", 2);
            if (partes.length != 2) {
                return null;
            }
            return GereUtilizadores.autenticar(partes[0], partes[1]);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
