package pt.upt.lp.api.dto;

import jakarta.validation.constraints.NotNull;
import pt.upt.lp.api.model.Estado;

public record AlterarEstadoRequest(
        @NotNull(message = "O novo estado é obrigatório")
        Estado estado) { }
