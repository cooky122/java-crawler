package crawler.util;

import com.microsoft.playwright.Page;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

/**
 * 크롤링 중 사용하는 부가 기능을 정리한 객체입니다.
 * <p>
 */
public class CrawlerUtils {

    /**
     * 알림 유형과 메세지를 받아 알림창을 띄웁니다.
     * <p>
     * @param alertType 알림 유형.
     * @param alertMessage 알림 메세지.
     */
    public static void showAlert(AlertType alertType, String alertMessage) {
        Alert alert = new Alert(alertType);
        alert.setContentText(alertMessage);
        alert.showAndWait();
    }

    /**
     * 페이지가 최소 시간과 최대 시간 사이의 무작위 시간동안 대기하도록 합니다.
     * <p>
     * @param page 페이지 객체.
     * @param minSeconds 최소 시간.
     * @param maxSeconds 최대 시간.
     */
    public void randomSleep(Page page, double minSeconds, double maxSeconds) {
        double minMillis = minSeconds * 1000;
        double maxMillis = maxSeconds * 1000;

        double randomMillis = minMillis + (Math.random() * (maxMillis - minMillis));

        page.waitForTimeout(randomMillis);
    }
}
