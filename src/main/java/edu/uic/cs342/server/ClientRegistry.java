package edu.uic.cs342.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ClientRegistry {
    private final Map<Integer, ClientHandler> clients = new HashMap<>();
    private int nextId = 101;

    public synchronized int add(ClientHandler client) {
        clients.put(nextId, client);

        return nextId++;
    }

    public synchronized void remove(int id) {
        clients.remove(id);
    }

    public synchronized ClientHandler get(int id) {
        return clients.get(id);
    }

    public synchronized List<ClientHandler> getAll() {
        return new ArrayList<>(clients.values());
    }

    public synchronized int size() {
        return clients.size();
    }

    public synchronized List<String> names() {
        List<String> names = new ArrayList<>();
        clients.forEach((id, client) -> names.add(client.getName() + " (" + id + ")"));

        return names;
    }
}
