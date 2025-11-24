package crawler.controller;

import crawler.model.dto.LoginInfo;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginSettingController {

    @FXML
    private TextField idField;

    @FXML
    private TextField passwordField;

    @FXML
    private Button saveButton;

    private boolean isSaved = false;

    @FXML
    private void handleSaveButton() {
        isSaved = true;

        Stage loginStage = (Stage) saveButton.getScene().getWindow();
        loginStage.close();
    }

    public LoginInfo getLoginInfo() {
        String id = idField.getText();
        String password = passwordField.getText();

        if (!isSaved) {
            return null;
        }

        return new LoginInfo(id, password);
    }
}
