package edu.uic.cs342.client;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class ConnectionController {
    @FXML
    private TextField hostField;
    @FXML
    private TextField portField;
    @FXML
    private TextField playerNameField;
    @FXML
    private Button connectButton;
    @FXML
    private Label statusLabel;

    private final ClientGameState state = ClientApp.getState();

    @FXML
    private void initialize() {
        connectButton.disableProperty().bind(hostField.textProperty().isEmpty()
                .or(portField.textProperty().isEmpty())
                .or(playerNameField.textProperty().isEmpty()));
        state.setListener(this::refresh);
        refresh();
    }

    @FXML
    private void handleConnect() {
        try {
            int port = Integer.parseInt(portField.getText().trim());
            state.name = playerNameField.getText().trim();
            statusLabel.setText("Connecting...");
            ClientApp.getClient().connect(hostField.getText().trim(), port, state.name);
        } catch (NumberFormatException e) {
            statusLabel.setText("Port must be a number.");
        }
    }

    public void refresh() {
        if (state.connected)
            ClientApp.showScreen("game.fxml", "Three Card Poker — Game");
        else
            statusLabel.setText(state.message);
    }
}
