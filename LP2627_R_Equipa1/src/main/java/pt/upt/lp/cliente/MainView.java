package pt.upt.lp.cliente;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Janela principal: os separadores dependem do perfil do utilizador autenticado. */
public class MainView {

    private final ApiClient api;
    private final JsonNode utilizador;
    private final Runnable terminarSessao;

    public MainView(ApiClient api, JsonNode utilizador, Runnable terminarSessao) {
        this.api = api;
        this.utilizador = utilizador;
        this.terminarSessao = terminarSessao;
    }

    public Parent construir() {
        String perfil = texto(utilizador, "perfil");

        Label saudacao = new Label("Olá, " + texto(utilizador, "nome") + " (" + perfil + ")");
        saudacao.setStyle("-fx-font-weight: bold;");
        Button sair = new Button("Terminar sessão");
        sair.setOnAction(e -> terminarSessao.run());
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(10, saudacao, espaco, sair);
        topo.setPadding(new Insets(10));

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        switch (perfil) {
            case "GESTOR" -> tabs.getTabs().addAll(tabTodas(), tabCatalogos());
            case "COLABORADOR" -> tabs.getTabs().addAll(tabNova(), tabMinhas(), tabAtribuidas());
            default -> tabs.getTabs().addAll(tabNova(), tabMinhas());
        }

        BorderPane raiz = new BorderPane();
        raiz.setTop(topo);
        raiz.setCenter(tabs);
        return raiz;
    }

    /** US2 - Registar ocorrência. */
    private Tab tabNova() {
        TextArea descricao = new TextArea();
        descricao.setPromptText("Descreva o problema (ex.: teclado partido)");
        descricao.setWrapText(true);
        descricao.setPrefRowCount(5);
        ComboBox<JsonNode> categoria = combo("/api/categorias", "Categoria");
        ComboBox<JsonNode> local = combo("/api/locais", "Local");
        Button registar = new Button("Registar ocorrência");

        registar.setOnAction(e -> {
            if (descricao.getText().isBlank() || categoria.getValue() == null || local.getValue() == null) {
                erro("Preencha a descrição, a categoria e o local.");
                return;
            }
            executar(() -> {
                Map<String, Object> corpo = Map.of(
                        "descricao", descricao.getText().trim(),
                        "categoriaId", categoria.getValue().path("id").asLong(),
                        "localId", local.getValue().path("id").asLong());
                JsonNode r = api.post("/api/ocorrencias", corpo);
                info("Ocorrência #" + r.path("id").asLong() + " registada com sucesso (estado: Reportada).");
                descricao.clear();
                categoria.setValue(null);
                local.setValue(null);
            });
        });
        return new Tab("Nova ocorrência", pagina(new Label("Descrição:"), descricao, categoria, local, registar));
    }

    /** US3 / US7 - As ocorrências que registei. */
    private Tab tabMinhas() {
        TableView<JsonNode> tabela = tabela("Ainda não registou nenhuma ocorrência.");
        TextArea detalhe = ligarDetalhe(tabela);
        Button atualizar = new Button("Atualizar");
        atualizar.setOnAction(e -> carregar(tabela, "/api/ocorrencias/minhas"));
        carregar(tabela, "/api/ocorrencias/minhas");
        return new Tab("As minhas ocorrências", pagina(atualizar, tabela, detalhe));
    }

    /** US6 / US8 / US9 - Ocorrências atribuídas ao colaborador. */
    private Tab tabAtribuidas() {
        final String caminho = "/api/ocorrencias/atribuidas";
        TableView<JsonNode> tabela = tabela("Não tem ocorrências atribuídas.");
        TextArea detalhe = ligarDetalhe(tabela);
        Button atualizar = new Button("Atualizar");
        Button iniciar = new Button("Iniciar tratamento");
        Button resolver = new Button("Resolver...");

        atualizar.setOnAction(e -> carregar(tabela, caminho));
        iniciar.setOnAction(e -> {
            JsonNode o = tabela.getSelectionModel().getSelectedItem();
            if (o == null) { erro("Selecione uma ocorrência."); return; }
            executar(() -> {
                api.patch("/api/ocorrencias/" + o.path("id").asLong() + "/estado", Map.of("estado", "EM_TRATAMENTO"));
                carregar(tabela, caminho);
            });
        });
        resolver.setOnAction(e -> {
            JsonNode o = tabela.getSelectionModel().getSelectedItem();
            if (o == null) { erro("Selecione uma ocorrência."); return; }
            pedirTexto("Resolver ocorrência", "Descreva a intervenção realizada").ifPresent(txt ->
                executar(() -> {
                    api.patch("/api/ocorrencias/" + o.path("id").asLong() + "/resolucao",
                            Map.of("descricaoResolucao", txt));
                    carregar(tabela, caminho);
                }));
        });
        carregar(tabela, caminho);
        return new Tab("Atribuídas a mim", pagina(new HBox(10, atualizar, iniciar, resolver), tabela, detalhe));
    }

    /** US4 / US5 / US10 - Gestor: todas as ocorrências, filtros, pesquisa e atribuição. */
    private Tab tabTodas() {
        TableView<JsonNode> tabela = tabela("Não foram encontradas ocorrências com os critérios indicados.");
        TextArea detalhe = ligarDetalhe(tabela);

        ComboBox<String> estado = new ComboBox<>();
        estado.getItems().addAll("REPORTADA", "EM_TRATAMENTO", "RESOLVIDA");
        estado.setPromptText("Estado");
        ComboBox<JsonNode> categoria = combo("/api/categorias", "Categoria");
        ComboBox<JsonNode> local = combo("/api/locais", "Local");
        TextField q = new TextField();
        q.setPromptText("Palavras-chave");
        Button pesquisar = new Button("Pesquisar");
        Button limpar = new Button("Limpar");
        Button atribuir = new Button("Atribuir a colaborador...");

        Runnable pesquisa = () -> {
            StringBuilder url = new StringBuilder("/api/ocorrencias?");
            if (estado.getValue() != null) url.append("estado=").append(estado.getValue()).append('&');
            if (categoria.getValue() != null) url.append("categoriaId=").append(categoria.getValue().path("id").asLong()).append('&');
            if (local.getValue() != null) url.append("localId=").append(local.getValue().path("id").asLong()).append('&');
            if (!q.getText().isBlank()) url.append("q=").append(URLEncoder.encode(q.getText().trim(), StandardCharsets.UTF_8));
            carregar(tabela, url.toString());
        };
        pesquisar.setOnAction(e -> pesquisa.run());
        q.setOnAction(e -> pesquisa.run());
        limpar.setOnAction(e -> {
            estado.setValue(null);
            categoria.setValue(null);
            local.setValue(null);
            q.clear();
            pesquisa.run();
        });
        atribuir.setOnAction(e -> {
            JsonNode o = tabela.getSelectionModel().getSelectedItem();
            if (o == null) { erro("Selecione uma ocorrência."); return; }
            executar(() -> {
                Map<String, Long> colaboradores = new LinkedHashMap<>();
                api.get("/api/utilizadores/colaboradores").forEach(c ->
                        colaboradores.put(texto(c, "nome") + " (" + texto(c, "email") + ")", c.path("id").asLong()));
                if (colaboradores.isEmpty()) { erro("Não existem colaboradores disponíveis."); return; }
                ChoiceDialog<String> dialogo = new ChoiceDialog<>(colaboradores.keySet().iterator().next(), colaboradores.keySet());
                dialogo.setTitle("Atribuir ocorrência");
                dialogo.setHeaderText("Selecione o colaborador responsável");
                dialogo.setContentText("Colaborador:");
                dialogo.showAndWait().ifPresent(escolha -> {
                    api.patch("/api/ocorrencias/" + o.path("id").asLong() + "/atribuicao",
                            Map.of("colaboradorId", colaboradores.get(escolha)));
                    pesquisa.run();
                });
            });
        });

        pesquisa.run();
        HBox filtros = new HBox(10, estado, categoria, local, q, pesquisar, limpar);
        return new Tab("Todas as ocorrências", pagina(filtros, tabela, new HBox(10, atribuir), detalhe));
    }

    /** Gestor: criar categorias e locais. */
    private Tab tabCatalogos() {
        TextField cat = new TextField();
        cat.setPromptText("Nova categoria");
        Button addCat = new Button("Adicionar categoria");
        addCat.setOnAction(e -> executar(() -> {
            api.post("/api/categorias", Map.of("nome", cat.getText().trim()));
            info("Categoria criada. Volte a abrir a sessão para a ver nas listas.");
            cat.clear();
        }));
        TextField loc = new TextField();
        loc.setPromptText("Novo local");
        Button addLoc = new Button("Adicionar local");
        addLoc.setOnAction(e -> executar(() -> {
            api.post("/api/locais", Map.of("nome", loc.getText().trim()));
            info("Local criado. Volte a abrir a sessão para o ver nas listas.");
            loc.clear();
        }));
        return new Tab("Categorias e locais", pagina(new HBox(10, cat, addCat), new HBox(10, loc, addLoc)));
    }

    private TableView<JsonNode> tabela(String mensagemVazia) {
        TableView<JsonNode> t = new TableView<>();
        t.getColumns().addAll(List.of(
                coluna("ID", "id", 50), coluna("Descrição", "descricao", 290),
                coluna("Categoria", "categoria", 130), coluna("Local", "local", 110),
                coluna("Registo", "dataRegisto", 125), coluna("Estado", "estado", 110),
                coluna("Reportada por", "reportadaPor", 120), coluna("Atribuída a", "atribuidaA", 120)));
        t.setPlaceholder(new Label(mensagemVazia));
        return t;
    }

    private TableColumn<JsonNode, String> coluna(String titulo, String campo, double largura) {
        TableColumn<JsonNode, String> c = new TableColumn<>(titulo);
        c.setCellValueFactory(d -> new SimpleStringProperty(formatar(texto(d.getValue(), campo))));
        c.setPrefWidth(largura);
        return c;
    }

    /** Ao selecionar uma linha, vai buscar o detalhe à API (GET /api/ocorrencias/{id}). */
    private TextArea ligarDetalhe(TableView<JsonNode> tabela) {
        TextArea area = new TextArea();
        area.setEditable(false);
        area.setPrefRowCount(8);
        tabela.getSelectionModel().selectedItemProperty().addListener((obs, antes, o) -> {
            if (o == null) { area.clear(); return; }
            try {
                area.setText(detalhe(api.get("/api/ocorrencias/" + o.path("id").asLong())));
            } catch (ApiClient.ClienteException ex) {
                area.setText(ex.getMessage());
            }
        });
        return area;
    }

    private String detalhe(JsonNode o) {
        StringBuilder sb = new StringBuilder();
        sb.append("Ocorrência #").append(o.path("id").asLong()).append('\n');
        sb.append("Descrição: ").append(texto(o, "descricao")).append('\n');
        sb.append("Categoria: ").append(texto(o, "categoria")).append("   Local: ").append(texto(o, "local")).append('\n');
        sb.append("Estado: ").append(formatar(texto(o, "estado"))).append('\n');
        sb.append("Registada em: ").append(formatar(texto(o, "dataRegisto")))
          .append(" por ").append(texto(o, "reportadaPor")).append('\n');
        if (!texto(o, "atribuidaA").isEmpty()) {
            sb.append("Atribuída a: ").append(texto(o, "atribuidaA"))
              .append(" em ").append(formatar(texto(o, "dataAtribuicao"))).append('\n');
        }
        sb.append("Última alteração: ").append(formatar(texto(o, "dataUltimaAlteracao"))).append('\n');
        if (!texto(o, "descricaoResolucao").isEmpty()) {
            sb.append("Resolução: ").append(texto(o, "descricaoResolucao")).append('\n');
            sb.append("Resolvida por ").append(texto(o, "resolvidaPor"))
              .append(" em ").append(formatar(texto(o, "dataResolucao"))).append('\n');
        }
        return sb.toString();
    }

    private ComboBox<JsonNode> combo(String caminho, String prompt) {
        ComboBox<JsonNode> cb = new ComboBox<>();
        cb.setPromptText(prompt);
        cb.setConverter(new StringConverter<>() {
            @Override public String toString(JsonNode n) { return n == null ? "" : texto(n, "nome"); }
            @Override public JsonNode fromString(String s) { return null; }
        });
        executar(() -> cb.getItems().setAll(lista(api.get(caminho))));
        return cb;
    }

    private Optional<String> pedirTexto(String titulo, String cabecalho) {
        Dialog<String> d = new Dialog<>();
        d.setTitle(titulo);
        d.setHeaderText(cabecalho);
        TextArea ta = new TextArea();
        ta.setWrapText(true);
        ta.setPrefRowCount(5);
        d.getDialogPane().setContent(ta);
        d.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        d.setResultConverter(b -> b == ButtonType.OK ? ta.getText() : null);
        return d.showAndWait();
    }

    private VBox pagina(Node... filhos) {
        VBox v = new VBox(10, filhos);
        v.setPadding(new Insets(10));
        for (Node n : filhos) {
            if (n instanceof TableView) VBox.setVgrow(n, Priority.ALWAYS);
        }
        return v;
    }

    private void carregar(TableView<JsonNode> tabela, String caminho) {
        executar(() -> tabela.getItems().setAll(lista(api.get(caminho))));
    }

    private void executar(Runnable acao) {
        try {
            acao.run();
        } catch (ApiClient.ClienteException e) {
            erro(e.getMessage());
        }
    }

    private void erro(String mensagem) { new Alert(Alert.AlertType.ERROR, mensagem).showAndWait(); }
    private void info(String mensagem) { new Alert(Alert.AlertType.INFORMATION, mensagem).showAndWait(); }

    private static List<JsonNode> lista(JsonNode array) {
        List<JsonNode> l = new ArrayList<>();
        array.forEach(l::add);
        return l;
    }

    private static String texto(JsonNode n, String campo) {
        JsonNode v = n.get(campo);
        return (v == null || v.isNull()) ? "" : v.asText();
    }

    /** "2026-12-09T10:15:30.1" -> "2026-12-09 10:15"; "EM_TRATAMENTO" -> "EM TRATAMENTO". */
    private static String formatar(String s) {
        if (s.length() >= 16 && s.charAt(10) == 'T') {
            return s.substring(0, 16).replace('T', ' ');
        }
        return s.replace('_', ' ');
    }
}
