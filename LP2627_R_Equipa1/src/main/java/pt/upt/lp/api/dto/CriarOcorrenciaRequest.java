package pt.upt.lp.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarOcorrenciaRequest(
        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 1000, message = "A descrição pode ter no máximo 1000 caracteres")
        String descricao,
        @NotNull(message = "A categoria é obrigatória")
        Integer categoriaId,
        @NotNull(message = "O local é obrigatório")
        Integer localId) { }
