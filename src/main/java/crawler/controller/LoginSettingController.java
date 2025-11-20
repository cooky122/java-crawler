package crawler.controller;

import crawler.model.service.LoginService;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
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

        loginButton.setDisable(true);

        loginService = new LoginService(id, password);

        CompletableFuture
                .runAsync(() -> loginService.createSessionFile())
                .exceptionally(exception -> {
                    Throwable exceptionCause = exception.getCause();

                    Platform.runLater(() -> {
                        if(exceptionCause instanceof IllegalArgumentException) {
                            showAlert(Alert.AlertType.ERROR, exceptionCause.getMessage());
                        }

                        if(exceptionCause instanceof com.microsoft.playwright.PlaywrightException) {
                            showAlert(Alert.AlertType.ERROR, exceptionCause.getMessage());
                        }
                    });
                    return null;
                })
                .whenComplete((result, error) -> {
                    Platform.runLater(() -> {

                        // 버튼 활성화
                        loginButton.setDisable(false);
                    });
                });
    }

    private void showAlert(AlertType alertType, String alertMessage) {
        Alert alert = new Alert(alertType);
        alert.setContentText(alertMessage);
        alert.showAndWait();
    }
}
