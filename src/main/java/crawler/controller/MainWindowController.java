package crawler.controller;

import crawler.model.CrawlingTarget;
import crawler.model.dto.CrawlingOption;
import crawler.model.dto.LoginInfo;
import crawler.model.service.Crawler;
import crawler.model.service.CrawlerCallback;
import crawler.util.CrawlerUtils;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * 크롤링을 진행하는 메인 컨트롤러입니다.
 * <p>
 * 키워드, 크롤링 옵션, 크롤링 데이터 수를 입력하고 시작버튼을 클릭해 크롤링을 진행합니다.
 */
public class MainWindowController {

    private LoginInfo loginInfo;

    @FXML
    private TextField keywordField;

    @FXML
    private TextField dataCountField;

    @FXML
    private CheckBox followerCheckBox;

    @FXML
    private CheckBox bioCheckBox;

    @FXML
    private Button startButton;

    @FXML
    private TextArea logTextArea;

    private Crawler crawler;

    @FXML
    private void handleStartButton() {
        CrawlingOption crawlingOption = createCrawlingOptions();

        logTextArea.clear();
        logTextArea.appendText("크롤링을 시작합니다.\n");
        startButton.setDisable(true);

        crawler = new Crawler();

        CrawlerCallback crawlerCallback = new CrawlerCallback() {
            @Override
            public void onLog(String message) {
                Platform.runLater(() -> logTextArea.appendText(message + "\n"));
            }
        };

        CompletableFuture
                .runAsync(() -> crawler.startCrawling(loginInfo, crawlingOption, crawlerCallback))
                .exceptionally(exception -> {
                    Throwable exceptionCause = exception.getCause();

                    Platform.runLater(() -> {
                        if(exceptionCause instanceof IllegalArgumentException) {
                            CrawlerUtils.showAlert(Alert.AlertType.ERROR, exceptionCause.getMessage());
                        }

                        if(exceptionCause instanceof com.microsoft.playwright.PlaywrightException) {
                            CrawlerUtils.showAlert(Alert.AlertType.ERROR, exceptionCause.getMessage());
                        }

                        if(exceptionCause instanceof IOException) {
                            CrawlerUtils.showAlert(Alert.AlertType.ERROR, exceptionCause.getMessage());
                        }
                    });
                    return null;
                })
                .whenComplete((result, error) -> {
                    Platform.runLater(() -> {

                        // 버튼 활성화
                        startButton.setDisable(false);
                    });
                });
    }

    /**
     * 사용자 아이디, 비밀번호가 저장된 loginInfo 객체를 이 클래스의 loginInfo 필드에 저장합니다.
     * <p>
     * @param loginInfo 아이디, 비밀번호가 저장된 객체입니다.
     */
    public void saveLoginInfo(LoginInfo loginInfo) {
        this.loginInfo = loginInfo;
    }

    private CrawlingOption createCrawlingOptions() {
        Set<CrawlingTarget> targets = new HashSet<>();

        String keyword = keywordField.getText();
        int dataCount = Integer.parseInt(dataCountField.getText());
        boolean followerCheck = followerCheckBox.isSelected();
        boolean bioCheck = bioCheckBox.isSelected();

        if (followerCheck)
            targets.add(CrawlingTarget.FOLLOWER_NUM);
        if (bioCheck)
            targets.add(CrawlingTarget.BIOGRAPHY);

        return new CrawlingOption(keyword, dataCount, targets);
    }
}
