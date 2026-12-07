package edu.uic.cs342.client;

import javafx.application.Platform;

public class MessageHandler {
    private final ClientGameState state;

    public MessageHandler(ClientGameState state) {
        this.state = state;
    }

    public void onMessage(String line) {
        Platform.runLater(() -> {
            String[] parts = line.split("\\|");

            switch (parts[0]) {
                case "WELCOME" -> state.connected = true;
                case "CARDS" -> state.cards = parts[1];
                case "STATE" -> {
                    state.phase = parts[1];
                    state.ante = Integer.parseInt(parts[2]);
                    state.pairPlus = Integer.parseInt(parts[3]);
                    state.play = Integer.parseInt(parts[4]);
                    state.winnings = Integer.parseInt(parts[5]);
                    state.message = parts[6];
                }
                case "RESULT" -> state.result = parts;
                case "ERROR" -> state.message = parts[1];
                case "GOODBYE" -> {
                    state.connected = false;
                    state.message = "Disconnected.";
                }
            }

            state.notifyListener();
        });
    }

    public void onConnectionFailed(String reason) {
        Platform.runLater(() -> {
            state.message = "Could not connect: " + reason;
            state.notifyListener();
        });
    }

    public void onDisconnected() {
        Platform.runLater(() -> {
            if (state.connected) {
                state.connected = false;
                state.message = "Connection lost.";
                state.notifyListener();
            }
        });
    }
}
