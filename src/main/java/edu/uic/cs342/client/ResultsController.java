package edu.uic.cs342.client;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class ResultsController {
    @FXML
    private HBox dealerCards;
    @FXML
    private Label dealerLabel;
    @FXML
    private Label qualifyLabel;
    @FXML
    private Label handLabel;
    @FXML
    private HBox cards;
    @FXML
    private Label messageLabel;
    @FXML
    private Label nameLabel;
    @FXML
    private Label outcomeLabel;
    @FXML
    private Label totalLabel;
    @FXML
    private Label detailLabel;
    @FXML
    private Label roundLabel;

    private final ClientGameState state = ClientApp.getState();

    @FXML
    private void initialize() {
        String[] result = state.result;

        for (String card : result[1].split(" "))
            dealerCards.getChildren().add(new CardView(card));

        for (String card : state.cards.split(" "))
            cards.getChildren().add(new CardView(card));

        dealerLabel.setText(result[2]);
        qualifyLabel.setText(result[3].equals("true") ? "QUALIFIES" : "DOES NOT QUALIFY");
        handLabel.setText(result[4].toUpperCase());
        messageLabel.setText(state.message);
        nameLabel.setText(state.name);
        outcomeLabel.setText(result[5]);
        totalLabel.setText("Total " + ClientApp.money(state.winnings));
        detailLabel.setText(line("Ante", state.ante, result[6]) + "\n"
                + line("Play", state.play, result[7]) + "\n"
                + line("Pair Plus", state.pairPlus, result[8]));
        roundLabel.setText("This round " + signed(result[9]));
        state.setListener(this::refresh);
    }

    @FXML
    private void handleNewRound() {
        ClientApp.getClient().send("NEW_ROUND");
    }

    @FXML
    private void handleDisconnect() {
        ClientApp.getClient().send("QUIT");
    }

    public void refresh() {
        if (!state.connected)
            ClientApp.showScreen("connection.fxml", "Three Card Poker — Connect");
        else if (state.phase.equals("BETTING"))
            ClientApp.showScreen("game.fxml", "Three Card Poker — Game");
    }

    private String line(String label, int bet, String result) {
        if (bet == 0)
            return label + " -";

        return label + " " + ClientApp.money(bet) + " → " + signed(result);
    }

    private String signed(String result) {
        int amount = Integer.parseInt(result);

        return amount > 0 ? "+" + ClientApp.money(amount) : ClientApp.money(amount);
    }
}
