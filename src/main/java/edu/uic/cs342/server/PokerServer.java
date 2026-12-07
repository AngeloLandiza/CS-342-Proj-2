package edu.uic.cs342.server;

import java.io.IOException;
import java.net.ServerSocket;

public class PokerServer {
    private final int port;
    private final ServerController controller;
    private final ClientRegistry registry = new ClientRegistry();
    private ServerSocket serverSocket;

    public PokerServer(int port, ServerController controller) {
        this.port = port;
        this.controller = controller;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        Thread.startVirtualThread(this::acceptClients);
    }

    public void stop() throws IOException {
        serverSocket.close();

        for (ClientHandler client : registry.getAll())
            client.close();
    }

    public int getPort() {
        return port;
    }

    private void acceptClients() {
        try {
            while (true)
                Thread.startVirtualThread(new ClientHandler(serverSocket.accept(), registry, controller));
        } catch (IOException e) {
            controller.log("Stopped accepting connections: " + e.getMessage());
        }
    }
}
