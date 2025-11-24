package crawler;

import crawler.controller.LoginSettingController;
import crawler.controller.MainWindowController;
import crawler.model.dto.LoginInfo;
import crawler.util.CrawlerUtils;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * 인스타그램 크롤러 애플리케이션의 메인 진입점 클래스입니다.
 * <p>
 * 이 클래스는 JavaFX {@link Application}의 생명주기를 관리하며,
 * 애플리케이션 시작 시 로그인 화면을 먼저 띄우고, 로그인 정보가 저장되면, 메인 작업 화면으로 전환하는 UI 흐름을 제어합니다.
 */
public class InstagramCrawler extends Application{

    /**
     * JavaFX 애플리케이션의 UI를 초기화하고 화면 흐름을 제어합니다.
     * <p>
     * 먼저 로그인 설정 창({@code LoginSetting.fxml})을 모달 형태로 띄워 사용자 입력을 받습니다.
     * 유효한 로그인 정보가 입력되면, 메인 화면({@code MainWindow.fxml})을 로드하고
     * 로그인 정보를 전달한 뒤 Primary Stage에 설정합니다.
     * <p>
     * FXML 로드 중 오류가 발생하면 경고 창을 표시합니다.
     *
     * @param primaryStage 애플리케이션의 메인 화면이 설정될 공간.
     */
    @Override
    public void start(Stage primaryStage) {

        try {
            FXMLLoader loginLoader = new FXMLLoader(getClass().getResource("/LoginSetting.fxml"));
            Parent loginRoot = loginLoader.load();
            LoginSettingController loginController = loginLoader.getController();

            Scene loginScene = new Scene(loginRoot);

            Stage loginStage = new Stage();
            loginStage.setTitle("Login");
            loginStage.setScene(loginScene);

            loginStage.showAndWait();

            LoginInfo loginInfo = loginController.getLoginInfo();

            if (loginInfo == null) {
                return;
            }

            FXMLLoader mainLoader = new FXMLLoader(getClass().getResource("/MainWindow.fxml"));
            Parent mainRoot = mainLoader.load();

            MainWindowController mainWindowController = mainLoader.getController();
            mainWindowController.saveLoginInfo(loginInfo);

            Scene mainScene = new Scene(mainRoot);
            primaryStage.setScene(mainScene);
            primaryStage.setTitle("Instagram Crawler");
            primaryStage.show();

        } catch (IllegalAccessError | IOException e) {
            CrawlerUtils.showAlert(Alert.AlertType.ERROR, e.getMessage());
        }
    }

    /**
     * 애플리케이션을 실행하는 메인 메서드입니다.
     * <p>
     * JavaFX 런타임을 시작하고 {@link #start(Stage)} 메서드를 호출합니다.
     *
     * @param args 커맨드 라인 인자.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
