package com.kanban.client.controller;

import com.google.gson.JsonObject;
import com.kanban.client.network.ServerConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class KanbanController {

    @FXML private HBox columnsContainer;
    @FXML private Label boardTitleLabel;

    private String[] columnNames = {
            "À faire", "En cours", "En révision", "Terminé"
    };

    @FXML
    public void initialize() {
        createColumns();
    }

    private void createColumns() {
        for (String columnName : columnNames) {
            VBox column = createColumn(columnName);
            columnsContainer.getChildren().add(column);
        }
    }

    private VBox createColumn(String name) {
        VBox column = new VBox(10);
        column.setPrefWidth(220);
        column.setStyle(
                "-fx-background-color: #ebecf0;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 8;");

        Label title = new Label(name);
        title.setStyle(
                "-fx-font-weight: bold;" +
                        "-fx-font-size: 14px;");

        column.getChildren().add(title);

        // Accepter le drop
        column.setOnDragOver(e -> {
            if (e.getDragboard().hasString()) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });

        column.setOnDragDropped(e -> {
            String taskTitle = e.getDragboard().getString();
            VBox taskCard = createTaskCard(taskTitle);
            column.getChildren().add(taskCard);
            e.setDropCompleted(true);
            e.consume();
        });

        // Ajouter une tâche de test
        VBox testTask = createTaskCard("Tâche test");
        column.getChildren().add(testTask);

        return column;
    }

    private VBox createTaskCard(String title) {
        VBox card = new VBox(5);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-padding: 10;" +
                        "-fx-background-radius: 6;" +
                        "-fx-cursor: hand;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 13px;");
        card.getChildren().add(titleLabel);

        // Démarrer le drag
        card.setOnDragDetected(e -> {
            Dragboard db = card.startDragAndDrop(
                    TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();
            content.putString(title);
            db.setContent(content);

            // Supprimer la carte de sa colonne
            VBox parentColumn = (VBox) card.getParent();
            parentColumn.getChildren().remove(card);
            e.consume();
        });

        return card;
    }

    @FXML
    private void handleNewTask() {
        System.out.println("Nouvelle tâche !");
    }
}