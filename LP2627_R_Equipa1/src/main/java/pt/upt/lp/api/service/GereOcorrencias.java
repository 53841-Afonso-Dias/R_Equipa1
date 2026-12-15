package pt.upt.lp.api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.hibernate.Session;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import pt.upt.lp.api.HibernateUtil;
import pt.upt.lp.api.dto.CriarOcorrenciaRequest;
import pt.upt.lp.api.dto.OcorrenciaResponse;
import pt.upt.lp.api.exception.ApiException;
import pt.upt.lp.api.model.Categoria;
import pt.upt.lp.api.model.Estado;
import pt.upt.lp.api.model.Local;
import pt.upt.lp.api.model.Ocorrencia;
import pt.upt.lp.api.model.Perfil;
import pt.upt.lp.api.model.Utilizador;

/**
 * Regras de negócio das ocorrências.
 * Máquina de estados: REPORTADA -> EM_TRATAMENTO -> RESOLVIDA.
 */
public class GereOcorrencias {

    // US2 - Registar ocorrência
    public static OcorrenciaResponse registar(Utilizador autor, CriarOcorrenciaRequest req) {
        return HibernateUtil.escrever(session -> {
            Utilizador reportadaPor = session.get(Utilizador.class, autor.getId());
            Categoria categoria = session.get(Categoria.class, req.categoriaId());
            if (categoria == null) {
                throw ApiException.naoEncontrado("Categoria não encontrada");
            }
            Local local = session.get(Local.class, req.localId());
            if (local == null) {
                throw ApiException.naoEncontrado("Local não encontrado");
            }
            Ocorrencia ocorrencia = new Ocorrencia(req.descricao().trim(), categoria, local, reportadaPor);
            session.persist(ocorrencia);
            return OcorrenciaResponse.de(ocorrencia);
        });
    }

    // US3 / US7 - Consultar as ocorrências que o utilizador registou
    public static List<OcorrenciaResponse> minhas(Utilizador utilizador) {
        return HibernateUtil.ler(session -> session.createQuery(
                "FROM Ocorrencia o WHERE o.reportadaPor.id = :id ORDER BY o.dataRegisto DESC", Ocorrencia.class)
                .setParameter("id", utilizador.getId())
                .getResultList()
                .stream()
                .map(OcorrenciaResponse::de)
                .toList());
    }

    // US6 - Colaborador consulta as ocorrências que lhe foram atribuídas
    public static List<OcorrenciaResponse> atribuidas(Utilizador colaborador) {
        return HibernateUtil.ler(session -> session.createQuery(
                "FROM Ocorrencia o WHERE o.atribuidaA.id = :id ORDER BY o.dataRegisto DESC", Ocorrencia.class)
                .setParameter("id", colaborador.getId())
                .getResultList()
                .stream()
                .map(OcorrenciaResponse::de)
                .toList());
    }

    // US4 / US10 - Gestor consulta todas, com filtros combináveis e pesquisa por palavras-chave
    public static List<OcorrenciaResponse> pesquisar(Estado estado, Integer categoriaId,
                                                     Integer localId, String palavras) {
        return HibernateUtil.ler(session -> {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Ocorrencia> cq = cb.createQuery(Ocorrencia.class);
            Root<Ocorrencia> o = cq.from(Ocorrencia.class);

            List<Predicate> filtros = new ArrayList<>();
            if (estado != null) {
                filtros.add(cb.equal(o.get("estado"), estado));
            }
            if (categoriaId != null) {
                filtros.add(cb.equal(o.get("categoria").get("id"), categoriaId));
            }
            if (localId != null) {
                filtros.add(cb.equal(o.get("local").get("id"), localId));
            }
            if (palavras != null && !palavras.isBlank()) {
                String like = "%" + palavras.trim().toLowerCase(Locale.ROOT) + "%";
                filtros.add(cb.or(
                        cb.like(cb.lower(o.<String>get("descricao")), like),
                        cb.like(cb.lower(o.get("categoria").<String>get("nome")), like),
                        cb.like(cb.lower(o.get("local").<String>get("nome")), like)));
            }
            cq.select(o)
              .where(filtros.toArray(new Predicate[0]))
              .orderBy(cb.desc(o.get("dataRegisto")));

            return session.createQuery(cq).getResultList().stream()
                    .map(OcorrenciaResponse::de)
                    .toList();
        });
    }

    // Detalhe: gestor, autor ou colaborador responsável
    public static OcorrenciaResponse detalhe(int id, Utilizador utilizador) {
        return HibernateUtil.ler(session -> {
            Ocorrencia o = obter(session, id);
            boolean gestor = utilizador.getPerfil() == Perfil.GESTOR;
            boolean autor = o.getReportadaPor().getId() == utilizador.getId();
            boolean responsavel = o.getAtribuidaA() != null
                    && o.getAtribuidaA().getId() == utilizador.getId();
            if (!(gestor || autor || responsavel)) {
                throw ApiException.proibido("Não tem permissão para consultar esta ocorrência");
            }
            return OcorrenciaResponse.de(o);
        });
    }

    // US5 - Gestor atribui (ou reatribui) a um colaborador
    public static OcorrenciaResponse atribuir(int id, int colaboradorId) {
        return HibernateUtil.escrever(session -> {
            Ocorrencia o = obter(session, id);
            if (o.getEstado() == Estado.RESOLVIDA) {
                throw ApiException.regra("Não é possível atribuir uma ocorrência já resolvida");
            }
            Utilizador colaborador = session.get(Utilizador.class, colaboradorId);
            if (colaborador == null) {
                throw ApiException.naoEncontrado("Colaborador não encontrado");
            }
            if (colaborador.getPerfil() != Perfil.COLABORADOR) {
                throw ApiException.pedidoInvalido("O utilizador selecionado não tem o perfil de colaborador");
            }
            o.atribuir(colaborador);
            return OcorrenciaResponse.de(o);
        });
    }

    // US8 - Colaborador responsável passa a EM_TRATAMENTO
    public static OcorrenciaResponse alterarEstado(int id, Utilizador colaborador, Estado novo) {
        return HibernateUtil.escrever(session -> {
            Ocorrencia o = obter(session, id);
            verificarResponsavel(o, colaborador);
            if (novo == Estado.RESOLVIDA) {
                throw ApiException.pedidoInvalido(
                        "Para resolver, use /resolucao e indique a descrição da intervenção realizada");
            }
            if (novo != Estado.EM_TRATAMENTO || o.getEstado() != Estado.REPORTADA) {
                throw ApiException.regra("Transição inválida: " + o.getEstado() + " -> " + novo);
            }
            o.iniciarTratamento();
            return OcorrenciaResponse.de(o);
        });
    }

    // US9 - Registar a intervenção e passar a RESOLVIDA
    public static OcorrenciaResponse resolver(int id, Utilizador colaborador, String descricaoResolucao) {
        return HibernateUtil.escrever(session -> {
            Ocorrencia o = obter(session, id);
            verificarResponsavel(o, colaborador);
            if (o.getEstado() != Estado.EM_TRATAMENTO) {
                throw ApiException.regra("A ocorrência tem de estar 'Em tratamento' para ser resolvida (estado atual: "
                        + o.getEstado() + ")");
            }
            Utilizador resolvidaPor = session.get(Utilizador.class, colaborador.getId());
            o.resolver(resolvidaPor, descricaoResolucao.trim());
            return OcorrenciaResponse.de(o);
        });
    }

    // ---------- auxiliares ----------
    private static Ocorrencia obter(Session session, int id) {
        Ocorrencia o = session.get(Ocorrencia.class, id);
        if (o == null) {
            throw ApiException.naoEncontrado("Ocorrência " + id + " não encontrada");
        }
        return o;
    }

    private static void verificarResponsavel(Ocorrencia o, Utilizador colaborador) {
        if (o.getAtribuidaA() == null || o.getAtribuidaA().getId() != colaborador.getId()) {
            throw ApiException.proibido("Apenas o colaborador responsável pode alterar esta ocorrência");
        }
    }
}
