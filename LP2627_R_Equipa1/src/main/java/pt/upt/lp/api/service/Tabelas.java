package pt.upt.lp.api.service;

import java.util.List;
import java.util.Locale;

import org.hibernate.Session;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import pt.upt.lp.api.HibernateUtil;
import pt.upt.lp.api.dto.CatalogoResponse;
import pt.upt.lp.api.exception.ApiException;
import pt.upt.lp.api.model.Categoria;
import pt.upt.lp.api.model.Local;

/** Tabelas de apoio: categorias e locais (o gestor pode criar novas). */
public class Tabelas {

    // ================= CATEGORIAS =================
    public static List<CatalogoResponse> listarCategorias() {
        return HibernateUtil.ler(session -> ordenados(session, Categoria.class).stream()
                .map(c -> new CatalogoResponse(c.getId(), c.getNome()))
                .toList());
    }

    public static CatalogoResponse criarCategoria(String nome) {
        return HibernateUtil.escrever(session -> {
            String n = nome.trim();
            if (existeNome(session, Categoria.class, n)) {
                throw ApiException.regra("Já existe uma categoria com o nome '" + n + "'");
            }
            Categoria categoria = new Categoria(n);
            session.persist(categoria);
            return new CatalogoResponse(categoria.getId(), categoria.getNome());
        });
    }

    // ================= LOCAIS =================
    public static List<CatalogoResponse> listarLocais() {
        return HibernateUtil.ler(session -> ordenados(session, Local.class).stream()
                .map(l -> new CatalogoResponse(l.getId(), l.getNome()))
                .toList());
    }

    public static CatalogoResponse criarLocal(String nome) {
        return HibernateUtil.escrever(session -> {
            String n = nome.trim();
            if (existeNome(session, Local.class, n)) {
                throw ApiException.regra("Já existe um local com o nome '" + n + "'");
            }
            Local local = new Local(n);
            session.persist(local);
            return new CatalogoResponse(local.getId(), local.getNome());
        });
    }

    // ================= auxiliares (Criteria API) =================
    private static <T> List<T> ordenados(Session session, Class<T> tipo) {
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(tipo);
        Root<T> raiz = cq.from(tipo);
        cq.select(raiz).orderBy(cb.asc(raiz.get("nome")));
        return session.createQuery(cq).getResultList();
    }

    public static <T> boolean existeNome(Session session, Class<T> tipo, String nome) {
        CriteriaBuilder cb = session.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<T> raiz = cq.from(tipo);
        cq.select(cb.count(raiz))
          .where(cb.equal(cb.lower(raiz.<String>get("nome")), nome.toLowerCase(Locale.ROOT)));
        return session.createQuery(cq).getSingleResult() > 0;
    }
}
