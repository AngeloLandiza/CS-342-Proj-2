package edu.uic.cs342.client;

import java.io.IOException;
import java.io.UncheckedIOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class ClientApp extends Application {
    private static Stage primaryStage;
    private static ClientGameState state;
    private static TcpClient client;

    @Override
    public void start(Stage stage) {
        ClientGameState gameState = new ClientGameState();
        open(stage, gameState, new TcpClient(new MessageHandler(gameState)));
    }

    public static void open(Stage stage, ClientGameState gameState, TcpClient tcpClient) {
        primaryStage = stage;
        state = gameState;
        client = tcpClient;
        showScreen("connection.fxml", "Three Card Poker — Connect");
        stage.show();
    }

    public static void showScreen(String resource, String title) {
        try {
            Parent root = FXMLLoader.load(
                    ClientApp.class.getResource("/edu/uic/cs342/client/" + resource)
            );
            Scene scene = new Scene(root, 760, 620);
            scene.getStylesheets().add(
                    ClientApp.class.getResource("/edu/uic/cs342/client/client.css").toExternalForm()
            );
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static ClientGameState getState() {
        return state;
    }

    public static TcpClient getClient() {
        return client;
    }

    public static String money(int amount) {
        if (amount < 0)
            return "-$" + -amount;

        return "$" + amount;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
