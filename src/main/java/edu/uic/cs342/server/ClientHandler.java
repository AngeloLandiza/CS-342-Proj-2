package edu.uic.cs342.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ClientRegistry registry;
    private final ServerController controller;
    private final GameSession session = new GameSession();
    private PrintWriter out;
    private String name;
    private int id;

    public ClientHandler(Socket socket, ClientRegistry registry, ServerController controller) {
        this.socket = socket;
        this.registry = registry;
        this.controller = controller;
    }

    @Override
    public void run() {
        try (socket) {
            out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String line;
            boolean open = true;

            while (open && (line = in.readLine()) != null)
                open = handleMessage(line);
        } catch (IOException e) {
            controller.log("Network error: " + e.getMessage());
        }

        if (id != 0) {
            registry.remove(id);
            controller.log(this + " disconnected.");
            showClients();
        }
    }

    public void close() throws IOException {
        socket.close();
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }

    private boolean handleMessage(String line) {
        String[] parts = line.split("\\|");

        try {
            if (id == 0 && !parts[0].equals("JOIN"))
                throw new IllegalStateException("Join first.");

            switch (parts[0]) {
                case "JOIN" -> join(parts[1]);
                case "BET" -> {
                    session.placeBets(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                    send("CARDS|" + cards(session.getPlayer().getHand()));
                    sendState("Cards dealt. Play or Fold.");
                    controller.log(this + " bet $" + parts[1] + " Ante and $" + parts[2] + " Pair Plus.");
                }
                case "PLAY" -> sendResult(session.play());
                case "FOLD" -> sendResult(session.fold());
                case "NEW_ROUND" -> {
                    session.newRound();
                    sendState("Set your bets, then deal.");
                }
                case "QUIT" -> {
                    send("GOODBYE");

                    return false;
                }
                default -> throw new IllegalArgumentException("Unknown message.");
            }
        } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
            sendError("Malformed message.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            sendError(e.getMessage());
        }

        return true;
    }

    private void join(String playerName) {
        if (id != 0)
            throw new IllegalStateException("Already joined.");

        name = playerName;
        id = registry.add(this);
        send("WELCOME|" + id);
        sendState("Set your bets, then deal.");
        controller.log(this + " connected.");
        showClients();
    }

    private void send(String message) {
        out.println(message);
    }

    private void sendState(String message) {
        Player player = session.getPlayer();
        send("STATE|" + session.getPhase() + "|" + player.getAnteBet() + "|" + player.getPairPlusBet() + "|"
                + player.getPlayBet() + "|" + player.getTotalWinnings() + "|" + message);
    }

    private void sendResult(RoundResult result) {
        ArrayList<Card> dealerHand = session.getDealer().getHand();
        send("RESULT|" + cards(dealerHand) + "|" + ThreeCardLogic.handName(dealerHand) + "|"
                + ThreeCardLogic.dealerQualifies(dealerHand) + "|"
                + ThreeCardLogic.handName(session.getPlayer().getHand()) + "|" + result.outcome() + "|"
                + result.ante() + "|" + result.play() + "|" + result.pairPlus() + "|" + result.total());
        sendState("Round complete: " + result.outcome());
        controller.log(this + " finished a round: " + result.outcome() + " " + result.total() + ".");
    }

    private void sendError(String message) {
        send("ERROR|" + message);
        controller.log("Error from " + (id == 0 ? socket.getRemoteSocketAddress() : this) + ": " + message);
    }

    private void showClients() {
        synchronized (registry) {
            controller.showClients(registry.names());
        }
    }

    private String cards(ArrayList<Card> hand) {
        return hand.get(0) + " " + hand.get(1) + " " + hand.get(2);
    }
}
