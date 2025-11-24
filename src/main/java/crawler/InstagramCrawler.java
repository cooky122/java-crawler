package crawler;

import crawler.controller.LoginSettingController;
import crawler.controller.MainWindowController;
import crawler.model.dto.LoginInfo;
import crawler.util.CrawlerUtils;
import java.io.IOException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

public class InstagramCrawler extends Application{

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

    public static void main(String[] args) {
        launch(args);
    }
}
