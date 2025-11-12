package crawler.controller;

import crawler.model.service.LoginService;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextField;

public class LoginSettingController {

    @FXML
    private TextField idField;

    @FXML
    private TextField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private ProgressBar loginProgressBar;

    private LoginService loginService;

    @FXML
    private void handleLoginButton() {
        String id = idField.getText();
        String password = passwordField.getText();

        loginService = new LoginService(id, password);
        CompletableFuture
                .runAsync(() -> loginService.createSessionFile())
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        loginButton.setDisable(false);
                    });
                    return null;
                });
    }
}
