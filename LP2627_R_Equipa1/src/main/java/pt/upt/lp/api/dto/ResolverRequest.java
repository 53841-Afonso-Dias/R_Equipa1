package pt.upt.lp.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResolverRequest(
        @NotBlank(message = "A descrição da intervenção é obrigatória")
        @Size(max = 2000, message = "A descrição da intervenção pode ter no máximo 2000 caracteres")
        String descricaoResolucao) { }
