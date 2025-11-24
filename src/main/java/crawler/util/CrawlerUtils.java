package crawler.util;

import com.microsoft.playwright.Page;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class CrawlerUtils {

    public static void showAlert(AlertType alertType, String alertMessage) {
        Alert alert = new Alert(alertType);
        alert.setContentText(alertMessage);
        alert.showAndWait();
    }

    public void randomSleep(Page page, double minSeconds, double maxSeconds) {
        double minMillis = minSeconds * 1000;
        double maxMillis = maxSeconds * 1000;

        double randomMillis = minMillis + (Math.random() * (maxMillis - minMillis));

        System.out.println(String.format("⏳ %.2f초 동안 대기합니다...", randomMillis / 1000));

        page.waitForTimeout(randomMillis);
    }
}
