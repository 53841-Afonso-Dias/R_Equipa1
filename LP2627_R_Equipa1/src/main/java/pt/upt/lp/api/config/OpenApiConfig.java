package pt.upt.lp.api.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

/** Documentação em http://localhost:8080/swagger-ui.html (botão "Authorize" = login). */
@Configuration
@OpenAPIDefinition(
        info = @Info(title = "API LP2627 R Equipa1", version = "1.0",
                description = "Laboratório de Programação 2026/2027 - Época de Recurso"),
        security = @SecurityRequirement(name = "basicAuth"))
@SecurityScheme(name = "basicAuth", type = SecuritySchemeType.HTTP, scheme = "basic")
public class OpenApiConfig { }
