package com.kanban.client.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.google.gson.JsonObject;
import com.kanban.client.network.ServerConnection;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Label passwordStrengthLabel;

    @FXML
    public void initialize() {
        passwordField.textProperty().addListener((obs, old, newVal) -> {
            if (newVal.length() < 8) {
                passwordStrengthLabel.setText("Trop court !");
                passwordStrengthLabel.setStyle(
                        "-fx-text-fill: red;");
            } else {
                passwordStrengthLabel.setText("Fort ✓");
                passwordStrengthLabel.setStyle(
                        "-fx-text-fill: green;");
            }
        });
    }

    @FXML
    private void handleRegister() {
        JsonObject data = new JsonObject();
        data.addProperty("fullName", fullNameField.getText());
        data.addProperty("email", emailField.getText());
        data.addProperty("password", passwordField.getText());

        try {
            ServerConnection.getInstance().connect("localhost", 5000);
            JsonObject response = ServerConnection.getInstance()
                    .sendRequest("REGISTER", data);

            if (response != null &&
                    "OK".equals(response.get("status").getAsString())) {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                                "/com/kanban/client/dashboard.fxml"));
                Scene scene = new Scene(loader.load(), 900, 600);
                Stage stage = (Stage) emailField.getScene().getWindow();
                stage.setScene(scene);
                stage.show();

            } else {
                errorLabel.setText("Erreur lors de l'inscription");
            }
        } catch (Exception e) {
            errorLabel.setText("Impossible de contacter le serveur");
        }
    }
}
