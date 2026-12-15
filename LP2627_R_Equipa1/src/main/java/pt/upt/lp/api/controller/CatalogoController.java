package pt.upt.lp.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import pt.upt.lp.api.dto.CatalogoResponse;
import pt.upt.lp.api.dto.NomeRequest;
import pt.upt.lp.api.model.Perfil;
import pt.upt.lp.api.model.Utilizador;
import pt.upt.lp.api.service.Permissoes;
import pt.upt.lp.api.service.Tabelas;

@RestController
@RequestMapping("/api")
public class CatalogoController {

    @Operation(summary = "Listar categorias")
    @GetMapping("/categorias")
    public List<CatalogoResponse> categorias() {
        return Tabelas.listarCategorias();
    }

    @Operation(summary = "Criar categoria (gestor)")
    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CatalogoResponse criarCategoria(@Valid @RequestBody NomeRequest req,
                                           @RequestAttribute("utilizador") Utilizador utilizador) {
        Permissoes.exigir(utilizador, Perfil.GESTOR);
        return Tabelas.criarCategoria(req.nome());
    }

    @Operation(summary = "Listar locais")
    @GetMapping("/locais")
    public List<CatalogoResponse> locais() {
        return Tabelas.listarLocais();
    }

    @Operation(summary = "Criar local (gestor)")
    @PostMapping("/locais")
    @ResponseStatus(HttpStatus.CREATED)
    public CatalogoResponse criarLocal(@Valid @RequestBody NomeRequest req,
                                       @RequestAttribute("utilizador") Utilizador utilizador) {
        Permissoes.exigir(utilizador, Perfil.GESTOR);
        return Tabelas.criarLocal(req.nome());
    }
}
