package edu.uic.cs342.client;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class GameController {
    @FXML
    private Label phaseLabel;
    @FXML
    private Label messageLabel;
    @FXML
    private Button actionButton;
    @FXML
    private Label anteChip;
    @FXML
    private Label pairPlusChip;
    @FXML
    private Label playChip;
    @FXML
    private HBox cards;
    @FXML
    private Label nameLabel;
    @FXML
    private Label badgeLabel;
    @FXML
    private Label winningsLabel;
    @FXML
    private TextField anteField;
    @FXML
    private TextField pairPlusField;
    @FXML
    private Label infoLabel;
    @FXML
    private Button playButton;
    @FXML
    private Button foldButton;

    private final ClientGameState state = ClientApp.getState();

    @FXML
    private void initialize() {
        nameLabel.setText(state.name);
        state.setListener(this::refresh);
        refresh();
    }

    @FXML
    private void handleAction() {
        if (!state.phase.equals("BETTING")) {
            ClientApp.showScreen("results.fxml", "Three Card Poker — Results");
            return;
        }

        try {
            String pairPlus = pairPlusField.getText().trim();
            ClientApp.getClient().send("BET|" + Integer.parseInt(anteField.getText().trim()) + "|"
                    + (pairPlus.isEmpty() ? 0 : Integer.parseInt(pairPlus)));
        } catch (NumberFormatException e) {
            messageLabel.setText("Invalid bet: Enter whole dollars.");
        }
    }

    @FXML
    private void handlePlay() {
        ClientApp.getClient().send("PLAY");
    }

    @FXML
    private void handleFold() {
        ClientApp.getClient().send("FOLD");
    }

    @FXML
    private void handleDisconnect() {
        ClientApp.getClient().send("QUIT");
    }

    public void refresh() {
        if (!state.connected) {
            ClientApp.showScreen("connection.fxml", "Three Card Poker — Connect");
            return;
        }

        boolean betting = state.phase.equals("BETTING");
        boolean deciding = state.phase.equals("DECIDING");

        phaseLabel.setText(betting ? "Step 1 of 2: Place Bets" : "Step 2 of 2: Play or Fold");
        messageLabel.setText(state.message);
        actionButton.setText(betting ? "Deal Cards" : "Show Results");
        actionButton.setDisable(deciding);
        anteField.setDisable(!betting);
        pairPlusField.setDisable(!betting);
        playButton.setDisable(!deciding);
        foldButton.setDisable(!deciding);
        playButton.setText(betting ? "Play" : "Play " + ClientApp.money(state.ante));
        badgeLabel.setText(betting ? "SET BETS" : deciding ? "YOUR MOVE" : "ROUND OVER");
        infoLabel.setText(betting
                ? "Ante is required. Pair Plus is optional."
                : "Play costs " + ClientApp.money(state.ante) + " (matches Ante).");
        winningsLabel.setText("Winnings " + ClientApp.money(state.winnings));
        anteChip.setText("ANTE\n" + chip(state.ante));
        pairPlusChip.setText("PAIR PLUS\n" + chip(state.pairPlus));
        playChip.setText("PLAY\n" + chip(state.play));
        cards.getChildren().clear();

        if (!betting)
            for (String card : state.cards.split(" "))
                cards.getChildren().add(new CardView(card));
    }

    private String chip(int amount) {
        return amount == 0 ? "-" : ClientApp.money(amount);
    }
}
