package edu.uic.cs342.server;

import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class ServerController {
    @FXML private TextField portField;
    @FXML private Label statusLabel;
    @FXML private Label clientCountLabel;
    @FXML private ListView<String> clientsList;
    @FXML private TextArea activityArea;

    private PokerServer server;

    @FXML
    private void handleStartServer() {
        if (server != null)
            return;

        try {
            PokerServer started = new PokerServer(Integer.parseInt(portField.getText().trim()), this);
            started.start();
            server = started;
            statusLabel.setText("Running on port " + server.getPort());
            log("Server started.");
        } catch (IOException | IllegalArgumentException e) {
            log("Error: could not start server: " + e.getMessage());
        }
    }

    @FXML
    private void handleStopServer() {
        if (server == null)
            return;

        try {
            server.stop();
        } catch (IOException e) {
            log("Error: " + e.getMessage());
        }

        server = null;
        statusLabel.setText("Stopped");
        log("Server stopped.");
    }

    public void log(String message) {
        Platform.runLater(() -> activityArea.appendText(message + System.lineSeparator()));
    }

    public void showClients(java.util.List<String> clientNames) {
        Platform.runLater(() -> {
            clientsList.getItems().setAll(clientNames);
            clientCountLabel.setText("Connected clients: " + clientNames.size());
        });
    }
}
