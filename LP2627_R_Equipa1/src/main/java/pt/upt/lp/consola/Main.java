package pt.upt.lp.consola;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

import pt.upt.lp.api.HibernateUtil;
import pt.upt.lp.api.dto.CatalogoResponse;
import pt.upt.lp.api.dto.CriarOcorrenciaRequest;
import pt.upt.lp.api.dto.OcorrenciaResponse;
import pt.upt.lp.api.dto.UtilizadorResponse;
import pt.upt.lp.api.model.Estado;
import pt.upt.lp.api.model.Perfil;
import pt.upt.lp.api.model.Utilizador;
import pt.upt.lp.api.service.GereOcorrencias;
import pt.upt.lp.api.service.GereUtilizadores;
import pt.upt.lp.api.service.Tabelas;

/**
 * Menu interativo na consola. Começa com a base de dados vazia: és tu que crias
 * os utilizadores, as categorias, os locais e as ocorrências.
 * (Usa as mesmas classes Gere* da API REST.)
 */
public class Main {

    private static final Scanner in = new Scanner(System.in);
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static void main(String[] args) {
        banner();
        int op;
        do {
            System.out.println("\n--- MENU INICIAL ---");
            System.out.println("1 - Iniciar sessão");
            System.out.println("2 - Criar utilizador");
            System.out.println("0 - Sair");
            op = lerInt("Opção: ");
            try {
                switch (op) {
                    case 1 -> iniciarSessao();
                    case 2 -> criarUtilizador(true);
                    case 0 -> System.out.println("Programa terminado!");
                    default -> System.out.println("Opção inválida!");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (op != 0);
        HibernateUtil.shutdown();
    }

    private static void banner() {
        System.out.println("███████╗██╗███████╗████████╗███████╗███╗   ███╗ █████╗ ");
        System.out.println("██╔════╝██║██╔════╝╚══██╔══╝██╔════╝████╗ ████║██╔══██╗");
        System.out.println("███████╗██║███████╗   ██║   █████╗  ██╔████╔██║███████║");
        System.out.println("╚════██║██║╚════██║   ██║   ██╔══╝  ██║╚██╔╝██║██╔══██║");
        System.out.println("███████║██║███████║   ██║   ███████╗██║ ╚═╝ ██║██║  ██║");
        System.out.println("╚══════╝╚═╝╚══════╝   ╚═╝   ╚══════╝╚═╝     ╚═╝╚═╝  ╚═╝");
        System.out.println();
        System.out.println(" ██████╗  ██████╗ ██████╗ ██████╗ ██████╗ ███████╗███╗   ██╗ ██████╗██╗ █████╗ ███████╗");
        System.out.println("██╔═══██╗██╔════╝██╔═══██╗██╔══██╗██╔══██╗██╔════╝████╗  ██║██╔════╝██║██╔══██╗██╔════╝");
        System.out.println("██║   ██║██║     ██║   ██║██████╔╝██████╔╝█████╗  ██╔██╗ ██║██║     ██║███████║███████╗");
        System.out.println("██║   ██║██║     ██║   ██║██╔══██╗██╔══██╗██╔══╝  ██║╚██╗██║██║     ██║██╔══██║╚════██║");
        System.out.println("╚██████╔╝╚██████╗╚██████╔╝██║  ██║██║  ██║███████╗██║ ╚████║╚██████╗██║██║  ██║███████║");
        System.out.println(" ╚═════╝  ╚═════╝ ╚═════╝ ╚═╝  ╚═╝╚═╝  ╚═╝╚══════╝╚═╝  ╚═══╝ ╚═════╝╚═╝╚═╝  ╚═╝╚══════╝");
        System.out.println();
        System.out.println("██╗   ██╗██████╗ ████████╗");
        System.out.println("██║   ██║██╔══██╗╚══██╔══╝");
        System.out.println("██║   ██║██████╔╝   ██║   ");
        System.out.println("██║   ██║██╔═══╝    ██║   ");
        System.out.println("╚██████╔╝██║        ╚═╝   ");
        System.out.println(" ╚═════╝ ╚═╝              ");
        System.out.println("\n=======================================================");
        System.out.println("              SISTEMA DE OCORRÊNCIAS UPT");
        System.out.println("=======================================================\n");
        System.out.println("                 ELEMENTOS DO GRUPO\n");
        System.out.println("53841 - Afonso Dias");
        System.out.println("54325 - Tiago Organista");
        System.out.println("\n=======================================================\n");
    }
    // ================= US1 - autenticar =================
    private static void iniciarSessao() {
        String email = lerTexto("Email: ");
        String password = lerTexto("Palavra-passe: ");
        Utilizador u = GereUtilizadores.autenticar(email, password);
        if (u == null) {
            System.out.println("Credenciais inválidas.");
            return;
        }
        System.out.println("Bem-vindo, " + u.getNome() + " (" + u.getPerfil() + ")");
        switch (u.getPerfil()) {
            case GESTOR -> menuGestor(u);
            case COLABORADOR -> menuColaborador(u);
            default -> menuEstudante(u);
        }
    }

    private static void criarUtilizador(boolean escolherPerfil) {
        System.out.println("O perfil é identificado pelo email:");
        System.out.println("  @alunos.upt.pt -> Estudante | @upt.pt -> Colaborador | @admin.upt.pt -> Gestor");
        String nome = lerTexto("Nome: ");
        String email = lerTexto("Email: ");
        String password = lerTexto("Palavra-passe: ");
        UtilizadorResponse r = GereUtilizadores.criar(nome, email, password);
        System.out.println("Utilizador criado: " + r.nome() + " (" + r.perfil() + ")");
    }

    // ================= ESTUDANTE =================
    private static void menuEstudante(Utilizador u) {
        int op;
        do {
            System.out.println("\n--- ESTUDANTE: " + u.getNome() + " ---");
            System.out.println("1 - Registar ocorrência");
            System.out.println("2 - As minhas ocorrências");
            System.out.println("0 - Terminar sessão");
            op = lerInt("Opção: ");
            try {
                switch (op) {
                    case 1 -> registarOcorrencia(u);
                    case 2 -> minhas(u);
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (op != 0);
    }

    // ================= COLABORADOR =================
    private static void menuColaborador(Utilizador u) {
        int op;
        do {
            System.out.println("\n--- COLABORADOR: " + u.getNome() + " ---");
            System.out.println("1 - Registar ocorrência");
            System.out.println("2 - As minhas ocorrências (que registei)");
            System.out.println("3 - Ocorrências atribuídas a mim");
            System.out.println("4 - Passar uma ocorrência a 'Em tratamento'");
            System.out.println("5 - Registar intervenção e resolver");
            System.out.println("0 - Terminar sessão");
            op = lerInt("Opção: ");
            try {
                switch (op) {
                    case 1 -> registarOcorrencia(u);
                    case 2 -> minhas(u);
                    case 3 -> listar(GereOcorrencias.atribuidas(u));
                    case 4 -> {
                        int id = lerInt("Id da ocorrência: ");
                        mostrar(GereOcorrencias.alterarEstado(id, u, Estado.EM_TRATAMENTO));
                    }
                    case 5 -> {
                        int id = lerInt("Id da ocorrência: ");
                        String desc = lerTexto("Descrição da intervenção: ");
                        if (desc.isBlank()) {
                            System.out.println("A descrição da intervenção é obrigatória.");
                        } else {
                            mostrar(GereOcorrencias.resolver(id, u, desc));
                        }
                    }
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (op != 0);
    }

    // ================= GESTOR =================
    private static void menuGestor(Utilizador u) {
        int op;
        do {
            System.out.println("\n--- GESTOR: " + u.getNome() + " ---");
            System.out.println("1 - Ver todas as ocorrências");
            System.out.println("2 - Pesquisar por palavras-chave");
            System.out.println("3 - Filtrar por estado");
            System.out.println("4 - Ver detalhe de uma ocorrência");
            System.out.println("5 - Atribuir ocorrência a um colaborador");
            System.out.println("6 - Criar categoria");
            System.out.println("7 - Criar local");
            System.out.println("8 - Criar utilizador");
            System.out.println("9 - Listar categorias e locais");
            System.out.println("10 - Listar utilizadores");
            System.out.println("11 - Eliminar utilizador");
            System.out.println("0 - Terminar sessão");
            op = lerInt("Opção: ");
            try {
                switch (op) {
                    case 1 -> listar(GereOcorrencias.pesquisar(null, null, null, null));
                    case 2 -> {
                        String q = lerTexto("Palavras-chave: ");
                        List<OcorrenciaResponse> r = GereOcorrencias.pesquisar(null, null, null, q);
                        if (r.isEmpty()) {
                            System.out.println("Não foram encontradas ocorrências para essa pesquisa.");
                        } else {
                            listar(r);
                        }
                    }
                    case 3 -> {
                        System.out.println("1 - Reportada, 2 - Em tratamento, 3 - Resolvida");
                        int e = lerInt("Estado: ");
                        Estado estado = switch (e) {
                            case 1 -> Estado.REPORTADA;
                            case 2 -> Estado.EM_TRATAMENTO;
                            case 3 -> Estado.RESOLVIDA;
                            default -> null;
                        };
                        if (estado == null) {
                            System.out.println("Estado inválido.");
                        } else {
                            listar(GereOcorrencias.pesquisar(estado, null, null, null));
                        }
                    }
                    case 4 -> mostrar(GereOcorrencias.detalhe(lerInt("Id da ocorrência: "), u));
                    case 5 -> atribuir();
                    case 6 -> System.out.println("Categoria criada: "
                            + Tabelas.criarCategoria(lerTexto("Nome da categoria: ")).nome());
                    case 7 -> System.out.println("Local criado: "
                            + Tabelas.criarLocal(lerTexto("Nome do local: ")).nome());
                    case 8 -> criarUtilizador(true);
                    case 9 -> {
                        System.out.println("Categorias:");
                        Tabelas.listarCategorias().forEach(c -> System.out.println("  " + c.id() + " - " + c.nome()));
                        System.out.println("Locais:");
                        Tabelas.listarLocais().forEach(l -> System.out.println("  " + l.id() + " - " + l.nome()));
                    }
                    case 10 -> GereUtilizadores.listar().forEach(x ->
                    System.out.println("  " + x.id() + " - " + x.nome() + " | " + x.email() + " | " + x.perfil()));
                    case 11 -> {
                	GereUtilizadores.listar().forEach(x ->
                        	System.out.println("  " + x.id() + " - " + x.nome() + " | " + x.email() + " | " + x.perfil()));
                	int id = lerInt("Id do utilizador a eliminar (0 = cancelar): ");
                	if (id > 0) {
                    	String confirma = lerTexto("Tem a certeza? (s/n): ");
                    	if (confirma.equalsIgnoreCase("s")) {
                        	GereUtilizadores.eliminar(u, id);
                        	System.out.println("Utilizador eliminado.");
                    	} else {
                        	System.out.println("Operação cancelada.");
                    	}
                	}
            	}
                    case 0 -> { }
                    default -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }
        } while (op != 0);
    }

    private static void atribuir() {
        List<UtilizadorResponse> colaboradores = GereUtilizadores.colaboradores();
        if (colaboradores.isEmpty()) {
            System.out.println("Ainda não existem colaboradores. Cria um utilizador com perfil Colaborador.");
            return;
        }
        int id = lerInt("Id da ocorrência: ");
        System.out.println("Colaboradores:");
        colaboradores.forEach(c -> System.out.println("  " + c.id() + " - " + c.nome()));
        int colab = lerInt("Id do colaborador: ");
        mostrar(GereOcorrencias.atribuir(id, colab));
        System.out.println("Atribuição guardada.");
    }

    // ================= US2 / US3 / US7 =================
    private static void registarOcorrencia(Utilizador u) {
        List<CatalogoResponse> categorias = Tabelas.listarCategorias();
        List<CatalogoResponse> locais = Tabelas.listarLocais();
        if (categorias.isEmpty() || locais.isEmpty()) {
            System.out.println("Ainda não há categorias/locais. Pede ao gestor para os criar.");
            return;
        }
        String descricao = lerTexto("Descrição: ");
        System.out.println("Categorias:");
        categorias.forEach(c -> System.out.println("  " + c.id() + " - " + c.nome()));
        int categoriaId = lerInt("Id da categoria: ");
        System.out.println("Locais:");
        locais.forEach(l -> System.out.println("  " + l.id() + " - " + l.nome()));
        int localId = lerInt("Id do local: ");
        if (descricao.isBlank()) {
            System.out.println("A descrição é obrigatória.");
            return;
        }
        OcorrenciaResponse r = GereOcorrencias.registar(u, new CriarOcorrenciaRequest(descricao, categoriaId, localId));
        System.out.println("Ocorrência registada com sucesso (estado: Reportada).");
        mostrar(r);
    }

    private static void minhas(Utilizador u) {
        List<OcorrenciaResponse> lista = GereOcorrencias.minhas(u);
        listar(lista);
        if (!lista.isEmpty()) {
            int id = lerInt("Id para ver o detalhe (0 = voltar): ");
            if (id != 0) {
                mostrar(GereOcorrencias.detalhe(id, u));
            }
        }
    }

    // ================= apresentação =================
    private static void listar(List<OcorrenciaResponse> lista) {
        if (lista.isEmpty()) {
            System.out.println("(sem ocorrências)");
            return;
        }
        for (OcorrenciaResponse o : lista) {
            System.out.printf("#%d | %s | %s | %s | %s | %s%n", o.id(), o.descricao(), o.categoria(),
                    o.local(), o.dataRegisto().format(DATA), o.estado());
        }
    }

    private static void mostrar(OcorrenciaResponse o) {
        System.out.println("-----------------------------");
        System.out.println("Ocorrência #" + o.id());
        System.out.println("Descrição:   " + o.descricao());
        System.out.println("Categoria:   " + o.categoria());
        System.out.println("Local:       " + o.local());
        System.out.println("Estado:      " + o.estado());
        System.out.println("Registada:   " + o.dataRegisto().format(DATA) + " por " + o.reportadaPor());
        if (o.atribuidaA() != null) {
            System.out.println("Atribuída a: " + o.atribuidaA()
                    + (o.dataAtribuicao() != null ? " em " + o.dataAtribuicao().format(DATA) : ""));
        }
        if (o.dataResolucao() != null) {
            System.out.println("Resolvida:   " + o.dataResolucao().format(DATA) + " por " + o.resolvidaPor());
            System.out.println("Intervenção: " + o.descricaoResolucao());
        }
        System.out.println("-----------------------------");
    }

    // ================= leitura =================
    private static String lerTexto(String pergunta) {
        System.out.print(pergunta);
        return in.nextLine().trim();
    }

    private static int lerInt(String pergunta) {
        System.out.print(pergunta);
        try {
            return Integer.parseInt(in.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
