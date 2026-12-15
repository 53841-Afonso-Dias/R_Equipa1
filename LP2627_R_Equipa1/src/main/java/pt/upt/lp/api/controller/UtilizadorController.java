package pt.upt.lp.api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import pt.upt.lp.api.dto.UtilizadorResponse;
import pt.upt.lp.api.model.Perfil;
import pt.upt.lp.api.model.Utilizador;
import pt.upt.lp.api.service.GereUtilizadores;
import pt.upt.lp.api.service.Permissoes;

@RestController
@RequestMapping("/api")
public class UtilizadorController {

    @Operation(summary = "US1 - Autenticar: valida as credenciais (HTTP Basic) e devolve o utilizador e o perfil")
    @PostMapping("/auth/login")
    public UtilizadorResponse login(@RequestAttribute("utilizador") Utilizador utilizador) {
        return UtilizadorResponse.de(utilizador);
    }

    @Operation(summary = "US5 - Lista de colaboradores disponíveis (gestor)")
    @GetMapping("/utilizadores/colaboradores")
    public List<UtilizadorResponse> colaboradores(@RequestAttribute("utilizador") Utilizador utilizador) {
        Permissoes.exigir(utilizador, Perfil.GESTOR);
        return GereUtilizadores.colaboradores();
    }
}
