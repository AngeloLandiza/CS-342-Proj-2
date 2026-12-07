package edu.uic.cs342.client;

public class ClientGameState {
    boolean connected;
    String name = "";
    String phase = "BETTING";
    String message = "Not connected";
    String cards = "";
    String[] result;
    int ante;
    int pairPlus;
    int play;
    int winnings;

    private Runnable listener;

    public void setListener(Runnable listener) {
        this.listener = listener;
    }

    public void notifyListener() {
        listener.run();
    }
}
