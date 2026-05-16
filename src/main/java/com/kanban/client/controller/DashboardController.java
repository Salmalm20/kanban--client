package com.kanban.client.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.kanban.client.network.ServerConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class DashboardController {

    @FXML private VBox boardsContainer;

    @FXML
    public void initialize() {
        loadBoards();
    }

    private void loadBoards() {
        JsonObject response = ServerConnection.getInstance()
                .sendRequest("GET_BOARDS", new JsonObject());

        if (response != null &&
                "OK".equals(response.get("status").getAsString())) {
            JsonArray boards = response
                    .getAsJsonArray("data");
            for (JsonElement el : boards) {
                JsonObject board = el.getAsJsonObject();
                VBox card = createBoardCard(board);
                boardsContainer.getChildren().add(card);
            }
        }
    }

    private VBox createBoardCard(JsonObject board) {
        VBox card = new VBox(10);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-padding: 20;" +
                        "-fx-background-radius: 12;" +
                        "-fx-cursor: hand;");

        Label title = new Label(
                board.get("title").getAsString());
        title.setStyle(
                "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;");

        card.getChildren().add(title);

        // Clic sur la carte → ouvre la vue Kanban
        card.setOnMouseClicked(e -> {
            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                                "/com/kanban/client/kanban.fxml"));
                Scene scene = new Scene(loader.load(), 900, 600);
                Stage stage = (Stage) boardsContainer
                        .getScene().getWindow();
                stage.setScene(scene);
                stage.show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        return card;
    }
}
