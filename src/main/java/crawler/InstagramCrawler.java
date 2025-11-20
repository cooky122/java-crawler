package crawler;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

public class InstagramCrawler extends Application{

    @Override
    public void start(Stage mainStage) {

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/MainWindow.fxml"));

            Parent root = loader.load();
            Scene scene = new Scene(root);

            mainStage.setTitle("Instagram Crawler");
            mainStage.setScene(scene);
            mainStage.show();

        } catch (IOException e) {
            e.printStackTrace();

            Alert alertWindow = new Alert(AlertType.ERROR);
            alertWindow.setTitle("시작 오류");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
