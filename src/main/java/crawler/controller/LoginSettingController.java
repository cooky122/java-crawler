package crawler.controller;

import crawler.model.dto.LoginInfo;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * 사용자 아이디, 비밀번호를 입력받는 컨트롤러 클래스입니다.
 * <p>
 * TextField를 이용해 아이디, 비밀번호를 입력받아 LoginInfo 객체로 반환하는 기능을 처리합니다.
 */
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

    /**
     * 로그인 정보를 객체로 생성해 반환합니다.
     * <p>
     * @return LoginInfo 객체를 반환합니다.
     */
    public LoginInfo getLoginInfo() {
        String id = idField.getText();
        String password = passwordField.getText();

        if (!isSaved) {
            return null;
        }

        return new LoginInfo(id, password);
    }
}
