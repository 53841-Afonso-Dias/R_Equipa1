package pt.upt.lp.api.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

import pt.upt.lp.api.HibernateUtil;
import pt.upt.lp.api.dto.UtilizadorResponse;
import pt.upt.lp.api.exception.ApiException;
import pt.upt.lp.api.model.Perfil;
import pt.upt.lp.api.model.Utilizador;

public class GereUtilizadores {

    /** US1 - Valida as credenciais. Devolve o utilizador ou null se forem inválidas. */
    public static Utilizador autenticar(String email, String password) {
        return HibernateUtil.ler(session -> {
            Utilizador u = session.createQuery(
                    "FROM Utilizador WHERE email = :email", Utilizador.class)
            		.setParameter("email", email.trim().toLowerCase())
                    .uniqueResult();
            if (u != null && u.getPassword().equals(hash(password))) {
                return u;
            }
            return null;
        });
    }

    /** US5 - Lista de colaboradores disponíveis para atribuição. */
    public static List<UtilizadorResponse> colaboradores() {
        return HibernateUtil.ler(session -> session.createQuery(
                "FROM Utilizador WHERE perfil = :perfil ORDER BY nome", Utilizador.class)
                .setParameter("perfil", Perfil.COLABORADOR)
                .getResultList()
                .stream()
                .map(UtilizadorResponse::de)
                .toList());
    }

    /** O perfil é decidido pelo domínio do email. */
    public static Perfil perfilPorEmail(String email) {
        String e = email.trim().toLowerCase();
        if (e.endsWith("@alunos.upt.pt")) {
            return Perfil.ESTUDANTE;
        }
        if (e.endsWith("@admin.upt.pt")) {
            return Perfil.GESTOR;
        }
        if (e.endsWith("@upt.pt")) {
            return Perfil.COLABORADOR;
        }
        throw ApiException.pedidoInvalido(
                "Email inválido. Use @alunos.upt.pt (estudante), @upt.pt (colaborador) ou @admin.upt.pt (gestor)");
    }

    /** Cria um utilizador (palavra-passe com hash); o perfil é identificado pelo email. */
    public static UtilizadorResponse criar(String nome, String email, String password) {
        if (nome == null || nome.isBlank() || email == null || email.isBlank()
                || password == null || password.isBlank()) {
            throw ApiException.pedidoInvalido("Nome, email e palavra-passe são obrigatórios");
        }
        Perfil perfil = perfilPorEmail(email);
        String emailLimpo = email.trim().toLowerCase();
        return HibernateUtil.escrever(session -> {
            Long existe = session.createQuery(
                    "SELECT COUNT(u) FROM Utilizador u WHERE u.email = :email", Long.class)
                    .setParameter("email", emailLimpo)
                    .getSingleResult();
            if (existe > 0) {
                throw ApiException.regra("Já existe um utilizador com o email " + emailLimpo);
            }
            Utilizador u = new Utilizador(nome.trim(), emailLimpo, hash(password), perfil);
            session.persist(u);
            return UtilizadorResponse.de(u);
        });
    }
    
    /** Lista todos os utilizadores (para o gestor escolher quem eliminar). */
    public static List<UtilizadorResponse> listar() {
        return HibernateUtil.ler(session -> session.createQuery(
                "FROM Utilizador ORDER BY perfil, nome", Utilizador.class)
                .getResultList()
                .stream()
                .map(UtilizadorResponse::de)
                .toList());
    }

    /** Só o gestor pode eliminar. Não elimina a própria conta nem quem tenha ocorrências associadas. */
    public static void eliminar(Utilizador gestor, int id) {
        Permissoes.exigir(gestor, Perfil.GESTOR);
        if (gestor.getId() == id) {
            throw ApiException.regra("Não pode eliminar a sua própria conta");
        }
        HibernateUtil.escrever(session -> {
            Utilizador u = session.get(Utilizador.class, id);
            if (u == null) {
                throw ApiException.naoEncontrado("Utilizador " + id + " não encontrado");
            }
            Long associadas = session.createQuery(
                    "SELECT COUNT(o) FROM Ocorrencia o WHERE o.reportadaPor.id = :id "
                    + "OR o.atribuidaA.id = :id OR o.resolvidaPor.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (associadas > 0) {
                throw ApiException.regra("Não é possível eliminar: o utilizador tem "
                        + associadas + " ocorrência(s) associada(s)");
            }
            session.remove(u);
            return null;
        });
    }

    public static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
