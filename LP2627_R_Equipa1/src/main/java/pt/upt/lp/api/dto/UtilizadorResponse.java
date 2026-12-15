package pt.upt.lp.api.dto;

import pt.upt.lp.api.model.Perfil;
import pt.upt.lp.api.model.Utilizador;

public record UtilizadorResponse(int id, String nome, String email, Perfil perfil) {
    public static UtilizadorResponse de(Utilizador u) {
        return new UtilizadorResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil());
    }
}
