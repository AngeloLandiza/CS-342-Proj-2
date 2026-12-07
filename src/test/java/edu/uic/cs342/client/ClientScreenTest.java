package edu.uic.cs342.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isDisabled;
import static org.testfx.matcher.base.NodeMatchers.isEnabled;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

import java.util.ArrayList;
import java.util.List;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

class ClientScreenTest extends ApplicationTest {
    private final List<String> sent = new ArrayList<>();
    private MessageHandler handler;

    @Override
    public void start(Stage stage) {
        ClientGameState state = new ClientGameState();
        handler = new MessageHandler(state);
        ClientApp.open(stage, state, new TcpClient(handler) {
            @Override
            public void connect(String host, int port, String name) {
                sent.add("JOIN|" + name);
            }

            @Override
            public void send(String message) {
                sent.add(message);
            }
        });
    }

    @Test
    void connectIsDisabledUntilPlayerNameIsEntered() {
        verifyThat("#connectButton", isDisabled());

        clickOn("#playerNameField").write("Alex");

        verifyThat("#connectButton", isEnabled());
    }

    @Test
    void connectSendsJoinAndShowsConnecting() {
        clickOn("#playerNameField").write("Alex");
        clickOn("#connectButton");

        assertEquals(List.of("JOIN|Alex"), sent);
        verifyThat("#statusLabel", hasText("Connecting..."));
    }

    @Test
    void welcomeOpensGameScreen() {
        join();

        verifyThat("#phaseLabel", hasText("Step 1 of 2: Place Bets"));
    }

    @Test
    void newRoundReturnsFromResultsToGameScreen() {
        finishRound();
        verifyThat("#outcomeLabel", hasText("WIN"));

        clickOn("#newRoundButton");
        receive("STATE|BETTING|0|0|0|10|Set your bets, then deal.");

        verifyThat("#phaseLabel", hasText("Step 1 of 2: Place Bets"));
    }

    @Test
    void playAndFoldAreDisabledWhileBetting() {
        join();

        verifyThat("#actionButton", isEnabled());
        verifyThat("#playButton", isDisabled());
        verifyThat("#foldButton", isDisabled());
    }

    @Test
    void dealSendsBetAndEnablesPlayAndFold() {
        deal();

        assertEquals(List.of("JOIN|Alex", "BET|5|0"), sent);
        verifyThat("#anteField", isDisabled());
        verifyThat("#actionButton", isDisabled());
        verifyThat("#playButton", isEnabled());
        verifyThat("#foldButton", isEnabled());
    }

    @Test
    void serverErrorIsShown() {
        join();

        receive("ERROR|Ante must be $5 to $25.");

        verifyThat("#messageLabel", hasText("Ante must be $5 to $25."));
    }

    @Test
    void resultsShowPayoutsFromServer() {
        finishRound();

        verifyThat("#totalLabel", hasText("Total $10"));
        verifyThat("#roundLabel", hasText("This round +$10"));
    }

    @Test
    void lostConnectionReturnsToConnectionScreen() {
        join();

        handler.onDisconnected();
        WaitForAsyncUtils.waitForFxEvents();

        verifyThat("#statusLabel", hasText("Connection lost."));
    }

    private void join() {
        clickOn("#playerNameField").write("Alex");
        clickOn("#connectButton");
        receive("WELCOME|101", "STATE|BETTING|0|0|0|0|Set your bets, then deal.");
    }

    private void deal() {
        join();
        clickOn("#actionButton");
        receive("CARDS|K♠ K♦ 4♣", "STATE|DECIDING|5|0|0|0|Cards dealt. Play or Fold.");
    }

    private void finishRound() {
        deal();
        clickOn("#playButton");
        receive("RESULT|Q♥ 7♠ 3♦|High Card|true|Pair|WIN|5|5|0|10", "STATE|RESOLVED|5|0|5|10|Round complete: WIN");
        clickOn("#actionButton");
    }

    private void receive(String... lines) {
        for (String line : lines)
            handler.onMessage(line);

        WaitForAsyncUtils.waitForFxEvents();
    }
}
