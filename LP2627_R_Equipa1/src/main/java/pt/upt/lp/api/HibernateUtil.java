package pt.upt.lp.api;

import java.util.function.Function;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    // Nos testes usa-se -Dhibernate.cfg=hibernate-test.cfg.xml (base de dados em memória)
    private static final SessionFactory sessionFactory =
            new Configuration()
                    .configure(System.getProperty("hibernate.cfg", "hibernate.cfg.xml"))
                    .buildSessionFactory();

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    /** Executa uma consulta numa sessão que é fechada no fim. */
    public static <T> T ler(Function<Session, T> acao) {
        try (Session session = sessionFactory.openSession()) {
            return acao.apply(session);
        }
    }

    /** Executa uma escrita numa transação (commit no fim, rollback se houver erro). */
    public static <T> T escrever(Function<Session, T> acao) {
        Session session = sessionFactory.openSession();
        Transaction transaction = session.beginTransaction();
        try {
            T resultado = acao.apply(session);
            transaction.commit();
            return resultado;
        } catch (RuntimeException e) {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }

    public static void shutdown() {
        sessionFactory.close();
    }
}
