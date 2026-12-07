package edu.uic.cs342.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TcpClient {
    private final MessageHandler handler;
    private volatile PrintWriter out;

    public TcpClient(MessageHandler handler) {
        this.handler = handler;
    }

    public void connect(String host, int port, String name) {
        Thread.startVirtualThread(() -> {
            try (Socket socket = new Socket(host, port)) {
                listen(socket, name);
            } catch (IOException e) {
                handler.onConnectionFailed(e.getMessage());
            }
        });
    }

    public void send(String message) {
        Thread.startVirtualThread(() -> out.println(message));
    }

    private void listen(Socket socket, String name) {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            out.println("JOIN|" + name);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            String line;

            while ((line = in.readLine()) != null)
                handler.onMessage(line);

            handler.onDisconnected();
        } catch (IOException e) {
            handler.onDisconnected();
        }
    }
}
