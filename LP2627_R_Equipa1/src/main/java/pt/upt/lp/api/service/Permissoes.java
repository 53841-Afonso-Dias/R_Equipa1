package pt.upt.lp.api.service;

import pt.upt.lp.api.exception.ApiException;
import pt.upt.lp.api.model.Perfil;
import pt.upt.lp.api.model.Utilizador;

public class Permissoes {

    /** Lança 403 se o utilizador não tiver um dos perfis indicados. */
    public static void exigir(Utilizador utilizador, Perfil... perfis) {
        for (Perfil p : perfis) {
            if (utilizador.getPerfil() == p) {
                return;
            }
        }
        throw ApiException.proibido("Não tem permissão para esta operação");
    }
}
