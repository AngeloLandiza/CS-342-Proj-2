package edu.uic.cs342.server;

public record RoundResult(String outcome, int ante, int play, int pairPlus) {
    public int total() {
        return ante + play + pairPlus;
    }
}
