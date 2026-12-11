package pt.upt.lp.api.dto;

import jakarta.validation.constraints.NotNull;

public record AtribuirRequest(
        @NotNull(message = "O colaborador é obrigatório")
        Integer colaboradorId) { }
