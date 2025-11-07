package crawler.view;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class MainWindowController {

    @FXML
    private Button loginSettingButton;

    @FXML
    private TextField keywordField;

    @FXML
    private CheckBox idCheckBox;

    @FXML
    private CheckBox followerCheckBox;

    @FXML
    private CheckBox bioCheckBox;

    @FXML
    private Button startButton;

    @FXML
    private ProgressBar crawlingProgressBar;

    @FXML
    private TextArea logTextArea;

    @FXML
    private void handleOpenSettingWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/LoginSetting.fxml"));
            Parent loginPage = loader.load();

            Stage loginWindow = new Stage();
            loginWindow.setTitle("설정");
            loginWindow.setScene(new Scene(loginPage));
        } catch (IOException e) {
            e.printStackTrace();
            logTextArea.appendText("로그인 설정창을 여는데 실패했습니다.");
        }
    }

    @FXML
    private void handleStartButton() {
        String keyword = keywordField.getText();

        logTextArea.appendText("크롤링을 시작합니다.(키워드: " + keyword + ")\n");
    }
}
