package pt.upt.lp.cliente;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private Stage stage;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Gestão de Ocorrências - UPT");
        mostrarLogin();
        stage.show();
    }

    private void mostrarLogin() {
        ApiClient api = new ApiClient();

        Label titulo = new Label("Gestão de Ocorrências UPT");
        titulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        TextField email = new TextField();
        email.setPromptText("Email");
        PasswordField password = new PasswordField();
        password.setPromptText("Palavra-passe");
        Label mensagem = new Label();
        mensagem.setStyle("-fx-text-fill: #b00020;");
        mensagem.setWrapText(true);
        Button entrar = new Button("Entrar");
        entrar.setDefaultButton(true);

        entrar.setOnAction(e -> {
            if (email.getText().isBlank() || password.getText().isEmpty()) {
                mensagem.setText("Introduza o email e a palavra-passe.");
                return;
            }
            try {
                api.definirCredenciais(email.getText().trim(), password.getText());
                JsonNode utilizador = api.post("/api/auth/login", null);
                mostrarPrincipal(api, utilizador);
            } catch (ApiClient.ClienteException ex) {
                mensagem.setText(ex.getMessage());
            }
        });

        VBox caixa = new VBox(12, titulo, email, password, entrar, mensagem);
        caixa.setAlignment(Pos.CENTER);
        caixa.setPadding(new Insets(30));
        caixa.setMaxWidth(320);
        VBox raiz = new VBox(caixa);
        raiz.setAlignment(Pos.CENTER);
        stage.setScene(new Scene(raiz, 480, 360));
    }

    private void mostrarPrincipal(ApiClient api, JsonNode utilizador) {
        MainView vista = new MainView(api, utilizador, this::mostrarLogin);
        stage.setScene(new Scene(vista.construir(), 1050, 680));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
