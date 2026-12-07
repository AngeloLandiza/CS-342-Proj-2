package edu.uic.cs342.server;

import java.util.ArrayList;

public class GameSession {
    public static final int MIN_BET = 5;
    public static final int MAX_BET = 25;

    private final Dealer dealer = new Dealer();
    private final Player player = new Player();
    private Phase phase = Phase.BETTING;

    public Phase getPhase() {
        return phase;
    }

    public Dealer getDealer() {
        return dealer;
    }

    public Player getPlayer() {
        return player;
    }

    public void placeBets(int ante, int pairPlus) {
        require(Phase.BETTING);

        if (!inRange(ante))
            throw new IllegalArgumentException("Ante must be $" + MIN_BET + " to $" + MAX_BET + ".");

        if (pairPlus != 0 && !inRange(pairPlus))
            throw new IllegalArgumentException("Pair Plus must be $" + MIN_BET + " to $" + MAX_BET + ".");

        player.setAnteBet(ante);
        player.setPairPlusBet(pairPlus);
        player.setHand(dealer.dealHand());
        dealer.setHand(dealer.dealHand());
        phase = Phase.DECIDING;
    }

    public RoundResult play() {
        require(Phase.DECIDING);
        player.setPlayBet(player.getAnteBet());

        int won = ThreeCardLogic.evalPPWinnings(player.getHand(), player.getPairPlusBet());
        int pairPlus = won > 0 ? won : -player.getPairPlusBet();
        int winner = ThreeCardLogic.dealerQualifies(dealer.getHand())
                ? ThreeCardLogic.compareHands(dealer.getHand(), player.getHand())
                : 0;
        int sign = winner == 2 ? 1 : winner == 1 ? -1 : 0;
        String outcome = sign > 0 ? "WIN" : sign < 0 ? "LOSE" : "PUSH";

        return finish(new RoundResult(outcome, sign * player.getAnteBet(), sign * player.getPlayBet(), pairPlus));
    }

    public RoundResult fold() {
        require(Phase.DECIDING);

        return finish(new RoundResult("FOLDED", -player.getAnteBet(), 0, -player.getPairPlusBet()));
    }

    public void newRound() {
        require(Phase.RESOLVED);
        player.setAnteBet(0);
        player.setPairPlusBet(0);
        player.setPlayBet(0);
        player.setHand(new ArrayList<>());
        dealer.setHand(new ArrayList<>());
        phase = Phase.BETTING;
    }

    private RoundResult finish(RoundResult result) {
        player.setTotalWinnings(player.getTotalWinnings() + result.total());
        phase = Phase.RESOLVED;

        return result;
    }

    private void require(Phase expected) {
        if (phase != expected)
            throw new IllegalStateException("Not allowed now.");
    }

    private boolean inRange(int bet) {
        return bet >= MIN_BET && bet <= MAX_BET;
    }
}
