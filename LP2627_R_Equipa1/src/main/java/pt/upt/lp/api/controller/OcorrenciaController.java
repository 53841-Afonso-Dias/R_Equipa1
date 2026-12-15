package pt.upt.lp.api.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import pt.upt.lp.api.dto.AlterarEstadoRequest;
import pt.upt.lp.api.dto.AtribuirRequest;
import pt.upt.lp.api.dto.CriarOcorrenciaRequest;
import pt.upt.lp.api.dto.OcorrenciaResponse;
import pt.upt.lp.api.dto.ResolverRequest;
import pt.upt.lp.api.model.Estado;
import pt.upt.lp.api.model.Perfil;
import pt.upt.lp.api.model.Utilizador;
import pt.upt.lp.api.service.GereOcorrencias;
import pt.upt.lp.api.service.Permissoes;

@RestController
@RequestMapping("/api/ocorrencias")
public class OcorrenciaController {

    @Operation(summary = "US2 - Registar ocorrência (estudante ou colaborador)")
    @PostMapping
    public ResponseEntity<OcorrenciaResponse> registar(@Valid @RequestBody CriarOcorrenciaRequest req,
                                                       @RequestAttribute("utilizador") Utilizador utilizador) {
        Permissoes.exigir(utilizador, Perfil.ESTUDANTE, Perfil.COLABORADOR);
        return ResponseEntity.status(HttpStatus.CREATED).body(GereOcorrencias.registar(utilizador, req));
    }

    @Operation(summary = "US3/US7 - Listar as ocorrências que eu registei")
    @GetMapping("/minhas")
    public List<OcorrenciaResponse> minhas(@RequestAttribute("utilizador") Utilizador utilizador) {
        return GereOcorrencias.minhas(utilizador);
    }

    @Operation(summary = "US6 - Listar as ocorrências atribuídas a mim (colaborador)")
    @GetMapping("/atribuidas")
    public List<OcorrenciaResponse> atribuidas(@RequestAttribute("utilizador") Utilizador utilizador) {
        Permissoes.exigir(utilizador, Perfil.COLABORADOR);
        return GereOcorrencias.atribuidas(utilizador);
    }

    @Operation(summary = "US4/US10 - Gestor: listar todas, com filtros (estado, categoria, local) e palavras-chave (q)")
    @GetMapping
    public List<OcorrenciaResponse> pesquisar(@RequestParam(required = false) Estado estado,
                                              @RequestParam(required = false) Integer categoriaId,
                                              @RequestParam(required = false) Integer localId,
                                              @RequestParam(required = false) String q,
                                              @RequestAttribute("utilizador") Utilizador utilizador) {
        Permissoes.exigir(utilizador, Perfil.GESTOR);
        return GereOcorrencias.pesquisar(estado, categoriaId, localId, q);
    }

    @Operation(summary = "Detalhe de uma ocorrência (gestor, autor ou colaborador responsável)")
    @GetMapping("/{id}")
    public OcorrenciaResponse detalhe(@PathVariable int id,
                                      @RequestAttribute("utilizador") Utilizador utilizador) {
        return GereOcorrencias.detalhe(id, utilizador);
    }

    @Operation(summary = "US5 - Atribuir ocorrência a um colaborador (gestor)")
    @PatchMapping("/{id}/atribuicao")
    public OcorrenciaResponse atribuir(@PathVariable int id, @Valid @RequestBody AtribuirRequest req,
                                       @RequestAttribute("utilizador") Utilizador utilizador) {
        Permissoes.exigir(utilizador, Perfil.GESTOR);
        return GereOcorrencias.atribuir(id, req.colaboradorId());
    }

    @Operation(summary = "US8 - Passar a EM_TRATAMENTO (colaborador responsável)")
    @PatchMapping("/{id}/estado")
    public OcorrenciaResponse alterarEstado(@PathVariable int id, @Valid @RequestBody AlterarEstadoRequest req,
                                            @RequestAttribute("utilizador") Utilizador utilizador) {
        Permissoes.exigir(utilizador, Perfil.COLABORADOR);
        return GereOcorrencias.alterarEstado(id, utilizador, req.estado());
    }

    @Operation(summary = "US9 - Registar a intervenção e resolver (colaborador responsável)")
    @PatchMapping("/{id}/resolucao")
    public OcorrenciaResponse resolver(@PathVariable int id, @Valid @RequestBody ResolverRequest req,
                                       @RequestAttribute("utilizador") Utilizador utilizador) {
        Permissoes.exigir(utilizador, Perfil.COLABORADOR);
        return GereOcorrencias.resolver(id, utilizador, req.descricaoResolucao());
    }
}
