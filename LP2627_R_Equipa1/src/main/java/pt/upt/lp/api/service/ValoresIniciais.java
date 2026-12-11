package pt.upt.lp.api.service;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import pt.upt.lp.api.HibernateUtil;
import pt.upt.lp.api.model.Categoria;
import pt.upt.lp.api.model.Local;
import pt.upt.lp.api.model.Perfil;
import pt.upt.lp.api.model.Utilizador;

/** Dados iniciais: utilizadores de teste, categorias e locais (só cria o que ainda não existe). */
@Component
public class ValoresIniciais implements CommandLineRunner {

    @Override
    public void run(String... args) {
        criar();
    }

    public static void criar() {
        HibernateUtil.escrever(session -> {
            Long total = session.createQuery("SELECT COUNT(u) FROM Utilizador u", Long.class)
                    .getSingleResult();
            if (total == 0) {
                session.persist(utilizador("Gestor UPT", "gestor@upt.pt", "gestor123", Perfil.GESTOR));
                session.persist(utilizador("Colaborador Um", "colab1@upt.pt", "colab123", Perfil.COLABORADOR));
                session.persist(utilizador("Colaborador Dois", "colab2@upt.pt", "colab123", Perfil.COLABORADOR));
                session.persist(utilizador("Estudante Um", "aluno1@upt.pt", "aluno123", Perfil.ESTUDANTE));
                session.persist(utilizador("Estudante Dois", "aluno2@upt.pt", "aluno123", Perfil.ESTUDANTE));
            }
            for (String nome : List.of("Equipamento informático", "Mobiliário", "Canalização",
                    "Eletricidade", "Limpeza", "Vidros e janelas")) {
                if (!Tabelas.existeNome(session, Categoria.class, nome)) {
                    session.persist(new Categoria(nome));
                }
            }
            for (String nome : List.of("Sala 414", "Laboratório 1", "Biblioteca", "Cantina", "Átrio principal")) {
                if (!Tabelas.existeNome(session, Local.class, nome)) {
                    session.persist(new Local(nome));
                }
            }
            return null;
        });
    }

    private static Utilizador utilizador(String nome, String email, String password, Perfil perfil) {
        return new Utilizador(nome, email, GereUtilizadores.hash(password), perfil);
    }
}
