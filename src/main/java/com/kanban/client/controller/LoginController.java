package com.kanban.client.controller;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.google.gson.JsonObject;
import com.kanban.client.network.ServerConnection;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    @FXML
    private void handleLogin() {
        JsonObject data = new JsonObject();
        data.addProperty("email", emailField.getText());
        data.addProperty("password", passwordField.getText());

        JsonObject response = ServerConnection.getInstance()
                .sendRequest("LOGIN", data);

        if (response != null &&
                "OK".equals(response.get("status").getAsString())) {
            System.out.println("Connexion réussie !");
        } else {
            errorLabel.setText("Email ou mot de passe incorrect");
        }
    }

    @FXML
    private void handleRegister() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/kanban/client/register.fxml"));
            Scene scene = new Scene(loader.load(), 900, 600);
            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            errorLabel.setText("Erreur de navigation");
        }
    }
}