package com.kanban.client.network;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import javafx.application.Platform;

import java.io.*;
import java.net.Socket;
import java.util.function.Consumer;

public class ServerConnection {

    private static ServerConnection instance;
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public static ServerConnection getInstance() {
        if (instance == null) instance = new ServerConnection();
        return instance;
    }

    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new PrintWriter(socket.getOutputStream(), true);
        in = new BufferedReader(
                new InputStreamReader(socket.getInputStream()));
    }

    public JsonObject sendRequest(String action, JsonObject data) {
        try {
            JsonObject request = new JsonObject();
            request.addProperty("action", action);
            request.add("data", data);
            out.println(request.toString());
            String response = in.readLine();
            return JsonParser.parseString(response).getAsJsonObject();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void startListening(Consumer<JsonObject> onMessage) {
        Thread listener = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    String finalLine = line;
                    Platform.runLater(() -> {
                        JsonObject msg = JsonParser
                                .parseString(finalLine).getAsJsonObject();
                        onMessage.accept(msg);
                    });
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
        listener.setDaemon(true);
        listener.start();
    }
}
