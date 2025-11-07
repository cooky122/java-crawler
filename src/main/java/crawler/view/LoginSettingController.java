package crawler.view;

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
    private Button login;

    @FXML
    private ProgressBar loginProgressBar;

    @FXML
    private void handleLoginButton() {
        String id = idField.getText();
        String password = passwordField.getText();


    }
}
